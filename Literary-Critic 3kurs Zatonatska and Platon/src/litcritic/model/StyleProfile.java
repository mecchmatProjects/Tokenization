package litcritic.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.TreeMap;

public class StyleProfile implements Serializable {

    private static final long serialVersionUID = 1L;

    private String title;
    private int paragraphCount;
    private int totalWordCount;
    private int uniqueWordCount;
    private int uniqueLemmaCount;
    private double typeTokenRatio;
    private double lemmaTypeTokenRatio;
    private double hapaxLegomenaRatio;
    private Map<String, Integer> wordFrequencies;
    private TreeMap<String, Integer> lemmaFrequencies;
    private List<String> topWords;
    private List<String> topLemmas;
    private SentenceStatistics sentenceStatistics;
    private StylisticFeatures stylisticFeatures;

    private transient Map<String, Double> cachedNormalizedVector;
    private transient String cachedSummaryPreview;

    public StyleProfile() {
        this.title = "";
        this.wordFrequencies = new HashMap<>();
        this.lemmaFrequencies = new TreeMap<>();
        this.topWords = new ArrayList<>();
        this.topLemmas = new ArrayList<>();
        this.sentenceStatistics = new SentenceStatistics();
        this.stylisticFeatures = new StylisticFeatures();
    }

    public StyleProfile(String title) {
        this();
        this.title = title;
    }

    public StyleProfile(
            String title,
            int paragraphCount,
            int totalWordCount,
            int uniqueWordCount,
            int uniqueLemmaCount,
            double typeTokenRatio,
            double lemmaTypeTokenRatio,
            double hapaxLegomenaRatio,
            Map<String, Integer> wordFrequencies,
            TreeMap<String, Integer> lemmaFrequencies,
            List<String> topWords,
            List<String> topLemmas,
            SentenceStatistics sentenceStatistics,
            StylisticFeatures stylisticFeatures
    ) {
        this.title = title;
        this.paragraphCount = paragraphCount;
        this.totalWordCount = totalWordCount;
        this.uniqueWordCount = uniqueWordCount;
        this.uniqueLemmaCount = uniqueLemmaCount;
        this.typeTokenRatio = typeTokenRatio;
        this.lemmaTypeTokenRatio = lemmaTypeTokenRatio;
        this.hapaxLegomenaRatio = hapaxLegomenaRatio;
        this.wordFrequencies = new HashMap<>(wordFrequencies);
        this.lemmaFrequencies = new TreeMap<>(lemmaFrequencies);
        this.topWords = new ArrayList<>(topWords);
        this.topLemmas = new ArrayList<>(topLemmas);
        this.sentenceStatistics = sentenceStatistics;
        this.stylisticFeatures = stylisticFeatures;
    }

    public Map<String, Double> getNormalizedLemmaVector() {
        if (cachedNormalizedVector == null) {
            double normSquared = 0.0;
            for (int count : lemmaFrequencies.values()) {
                normSquared += (double) count * count;
            }
            double norm = Math.sqrt(normSquared);
            Map<String, Double> vector = new HashMap<>();
            if (norm > 0.0) {
                for (Map.Entry<String, Integer> entry : lemmaFrequencies.entrySet()) {
                    vector.put(entry.getKey(), entry.getValue() / norm);
                }
            }
            cachedNormalizedVector = Collections.unmodifiableMap(vector);
        }
        return cachedNormalizedVector;
    }

    public String getSummaryPreview() {
        if (cachedSummaryPreview == null) {
            cachedSummaryPreview = String.format(
                    "%s | слів: %d | унік. лем: %d | TTR: %.3f | сер. речення: %.2f сл.",
                    title,
                    totalWordCount,
                    uniqueLemmaCount,
                    typeTokenRatio,
                    sentenceStatistics != null ? sentenceStatistics.getAverageLength() : 0.0
            );
        }
        return cachedSummaryPreview;
    }

    private void invalidateTransientCaches() {
        this.cachedNormalizedVector = null;
        this.cachedSummaryPreview = null;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
        invalidateTransientCaches();
    }

    public int getParagraphCount() {
        return paragraphCount;
    }

    public void setParagraphCount(int paragraphCount) {
        this.paragraphCount = paragraphCount;
    }

    public int getTotalWordCount() {
        return totalWordCount;
    }

    public void setTotalWordCount(int totalWordCount) {
        this.totalWordCount = totalWordCount;
        invalidateTransientCaches();
    }

    public int getUniqueWordCount() {
        return uniqueWordCount;
    }

    public void setUniqueWordCount(int uniqueWordCount) {
        this.uniqueWordCount = uniqueWordCount;
    }

    public int getUniqueLemmaCount() {
        return uniqueLemmaCount;
    }

    public void setUniqueLemmaCount(int uniqueLemmaCount) {
        this.uniqueLemmaCount = uniqueLemmaCount;
        invalidateTransientCaches();
    }

    public double getTypeTokenRatio() {
        return typeTokenRatio;
    }

    public void setTypeTokenRatio(double typeTokenRatio) {
        this.typeTokenRatio = typeTokenRatio;
        invalidateTransientCaches();
    }

    public double getLemmaTypeTokenRatio() {
        return lemmaTypeTokenRatio;
    }

    public void setLemmaTypeTokenRatio(double lemmaTypeTokenRatio) {
        this.lemmaTypeTokenRatio = lemmaTypeTokenRatio;
    }

    public double getHapaxLegomenaRatio() {
        return hapaxLegomenaRatio;
    }

    public void setHapaxLegomenaRatio(double hapaxLegomenaRatio) {
        this.hapaxLegomenaRatio = hapaxLegomenaRatio;
    }

    public Map<String, Integer> getWordFrequencies() {
        return wordFrequencies;
    }

    public void setWordFrequencies(Map<String, Integer> wordFrequencies) {
        this.wordFrequencies = new HashMap<>(wordFrequencies);
    }

    public TreeMap<String, Integer> getLemmaFrequencies() {
        return lemmaFrequencies;
    }

    public void setLemmaFrequencies(TreeMap<String, Integer> lemmaFrequencies) {
        this.lemmaFrequencies = new TreeMap<>(lemmaFrequencies);
        invalidateTransientCaches();
    }

    public List<String> getTopWords() {
        return topWords;
    }

    public void setTopWords(List<String> topWords) {
        this.topWords = new ArrayList<>(topWords);
    }

    public List<String> getTopLemmas() {
        return topLemmas;
    }

    public void setTopLemmas(List<String> topLemmas) {
        this.topLemmas = new ArrayList<>(topLemmas);
    }

    public SentenceStatistics getSentenceStatistics() {
        return sentenceStatistics;
    }

    public void setSentenceStatistics(SentenceStatistics sentenceStatistics) {
        this.sentenceStatistics = sentenceStatistics;
        invalidateTransientCaches();
    }

    public StylisticFeatures getStylisticFeatures() {
        return stylisticFeatures;
    }

    public void setStylisticFeatures(StylisticFeatures stylisticFeatures) {
        this.stylisticFeatures = stylisticFeatures;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof StyleProfile)) {
            return false;
        }
        StyleProfile that = (StyleProfile) o;
        return paragraphCount == that.paragraphCount
                && totalWordCount == that.totalWordCount
                && uniqueWordCount == that.uniqueWordCount
                && uniqueLemmaCount == that.uniqueLemmaCount
                && Double.compare(that.typeTokenRatio, typeTokenRatio) == 0
                && Double.compare(that.lemmaTypeTokenRatio, lemmaTypeTokenRatio) == 0
                && Double.compare(that.hapaxLegomenaRatio, hapaxLegomenaRatio) == 0
                && Objects.equals(title, that.title)
                && Objects.equals(wordFrequencies, that.wordFrequencies)
                && Objects.equals(lemmaFrequencies, that.lemmaFrequencies)
                && Objects.equals(topWords, that.topWords)
                && Objects.equals(topLemmas, that.topLemmas)
                && Objects.equals(sentenceStatistics, that.sentenceStatistics)
                && Objects.equals(stylisticFeatures, that.stylisticFeatures);
    }

    @Override
    public int hashCode() {
        return Objects.hash(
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

    @Override
    public String toString() {
        return "StyleProfile{" + getSummaryPreview() + '}';
    }
}