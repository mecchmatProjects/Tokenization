package litcritic.io;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public class FileTextLoader extends AbstractTextLoader {

    @Override
    public String load(String source) throws IOException {
        Path path = Path.of(source);
        try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            return readAllFromReader(reader);
        }
    }
}