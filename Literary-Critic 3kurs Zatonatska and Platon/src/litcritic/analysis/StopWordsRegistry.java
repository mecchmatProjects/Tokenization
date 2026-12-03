package litcritic.analysis;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

public class StopWordsRegistry {

    private final Set<String> stopWords;

    public StopWordsRegistry() {
        Set<String> words = new HashSet<>(Arrays.asList(
                "і", "й", "та", "а", "але", "чи", "або", "бо", "що", "як", "коли", "де",
                "у", "в", "на", "до", "з", "із", "зі", "від", "про", "по", "за", "над", "під", "при", "між", "через", "без", "для", "біля",
                "не", "ні", "би", "б", "же", "ж", "ще", "вже", "уже", "ось", "от", "ну", "так", "тільки", "лише", "навіть", "аж",
                "я", "ти", "він", "вона", "воно", "ми", "ви", "вони", "мене", "мені", "його", "її", "їх", "нам", "вам", "ним", "нею",
                "цей", "ця", "це", "ці", "той", "та", "те", "ті", "свій", "мій", "твій", "наш", "ваш", "який", "котрий", "усі", "всі", "весь",
                "бути", "був", "була", "було", "були", "є", "тут", "там", "тоді", "потім", "тепер", "завжди", "ніколи",
                "the", "a", "an", "and", "or", "but", "if", "in", "on", "at", "to", "from", "of", "for", "with", "by", "as", "into",
                "is", "am", "are", "was", "were", "be", "been", "being", "have", "has", "had", "do", "does", "did",
                "i", "you", "he", "she", "it", "we", "they", "me", "him", "her", "us", "them", "my", "your", "his", "its", "our", "their",
                "this", "that", "these", "those", "not", "no", "so", "very", "just", "only", "there", "here", "then", "than", "when", "where"
        ));
        this.stopWords = Collections.unmodifiableSet(words);
    }

    public boolean isStopWord(String word) {
        if (word == null || word.isEmpty()) {
            return true;
        }
        return stopWords.contains(word.toLowerCase(Locale.ROOT));
    }

    public Set<String> getAllStopWords() {
        return stopWords;
    }
}