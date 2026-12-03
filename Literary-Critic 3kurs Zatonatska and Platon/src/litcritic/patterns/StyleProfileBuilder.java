package litcritic.patterns;

import litcritic.model.SentenceStatistics;
import litcritic.model.StyleProfile;
import litcritic.model.StylisticFeatures;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public class StyleProfileBuilder {

    private String title = "";
    private int paragraphCount;
    private int totalWordCount;
    private int uniqueWordCount;
    private int uniqueLemmaCount;
    private double typeTokenRatio;
    private double lemmaTypeTokenRatio;
    private double hapaxLegomenaRatio;
    private Map<String, Integer> wordFrequencies = new HashMap<>();
    private TreeMap<String, Integer> lemmaFrequencies = new TreeMap<>();
    private List<String> topWords = new ArrayList<>();
    private List<String> topLemmas = new ArrayList<>();
    private SentenceStatistics sentenceStatistics = new SentenceStatistics();
    private StylisticFeatures stylisticFeatures = new StylisticFeatures();

    public StyleProfileBuilder withTitle(String title) {
        this.title = title;
        return this;
    }

    public StyleProfileBuilder withParagraphCount(int paragraphCount) {
        this.paragraphCount = paragraphCount;
        return this;
    }

    public StyleProfileBuilder withWordCounts(int totalWordCount, int uniqueWordCount, int uniqueLemmaCount) {
        this.totalWordCount = totalWordCount;
        this.uniqueWordCount = uniqueWordCount;
        this.uniqueLemmaCount = uniqueLemmaCount;
        return this;
    }

    public StyleProfileBuilder withLexicalDiversity(
            double typeTokenRatio,
            double lemmaTypeTokenRatio,
            double hapaxLegomenaRatio
    ) {
        this.typeTokenRatio = typeTokenRatio;
        this.lemmaTypeTokenRatio = lemmaTypeTokenRatio;
        this.hapaxLegomenaRatio = hapaxLegomenaRatio;
        return this;
    }

    public StyleProfileBuilder withWordFrequencies(Map<String, Integer> wordFrequencies) {
        this.wordFrequencies = new HashMap<>(wordFrequencies);
        return this;
    }

    public StyleProfileBuilder withLemmaFrequencies(TreeMap<String, Integer> lemmaFrequencies) {
        this.lemmaFrequencies = new TreeMap<>(lemmaFrequencies);
        return this;
    }

    public StyleProfileBuilder withTopWords(List<String> topWords) {
        this.topWords = new ArrayList<>(topWords);
        return this;
    }

    public StyleProfileBuilder withTopLemmas(List<String> topLemmas) {
        this.topLemmas = new ArrayList<>(topLemmas);
        return this;
    }

    public StyleProfileBuilder withSentenceStatistics(SentenceStatistics sentenceStatistics) {
        this.sentenceStatistics = sentenceStatistics;
        return this;
    }

    public StyleProfileBuilder withStylisticFeatures(StylisticFeatures stylisticFeatures) {
        this.stylisticFeatures = stylisticFeatures;
        return this;
    }

    public StyleProfile build() {
        return new StyleProfile(
                title,
                paragraphCount,
                totalWordCount,
                uniqueWordCount,
                uniqueLemmaCount,
                typeTokenRatio,
                lemmaTypeTokenRatio,
                hapaxLegomenaRatio,
                wordFrequencies,
                lemmaFrequencies,
                topWords,
                topLemmas,
                sentenceStatistics,
                stylisticFeatures
        );
    }
}