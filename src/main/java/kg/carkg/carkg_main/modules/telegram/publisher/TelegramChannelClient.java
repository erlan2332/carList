package kg.carkg.carkg_main.modules.telegram.publisher;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import kg.carkg.carkg_main.modules.telegram.config.TelegramChannelProps;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.*;

@Component
public class TelegramChannelClient {
    private final RestTemplate rest = new RestTemplate();
    private final TelegramChannelProps props;
    private final ObjectMapper om = new ObjectMapper();

    public TelegramChannelClient(TelegramChannelProps props) {
        this.props = props;
    }

    private String api(String method) {
        return "https://api.telegram.org/bot" + props.token() + "/" + method;
    }

    public void sendMessage(String chatId, String text, Map<String, Object> replyMarkupOrNull) {
        if (text == null || text.isBlank()) {
            throw new IllegalArgumentException("Telegram sendMessage: text is empty");
        }

        Map<String, Object> body = new HashMap<>();
        body.put("chat_id", chatId);
        body.put("text", text);
        body.put("parse_mode", "HTML");
        body.put("disable_web_page_preview", true);

        if (replyMarkupOrNull != null) body.put("reply_markup", replyMarkupOrNull);
        postJson(api("sendMessage"), body);
    }

    /**
     * ✅ Один пост: фото + подпись + кнопка
     * Telegram поддерживает inline клавиатуру тут.
     */
    public void sendPhoto(String chatId, String photoUrl, String captionOrNull, Map<String, Object> replyMarkupOrNull) {
        if (photoUrl == null || photoUrl.isBlank()) {
            throw new IllegalArgumentException("Telegram sendPhoto: photoUrl is empty");
        }

        Map<String, Object> body = new HashMap<>();
        body.put("chat_id", chatId);
        body.put("photo", photoUrl);

        if (captionOrNull != null && !captionOrNull.isBlank()) {
            body.put("caption", captionOrNull);
            body.put("parse_mode", "HTML");
        }

        if (replyMarkupOrNull != null) body.put("reply_markup", replyMarkupOrNull);

        postJson(api("sendPhoto"), body);
    }

    // Оставляю на будущее (альбом), но для "всё одним постом" не используем.
    public void sendMediaGroup(String chatId, List<Map<String, Object>> media) {
        Map<String, Object> body = new HashMap<>();
        body.put("chat_id", chatId);
        body.put("media", media);
        postJson(api("sendMediaGroup"), body);
    }

    private void postJson(String url, Map<String, Object> body) {
        HttpHeaders h = new HttpHeaders();
        h.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<Map<String, Object>> req = new HttpEntity<>(body, h);

        ResponseEntity<String> resp = rest.postForEntity(url, req, String.class);
        String respBody = resp.getBody();

        if (!resp.getStatusCode().is2xxSuccessful()) {
            throw new RuntimeException("Telegram HTTP error: " + resp.getStatusCode() + " body=" + respBody);
        }

        try {
            JsonNode json = om.readTree(respBody == null ? "{}" : respBody);
            if (!json.path("ok").asBoolean(false)) {
                throw new RuntimeException("Telegram API error: " + json.path("description").asText() + " body=" + respBody);
            }
        } catch (Exception e) {
            throw new RuntimeException("Telegram API bad response: " + respBody, e);
        }
    }
}
