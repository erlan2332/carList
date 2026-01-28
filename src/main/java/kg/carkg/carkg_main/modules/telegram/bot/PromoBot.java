package kg.carkg.carkg_main.modules.telegram.bot;

import kg.carkg.carkg_main.shared.common.BadRequestException;
import kg.carkg.carkg_main.shared.common.NotFoundException;
import kg.carkg.carkg_main.modules.wheels.dto.internal.InternalAdByCodeDto;
import kg.carkg.carkg_main.modules.wheels.dto.internal.SetPromoByCodeResponse;
import kg.carkg.carkg_main.modules.wheels.usecase.AdUseCases;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.api.methods.AnswerCallbackQuery;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.methods.updatingmessages.DeleteMessage;
import org.telegram.telegrambots.meta.api.objects.*;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardButton;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Pattern;

@Component
public class PromoBot extends TelegramLongPollingBot {

    private final AdUseCases adUseCases;

    private final String token;
    private final String username;

    // ✅ allowlist по username (без @), в нижнем регистре
    private final Set<String> allowedUsernames;

    public PromoBot(
            AdUseCases adUseCases,
            @Value("${app.telegram.token}") String token,
            @Value("${app.telegram.username}") String username,
            @Value("${app.telegram.allowed-usernames:}") String allowedUsernamesCsv
    ) {
        this.adUseCases = adUseCases;
        this.token = token;
        this.username = username;
        this.allowedUsernames = parseAllowedUsernames(allowedUsernamesCsv);
    }

    @Override
    public String getBotToken() { return token; }

    @Override
    public String getBotUsername() { return username; }

    // ---- Dialog state ----

    private enum State { WAIT_CODE, WAIT_NEW_PRICE }

    private static final Pattern CODE_6 = Pattern.compile("^\\d{6}$");

    // callback data
    private static final String CB_KEEP = "PROMO_KEEP";
    private static final String CB_CHANGE = "PROMO_CHANGE";

    private static class Session {
        State state = State.WAIT_CODE;
        String code;
        InternalAdByCodeDto ad;

        // ✅ хранит ТОЛЬКО последнее сообщение бота с inline-кнопками
        Integer lastKeyboardMsgId;
    }

    private final Map<Long, Session> sessions = new ConcurrentHashMap<>();

    private Session session(Long chatId) {
        return sessions.computeIfAbsent(chatId, k -> new Session());
    }

    @Override
    public void onUpdateReceived(Update update) {
        try {
            // callback
            if (update.hasCallbackQuery()) {
                CallbackQuery cq = update.getCallbackQuery();
                Long chatId = cq.getMessage().getChatId();

                // ✅ проверка доступа по username
                if (!isAllowedByUsername(cq.getFrom())) {
                    answerCallbackSafe(cq.getId(), "Нет доступа");
                    send(chatId, "⛔️ Доступ запрещён.");
                    return;
                }

                handleCallback(cq);
                return;
            }

            // message
            if (!update.hasMessage() || !update.getMessage().hasText()) return;

            Message msg = update.getMessage();
            Long chatId = msg.getChatId();
            String text = msg.getText().trim();

            // ✅ проверка доступа по username
            if (!isAllowedByUsername(msg.getFrom())) {
                send(chatId, "⛔️ Доступ запрещён.");
                return;
            }

            Session s = session(chatId);

            if (text.equals("/start")) {
                reset(s);
                deleteKeyboardMsgIfAny(chatId, s);
                send(chatId, "Привет! Отправь 6-значный код машины (например 000123).");
                return;
            }

            // (необязательно) показать кто ты
            if (text.equals("/whoami")) {
                String u = msg.getFrom() != null ? msg.getFrom().getUserName() : null;
                send(chatId, "Твой username: @" + (u == null ? "— (нет username)" : u));
                return;
            }

            if (s.state == State.WAIT_CODE) {
                handleCode(chatId, s, text);
            } else if (s.state == State.WAIT_NEW_PRICE) {
                handleNewPrice(chatId, s, text);
            }

        } catch (Exception e) {
            Long chatId = null;
            if (update.hasMessage()) chatId = update.getMessage().getChatId();
            else if (update.hasCallbackQuery()) chatId = update.getCallbackQuery().getMessage().getChatId();

            if (chatId != null) {
                Session s = session(chatId);
                // удаляем только кнопочное сообщение (если было)
                deleteKeyboardMsgIfAny(chatId, s);
                send(chatId, "Ошибка: " + safeMessage(e) + "\n/start чтобы начать заново.");
            }
        }
    }

    // 1) Пользователь прислал код -> бот нашёл авто -> сразу 2 кнопки
    private void handleCode(Long chatId, Session s, String text) {
        if (!CODE_6.matcher(text).matches()) {
            send(chatId, "Код должен быть из 6 цифр. Пример: 000123");
            return;
        }

        InternalAdByCodeDto ad = adUseCases.getInternalByCode(text);

        s.code = text;
        s.ad = ad;
        s.state = State.WAIT_CODE; // остаёмся здесь, дальше выбор кнопкой

        String car = String.format("%s %s %s",
                nz(ad.brand()), nz(ad.model()), ad.year() == null ? "" : ad.year());

        String msg =
                "Нашёл:\n" +
                        car + "\n" +
                        "Код: " + ad.code() + "\n" +
                        "Текущая цена: " + ad.price() + "\n" +
                        (ad.promoPrice() != null ? ("Сейчас уже акция: " + ad.promoPrice() + "\n") : "") +
                        "\nВыбери действие:";

        InlineKeyboardMarkup kb = new InlineKeyboardMarkup(List.of(
                List.of(button("✅ Оставить текущую цену (сделать акцией)", CB_KEEP)),
                List.of(button("✏️ Изменить цену", CB_CHANGE))
        ));

        // ✅ удаляем ТОЛЬКО прошлую клавиатуру и отправляем новую
        sendKeyboard(chatId, s, msg, kb);
    }

    // 2) Нажали кнопку: удаляем кнопочное сообщение и выполняем действие
    private void handleCallback(CallbackQuery cq) throws TelegramApiException {
        Long chatId = cq.getMessage().getChatId();
        String data = cq.getData();

        Session s = session(chatId);

        // ✅ удаляем сообщение, на котором нажали кнопку (оно кнопочное)
        deleteSafe(chatId, cq.getMessage().getMessageId());
        s.lastKeyboardMsgId = null;

        if (s.code == null || s.ad == null) {
            answerCallback(cq.getId(), "Сессия пустая. Нажми /start");
            send(chatId, "Нажми /start и начни заново.");
            return;
        }

        if (CB_KEEP.equals(data)) {
            SetPromoByCodeResponse res = adUseCases.setPromoByCode(s.code, null, true);
            answerCallback(cq.getId(), "Готово!");
            reset(s);

            send(chatId,
                    "✅ Сделано! Машина стала акционной.\n" +
                            "Код: " + res.code() + "\n" +
                            "Цена: " + res.price() + "\n" +
                            "Акционная цена: " + res.promoPrice() + " (оставили текущую)\n\n" +
                            "Отправь следующий 6-значный код.");
            return;
        }

        if (CB_CHANGE.equals(data)) {
            answerCallback(cq.getId(), "Ок, введи новую цену");
            s.state = State.WAIT_NEW_PRICE;

            send(chatId,
                    "Введи новую акционную цену (числом), например: 1200000\n" +
                            "Код: " + s.code + "\n" +
                            "Текущая цена: " + s.ad.price());
        }
    }

    // 3) Пользователь ввёл новую цену -> делаем акцию
    private void handleNewPrice(Long chatId, Session s, String text) {
        if (s.code == null || s.ad == null) {
            reset(s);
            send(chatId, "Сессия пустая. Нажми /start");
            return;
        }

        Long newPrice = parseLongPrice(text);
        if (newPrice == null || newPrice <= 0) {
            send(chatId, "Цена должна быть числом > 0. Пример: 1200000");
            return;
        }

        SetPromoByCodeResponse res = adUseCases.setPromoByCode(s.code, newPrice, false);

        reset(s);
        send(chatId,
                "✅ Сделано! Машина стала акционной.\n" +
                        "Код: " + res.code() + "\n" +
                        "Цена: " + res.price() + "\n" +
                        "Акционная цена: " + res.promoPrice() + "\n\n" +
                        "Отправь следующий 6-значный код.");
    }

    private void reset(Session s) {
        s.state = State.WAIT_CODE;
        s.code = null;
        s.ad = null;
        // lastKeyboardMsgId не трогаем — его удаляем по месту
    }

    private InlineKeyboardButton button(String text, String data) {
        InlineKeyboardButton b = new InlineKeyboardButton();
        b.setText(text);
        b.setCallbackData(data);
        return b;
    }

    // ---- keyboard message management (delete only button messages) ----

    private void deleteKeyboardMsgIfAny(Long chatId, Session s) {
        if (s.lastKeyboardMsgId == null) return;
        deleteSafe(chatId, s.lastKeyboardMsgId);
        s.lastKeyboardMsgId = null;
    }

    private void sendKeyboard(Long chatId, Session s, String text, InlineKeyboardMarkup kb) {
        // ✅ удаляем ТОЛЬКО старое кнопочное сообщение
        deleteKeyboardMsgIfAny(chatId, s);

        SendMessage sm = new SendMessage(chatId.toString(), text);
        sm.setReplyMarkup(kb);

        try {
            Message sent = execute(sm);
            s.lastKeyboardMsgId = sent.getMessageId();
        } catch (TelegramApiException ignored) {}
    }

    private void deleteSafe(Long chatId, Integer msgId) {
        try {
            execute(new DeleteMessage(chatId.toString(), msgId));
        } catch (Exception ignored) {
            // Telegram может запретить удалить старое/чужое сообщение — игнорируем
        }
    }

    // ---- simple send ----

    private void send(Long chatId, String text) {
        SendMessage sm = new SendMessage(chatId.toString(), text);
        try {
            execute(sm);
        } catch (TelegramApiException ignored) {}
    }

    private void answerCallback(String callbackId, String text) throws TelegramApiException {
        AnswerCallbackQuery a = new AnswerCallbackQuery();
        a.setCallbackQueryId(callbackId);
        a.setText(text);
        execute(a);
    }

    private void answerCallbackSafe(String callbackId, String text) {
        try {
            answerCallback(callbackId, text);
        } catch (Exception ignored) {}
    }

    private Long parseLongPrice(String raw) {
        try {
            String s = raw.replace(" ", "").replace("_", "");
            return Long.parseLong(s);
        } catch (Exception e) {
            return null;
        }
    }

    private String safeMessage(Exception e) {
        if (e instanceof NotFoundException || e instanceof BadRequestException) return e.getMessage();
        return "Unexpected error";
    }

    private String nz(String s) { return s == null ? "" : s; }

    // ---- allowlist by username ----

    private Set<String> parseAllowedUsernames(String raw) {
        Set<String> set = new HashSet<>();
        if (raw == null || raw.isBlank()) return set; // пусто => никого не пускаем
        for (String p : raw.split(",")) {
            String s = p.trim().toLowerCase();
            if (s.startsWith("@")) s = s.substring(1);
            if (!s.isBlank()) set.add(s);
        }
        return set;
    }

    private boolean isAllowedByUsername(User u) {
        if (u == null) return false;
        String name = u.getUserName();
        if (name == null || name.isBlank()) return false; // если у человека нет username — не пускаем
        return allowedUsernames.contains(name.toLowerCase());
    }
}
