package tokenization.tokenizer;

import org.junit.jupiter.api.Test;
import tokenization.core.Token;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Дуже великий текст (README §34): усі стратегії мають коректно обробити кілька мегабайтів.
 */
class LargeTextTest {

    private static final int REPEATS = 300_000;

    private String largeText() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < REPEATS; i++) {
            sb.append("Hello, world! ");
        }
        return sb.toString();
    }

    @Test
    void allStrategiesHandleLargeText() {
        String text = largeText();

        assertEquals(2 * REPEATS, new WhitespaceTokenizer().tokenize(text).size());
        assertEquals(4 * REPEATS, new BasicTokenizer().tokenize(text).size());

        List<Token> tokens = new RuleBasedTokenizer().tokenize(text);
        assertEquals(4 * REPEATS, tokens.size());
        Token last = tokens.get(tokens.size() - 1);
        assertEquals("!", last.getText());
        assertEquals(text.length() - 2, last.getPosition());
    }
}
