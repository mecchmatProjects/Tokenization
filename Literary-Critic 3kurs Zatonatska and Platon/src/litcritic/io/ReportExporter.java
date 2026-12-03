package litcritic.io;

import litcritic.model.ComparisonResult;
import litcritic.model.SentenceStatistics;
import litcritic.model.StyleProfile;
import litcritic.model.StylisticFeatures;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collection;
import java.util.Locale;

public class ReportExporter {

    public String buildProfileTextReport(StyleProfile profile) {
        SentenceStatistics stats = profile.getSentenceStatistics();
        StylisticFeatures features = profile.getStylisticFeatures();
        StringBuilder sb = new StringBuilder();

        sb.append("==========================================================\n");
        sb.append("ЗВІТ СТИЛІСТИЧНОГО АНАЛІЗУ: ").append(profile.getTitle()).append('\n');
        sb.append("==========================================================\n");
        sb.append(String.format(Locale.US, "Абзаців: %d%n", profile.getParagraphCount()));
        sb.append(String.format(Locale.US, "Речень: %d%n", stats.getSentenceCount()));
        sb.append(String.format(Locale.US, "Загальна кількість слів: %d%n", profile.getTotalWordCount()));
        sb.append(String.format(Locale.US, "Унікальних словоформ: %d%n", profile.getUniqueWordCount()));
        sb.append(String.format(Locale.US, "Унікальних лем: %d%n", profile.getUniqueLemmaCount()));
        sb.append(String.format(Locale.US, "TTR (словоформи): %.4f%n", profile.getTypeTokenRatio()));
        sb.append(String.format(Locale.US, "TTR (леми): %.4f%n", profile.getLemmaTypeTokenRatio()));
        sb.append(String.format(Locale.US, "Частка Hapax Legomena: %.2f%%%n", profile.getHapaxLegomenaRatio() * 100.0));
        sb.append('\n');

        sb.append("--- Статистика речень і слів ---\n");
        sb.append(String.format(Locale.US, "Мінімальна довжина речення: %d сл.%n", stats.getMinLength()));
        sb.append(String.format(Locale.US, "Максимальна довжина речення: %d сл.%n", stats.getMaxLength()));
        sb.append(String.format(Locale.US, "Середня довжина речення: %.2f сл.%n", stats.getAverageLength()));
        sb.append(String.format(Locale.US, "Медіана довжини речення: %.2f сл.%n", stats.getMedianLength()));
        sb.append(String.format(Locale.US, "Стандартне відхилення: %.2f%n", stats.getStandardDeviation()));
        sb.append(String.format(Locale.US, "Середня довжина слова: %.2f симв.%n", stats.getAverageWordLength()));
        sb.append('\n');

        sb.append("--- Характерні мовні конструкції ---\n");
        sb.append(String.format(Locale.US, "Питальні речення: %.2f%%%n", features.getInterrogativeRatio() * 100.0));
        sb.append(String.format(Locale.US, "Окличні речення: %.2f%%%n", features.getExclamatoryRatio() * 100.0));
        sb.append(String.format(Locale.US, "Речення з трикрапкою: %.2f%%%n", features.getEllipsisRatio() * 100.0));
        sb.append(String.format(Locale.US, "Пряма мова / діалоги: %s (%d фрагм.)%n",
                features.isHasDirectSpeech() ? "наявні" : "відсутні", features.getDialogueCount()));
        sb.append(String.format(Locale.US, "Сполучники: %d | Частки: %d | Вставні слова: %d%n",
                features.getConjunctionCount(), features.getParticleCount(), features.getIntroductoryWordCount()));
        sb.append('\n');

        sb.append("--- Топ слів ---\n");
        sb.append(String.join(", ", profile.getTopWords())).append("\n\n");

        sb.append("--- Топ лем ---\n");
        sb.append(String.join(", ", profile.getTopLemmas())).append("\n\n");

        sb.append("--- Топ біграм ---\n");
        sb.append(String.join("; ", features.getTopBigrams())).append("\n\n");

        sb.append("--- Топ триграм ---\n");
        sb.append(String.join("; ", features.getTopTrigrams())).append("\n\n");

        sb.append("--- Локальні тавтології ---\n");
        if (features.getLocalTautologies().isEmpty()) {
            sb.append("Не виявлено\n");
        } else {
            for (String tautology : features.getLocalTautologies()) {
                sb.append(" - ").append(tautology).append('\n');
            }
        }
        return sb.toString();
    }

    public String buildComparisonTextReport(ComparisonResult result) {
        StringBuilder sb = new StringBuilder();
        sb.append("==========================================================\n");
        sb.append("ПОРІВНЯННЯ ПРОФІЛІВ: ")
                .append(result.getFirstTitle())
                .append(" vs ")
                .append(result.getSecondTitle())
                .append('\n');
        sb.append("==========================================================\n");
        sb.append("Стратегія: ").append(result.getStrategyName()).append('\n');
        sb.append(String.format(Locale.US, "Коефіцієнт подібності: %.4f (%.2f%%)%n",
                result.getSimilarityScore(), result.getSimilarityScore() * 100.0));
        sb.append(String.format(Locale.US, "Відстань між профілями: %.4f%n", result.getProfileDistance()));
        sb.append(String.format(Locale.US, "Спільних лем: %d%n", result.getSharedVocabularyCount()));
        sb.append(String.format(Locale.US, "Унікальних лем (%s): %d%n",
                result.getFirstTitle(), result.getFirstUniqueCount()));
        sb.append(String.format(Locale.US, "Унікальних лем (%s): %d%n",
                result.getSecondTitle(), result.getSecondUniqueCount()));
        sb.append("Найчастіші спільні леми: ").append(String.join(", ", result.getTopSharedWords())).append('\n');
        sb.append("Унікальні для ").append(result.getFirstTitle()).append(": ")
                .append(String.join(", ", result.getTopFirstUniqueWords())).append('\n');
        sb.append("Унікальні для ").append(result.getSecondTitle()).append(": ")
                .append(String.join(", ", result.getTopSecondUniqueWords())).append('\n');
        return sb.toString();
    }

    public void exportTextReport(StyleProfile profile, String filePath) throws IOException {
        try (BufferedWriter writer = Files.newBufferedWriter(Path.of(filePath), StandardCharsets.UTF_8)) {
            writer.write(buildProfileTextReport(profile));
        }
    }

    public void exportComparisonReport(ComparisonResult result, String filePath) throws IOException {
        try (BufferedWriter writer = Files.newBufferedWriter(Path.of(filePath), StandardCharsets.UTF_8)) {
            writer.write(buildComparisonTextReport(result));
        }
    }

    public void exportProfilesToCsv(Collection<StyleProfile> profiles, String filePath) throws IOException {
        try (BufferedWriter writer = Files.newBufferedWriter(Path.of(filePath), StandardCharsets.UTF_8)) {
            writer.write("Title,Paragraphs,Sentences,TotalWords,UniqueWords,UniqueLemmas,TTR,LemmaTTR,HapaxRatio,");
            writer.write("MinSentLen,MaxSentLen,AvgSentLen,MedianSentLen,StdDevSentLen,AvgWordLen,");
            writer.write("InterrogativeRatio,ExclamatoryRatio,EllipsisRatio,Dialogues,Conjunctions,Particles,IntroductoryWords\n");

            for (StyleProfile profile : profiles) {
                SentenceStatistics s = profile.getSentenceStatistics();
                StylisticFeatures f = profile.getStylisticFeatures();
                writer.write(String.format(
                        Locale.US,
                        "\"%s\",%d,%d,%d,%d,%d,%.4f,%.4f,%.4f,%d,%d,%.2f,%.2f,%.2f,%.2f,%.4f,%.4f,%.4f,%d,%d,%d,%d%n",
                        profile.getTitle().replace("\"", "\"\""),
                        profile.getParagraphCount(),
                        s.getSentenceCount(),
                        profile.getTotalWordCount(),
                        profile.getUniqueWordCount(),
                        profile.getUniqueLemmaCount(),
                        profile.getTypeTokenRatio(),
                        profile.getLemmaTypeTokenRatio(),
                        profile.getHapaxLegomenaRatio(),
                        s.getMinLength(),
                        s.getMaxLength(),
                        s.getAverageLength(),
                        s.getMedianLength(),
                        s.getStandardDeviation(),
                        s.getAverageWordLength(),
                        f.getInterrogativeRatio(),
                        f.getExclamatoryRatio(),
                        f.getEllipsisRatio(),
                        f.getDialogueCount(),
                        f.getConjunctionCount(),
                        f.getParticleCount(),
                        f.getIntroductoryWordCount()
                ));
            }
        }
    }
}