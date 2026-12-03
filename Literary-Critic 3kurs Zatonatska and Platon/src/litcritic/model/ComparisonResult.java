package litcritic.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class ComparisonResult {

    private String firstTitle;
    private String secondTitle;
    private String strategyName;
    private double similarityScore;
    private double profileDistance;
    private int sharedVocabularyCount;
    private int firstUniqueCount;
    private int secondUniqueCount;
    private List<String> topSharedWords;
    private List<String> topFirstUniqueWords;
    private List<String> topSecondUniqueWords;

    public ComparisonResult() {
        this.firstTitle = "";
        this.secondTitle = "";
        this.strategyName = "";
        this.topSharedWords = new ArrayList<>();
        this.topFirstUniqueWords = new ArrayList<>();
        this.topSecondUniqueWords = new ArrayList<>();
    }

    public ComparisonResult(
            String firstTitle,
            String secondTitle,
            String strategyName,
            double similarityScore,
            double profileDistance,
            int sharedVocabularyCount,
            int firstUniqueCount,
            int secondUniqueCount,
            List<String> topSharedWords,
            List<String> topFirstUniqueWords,
            List<String> topSecondUniqueWords
    ) {
        this.firstTitle = firstTitle;
        this.secondTitle = secondTitle;
        this.strategyName = strategyName;
        this.similarityScore = similarityScore;
        this.profileDistance = profileDistance;
        this.sharedVocabularyCount = sharedVocabularyCount;
        this.firstUniqueCount = firstUniqueCount;
        this.secondUniqueCount = secondUniqueCount;
        this.topSharedWords = new ArrayList<>(topSharedWords);
        this.topFirstUniqueWords = new ArrayList<>(topFirstUniqueWords);
        this.topSecondUniqueWords = new ArrayList<>(topSecondUniqueWords);
    }

    public String getFirstTitle() {
        return firstTitle;
    }

    public void setFirstTitle(String firstTitle) {
        this.firstTitle = firstTitle;
    }

    public String getSecondTitle() {
        return secondTitle;
    }

    public void setSecondTitle(String secondTitle) {
        this.secondTitle = secondTitle;
    }

    public String getStrategyName() {
        return strategyName;
    }

    public void setStrategyName(String strategyName) {
        this.strategyName = strategyName;
    }

    public double getSimilarityScore() {
        return similarityScore;
    }

    public void setSimilarityScore(double similarityScore) {
        this.similarityScore = similarityScore;
    }

    public double getProfileDistance() {
        return profileDistance;
    }

    public void setProfileDistance(double profileDistance) {
        this.profileDistance = profileDistance;
    }

    public int getSharedVocabularyCount() {
        return sharedVocabularyCount;
    }

    public void setSharedVocabularyCount(int sharedVocabularyCount) {
        this.sharedVocabularyCount = sharedVocabularyCount;
    }

    public int getFirstUniqueCount() {
        return firstUniqueCount;
    }

    public void setFirstUniqueCount(int firstUniqueCount) {
        this.firstUniqueCount = firstUniqueCount;
    }

    public int getSecondUniqueCount() {
        return secondUniqueCount;
    }

    public void setSecondUniqueCount(int secondUniqueCount) {
        this.secondUniqueCount = secondUniqueCount;
    }

    public List<String> getTopSharedWords() {
        return topSharedWords;
    }

    public void setTopSharedWords(List<String> topSharedWords) {
        this.topSharedWords = new ArrayList<>(topSharedWords);
    }

    public List<String> getTopFirstUniqueWords() {
        return topFirstUniqueWords;
    }

    public void setTopFirstUniqueWords(List<String> topFirstUniqueWords) {
        this.topFirstUniqueWords = new ArrayList<>(topFirstUniqueWords);
    }

    public List<String> getTopSecondUniqueWords() {
        return topSecondUniqueWords;
    }

    public void setTopSecondUniqueWords(List<String> topSecondUniqueWords) {
        this.topSecondUniqueWords = new ArrayList<>(topSecondUniqueWords);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof ComparisonResult)) {
            return false;
        }
        ComparisonResult that = (ComparisonResult) o;
        return Double.compare(that.similarityScore, similarityScore) == 0
                && Double.compare(that.profileDistance, profileDistance) == 0
                && sharedVocabularyCount == that.sharedVocabularyCount
                && firstUniqueCount == that.firstUniqueCount
                && secondUniqueCount == that.secondUniqueCount
                && Objects.equals(firstTitle, that.firstTitle)
                && Objects.equals(secondTitle, that.secondTitle)
                && Objects.equals(strategyName, that.strategyName)
                && Objects.equals(topSharedWords, that.topSharedWords)
                && Objects.equals(topFirstUniqueWords, that.topFirstUniqueWords)
                && Objects.equals(topSecondUniqueWords, that.topSecondUniqueWords);
    }

    @Override
    public int hashCode() {
        return Objects.hash(
                firstTitle,
                secondTitle,
                strategyName,
                similarityScore,
                profileDistance,
                sharedVocabularyCount,
                firstUniqueCount,
                secondUniqueCount,
                topSharedWords,
                topFirstUniqueWords,
                topSecondUniqueWords
        );
    }

    @Override
    public String toString() {
        return String.format(
                "ComparisonResult{%s vs %s | %s | similarity=%.4f | distance=%.4f}",
                firstTitle, secondTitle, strategyName, similarityScore, profileDistance
        );
    }
}