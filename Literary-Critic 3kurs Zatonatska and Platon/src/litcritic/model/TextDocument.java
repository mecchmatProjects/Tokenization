package litcritic.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class TextDocument {

    private String sourceName;
    private String rawContent;
    private String cleanedContent;
    private List<String> paragraphs;
    private List<String> sentences;
    private List<String> tokens;
    private List<String> lemmas;

    public TextDocument() {
        this.sourceName = "";
        this.rawContent = "";
        this.cleanedContent = "";
        this.paragraphs = new ArrayList<>();
        this.sentences = new ArrayList<>();
        this.tokens = new ArrayList<>();
        this.lemmas = new ArrayList<>();
    }

    public TextDocument(String sourceName, String rawContent) {
        this();
        this.sourceName = sourceName;
        this.rawContent = rawContent;
    }

    public TextDocument(
            String sourceName,
            String rawContent,
            String cleanedContent,
            List<String> paragraphs,
            List<String> sentences,
            List<String> tokens,
            List<String> lemmas
    ) {
        this.sourceName = sourceName;
        this.rawContent = rawContent;
        this.cleanedContent = cleanedContent;
        this.paragraphs = new ArrayList<>(paragraphs);
        this.sentences = new ArrayList<>(sentences);
        this.tokens = new ArrayList<>(tokens);
        this.lemmas = new ArrayList<>(lemmas);
    }

    public String getSourceName() {
        return sourceName;
    }

    public void setSourceName(String sourceName) {
        this.sourceName = sourceName;
    }

    public String getRawContent() {
        return rawContent;
    }

    public void setRawContent(String rawContent) {
        this.rawContent = rawContent;
    }

    public String getCleanedContent() {
        return cleanedContent;
    }

    public void setCleanedContent(String cleanedContent) {
        this.cleanedContent = cleanedContent;
    }

    public List<String> getParagraphs() {
        return paragraphs;
    }

    public void setParagraphs(List<String> paragraphs) {
        this.paragraphs = new ArrayList<>(paragraphs);
    }

    public List<String> getSentences() {
        return sentences;
    }

    public void setSentences(List<String> sentences) {
        this.sentences = new ArrayList<>(sentences);
    }

    public List<String> getTokens() {
        return tokens;
    }

    public void setTokens(List<String> tokens) {
        this.tokens = new ArrayList<>(tokens);
    }

    public List<String> getLemmas() {
        return lemmas;
    }

    public void setLemmas(List<String> lemmas) {
        this.lemmas = new ArrayList<>(lemmas);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof TextDocument)) {
            return false;
        }
        TextDocument that = (TextDocument) o;
        return Objects.equals(sourceName, that.sourceName)
                && Objects.equals(rawContent, that.rawContent)
                && Objects.equals(cleanedContent, that.cleanedContent)
                && Objects.equals(paragraphs, that.paragraphs)
                && Objects.equals(sentences, that.sentences)
                && Objects.equals(tokens, that.tokens)
                && Objects.equals(lemmas, that.lemmas);
    }

    @Override
    public int hashCode() {
        return Objects.hash(sourceName, rawContent, cleanedContent, paragraphs, sentences, tokens, lemmas);
    }

    @Override
    public String toString() {
        return "TextDocument{"
                + "sourceName='" + sourceName + '\''
                + ", paragraphs=" + paragraphs.size()
                + ", sentences=" + sentences.size()
                + ", tokens=" + tokens.size()
                + ", lemmas=" + lemmas.size()
                + '}';
    }
}