package litcritic.analysis;

import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class TextPreprocessor {

    private static final Pattern CONTROL_CHARS_PATTERN = Pattern.compile("[\\p{Cc}&&[^\\n\\r\\t]]");
    private static final Pattern DASH_PATTERN = Pattern.compile("(?<=\\s)--+(?=\\s)|[\\u2012\\u2013\\u2014\\u2015]");
    private static final Pattern QUOTES_PATTERN = Pattern.compile("[«»„“”‟]");
    private static final Pattern APOSTROPHE_PATTERN = Pattern.compile("[’`ʼ]");
    private static final Pattern HORIZONTAL_SPACES_PATTERN = Pattern.compile("[ \\t\\x0B\\f]+");
    private static final Pattern MULTIPLE_NEWLINES_PATTERN = Pattern.compile("\\r\\n|\\r");
    private static final Pattern EXCESS_BLANK_LINES_PATTERN = Pattern.compile("\\n{3,}");

    public String cleanText(String rawText) {
        if (rawText == null || rawText.isEmpty()) {
            return "";
        }
        String normalized = MULTIPLE_NEWLINES_PATTERN.matcher(rawText).replaceAll("\n");
        normalized = CONTROL_CHARS_PATTERN.matcher(normalized).replaceAll("");
        normalized = DASH_PATTERN.matcher(normalized).replaceAll("—");
        normalized = QUOTES_PATTERN.matcher(normalized).replaceAll("\"");
        normalized = APOSTROPHE_PATTERN.matcher(normalized).replaceAll("'");
        normalized = EXCESS_BLANK_LINES_PATTERN.matcher(normalized).replaceAll("\n\n");

        StringBuilder result = new StringBuilder(normalized.length());
        String[] lines = normalized.split("\n", -1);
        for (int i = 0; i < lines.length; i++) {
            Matcher spaceMatcher = HORIZONTAL_SPACES_PATTERN.matcher(lines[i].trim());
            result.append(spaceMatcher.replaceAll(" "));
            if (i < lines.length - 1) {
                result.append('\n');
            }
        }
        return result.toString().trim();
    }

    public String normalizeCase(String text) {
        if (text == null) {
            return "";
        }
        return text.toLowerCase(Locale.ROOT);
    }
}