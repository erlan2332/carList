package kg.carkg.carkg_main.modules.telegram.publisher;

import kg.carkg.carkg_main.modules.wheels.domain.entity.Ad;
import kg.carkg.carkg_main.modules.wheels.domain.entity.AdMedia;
import kg.carkg.carkg_main.modules.wheels.domain.enums.MediaType;
import kg.carkg.carkg_main.modules.wheels.repository.AdMediaRepository;
import kg.carkg.carkg_main.modules.wheels.repository.AdRepository;
import kg.carkg.carkg_main.modules.telegram.config.PublicBaseProps;
import kg.carkg.carkg_main.modules.telegram.config.TelegramChannelProps;
import org.springframework.stereotype.Service;

import java.text.NumberFormat;
import java.util.*;

@Service
public class TelegramAdPublisher {

    private final TelegramChannelClient tg;
    private final TelegramChannelProps tgProps;
    private final PublicBaseProps baseProps;
    private final AdRepository adRepo;
    private final AdMediaRepository mediaRepo;

    public TelegramAdPublisher(
            TelegramChannelClient tg,
            TelegramChannelProps tgProps,
            PublicBaseProps baseProps,
            AdRepository adRepo,
            AdMediaRepository mediaRepo
    ) {
        this.tg = tg;
        this.tgProps = tgProps;
        this.baseProps = baseProps;
        this.adRepo = adRepo;
        this.mediaRepo = mediaRepo;
    }

    /**
     * ✅ ОДНО сообщение в канале:
     * - 1 фото (обложка)
     * - читабельный caption (сначала дилер, потом авто, потом цена, потом остальное)
     * - inline-кнопка "Подробнее" (ведёт на сайт)
     */
    public void publishAdToChannel(Long adId) {
        Ad ad = adRepo.findById(adId)
                .orElseThrow(() -> new IllegalArgumentException("Ad not found: " + adId));

        List<String> photos = mediaRepo.findByAd_IdOrderBySortOrderAscIdAsc(adId).stream()
                .filter(m -> m != null && m.getType() == MediaType.PHOTO)
                .map(AdMedia::getUrl)
                .filter(Objects::nonNull)
                .map(String::trim)
                .filter(s -> !s.isBlank())
                .map(this::toAbsoluteUrl)
                .distinct()
                .toList();

        String caption = buildCaptionHtml(ad);
        String publicUrl = buildPublicUrl(ad);

        // ✅ 1) Альбом фоток (до 10 в группе)
        if (!photos.isEmpty()) {
            int idx = 0;
            while (idx < photos.size()) {
                int end = Math.min(idx + 10, photos.size());
                List<Map<String, Object>> media = new ArrayList<>();

                for (int i = idx; i < end; i++) {
                    Map<String, Object> item = new HashMap<>();
                    item.put("type", "photo");
                    item.put("media", photos.get(i));

                    // caption — только на первом фото первой группы
                    if (idx == 0 && i == idx) {
                        item.put("caption", caption);
                        item.put("parse_mode", "HTML");
                    }

                    media.add(item);
                }

                tg.sendMediaGroup(tgProps.channelId(), media);
                idx = end;
            }

            // ✅ 2) Кнопка отдельным сообщением (к альбому нельзя прикрепить)
            tg.sendMessage(
                    tgProps.channelId(),
                    "Открыть объявление:",
                    inlineUrlButton("Подробнее", publicUrl)
            );

        } else {
            // Нет фото: всё одним сообщением с кнопкой
            tg.sendMessage(tgProps.channelId(), caption, inlineUrlButton("Подробнее", publicUrl));
        }
    }


    private Map<String, Object> inlineUrlButton(String text, String url) {
        Map<String, Object> btn = new HashMap<>();
        btn.put("text", text);
        btn.put("url", url);

        Map<String, Object> markup = new HashMap<>();
        markup.put("inline_keyboard", List.of(List.of(btn)));
        return markup;
    }

    private String buildPublicUrl(Ad ad) {
        String code = ad.getCode() == null ? "" : ad.getCode();
        return "https://carkg.kg/c/" + escAttr(code);
    }

    /**
     * Порядок:
     * 1) Автосалон
     * 2) Модель/год
     * 3) Цена
     * 4) Пробег/топливо/объём/код
     */
    private String buildCaptionHtml(Ad ad) {
        // 1) дилер
        String dealerName = ad.getDealer() != null ? nz(ad.getDealer().getName()) : "";
        String city = ad.getDealer() != null ? nz(ad.getDealer().getCity()) : "";

        StringBuilder sb = new StringBuilder();

        if (!dealerName.isBlank()) {
            sb.append("<b>").append(esc(dealerName)).append("</b>");
            if (!city.isBlank()) sb.append(" • ").append(esc(city));
            sb.append("\n\n");
        }

        // 2) авто
        String title = (nz(ad.getBrand()) + " " + nz(ad.getModel())).trim();
        if (title.isBlank()) title = "Авто";

        sb.append("<b>").append(esc(title)).append("</b>");
        if (ad.getYear() != null) sb.append(" • ").append(esc(String.valueOf(ad.getYear())));
        sb.append("\n");

        // 3) цена
        Long price = ad.getPrice();
        Long promo = ad.getPromoPrice();

        if (promo != null && promo > 0) {
            sb.append("<s>")
                    .append(esc(fmtMoney(price)))
                    .append("</s>  <b>")
                    .append(esc(fmtMoney(promo)))
                    .append("</b> c \n");
        } else {
            sb.append("<b>")
                    .append(esc(fmtMoney(price)))
                    .append("</b> c\n");
        }

        // 4) остальное
        String mileage = ad.getMileage() == null ? "—" : (fmtInt(ad.getMileage()) + " км");
        String fuel = ruFuel(ad.getFuelType() == null ? null : ad.getFuelType().name());
        String vol = ad.getEngineVolume() == null ? "—" : (ad.getEngineVolume().stripTrailingZeros().toPlainString() + " л");
        String code = ad.getCode() == null ? "—" : ad.getCode();

        sb.append("Пробег: <b>").append(esc(mileage)).append("</b>\n");
        sb.append("Топливо: <b>").append(esc(fuel)).append("</b>\n");
        sb.append("Объём: <b>").append(esc(vol)).append("</b>\n");
        sb.append("Код: <b>").append(esc(code)).append("</b>");

        return sb.toString();
    }

    private String toAbsoluteUrl(String raw) {
        if (raw.startsWith("http://") || raw.startsWith("https://")) return raw;

        String base = baseProps.publicBaseUrl();
        if (base == null || base.isBlank()) {
            throw new IllegalStateException("app.public-base-url is empty (needed to build absolute media URLs)");
        }

        if (base.endsWith("/") && raw.startsWith("/")) return base.substring(0, base.length() - 1) + raw;
        if (!base.endsWith("/") && !raw.startsWith("/")) return base + "/" + raw;
        return base + raw;
    }

    private static String fmtMoney(Long v) {
        if (v == null) return "—";
        return NumberFormat.getInstance(new Locale("ru", "RU")).format(v);
    }

    private static String fmtInt(Integer v) {
        if (v == null) return "—";
        return NumberFormat.getInstance(new Locale("ru", "RU")).format(v);
    }

    private static String ruFuel(String v) {
        if (v == null || v.isBlank()) return "—";
        return switch (v) {
            case "GASOLINE" -> "Бензин";
            case "DIESEL" -> "Дизель";
            case "HYBRID" -> "Гибрид";
            case "ELECTRIC" -> "Электро";
            case "GAS" -> "Газ";
            default -> v;
        };
    }

    private static String nz(String s) { return s == null ? "" : s; }

    private static String esc(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;");
    }

    private static String escAttr(String s) {
        if (s == null) return "";
        return esc(s).replace("\"", "&quot;");
    }
}
