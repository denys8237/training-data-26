import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.stream.Collectors;

/**
 * Клас DataFileHandler читає та записує файли зі значеннями Double (по одному в рядку, UTF-8)
 * з використанням лямбда-виразів і Stream API.
 */
public class DataFileHandler {
    /**
     * Завантажує масив значень Double з файлу.
     * Порожні рядки пропускаються, початковий BOM прибирається.
     *
     * @param filePath Шлях до файлу з даними.
     * @return Масив об'єктів Double.
     * @throws IOException якщо файл не прочитано або рядок не є числом.
     */
    public static Double[] loadArrayFromFile(String filePath) throws IOException {
        // try-with-resources закриває файл автоматично; кодування UTF-8 задано явно
        try (BufferedReader fileReader = Files.newBufferedReader(Path.of(filePath), StandardCharsets.UTF_8)) {
            // lines() - джерело: потік рядків файлу; toArray() - термінальна операція
            return fileReader.lines()
                    // прибираємо BOM на початку і пробіли по краях
                    .map(currentLine -> currentLine.replaceAll("^\\uFEFF", "").trim())
                    // пропускаємо порожні рядки
                    .filter(currentLine -> !currentLine.isEmpty())
                    // перетворюємо рядок на Double: посилання на статичний метод Double.valueOf(String)
                    .map(Double::valueOf)
                    // збираємо елементи потоку в масив: посилання на конструктор масиву Double[]
                    .toArray(Double[]::new);
        } catch (RuntimeException exception) {
            // лямбда-вираз не може кинути IOException, тому помилку формату (NumberFormatException)
            // перетворюємо на IOException зі зрозумілим повідомленням
            throw new IOException("Некоректні дані у файлі " + filePath, exception);
        }
    }

    /**
     * Зберігає масив значень Double у файл (UTF-8), по одному значенню в рядку.
     *
     * @param valueArray Масив об'єктів Double.
     * @param filePath Шлях до файлу для збереження.
     */
    public static void writeArrayToFile(Double[] valueArray, String filePath) {
        try (BufferedWriter fileWriter = Files.newBufferedWriter(Path.of(filePath), StandardCharsets.UTF_8)) {
            // перетворюємо кожне значення на рядок і з'єднуємо рядки розділювачем рядків ОС;
            // String::valueOf, бо Double::toString неоднозначне (є і статичний toString(double))
            String content = Arrays.stream(valueArray)
                    .map(String::valueOf)
                    .collect(Collectors.joining(System.lineSeparator()));

            fileWriter.write(content);
            // для порожнього масиву файл лишається порожнім
            if (valueArray.length > 0) {
                fileWriter.newLine();
            }
        } catch (IOException ioException) {
            throw new java.io.UncheckedIOException("Не вдалося записати " + filePath, ioException);
        }
    }
}
