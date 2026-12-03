package litcritic.patterns;

public interface LemmatizerStrategy {

    String lemmatize(String word);

    String getLanguageName();
}