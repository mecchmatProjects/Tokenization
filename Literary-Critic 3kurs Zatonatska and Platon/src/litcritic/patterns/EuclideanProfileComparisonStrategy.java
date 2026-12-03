package litcritic.patterns;

import litcritic.model.ComparisonResult;
import litcritic.model.StyleProfile;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class EuclideanProfileComparisonStrategy implements TextComparisonStrategy {

    @Override
    public ComparisonResult compare(StyleProfile first, StyleProfile second) {
        double distance = CosineComparisonStrategy.computeStylisticDistance(first, second);
        double similarityScore = 1.0 / (1.0 + distance);

        Set<String> firstVocab = new HashSet<>(first.getLemmaFrequencies().keySet());
        Set<String> secondVocab = new HashSet<>(second.getLemmaFrequencies().keySet());

        Set<String> sharedVocab = new HashSet<>(firstVocab);
        sharedVocab.retainAll(secondVocab);

        Set<String> firstUnique = new HashSet<>(firstVocab);
        firstUnique.removeAll(secondVocab);

        Set<String> secondUnique = new HashSet<>(secondVocab);
        secondUnique.removeAll(firstVocab);

        List<String> topShared = CosineComparisonStrategy.selectTopByCombinedFrequency(
                sharedVocab,
                first.getLemmaFrequencies(),
                second.getLemmaFrequencies()
        );
        List<String> topFirstUnique = CosineComparisonStrategy.selectTopByFrequency(
                firstUnique,
                first.getLemmaFrequencies()
        );
        List<String> topSecondUnique = CosineComparisonStrategy.selectTopByFrequency(
                secondUnique,
                second.getLemmaFrequencies()
        );

        return new ComparisonResult(
                first.getTitle(),
                second.getTitle(),
                getStrategyName(),
                similarityScore,
                distance,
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
        return "Евклідова відстань між стилістичними профілями";
    }
}