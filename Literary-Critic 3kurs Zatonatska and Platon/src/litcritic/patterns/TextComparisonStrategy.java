package litcritic.patterns;

import litcritic.model.ComparisonResult;
import litcritic.model.StyleProfile;

public interface TextComparisonStrategy {

    ComparisonResult compare(StyleProfile first, StyleProfile second);

    String getStrategyName();
}