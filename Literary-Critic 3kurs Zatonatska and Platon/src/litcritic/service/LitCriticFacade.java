package litcritic.service;

import litcritic.analysis.CompositeLemmatizer;
import litcritic.analysis.StylisticAnalyzer;
import litcritic.io.FileTextLoader;
import litcritic.io.ProfileSerializer;
import litcritic.io.ReportExporter;
import litcritic.io.UrlTextLoader;
import litcritic.model.ComparisonResult;
import litcritic.model.StyleProfile;
import litcritic.model.TextDocument;
import litcritic.patterns.CosineComparisonStrategy;
import litcritic.patterns.LemmatizerStrategy;
import litcritic.patterns.TextComparisonStrategy;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class LitCriticFacade {

    private static final int DEFAULT_TOP_LIMIT = 10;

    private final FileTextLoader fileLoader;
    private final UrlTextLoader urlLoader;
    private final StylisticAnalyzer analyzer;
    private final ProfileSerializer serializer;
    private final ReportExporter reportExporter;
    private final BatchAnalysisService batchAnalysisService;
    private final ConcurrentHashMap<String, StyleProfile> profiles;

    private LemmatizerStrategy lemmatizerStrategy;
    private TextComparisonStrategy comparisonStrategy;
    private boolean filterStopWords;
    private int topLimit;

    public LitCriticFacade() {
        this.fileLoader = new FileTextLoader();
        this.urlLoader = new UrlTextLoader();
        this.analyzer = new StylisticAnalyzer();
        this.serializer = new ProfileSerializer();
        this.reportExporter = new ReportExporter();
        this.batchAnalysisService = new BatchAnalysisService(
                Math.min(4, Runtime.getRuntime().availableProcessors())
        );
        this.profiles = new ConcurrentHashMap<>();
        this.lemmatizerStrategy = new CompositeLemmatizer();
        this.comparisonStrategy = new CosineComparisonStrategy();
        this.filterStopWords = true;
        this.topLimit = DEFAULT_TOP_LIMIT;
    }

    public StyleProfile analyzeLocalFile(String filePath) throws IOException {
        String rawContent = fileLoader.load(filePath);
        String title = Path.of(filePath).getFileName().toString();
        TextDocument document = analyzer.processDocument(title, rawContent, lemmatizerStrategy);
        StyleProfile profile = analyzer.analyze(document, filterStopWords, topLimit);
        profiles.put(profile.getTitle(), profile);
        return profile;
    }

    public Map<String, StyleProfile> analyzeLocalFilesBatch(List<String> filePaths) {
        ConcurrentHashMap<String, StyleProfile> batchResults = batchAnalysisService.analyzeFilesInParallel(
                filePaths,
                fileLoader,
                analyzer,
                lemmatizerStrategy,
                filterStopWords,
                topLimit
        );
        profiles.putAll(batchResults);
        return Collections.unmodifiableMap(batchResults);
    }

    public StyleProfile analyzeFromUrl(String urlAddress, String customTitle) throws IOException {
        String rawContent = urlLoader.load(urlAddress);
        String title = (customTitle == null || customTitle.isBlank()) ? urlAddress : customTitle.trim();
        TextDocument document = analyzer.processDocument(title, rawContent, lemmatizerStrategy);
        StyleProfile profile = analyzer.analyze(document, filterStopWords, topLimit);
        profiles.put(profile.getTitle(), profile);
        return profile;
    }

    public ComparisonResult compareProfiles(String firstTitle, String secondTitle) {
        StyleProfile first = profiles.get(firstTitle);
        StyleProfile second = profiles.get(secondTitle);
        if (first == null || second == null) {
            throw new IllegalArgumentException("Один або обидва профілі не знайдено у пам'яті.");
        }
        return comparisonStrategy.compare(first, second);
    }

    public void saveProfileBinary(String title, String outputPath) throws IOException {
        StyleProfile profile = profiles.get(title);
        if (profile == null) {
            throw new IllegalArgumentException("Профіль не знайдено: " + title);
        }
        serializer.saveProfile(profile, outputPath);
    }

    public StyleProfile loadProfileBinary(String inputPath) throws IOException, ClassNotFoundException {
        StyleProfile profile = serializer.loadProfile(inputPath);
        profiles.put(profile.getTitle(), profile);
        return profile;
    }

    public void exportTextReport(String title, String outputPath) throws IOException {
        StyleProfile profile = profiles.get(title);
        if (profile == null) {
            throw new IllegalArgumentException("Профіль не знайдено: " + title);
        }
        reportExporter.exportTextReport(profile, outputPath);
    }

    public void exportComparisonReport(ComparisonResult result, String outputPath) throws IOException {
        reportExporter.exportComparisonReport(result, outputPath);
    }

    public void exportAllProfilesToCsv(String outputPath) throws IOException {
        reportExporter.exportProfilesToCsv(profiles.values(), outputPath);
    }

    public String formatProfileReport(StyleProfile profile) {
        return reportExporter.buildProfileTextReport(profile);
    }

    public String formatComparisonReport(ComparisonResult result) {
        return reportExporter.buildComparisonTextReport(result);
    }

    public Map<String, StyleProfile> getLoadedProfiles() {
        return Collections.unmodifiableMap(profiles);
    }

    public LemmatizerStrategy getLemmatizerStrategy() {
        return lemmatizerStrategy;
    }

    public void setLemmatizerStrategy(LemmatizerStrategy lemmatizerStrategy) {
        this.lemmatizerStrategy = lemmatizerStrategy;
    }

    public TextComparisonStrategy getComparisonStrategy() {
        return comparisonStrategy;
    }

    public void setComparisonStrategy(TextComparisonStrategy comparisonStrategy) {
        this.comparisonStrategy = comparisonStrategy;
    }

    public boolean isFilterStopWords() {
        return filterStopWords;
    }

    public void setFilterStopWords(boolean filterStopWords) {
        this.filterStopWords = filterStopWords;
    }

    public int getTopLimit() {
        return topLimit;
    }

    public void setTopLimit(int topLimit) {
        this.topLimit = Math.max(1, topLimit);
    }

    public void shutdown() {
        batchAnalysisService.shutdown();
    }
}