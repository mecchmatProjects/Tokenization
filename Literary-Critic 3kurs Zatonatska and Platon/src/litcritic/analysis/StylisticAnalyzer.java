package litcritic.analysis;

import litcritic.model.SentenceStatistics;
import litcritic.model.StyleProfile;
import litcritic.model.StylisticFeatures;
import litcritic.model.TextDocument;
import litcritic.patterns.LemmatizerStrategy;
import litcritic.patterns.StyleProfileBuilder;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Set;
import java.util.TreeMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class StylisticAnalyzer {

    private static final int TAUTOLOGY_WINDOW = 6;
    private static final int MAX_TAUTOLOGY_EXAMPLES = 15;

    private static final Pattern INTERROGATIVE_PATTERN = Pattern.compile("\\?\\s*$");
    private static final Pattern EXCLAMATORY_PATTERN = Pattern.compile("!\\s*$");
    private static final Pattern ELLIPSIS_PATTERN = Pattern.compile("(?:\\.{3}|…)\\s*$");
    private static final Pattern DIALOGUE_LINE_PATTERN = Pattern.compile("(?m)^\\s*—\\s+\\S+");
    private static final Pattern DIRECT_SPEECH_QUOTE_PATTERN = Pattern.compile("\"[^\"]{3,}\"\\s*(?:—|,|\\.|!|\\?)");
    private static final Pattern CONJUNCTION_PATTERN = Pattern.compile(
            "(?iu)(?<![\\p{L}])(і|й|та|а|але|проте|однак|зате|чи|або|бо|тому що|щоб|якщо|коли|хоча|ніби|неначе|and|but|or|because|although|while|if|however)(?![\\p{L}])"
    );
    private static final Pattern PARTICLE_PATTERN = Pattern.compile(
            "(?iu)(?<![\\p{L}])(не|ні|би|б|же|ж|ще|вже|лише|тільки|навіть|аж|ось|от|невже|хіба|таки|just|only|even|merely|indeed)(?![\\p{L}])"
    );
    private static final Pattern INTRODUCTORY_PATTERN = Pattern.compile(
            "(?iu)(?<![\\p{L}])(мабуть|здається|напевно|можливо|очевидно|отже|нарешті|наприклад|по-перше|по-друге|зрештою|безперечно|на жаль|на щастя|perhaps|probably|obviously|therefore|moreover|unfortunately|fortunately|meanwhile)(?![\\p{L}])"
    );

    private final TextPreprocessor preprocessor;
    private final TextTokenizer tokenizer;
    private final StopWordsRegistry stopWordsRegistry;

    public StylisticAnalyzer() {
        this.preprocessor = new TextPreprocessor();
        this.tokenizer = new TextTokenizer();
        this.stopWordsRegistry = new StopWordsRegistry();
    }

    public TextDocument processDocument(String sourceName, String rawContent, LemmatizerStrategy lemmatizer) {
        String cleaned = preprocessor.cleanText(rawContent);
        List<String> paragraphs = tokenizer.splitParagraphs(cleaned);
        List<String> sentences = tokenizer.splitSentences(cleaned);
        List<String> rawTokens = tokenizer.tokenizeWords(cleaned);

        List<String> normalizedTokens = new ArrayList<>(rawTokens.size());
        List<String> lemmas = new ArrayList<>(rawTokens.size());
        for (String token : rawTokens) {
            String lower = preprocessor.normalizeCase(token);
            normalizedTokens.add(lower);
            lemmas.add(lemmatizer.lemmatize(lower));
        }

        return new TextDocument(sourceName, rawContent, cleaned, paragraphs, sentences, normalizedTokens, lemmas);
    }

    public StyleProfile analyze(TextDocument document, boolean filterStopWords, int topLimit) {
        List<String> tokens = document.getTokens();
        List<String> lemmas = document.getLemmas();

        Map<String, Integer> wordFrequencies = new HashMap<>();
        TreeMap<String, Integer> lemmaFrequencies = new TreeMap<>();
        Set<String> allUniqueWords = new HashSet<>(tokens);
        Set<String> allUniqueLemmas = new HashSet<>(lemmas);

        int totalWords = tokens.size();
        for (int i = 0; i < totalWords; i++) {
            String token = tokens.get(i);
            String lemma = lemmas.get(i);
            if (!filterStopWords || !stopWordsRegistry.isStopWord(token)) {
                wordFrequencies.merge(token, 1, Integer::sum);
            }
            if (!filterStopWords || (!stopWordsRegistry.isStopWord(token) && !stopWordsRegistry.isStopWord(lemma))) {
                lemmaFrequencies.merge(lemma, 1, Integer::sum);
            }
        }

        double typeTokenRatio = totalWords > 0 ? (double) allUniqueWords.size() / totalWords : 0.0;
        double lemmaTypeTokenRatio = totalWords > 0 ? (double) allUniqueLemmas.size() / totalWords : 0.0;
        double hapaxRatio = calculateHapaxRatio(tokens);

        List<String> topWords = extractTopEntries(wordFrequencies, topLimit);
        List<String> topLemmas = extractTopEntries(lemmaFrequencies, topLimit);

        SentenceStatistics sentenceStats = computeSentenceStatistics(document.getSentences(), tokens);
        StylisticFeatures stylisticFeatures = computeStylisticFeatures(
                document.getCleanedContent(),
                document.getSentences(),
                tokens,
                lemmas,
                filterStopWords,
                topLimit
        );

        return new StyleProfileBuilder()
                .withTitle(document.getSourceName())
                .withParagraphCount(document.getParagraphs().size())
                .withWordCounts(totalWords, allUniqueWords.size(), allUniqueLemmas.size())
                .withLexicalDiversity(typeTokenRatio, lemmaTypeTokenRatio, hapaxRatio)
                .withWordFrequencies(wordFrequencies)
                .withLemmaFrequencies(lemmaFrequencies)
                .withTopWords(topWords)
                .withTopLemmas(topLemmas)
                .withSentenceStatistics(sentenceStats)
                .withStylisticFeatures(stylisticFeatures)
                .build();
    }

    private double calculateHapaxRatio(List<String> tokens) {
        if (tokens.isEmpty()) {
            return 0.0;
        }
        Map<String, Integer> rawCounts = new HashMap<>();
        for (String token : tokens) {
            rawCounts.merge(token, 1, Integer::sum);
        }
        int hapaxCount = 0;
        for (int count : rawCounts.values()) {
            if (count == 1) {
                hapaxCount++;
            }
        }
        return (double) hapaxCount / rawCounts.size();
    }

    private SentenceStatistics computeSentenceStatistics(List<String> sentences, List<String> allTokens) {
        if (sentences.isEmpty()) {
            return new SentenceStatistics(0, 0, 0, 0.0, 0.0, 0.0, 0.0);
        }
        List<Integer> lengths = new ArrayList<>(sentences.size());
        int sum = 0;
        int min = Integer.MAX_VALUE;
        int max = Integer.MIN_VALUE;

        for (String sentence : sentences) {
            int wordCount = tokenizer.tokenizeWords(sentence).size();
            lengths.add(wordCount);
            sum += wordCount;
            if (wordCount < min) {
                min = wordCount;
            }
            if (wordCount > max) {
                max = wordCount;
            }
        }

        double average = (double) sum / lengths.size();
        Collections.sort(lengths);
        double median;
        int mid = lengths.size() / 2;
        if (lengths.size() % 2 == 0) {
            median = (lengths.get(mid - 1) + lengths.get(mid)) / 2.0;
        } else {
            median = lengths.get(mid);
        }

        double varianceSum = 0.0;
        for (int length : lengths) {
            double diff = length - average;
            varianceSum += diff * diff;
        }
        double stdDev = Math.sqrt(varianceSum / lengths.size());

        long totalChars = 0;
        for (String token : allTokens) {
            totalChars += token.length();
        }
        double averageWordLength = allTokens.isEmpty() ? 0.0 : (double) totalChars / allTokens.size();

        return new SentenceStatistics(
                sentences.size(),
                min,
                max,
                average,
                median,
                stdDev,
                averageWordLength
        );
    }

    private StylisticFeatures computeStylisticFeatures(
            String cleanedText,
            List<String> sentences,
            List<String> tokens,
            List<String> lemmas,
            boolean filterStopWords,
            int topLimit
    ) {
        int interrogativeCount = 0;
        int exclamatoryCount = 0;
        int ellipsisCount = 0;

        for (String sentence : sentences) {
            if (INTERROGATIVE_PATTERN.matcher(sentence).find()) {
                interrogativeCount++;
            }
            if (EXCLAMATORY_PATTERN.matcher(sentence).find()) {
                exclamatoryCount++;
            }
            if (ELLIPSIS_PATTERN.matcher(sentence).find()) {
                ellipsisCount++;
            }
        }

        int totalSentences = sentences.size();
        double interrogativeRatio = totalSentences > 0 ? (double) interrogativeCount / totalSentences : 0.0;
        double exclamatoryRatio = totalSentences > 0 ? (double) exclamatoryCount / totalSentences : 0.0;
        double ellipsisRatio = totalSentences > 0 ? (double) ellipsisCount / totalSentences : 0.0;

        int dialogueLines = countPatternMatches(DIALOGUE_LINE_PATTERN, cleanedText);
        int quotedSpeech = countPatternMatches(DIRECT_SPEECH_QUOTE_PATTERN, cleanedText);
        int dialogueCount = dialogueLines + quotedSpeech;
        boolean hasDirectSpeech = dialogueCount > 0;

        int conjunctionCount = countPatternMatches(CONJUNCTION_PATTERN, cleanedText);
        int particleCount = countPatternMatches(PARTICLE_PATTERN, cleanedText);
        int introductoryCount = countPatternMatches(INTRODUCTORY_PATTERN, cleanedText);

        List<String> topBigrams = extractTopNgrams(tokens, 2, filterStopWords, topLimit);
        List<String> topTrigrams = extractTopNgrams(tokens, 3, filterStopWords, topLimit);
        List<String> localTautologies = detectLocalTautologies(tokens, lemmas);

        return new StylisticFeatures(
                interrogativeRatio,
                exclamatoryRatio,
                ellipsisRatio,
                dialogueCount,
                hasDirectSpeech,
                conjunctionCount,
                particleCount,
                introductoryCount,
                topBigrams,
                topTrigrams,
                localTautologies
        );
    }

    private int countPatternMatches(Pattern pattern, String text) {
        int count = 0;
        Matcher matcher = pattern.matcher(text);
        while (matcher.find()) {
            count++;
        }
        return count;
    }

    private List<String> extractTopNgrams(List<String> tokens, int n, boolean filterStopWords, int limit) {
        Map<String, Integer> ngramCounts = new HashMap<>();
        if (tokens.size() < n) {
            return Collections.emptyList();
        }
        for (int i = 0; i <= tokens.size() - n; i++) {
            boolean allStopWords = true;
            StringBuilder phrase = new StringBuilder();
            for (int j = 0; j < n; j++) {
                String word = tokens.get(i + j);
                if (!stopWordsRegistry.isStopWord(word)) {
                    allStopWords = false;
                }
                if (j > 0) {
                    phrase.append(' ');
                }
                phrase.append(word);
            }
            if (!filterStopWords || !allStopWords) {
                ngramCounts.merge(phrase.toString(), 1, Integer::sum);
            }
        }
        Map<String, Integer> repeatedOnly = new HashMap<>();
        for (Map.Entry<String, Integer> entry : ngramCounts.entrySet()) {
            if (entry.getValue() > 1) {
                repeatedOnly.put(entry.getKey(), entry.getValue());
            }
        }
        return extractTopEntries(repeatedOnly.isEmpty() ? ngramCounts : repeatedOnly, limit);
    }

    private List<String> detectLocalTautologies(List<String> tokens, List<String> lemmas) {
        List<String> tautologies = new ArrayList<>();
        Map<String, Integer> lastSeenPosition = new HashMap<>();

        for (int i = 0; i < lemmas.size(); i++) {
            String lemma = lemmas.get(i);
            String token = tokens.get(i);
            if (lemma.length() < 3 || stopWordsRegistry.isStopWord(token) || stopWordsRegistry.isStopWord(lemma)) {
                continue;
            }
            Integer previousIndex = lastSeenPosition.get(lemma);
            if (previousIndex != null && (i - previousIndex) <= TAUTOLOGY_WINDOW) {
                int distance = i - previousIndex;
                tautologies.add(String.format("%s (повтор через %d сл., позиція %d)", lemma, distance, i + 1));
                if (tautologies.size() >= MAX_TAUTOLOGY_EXAMPLES) {
                    break;
                }
            }
            lastSeenPosition.put(lemma, i);
        }
        return tautologies;
    }

    private List<String> extractTopEntries(Map<String, Integer> frequencyMap, int limit) {
        if (frequencyMap.isEmpty() || limit <= 0) {
            return Collections.emptyList();
        }
        PriorityQueue<FrequencyItem> minHeap = new PriorityQueue<>(
                Comparator.comparingInt((FrequencyItem item) -> item.count)
                        .thenComparing(item -> item.key, Comparator.reverseOrder())
        );

        for (Map.Entry<String, Integer> entry : frequencyMap.entrySet()) {
            minHeap.offer(new FrequencyItem(entry.getKey(), entry.getValue()));
            if (minHeap.size() > limit) {
                minHeap.poll();
            }
        }

        List<String> result = new ArrayList<>(minHeap.size());
        while (!minHeap.isEmpty()) {
            FrequencyItem item = minHeap.poll();
            result.add(item.key + " (" + item.count + ")");
        }
        Collections.reverse(result);
        return result;
    }

    private static final class FrequencyItem {
        private final String key;
        private final int count;

        private FrequencyItem(String key, int count) {
            this.key = key;
            this.count = count;
        }
    }
}