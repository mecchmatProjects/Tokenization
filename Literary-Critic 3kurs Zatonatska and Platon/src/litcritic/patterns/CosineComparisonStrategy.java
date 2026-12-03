package litcritic.patterns;

import litcritic.model.ComparisonResult;
import litcritic.model.StyleProfile;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class CosineComparisonStrategy implements TextComparisonStrategy {

    private static final int SAMPLE_LIMIT = 10;

    @Override
    public ComparisonResult compare(StyleProfile first, StyleProfile second) {
        Map<String, Double> firstVector = first.getNormalizedLemmaVector();
        Map<String, Double> secondVector = second.getNormalizedLemmaVector();

        double cosineSimilarity = 0.0;
        for (Map.Entry<String, Double> entry : firstVector.entrySet()) {
            Double otherValue = secondVector.get(entry.getKey());
            if (otherValue != null) {
                cosineSimilarity += entry.getValue() * otherValue;
            }
        }
        cosineSimilarity = Math.max(0.0, Math.min(1.0, cosineSimilarity));
        double profileDistance = computeStylisticDistance(first, second);

        Set<String> firstVocab = new HashSet<>(first.getLemmaFrequencies().keySet());
        Set<String> secondVocab = new HashSet<>(second.getLemmaFrequencies().keySet());

        Set<String> sharedVocab = new HashSet<>(firstVocab);
        sharedVocab.retainAll(secondVocab);

        Set<String> firstUnique = new HashSet<>(firstVocab);
        firstUnique.removeAll(secondVocab);

        Set<String> secondUnique = new HashSet<>(secondVocab);
        secondUnique.removeAll(firstVocab);

        List<String> topShared = selectTopByCombinedFrequency(
                sharedVocab,
                first.getLemmaFrequencies(),
                second.getLemmaFrequencies()
        );
        List<String> topFirstUnique = selectTopByFrequency(firstUnique, first.getLemmaFrequencies());
        List<String> topSecondUnique = selectTopByFrequency(secondUnique, second.getLemmaFrequencies());

        return new ComparisonResult(
                first.getTitle(),
                second.getTitle(),
                getStrategyName(),
                cosineSimilarity,
                profileDistance,
                sharedVocab.size(),
                firstUnique.size(),
                secondUnique.size(),
                topShared,
                topFirstUnique,
                topSecondUnique
        );
    }

    @Override
    public String getStrategyName() {
        return "Косинусна подібність частотних векторів лем";
    }

    static double computeStylisticDistance(StyleProfile first, StyleProfile second) {
        double[] firstMetrics = extractMetricVector(first);
        double[] secondMetrics = extractMetricVector(second);
        double sumSquared = 0.0;
        for (int i = 0; i < firstMetrics.length; i++) {
            double diff = firstMetrics[i] - secondMetrics[i];
            sumSquared += diff * diff;
        }
        return Math.sqrt(sumSquared);
    }

    static double[] extractMetricVector(StyleProfile profile) {
        double avgSentenceLen = profile.getSentenceStatistics().getAverageLength() / 25.0;
        double avgWordLen = profile.getSentenceStatistics().getAverageWordLength() / 10.0;
        double dialogueDensity = profile.getSentenceStatistics().getSentenceCount() > 0
                ? (double) profile.getStylisticFeatures().getDialogueCount()
                / profile.getSentenceStatistics().getSentenceCount()
                : 0.0;
        return new double[]{
                profile.getTypeTokenRatio(),
                profile.getHapaxLegomenaRatio(),
                avgSentenceLen,
                avgWordLen,
                profile.getStylisticFeatures().getInterrogativeRatio(),
                profile.getStylisticFeatures().getExclamatoryRatio(),
                profile.getStylisticFeatures().getEllipsisRatio(),
                dialogueDensity
        };
    }

    static List<String> selectTopByFrequency(Set<String> words, Map<String, Integer> frequencies) {
        List<String> list = new ArrayList<>(words);
        list.sort(Comparator.comparingInt((String word) -> frequencies.getOrDefault(word, 0)).reversed()
                .thenComparing(Comparator.naturalOrder()));
        return list.subList(0, Math.min(SAMPLE_LIMIT, list.size()));
    }

    static List<String> selectTopByCombinedFrequency(
            Set<String> words,
            Map<String, Integer> firstFreq,
            Map<String, Integer> secondFreq
    ) {
        List<String> list = new ArrayList<>(words);
        list.sort(Comparator.comparingInt(
                (String word) -> firstFreq.getOrDefault(word, 0) + secondFreq.getOrDefault(word, 0)
        ).reversed().thenComparing(Comparator.naturalOrder()));
        return list.subList(0, Math.min(SAMPLE_LIMIT, list.size()));
    }
}