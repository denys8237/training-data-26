import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Vector;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/**
 * Клас BasicDataOperationsUsingList реалізує операції з масивом Double[] і колекцією Vector<Double>
 * з використанням лямбда-виразів і Stream API.
 *
 * <p>Методи класу:</p>
 * <ul>
 *   <li>{@link #executeDataOperations(Double, Double)} - Виконує комплекс операцій з даними.</li>
 *   <li>{@link #performArraySorting()} - Упорядковує масив елементів Double.</li>
 *   <li>{@link #findInArray()} - Здійснює пошук елемента в масиві Double.</li>
 *   <li>{@link #locateMinMaxInArray()} - Визначає найменше і найбільше значення в масиві.</li>
 *   <li>{@link #sortList()} - Сортує колекцію List з Double.</li>
 *   <li>{@link #findInList()} - Пошук конкретного значення в списку.</li>
 *   <li>{@link #locateMinMaxInList()} - Пошук мінімального і максимального значення в списку.</li>
 *   <li>analyzeCondition(...) - вибірка скінченних значень в інтервалі [lower; upper] для масиву і List.</li>
 * </ul>
 */
public class BasicDataOperationsUsingList {
    private boolean listSorted = false;
    private boolean arraySorted = false;
    private Double valueToSearch;
    private Double[] valueArray;
    private List<Double> valueList;

    /**
     * Конструктор, який iнiцiалiзує об'єкт з готовими даними.
     *
     * @param valueToSearch Значення для пошуку
     * @param valueArray Масив Double
     */
    BasicDataOperationsUsingList(Double valueToSearch, Double[] valueArray) {
        this.valueToSearch = valueToSearch;
        // власна копія масиву: сортування не зіпсує вхідні дані для Set і Queue
        this.valueArray = valueArray.clone();
        this.valueList = new Vector<>(Arrays.asList(valueArray));
    }

    /**
     * Виконує комплексні операції з структурами даних.
     *
     * @param lower нижня межа інтервалу вибірки (включно)
     * @param upper верхня межа інтервалу вибірки (включно)
     */
    public void executeDataOperations(Double lower, Double upper) {
        // спочатку працюємо з колекцією List (Vector)
        System.out.println("List: до сортування");
        analyzeCondition(valueList, listSorted, lower, upper);
        findInList();
        locateMinMaxInList();

        sortList();
        System.out.println("List: після сортування");
        analyzeCondition(valueList, listSorted, lower, upper);

        findInList();
        locateMinMaxInList();

        // потім обробляємо масив Double[]
        System.out.println("Масив: до сортування");
        analyzeCondition(valueArray, arraySorted, lower, upper);
        findInArray();
        locateMinMaxInArray();

        performArraySorting();
        System.out.println("Масив: після сортування");
        analyzeCondition(valueArray, arraySorted, lower, upper);

        findInArray();
        locateMinMaxInArray();

        // зберігаємо до окремого файлу відсортований вміст Vector
        DataFileHandler.writeArrayToFile(valueList.toArray(new Double[0]), BasicDataOperations.SORTED_FILE_PREFIX + ".list.data");
    }

    /**
     * Упорядковує масив об'єктів Double за зростанням.
     */
    void performArraySorting() {
        long timeStart = System.nanoTime();

        // sorted() - проміжна операція, toArray() збирає елементи потоку в новий масив;
        // потік не змінює вихідний масив, тому результат присвоюємо полю
        valueArray = Arrays.stream(valueArray)
                .sorted()
                .toArray(Double[]::new);
        arraySorted = true;

        PerformanceTracker.displayOperationTime(timeStart, "сортування масиву Double[]");
    }

    /**
     * Здійснює пошук конкретного значення в масиві Double.
     */
    void findInArray() {
        // назву операції будуємо до заміру, щоб склеювання рядка не потрапило у вимір
        String operationName = "пошук елемента '" + valueToSearch + "' в масивi Double[], " + (arraySorted ? "після сортування" : "до сортування");
        long timeStart = System.nanoTime();

        int position;
        if (arraySorted) {
            // бінарний пошук коректний лише для відсортованого масиву
            position = Arrays.binarySearch(valueArray, valueToSearch);
        } else {
            // потік індексів масиву: findFirst() зупиняє перебір на першому збігу,
            // orElse(-1) дає -1, якщо значення в масиві немає
            position = IntStream.range(0, valueArray.length)
                    .filter(index -> valueArray[index].compareTo(valueToSearch) == 0)
                    .findFirst()
                    .orElse(-1);
        }

        PerformanceTracker.displayOperationTime(timeStart, operationName);

        if (position >= 0) {
            System.out.println("Елемент '" + valueToSearch + "' знайдено в масивi за позицією: " + position);
        } else {
            System.out.println("Елемент '" + valueToSearch + "' відсутній в масиві.");
        }
    }

    /**
     * Визначає найменше та найбільше значення в масиві Double.
     */
    void locateMinMaxInArray() {
        if (valueArray == null || valueArray.length == 0) {
            System.out.println("Масив є пустим або не ініціалізованим.");
            return;
        }

        // назву операції будуємо до заміру, щоб склеювання рядка не потрапило у вимір
        String operationName = "визначення мiнiмального i максимального значення в масивi Double[], " + (arraySorted ? "після сортування" : "до сортування");
        long timeStart = System.nanoTime();

        Double minValue;
        Double maxValue;

        if (arraySorted) {
            // у відсортованому масиві граничні значення лежать на його кінцях
            minValue = valueArray[0];
            maxValue = valueArray[valueArray.length - 1];
        } else {
            // min() і max() повертають Optional<Double>; масив не порожній (перевірено вище),
            // тому orElseThrow() не кидає виняток. Double::compareTo узгоджений із sorted()
            minValue = Arrays.stream(valueArray)
                    .min(Double::compareTo)
                    .orElseThrow();
            maxValue = Arrays.stream(valueArray)
                    .max(Double::compareTo)
                    .orElseThrow();
        }

        PerformanceTracker.displayOperationTime(timeStart, operationName);

        System.out.println("Найменше значення в масивi: " + minValue);
        System.out.println("Найбільше значення в масивi: " + maxValue);
    }

    /**
     * Шукає конкретне значення в колекції Vector.
     */
    void findInList() {
        // назву операції будуємо до заміру, щоб склеювання рядка не потрапило у вимір
        String operationName = "пошук елемента '" + valueToSearch + "' в Vector<Double>, " + (listSorted ? "після сортування" : "до сортування");
        long timeStart = System.nanoTime();

        int position;
        if (listSorted) {
            position = Collections.binarySearch(valueList, valueToSearch);
        } else {
            // takeWhile() пропускає елементи до першого збігу, count() рахує їх:
            // кількість елементів перед шуканим і є його позицією;
            // якщо збігу немає, лічильник дорівнює розміру списку - це ознака "не знайдено"
            long elementsBeforeMatch = valueList.stream()
                    .takeWhile(value -> value.compareTo(valueToSearch) != 0)
                    .count();
            position = elementsBeforeMatch < valueList.size() ? (int) elementsBeforeMatch : -1;
        }

        PerformanceTracker.displayOperationTime(timeStart, operationName);

        if (position >= 0) {
            System.out.println("Елемент '" + valueToSearch + "' знайдено в Vector за позицією: " + position);
        } else {
            System.out.println("Елемент '" + valueToSearch + "' відсутній в Vector.");
        }
    }

    /**
     * Визначає найменше і найбільше значення в колекції Vector.
     */
    void locateMinMaxInList() {
        if (valueList == null || valueList.isEmpty()) {
            System.out.println("Колекція Vector є пустою або не ініціалізованою.");
            return;
        }

        // назву операції будуємо до заміру, щоб склеювання рядка не потрапило у вимір
        String operationName = "визначення мiнiмального i максимального значення в Vector<Double>, " + (listSorted ? "після сортування" : "до сортування");
        long timeStart = System.nanoTime();

        Double minValue;
        Double maxValue;

        if (listSorted) {
            // у відсортованому списку граничні значення лежать на його кінцях
            minValue = valueList.get(0);
            maxValue = valueList.get(valueList.size() - 1);
        } else {
            // min() і max() повертають Optional<Double>; список не порожній, тому значення є
            minValue = valueList.stream()
                    .min(Double::compareTo)
                    .orElseThrow();
            maxValue = valueList.stream()
                    .max(Double::compareTo)
                    .orElseThrow();
        }

        PerformanceTracker.displayOperationTime(timeStart, operationName);

        System.out.println("Найменше значення в List: " + minValue);
        System.out.println("Найбільше значення в List: " + maxValue);
    }

    /**
     * Упорядковує колекцію Vector з Double за зростанням.
     */
    void sortList() {
        long timeStart = System.nanoTime();

        // Collectors.toCollection(Vector::new) збирає відсортований потік у новий Vector
        // (toList() повернув би незмінюваний список, а не Vector варіанта)
        valueList = valueList.stream()
                .sorted()
                .collect(Collectors.toCollection(Vector::new));
        listSorted = true;

        PerformanceTracker.displayOperationTime(timeStart, "сортування Vector<Double>");
    }

    // BEGIN CONDITION
    /** Чи є значення скінченним і чи лежить воно в [lower; upper] включно. */
    private static boolean matchesCondition(Double value, Double lower, Double upper) {
        return Double.isFinite(value) && value >= lower && value <= upper;
    }

    /** Перевірка параметрів умови до запуску таймера. */
    private static void checkBounds(Double lower, Double upper) {
        if (!Double.isFinite(lower) || !Double.isFinite(upper)) {
            throw new IllegalArgumentException("Межі інтервалу мають бути скінченними числами");
        }
        if (lower.compareTo(upper) > 0) {
            throw new IllegalArgumentException("Нижня межа перевищує верхню");
        }
    }

    /** вибірка даних з масиву; sorted=true лише для даних, упорядкованих за зростанням. */
    public int analyzeCondition(Double[] values, boolean sorted, Double lower, Double upper) {
        checkBounds(lower, upper);
        String conditionDescription = "скінченні значення в інтервалі [" + lower + "; " + upper + "] включно";
        String phase = sorted ? "після сортування" : "до сортування";
        System.out.println("Масив: вибірка даних " + phase + ". Умова: " + conditionDescription);
        // назву операції будуємо до заміру, щоб склеювання рядка не потрапило у вимір
        String operationName = "вибірка даних: масив Double[], " + phase + ", умова: " + conditionDescription;
        long timeStart = System.nanoTime();
        Double[] matches;
        if (!sorted) {
            // Невпорядковані дані: filter() перевіряє кожне входження.
            matches = Arrays.stream(values)
                    .filter(value -> matchesCondition(value, lower, upper))
                    .toArray(Double[]::new);
        } else {
            // Впорядковані дані (-Infinity < ... < +Infinity < NaN): dropWhile() відкидає
            // початкові значення, менші за lower (зокрема -Infinity), а takeWhile() зупиняє потік
            // на першому значенні, більшому за upper (або на +Infinity чи NaN, для яких
            // value <= upper хибне), тож решта масиву не переглядається.
            matches = Arrays.stream(values)
                    .dropWhile(value -> value < lower)
                    .takeWhile(value -> value <= upper)
                    .toArray(Double[]::new);
        }
        PerformanceTracker.displayOperationTime(timeStart, operationName);
        // Друк результатів не входить у виміряний час пошуку.
        Arrays.stream(matches).forEach(System.out::println);
        int count = matches.length;
        System.out.println("У масиві знайдено " + count + " входжень (повтори враховано). Умова: " + conditionDescription + ".");
        return count;
    }

    /** вибірка даних з List; sorted=true лише для даних, упорядкованих за зростанням. */
    public int analyzeCondition(List<Double> values, boolean sorted, Double lower, Double upper) {
        checkBounds(lower, upper);
        String conditionDescription = "скінченні значення в інтервалі [" + lower + "; " + upper + "] включно";
        String phase = sorted ? "після сортування" : "до сортування";
        System.out.println("List: вибірка даних " + phase + ". Умова: " + conditionDescription);
        // назву операції будуємо до заміру, щоб склеювання рядка не потрапило у вимір
        String operationName = "вибірка даних: Vector<Double>, " + phase + ", умова: " + conditionDescription;
        long timeStart = System.nanoTime();
        List<Double> matches;
        if (!sorted) {
            // Невпорядковані дані: filter() перевіряє кожне входження.
            matches = values.stream()
                    .filter(value -> matchesCondition(value, lower, upper))
                    .toList();
        } else {
            // Впорядковані дані: dropWhile() відкидає значення, менші за lower,
            // takeWhile() зупиняється на першому значенні, більшому за upper (або NaN).
            matches = values.stream()
                    .dropWhile(value -> value < lower)
                    .takeWhile(value -> value <= upper)
                    .toList();
        }
        PerformanceTracker.displayOperationTime(timeStart, operationName);
        // Друк результатів не входить у виміряний час пошуку.
        matches.forEach(System.out::println);
        int count = matches.size();
        System.out.println("У List знайдено " + count + " входжень (повтори враховано). Умова: " + conditionDescription + ".");
        return count;
    }
    // END CONDITION
}
