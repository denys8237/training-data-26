import java.util.Arrays;
import java.util.Set;
import java.util.TreeSet;

/**
 * Клас BasicDataOperationsUsingSet реалізує операції з множиною TreeSet для Double
 * з використанням лямбда-виразів і Stream API.
 *
 * <p>Методи класу:</p>
 * <ul>
 *   <li>{@link #executeDataAnalysis()} - Запускає аналіз даних.</li>
 *   <li>{@link #findInSet()} - Пошук значення в множині Double.</li>
 *   <li>{@link #locateMinMaxInSet()} - Знаходить мінімальне і максимальне значення в множині.</li>
 *   <li>{@link #analyzeDuplicates()} - Порівнює кількість вхідних значень і елементів множини.</li>
 * </ul>
 */
public class BasicDataOperationsUsingSet {
    Double valueToSearch;
    int sourceValueCount;
    Set<Double> valueSet;

    /**
     * Конструктор, який iнiцiалiзує об'єкт з готовими даними.
     *
     * @param valueToSearch Значення для пошуку
     * @param valueArray Масив Double
     */
    BasicDataOperationsUsingSet(Double valueToSearch, Double[] valueArray) {
        this.valueToSearch = valueToSearch;
        this.sourceValueCount = valueArray.length;
        // TreeSet зберігає елементи в природному порядку (червоно-чорне дерево),
        // а повтори визначає через compareTo(): однакові числа додаються лише раз
        this.valueSet = new TreeSet<>(Arrays.asList(valueArray));
    }

    /**
     * Запускає комплексний аналіз даних з використанням множини TreeSet.
     *
     * Метод виконує пошук, визначення граничних значень і аналіз повторів у множині Double.
     */
    public void executeDataAnalysis() {
        findInSet();
        locateMinMaxInSet();
        analyzeDuplicates();

        // зберігаємо до файлу відсортовані унікальні значення з TreeSet (без повторів)
        Double[] sortedSetValues = valueSet.stream()
                .sorted()
                .toArray(Double[]::new);
        DataFileHandler.writeArrayToFile(sortedSetValues, BasicDataOperations.SORTED_FILE_PREFIX + ".set.data");
    }

    /**
     * Здійснює пошук конкретного значення в множині Double.
     */
    private void findInSet() {
        // назву операції будуємо до заміру, щоб склеювання рядка не потрапило у вимір
        String operationName = "пошук елемента '" + valueToSearch + "' в TreeSet<Double>";
        long timeStart = System.nanoTime();

        // anyMatch() перебирає елементи потоку, доки предикат не поверне true: це лінійний
        // пошук, O(n). Метод contains() знайшов би елемент TreeSet спуском деревом за O(log n).
        boolean elementExists = valueSet.stream()
                .anyMatch(value -> value.equals(valueToSearch));

        PerformanceTracker.displayOperationTime(timeStart, operationName);

        if (elementExists) {
            System.out.println("Елемент '" + valueToSearch + "' знайдено в TreeSet");
        } else {
            System.out.println("Елемент '" + valueToSearch + "' відсутній в TreeSet.");
        }
    }

    /**
     * Визначає найменше та найбільше значення в множині Double.
     */
    private void locateMinMaxInSet() {
        if (valueSet == null || valueSet.isEmpty()) {
            System.out.println("TreeSet є пустим або не ініціалізованим.");
            return;
        }

        long timeStart = System.nanoTime();

        // min() і max() - термінальні операції: кожна обходить увесь потік і порівнює
        // елементи через compareTo(), O(n). (У TreeSet є first()/last() за O(log n),
        // але за завданням використовуємо однаковий код для всіх колекцій.)
        // Результат - Optional<Double>; множина не порожня, тому значення є.
        Double minValue = valueSet.stream()
                .min(Double::compareTo)
                .orElseThrow();
        Double maxValue = valueSet.stream()
                .max(Double::compareTo)
                .orElseThrow();

        PerformanceTracker.displayOperationTime(timeStart, "визначення мiнiмального i максимального значення в TreeSet<Double>");

        System.out.println("Найменше значення в TreeSet: " + minValue);
        System.out.println("Найбільше значення в TreeSet: " + maxValue);
    }

    /**
     * Порівнює кількість вхідних значень і елементів множини: різниця — це відкинуті повтори.
     */
    private void analyzeDuplicates() {
        System.out.println("Кiлькiсть вхiдних значень: " + sourceValueCount);
        System.out.println("Кiлькiсть елементiв в TreeSet: " + valueSet.size());
        System.out.println("Повторних входжень, вiдкинутих TreeSet: " + (sourceValueCount - valueSet.size()));
    }
}
