package litcritic.analysis;

import litcritic.patterns.LemmatizerStrategy;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public abstract class AbstractRuleBasedLemmatizer implements LemmatizerStrategy {

    protected final Map<String, String> irregularForms;
    protected final List<String> suffixes;
    protected final int minStemLength;

    protected AbstractRuleBasedLemmatizer(int minStemLength) {
        this.irregularForms = new HashMap<>();
        this.suffixes = new ArrayList<>();
        this.minStemLength = minStemLength;
    }

    @Override
    public String lemmatize(String word) {
        if (word == null || word.isBlank()) {
            return "";
        }
        String normalized = word.toLowerCase(Locale.ROOT).trim();
        if (irregularForms.containsKey(normalized)) {
            return irregularForms.get(normalized);
        }
        String specialResult = applySpecialRules(normalized);
        if (specialResult != null) {
            return specialResult;
        }
        for (String suffix : suffixes) {
            if (normalized.endsWith(suffix) && normalized.length() - suffix.length() >= minStemLength) {
                return normalized.substring(0, normalized.length() - suffix.length());
            }
        }
        return normalized;
    }

    protected String applySpecialRules(String normalizedWord) {
        return null;
    }
}