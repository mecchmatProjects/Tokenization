package litcritic.io;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.URI;
import java.net.URL;
import java.net.URLConnection;
import java.nio.charset.StandardCharsets;
import java.util.regex.Pattern;

public class UrlTextLoader extends AbstractTextLoader {

    private static final int TIMEOUT_MILLIS = 8000;
    private static final Pattern SCRIPT_STYLE_PATTERN = Pattern.compile(
            "(?is)<(script|style)[^>]*>.*?</\\1>"
    );
    private static final Pattern HTML_TAG_PATTERN = Pattern.compile("<[^>]+>");

    @Override
    public String load(String source) throws IOException {
        URL url = URI.create(source.trim()).toURL();
        URLConnection connection = url.openConnection();
        connection.setConnectTimeout(TIMEOUT_MILLIS);
        connection.setReadTimeout(TIMEOUT_MILLIS);
        connection.setRequestProperty("User-Agent", "LitCritic-JavaClient/1.0");

        String rawText;
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(connection.getInputStream(), StandardCharsets.UTF_8)
        )) {
            rawText = readAllFromReader(reader);
        }

        String contentType = connection.getContentType();
        if (contentType != null && contentType.toLowerCase().contains("html")) {
            return stripHtml(rawText);
        }
        return rawText;
    }

    private String stripHtml(String html) {
        String withoutScripts = SCRIPT_STYLE_PATTERN.matcher(html).replaceAll(" ");
        return HTML_TAG_PATTERN.matcher(withoutScripts).replaceAll(" ");
    }
}