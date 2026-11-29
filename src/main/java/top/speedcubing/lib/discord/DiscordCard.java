package top.speedcubing.lib.discord;

import java.awt.Color;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * A webhook message built from Discord's Components V2 (message flag {@code 1 << 15}): one Container with an accent
 * colour holding a header (text, optionally with a thumbnail beside it), text blocks and separators. Webhooks no bot
 * owns need {@code ?with_components=true} for components, and a V2 message carries no {@code content} or embeds. Text
 * displays may total 4000 characters per message; longer text is cut. The same cards as CubingAC's alerts, which keeps
 * its own copy so that it needs no speedcubing library.
 */
public final class DiscordCard {
    private static final int IS_COMPONENTS_V2 = 1 << 15;
    private static final int TEXT_LIMIT = 4000;
    private static final int TYPE_SECTION = 9, TYPE_TEXT = 10, TYPE_THUMBNAIL = 11, TYPE_SEPARATOR = 14, TYPE_CONTAINER = 17;

    private final List<String> components = new ArrayList<>();
    private Color accent;
    private int textLength;

    public DiscordCard accent(Color accent) {
        this.accent = accent;
        return this;
    }

    /**
     * One to three markdown blocks with a small image to their right (a Section with a Thumbnail). The section is as
     * tall as the image, so a short header alone leaves a gap under it: pass the body along with the header. Without
     * an image the blocks are plain text.
     */
    public DiscordCard header(String thumbnailUrl, String... markdown) {
        if (markdown.length < 1 || markdown.length > 3) throw new IllegalArgumentException("a section holds 1 to 3 texts");
        if (thumbnailUrl == null) {
            for (String block : markdown) text(block);
            return this;
        }
        StringBuilder texts = new StringBuilder();
        for (String block : markdown) texts.append(texts.length() == 0 ? "" : ",").append(textDisplay(block));
        components.add("{\"type\":" + TYPE_SECTION + ",\"components\":[" + texts + "],"
                + "\"accessory\":{\"type\":" + TYPE_THUMBNAIL + ",\"media\":{\"url\":" + quote(thumbnailUrl) + "}}}");
        return this;
    }

    public DiscordCard text(String markdown) {
        components.add(textDisplay(markdown));
        return this;
    }

    public DiscordCard separator() {
        components.add("{\"type\":" + TYPE_SEPARATOR + "}");
        return this;
    }

    /**
     * Posts the card. A failure (Discord down, webhook deleted) is logged and swallowed:
     * callers post alongside real work such as bans, which must not depend on Discord.
     */
    public void send(String webhookUrl) {
        try {
            post(webhookUrl);
        } catch (IOException e) {
            // not the message: for HTTP errors it can name the webhook URL, which is a secret
            System.err.println("[DiscordCard] webhook failed: " + e.getClass().getSimpleName()
                    + (e instanceof java.io.FileNotFoundException ? " (webhook deleted?)" : ""));
        }
    }

    private void post(String webhookUrl) throws IOException {
        StringBuilder container = new StringBuilder("{\"type\":").append(TYPE_CONTAINER);
        if (accent != null) container.append(",\"accent_color\":").append(accent.getRGB() & 0xFFFFFF);
        container.append(",\"components\":[").append(String.join(",", components)).append("]}");
        byte[] json = ("{\"flags\":" + IS_COMPONENTS_V2 + ",\"allowed_mentions\":{\"parse\":[]},\"components\":[" + container + "]}")
                .getBytes(StandardCharsets.UTF_8);

        HttpURLConnection connection = (HttpURLConnection) new URL(webhookUrl + (webhookUrl.contains("?") ? "&" : "?")
                + "with_components=true").openConnection();
        connection.setRequestMethod("POST");
        connection.setDoOutput(true);
        connection.addRequestProperty("User-Agent", "speedcubing");
        connection.addRequestProperty("Content-Type", "application/json");
        try (OutputStream out = connection.getOutputStream()) {
            out.write(json);
        }
        int status = connection.getResponseCode();
        if (status >= 400) {
            drain(connection.getErrorStream());
            throw new IOException("HTTP " + status);
        }
        drain(connection.getInputStream());
    }

    /** Text shown as typed: markdown characters escaped. */
    public static String escape(String text) {
        return text.replaceAll("(?i)§[0-9a-fk-or]", "").replaceAll("([\\\\*_~`|>#\\[\\]-])", "\\\\$1");
    }

    /** Lines in a code block; backtick runs are broken up so they can't end it. */
    public static String codeBlock(String text) {
        return "```\n" + text.replaceAll("(?i)§[0-9a-fk-or]", "").replace("`", "'") + "\n```";
    }

    private String textDisplay(String markdown) {
        int room = Math.max(0, TEXT_LIMIT - textLength);
        String text = markdown.length() <= room ? markdown : markdown.substring(0, Math.max(0, room - 1)) + "…";
        textLength += text.length();
        return "{\"type\":" + TYPE_TEXT + ",\"content\":" + quote(text) + "}";
    }

    private static void drain(InputStream in) throws IOException {
        if (in == null) return;
        try (InputStream stream = in) {
            stream.readAllBytes();
        }
    }

    private static String quote(String text) {
        StringBuilder out = new StringBuilder(text.length() + 2).append('"');
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            switch (c) {
                case '"': out.append("\\\""); break;
                case '\\': out.append("\\\\"); break;
                case '\n': out.append("\\n"); break;
                case '\r': out.append("\\r"); break;
                case '\t': out.append("\\t"); break;
                default:
                    if (c < 0x20) out.append(String.format("\\u%04x", (int) c));
                    else out.append(c);
            }
        }
        return out.append('"').toString();
    }
}
