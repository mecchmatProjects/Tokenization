package litcritic.model;

import java.io.Serializable;
import java.util.Objects;

public class SentenceStatistics implements Serializable {

    private static final long serialVersionUID = 1L;

    private int sentenceCount;
    private int minLength;
    private int maxLength;
    private double averageLength;
    private double medianLength;
    private double standardDeviation;
    private double averageWordLength;

    public SentenceStatistics() {
    }

    public SentenceStatistics(
            int sentenceCount,
            int minLength,
            int maxLength,
            double averageLength,
            double medianLength,
            double standardDeviation,
            double averageWordLength
    ) {
        this.sentenceCount = sentenceCount;
        this.minLength = minLength;
        this.maxLength = maxLength;
        this.averageLength = averageLength;
        this.medianLength = medianLength;
        this.standardDeviation = standardDeviation;
        this.averageWordLength = averageWordLength;
    }

    public int getSentenceCount() {
        return sentenceCount;
    }

    public void setSentenceCount(int sentenceCount) {
        this.sentenceCount = sentenceCount;
    }

    public int getMinLength() {
        return minLength;
    }

    public void setMinLength(int minLength) {
        this.minLength = minLength;
    }

    public int getMaxLength() {
        return maxLength;
    }

    public void setMaxLength(int maxLength) {
        this.maxLength = maxLength;
    }

    public double getAverageLength() {
        return averageLength;
    }

    public void setAverageLength(double averageLength) {
        this.averageLength = averageLength;
    }

    public double getMedianLength() {
        return medianLength;
    }

    public void setMedianLength(double medianLength) {
        this.medianLength = medianLength;
    }

    public double getStandardDeviation() {
        return standardDeviation;
    }

    public void setStandardDeviation(double standardDeviation) {
        this.standardDeviation = standardDeviation;
    }

    public double getAverageWordLength() {
        return averageWordLength;
    }

    public void setAverageWordLength(double averageWordLength) {
        this.averageWordLength = averageWordLength;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof SentenceStatistics)) {
            return false;
        }
        SentenceStatistics that = (SentenceStatistics) o;
        return sentenceCount == that.sentenceCount
                && minLength == that.minLength
                && maxLength == that.maxLength
                && Double.compare(that.averageLength, averageLength) == 0
                && Double.compare(that.medianLength, medianLength) == 0
                && Double.compare(that.standardDeviation, standardDeviation) == 0
                && Double.compare(that.averageWordLength, averageWordLength) == 0;
    }

    @Override
    public int hashCode() {
        return Objects.hash(
                sentenceCount,
                minLength,
                maxLength,
                averageLength,
                medianLength,
                standardDeviation,
                averageWordLength
        );
    }

    @Override
    public String toString() {
        return String.format(
                "SentenceStatistics{count=%d, min=%d, max=%d, avg=%.2f, median=%.2f, stdDev=%.2f, avgWordLen=%.2f}",
                sentenceCount, minLength, maxLength, averageLength, medianLength, standardDeviation, averageWordLength
        );
    }
}