package litcritic.analysis;

import litcritic.patterns.LemmatizerStrategy;

import java.util.regex.Pattern;

public class CompositeLemmatizer implements LemmatizerStrategy {

    private static final Pattern CYRILLIC_PATTERN = Pattern.compile(".*\\p{IsCyrillic}.*");

    private final UkrainianLemmatizer ukrainianLemmatizer;
    private final EnglishLemmatizer englishLemmatizer;

    public CompositeLemmatizer() {
        this.ukrainianLemmatizer = new UkrainianLemmatizer();
        this.englishLemmatizer = new EnglishLemmatizer();
    }

    @Override
    public String lemmatize(String word) {
        if (word == null || word.isBlank()) {
            return "";
        }
        if (CYRILLIC_PATTERN.matcher(word).matches()) {
            return ukrainianLemmatizer.lemmatize(word);
        }
        return englishLemmatizer.lemmatize(word);
    }

    @Override
    public String getLanguageName() {
        return "Автоматична (Українська + Англійська)";
    }
}