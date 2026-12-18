import java.util.Queue;
import java.util.Arrays;
import java.util.PriorityQueue;

/**
 * Клас BasicDataOperationsUsingQueue реалізує роботу з чергою PriorityQueue для Double
 * з використанням лямбда-виразів і Stream API.
 *
 * <p>Основні функції класу:</p>
 * <ul>
 *   <li>{@link #runDataProcessing()} - Запускає комплекс операцій з даними.</li>
 *   <li>{@link #findInQueue()} - Пошук значення в черзі Double.</li>
 *   <li>{@link #locateMinMaxInQueue()} - Знаходить граничні значення в черзі.</li>
 *   <li>{@link #performQueueOperations()} - Виконує операції peek і poll з чергою.</li>
 * </ul>
 *
 */
public class BasicDataOperationsUsingQueue {
    private Double valueToSearch;
    private Queue<Double> valueQueue;

    /**
     * Конструктор, який iнiцiалiзує об'єкт з готовими даними.
     *
     * @param valueToSearch Значення для пошуку
     * @param valueArray Масив Double
     */
    BasicDataOperationsUsingQueue(Double valueToSearch, Double[] valueArray) {
        this.valueToSearch = valueToSearch;
        this.valueQueue = new PriorityQueue<>(Arrays.asList(valueArray));
    }

    /**
     * Запускає комплексну обробку даних з використанням черги.
     *
     * Метод виконує пошук і визначення граничних значень у черзі Double,
     * а потім операції peek і poll.
     */
    public void runDataProcessing() {
        findInQueue();
        locateMinMaxInQueue();

        // зберігаємо до файлу відсортовані значення з PriorityQueue (з повторами);
        // порядок обходу черги не є відсортованим, тому сортуємо копію її вмісту
        Double[] sortedQueueValues = valueQueue.stream()
                .sorted()
                .toArray(Double[]::new);
        DataFileHandler.writeArrayToFile(sortedQueueValues, BasicDataOperations.SORTED_FILE_PREFIX + ".queue.data");

        // Вилучення виконуємо після пошуку і запису файлу, щоб вони працювали з повним складом черги.
        performQueueOperations();
    }

    /**
     * Здійснює пошук конкретного значення в черзі Double.
     */
    private void findInQueue() {
        // назву операції будуємо до заміру, щоб склеювання рядка не потрапило у вимір
        String operationName = "пошук елемента '" + valueToSearch + "' в PriorityQueue<Double>";
        long timeStart = System.nanoTime();

        // PriorityQueue зберігає елементи як бінарну купу в масиві, тому бінарний пошук
        // неможливий. anyMatch() перебирає елементи потоку, доки предикат не поверне true:
        // це лінійний пошук, O(n), як і в методі contains().
        boolean elementExists = valueQueue.stream()
                .anyMatch(value -> value.equals(valueToSearch));

        PerformanceTracker.displayOperationTime(timeStart, operationName);

        if (elementExists) {
            System.out.println("Елемент '" + valueToSearch + "' знайдено в PriorityQueue");
        } else {
            System.out.println("Елемент '" + valueToSearch + "' відсутній в PriorityQueue.");
        }
    }

    /**
     * Визначає найменше та найбільше значення в черзі Double.
     */
    private void locateMinMaxInQueue() {
        if (valueQueue == null || valueQueue.isEmpty()) {
            System.out.println("Черга є пустою або не ініціалізованою.");
            return;
        }

        long timeStart = System.nanoTime();

        // min() і max() - термінальні операції: кожна обходить увесь потік і порівнює
        // елементи через compareTo(), O(n). Результат - Optional<Double>;
        // черга не порожня, тому значення є.
        Double minValue = valueQueue.stream()
                .min(Double::compareTo)
                .orElseThrow();
        Double maxValue = valueQueue.stream()
                .max(Double::compareTo)
                .orElseThrow();

        PerformanceTracker.displayOperationTime(timeStart, "визначення мiнiмального i максимального значення в PriorityQueue<Double>");

        System.out.println("Найменше значення в PriorityQueue: " + minValue);
        System.out.println("Найбільше значення в PriorityQueue: " + maxValue);
    }

    /**
     * Виконує операції peek і poll з чергою Double.
     */
    private void performQueueOperations() {
        if (valueQueue == null || valueQueue.isEmpty()) {
            System.out.println("Черга є пустою або не ініціалізованою.");
            return;
        }

        // peek() повертає корінь купи, тобто найменше значення, не видаляючи його; O(1).
        Double headElement = valueQueue.peek();
        System.out.println("Головний елемент черги (peek): " + headElement);

        // poll() видаляє корінь і відновлює купу за O(log n). Новим коренем стає наступне найменше.
        headElement = valueQueue.poll();
        System.out.println("Видалений елемент черги (poll): " + headElement);

        headElement = valueQueue.peek();
        System.out.println("Новий головний елемент черги: " + headElement);
    }
}
