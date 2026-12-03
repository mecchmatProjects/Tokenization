package litcritic.service;

import litcritic.analysis.StylisticAnalyzer;
import litcritic.io.FileTextLoader;
import litcritic.model.StyleProfile;
import litcritic.model.TextDocument;
import litcritic.patterns.LemmatizerStrategy;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class BatchAnalysisService {

    private final ExecutorService executorService;

    public BatchAnalysisService(int threadCount) {
        this.executorService = Executors.newFixedThreadPool(Math.max(1, threadCount));
    }

    public ConcurrentHashMap<String, StyleProfile> analyzeFilesInParallel(
            List<String> filePaths,
            FileTextLoader fileLoader,
            StylisticAnalyzer analyzer,
            LemmatizerStrategy lemmatizer,
            boolean filterStopWords,
            int topLimit
    ) {
        ConcurrentHashMap<String, StyleProfile> results = new ConcurrentHashMap<>();
        List<Future<StyleProfile>> futures = new ArrayList<>();

        for (String filePath : filePaths) {
            Future<StyleProfile> future = executorService.submit(() -> {
                String rawContent = fileLoader.load(filePath);
                String fileName = Path.of(filePath).getFileName().toString();
                TextDocument document = analyzer.processDocument(fileName, rawContent, lemmatizer);
                StyleProfile profile = analyzer.analyze(document, filterStopWords, topLimit);
                results.put(profile.getTitle(), profile);
                return profile;
            });
            futures.add(future);
        }

        for (int i = 0; i < futures.size(); i++) {
            try {
                futures.get(i).get();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                System.err.println("Перервано обробку файлу: " + filePaths.get(i));
            } catch (ExecutionException e) {
                System.err.println("Помилка обробки файлу " + filePaths.get(i) + ": " + e.getCause().getMessage());
            }
        }
        return results;
    }

    public void shutdown() {
        executorService.shutdown();
    }
}