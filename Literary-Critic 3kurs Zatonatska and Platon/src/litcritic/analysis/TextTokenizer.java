package litcritic.analysis;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class TextTokenizer {

    private static final Pattern PARAGRAPH_SPLIT_PATTERN = Pattern.compile("\\n\\s*\\n+");
    private static final Pattern SENTENCE_PATTERN = Pattern.compile("[^.!?…]+(?:\\.{3}|[.!?…]+|$)");
    private static final Pattern WORD_PATTERN = Pattern.compile("[\\p{L}]+(?:['\\-][\\p{L}]+)*");

    public List<String> splitParagraphs(String cleanedText) {
        List<String> paragraphs = new ArrayList<>();
        if (cleanedText == null || cleanedText.isBlank()) {
            return paragraphs;
        }
        String[] parts = PARAGRAPH_SPLIT_PATTERN.split(cleanedText);
        for (String part : parts) {
            String trimmed = part.trim();
            if (!trimmed.isEmpty()) {
                paragraphs.add(trimmed);
            }
        }
        return paragraphs;
    }

    public List<String> splitSentences(String cleanedText) {
        List<String> sentences = new ArrayList<>();
        if (cleanedText == null || cleanedText.isBlank()) {
            return sentences;
        }
        String singleLine = cleanedText.replace('\n', ' ');
        Matcher matcher = SENTENCE_PATTERN.matcher(singleLine);
        while (matcher.find()) {
            String sentence = matcher.group().trim();
            if (!sentence.isEmpty() && WORD_PATTERN.matcher(sentence).find()) {
                sentences.add(sentence);
            }
        }
        return sentences;
    }

    public List<String> tokenizeWords(String text) {
        List<String> tokens = new ArrayList<>();
        if (text == null || text.isBlank()) {
            return tokens;
        }
        Matcher matcher = WORD_PATTERN.matcher(text);
        while (matcher.find()) {
            tokens.add(matcher.group());
        }
        return tokens;
    }
}