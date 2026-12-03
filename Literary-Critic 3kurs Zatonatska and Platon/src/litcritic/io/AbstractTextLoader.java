package litcritic.io;

import java.io.BufferedReader;
import java.io.IOException;

public abstract class AbstractTextLoader {

    public abstract String load(String source) throws IOException;

    protected String readAllFromReader(BufferedReader reader) throws IOException {
        StringBuilder content = new StringBuilder();
        String line;
        while ((line = reader.readLine()) != null) {
            content.append(line).append('\n');
        }
        return content.toString();
    }
}