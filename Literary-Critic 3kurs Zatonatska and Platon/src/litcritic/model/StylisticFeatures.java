package litcritic.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class StylisticFeatures implements Serializable {

    private static final long serialVersionUID = 1L;

    private double interrogativeRatio;
    private double exclamatoryRatio;
    private double ellipsisRatio;
    private int dialogueCount;
    private boolean hasDirectSpeech;
    private int conjunctionCount;
    private int particleCount;
    private int introductoryWordCount;
    private List<String> topBigrams;
    private List<String> topTrigrams;
    private List<String> localTautologies;

    public StylisticFeatures() {
        this.topBigrams = new ArrayList<>();
        this.topTrigrams = new ArrayList<>();
        this.localTautologies = new ArrayList<>();
    }

    public StylisticFeatures(
            double interrogativeRatio,
            double exclamatoryRatio,
            double ellipsisRatio,
            int dialogueCount,
            boolean hasDirectSpeech,
            int conjunctionCount,
            int particleCount,
            int introductoryWordCount,
            List<String> topBigrams,
            List<String> topTrigrams,
            List<String> localTautologies
    ) {
        this.interrogativeRatio = interrogativeRatio;
        this.exclamatoryRatio = exclamatoryRatio;
        this.ellipsisRatio = ellipsisRatio;
        this.dialogueCount = dialogueCount;
        this.hasDirectSpeech = hasDirectSpeech;
        this.conjunctionCount = conjunctionCount;
        this.particleCount = particleCount;
        this.introductoryWordCount = introductoryWordCount;
        this.topBigrams = new ArrayList<>(topBigrams);
        this.topTrigrams = new ArrayList<>(topTrigrams);
        this.localTautologies = new ArrayList<>(localTautologies);
    }

    public double getInterrogativeRatio() {
        return interrogativeRatio;
    }

    public void setInterrogativeRatio(double interrogativeRatio) {
        this.interrogativeRatio = interrogativeRatio;
    }

    public double getExclamatoryRatio() {
        return exclamatoryRatio;
    }

    public void setExclamatoryRatio(double exclamatoryRatio) {
        this.exclamatoryRatio = exclamatoryRatio;
    }

    public double getEllipsisRatio() {
        return ellipsisRatio;
    }

    public void setEllipsisRatio(double ellipsisRatio) {
        this.ellipsisRatio = ellipsisRatio;
    }

    public int getDialogueCount() {
        return dialogueCount;
    }

    public void setDialogueCount(int dialogueCount) {
        this.dialogueCount = dialogueCount;
    }

    public boolean isHasDirectSpeech() {
        return hasDirectSpeech;
    }

    public void setHasDirectSpeech(boolean hasDirectSpeech) {
        this.hasDirectSpeech = hasDirectSpeech;
    }

    public int getConjunctionCount() {
        return conjunctionCount;
    }

    public void setConjunctionCount(int conjunctionCount) {
        this.conjunctionCount = conjunctionCount;
    }

    public int getParticleCount() {
        return particleCount;
    }

    public void setParticleCount(int particleCount) {
        this.particleCount = particleCount;
    }

    public int getIntroductoryWordCount() {
        return introductoryWordCount;
    }

    public void setIntroductoryWordCount(int introductoryWordCount) {
        this.introductoryWordCount = introductoryWordCount;
    }

    public List<String> getTopBigrams() {
        return topBigrams;
    }

    public void setTopBigrams(List<String> topBigrams) {
        this.topBigrams = new ArrayList<>(topBigrams);
    }

    public List<String> getTopTrigrams() {
        return topTrigrams;
    }

    public void setTopTrigrams(List<String> topTrigrams) {
        this.topTrigrams = new ArrayList<>(topTrigrams);
    }

    public List<String> getLocalTautologies() {
        return localTautologies;
    }

    public void setLocalTautologies(List<String> localTautologies) {
        this.localTautologies = new ArrayList<>(localTautologies);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof StylisticFeatures)) {
            return false;
        }
        StylisticFeatures that = (StylisticFeatures) o;
        return Double.compare(that.interrogativeRatio, interrogativeRatio) == 0
                && Double.compare(that.exclamatoryRatio, exclamatoryRatio) == 0
                && Double.compare(that.ellipsisRatio, ellipsisRatio) == 0
                && dialogueCount == that.dialogueCount
                && hasDirectSpeech == that.hasDirectSpeech
                && conjunctionCount == that.conjunctionCount
                && particleCount == that.particleCount
                && introductoryWordCount == that.introductoryWordCount
                && Objects.equals(topBigrams, that.topBigrams)
                && Objects.equals(topTrigrams, that.topTrigrams)
                && Objects.equals(localTautologies, that.localTautologies);
    }

    @Override
    public int hashCode() {
        return Objects.hash(
                interrogativeRatio,
                exclamatoryRatio,
                ellipsisRatio,
                dialogueCount,
                hasDirectSpeech,
                conjunctionCount,
                particleCount,
                introductoryWordCount,
                topBigrams,
                topTrigrams,
                localTautologies
        );
    }

    @Override
    public String toString() {
        return String.format(
                "StylisticFeatures{interrogative=%.2f%%, exclamatory=%.2f%%, ellipsis=%.2f%%, dialogues=%d, directSpeech=%b}",
                interrogativeRatio * 100.0,
                exclamatoryRatio * 100.0,
                ellipsisRatio * 100.0,
                dialogueCount,
                hasDirectSpeech
        );
    }
}