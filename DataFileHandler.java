import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Клас DataFileHandler читає та записує файли зі значеннями Double (по одному в рядку, UTF-8).
 */
public class DataFileHandler {
    /**
     * Завантажує масив значень Double з файлу.
     * Порожні рядки пропускаються, початковий BOM прибирається.
     *
     * @param filePath Шлях до файлу з даними.
     * @return Масив об'єктів Double.
     * @throws IOException якщо файл не прочитано або рядок не є числом (з номером рядка).
     */
    public static Double[] loadArrayFromFile(String filePath) throws IOException {
        List<Double> loadedValues = new ArrayList<>();
        int lineNumber = 0;

        // try-with-resources закриває файл автоматично; кодування UTF-8 задано явно
        try (BufferedReader fileReader = Files.newBufferedReader(Path.of(filePath), StandardCharsets.UTF_8)) {
            String currentLine;
            while ((currentLine = fileReader.readLine()) != null) {
                lineNumber++;
                // прибираємо BOM на початку і пробіли по краях
                currentLine = currentLine.replaceAll("^\\uFEFF", "").trim();
                if (currentLine.isEmpty()) {
                    continue;
                }
                try {
                    Double parsedValue = Double.valueOf(currentLine);
                    loadedValues.add(parsedValue);
                } catch (NumberFormatException formatException) {
                    throw new IOException("Рядок " + lineNumber + " файлу " + filePath
                            + " не є числом Double: '" + currentLine + "'", formatException);
                }
            }
        }

        return loadedValues.toArray(new Double[0]);
    }

    /**
     * Зберігає масив значень Double у файл (UTF-8), по одному значенню в рядку.
     *
     * @param valueArray Масив об'єктів Double.
     * @param filePath Шлях до файлу для збереження.
     */
    public static void writeArrayToFile(Double[] valueArray, String filePath) {
        try (BufferedWriter fileWriter = Files.newBufferedWriter(Path.of(filePath), StandardCharsets.UTF_8)) {
            for (Double valueElement : valueArray) {
                fileWriter.write(valueElement.toString());
                fileWriter.newLine();
            }
        } catch (IOException ioException) {
            throw new java.io.UncheckedIOException("Не вдалося записати " + filePath, ioException);
        }
    }
}
