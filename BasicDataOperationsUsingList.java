import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.ListIterator;
import java.util.Vector;

/**
 * Клас BasicDataOperationsUsingList реалізує операції з масивом Double[] і колекцією Vector<Double>.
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

        Arrays.sort(valueArray);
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

        int position = -1;
        if (arraySorted) {
            // бінарний пошук коректний лише для відсортованого масиву
            position = Arrays.binarySearch(valueArray, valueToSearch);
        } else {
            for (int i = 0; i < valueArray.length; i++) {
                if (valueArray[i].compareTo(valueToSearch) == 0) {
                    position = i;
                    break;
                }
            }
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

        Double minValue = valueArray[0];
        Double maxValue = valueArray[0];

        if (arraySorted) {
            // у відсортованому масиві граничні значення лежать на його кінцях
            maxValue = valueArray[valueArray.length - 1];
        } else {
            for (Double currentValue : valueArray) {
                // compareTo узгоджений з Arrays.sort (NaN, -0.0 і 0.0 впорядковуються однаково)
                if (currentValue.compareTo(minValue) < 0) {
                    minValue = currentValue;
                }
                if (currentValue.compareTo(maxValue) > 0) {
                    maxValue = currentValue;
                }
            }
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

        int position = -1;
        if (listSorted) {
            position = Collections.binarySearch(valueList, valueToSearch);
        } else {
            int index = 0;
            for (Double value : valueList) {
                if (value.compareTo(valueToSearch) == 0) {
                    position = index;
                    break;
                }
                index++;
            }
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
            minValue = Collections.min(valueList);
            maxValue = Collections.max(valueList);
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

        Collections.sort(valueList);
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
        Double[] matches = new Double[values.length];
        int count = 0;
        int inspected = 0;
        boolean boundsFound = false;
        if (!sorted) {
            // Невпорядковані дані: перевіряємо кожне входження.
            for (int i = 0; i < values.length; i++) {
                Double value = values[i];
                inspected++;
                if (matchesCondition(value, lower, upper)) {
                    matches[count++] = value;
                }
            }
        } else {
            // Відсортований масив: значення умови займають суцільний проміжок [from; to).
            // Межі скінченні, тому -Infinity, +Infinity і NaN у цей проміжок не потрапляють.
            int lowerIndex = Arrays.binarySearch(values, lower);
            int upperIndex = Arrays.binarySearch(values, upper);
            if (lowerIndex >= 0 && upperIndex >= 0) {
                // Обидві межі є в даних. Для повторів binarySearch() повертає індекс будь-якого
                // з однакових значень, тому зсуваємось до першого входження нижньої межі
                // і за останнє входження верхньої (порівнюємо через compareTo(), а не equals()).
                int from = lowerIndex;
                while (from > 0 && values[from - 1].compareTo(lower) == 0) from--;
                int to = upperIndex + 1;
                while (to < values.length && values[to].compareTo(upper) == 0) to++;
                // Копіюємо проміжок одним викликом, без перевірки кожного елемента.
                matches = Arrays.copyOfRange(values, from, to);
                count = matches.length;
                boundsFound = true;
            } else {
                // Межі немає в даних: реалізація з роботи №2.
                // Йдемо від початку (від найменших значень). Порядок Double.compareTo:
                // -Infinity < ... < +Infinity < NaN, тому після першого NaN або значення > upper
                // далі збігів уже не буде.
                for (int i = 0; i < values.length; i++) {
                    Double value = values[i];
                    inspected++;
                    if (value.isNaN() || value > upper) {
                        break;
                    }
                    if (matchesCondition(value, lower, upper)) {
                        matches[count++] = value;
                    }
                }
            }
        }
        PerformanceTracker.displayOperationTime(timeStart, operationName);
        // Поза виміряним часом: повідомлення і запис вибірки у файл (на екран значення не виводяться).
        if (boundsFound) {
            System.out.println("Межі вибірки знайдено методом Arrays.binarySearch()");
        } else {
            System.out.println("Переглянуто елементів: " + inspected);
        }
        DataFileHandler.writeArrayToFile(Arrays.copyOf(matches, count),
                BasicDataOperations.SELECTION_FILE_PREFIX + ".array." + (sorted ? "after" : "before") + ".data");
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
        Double[] matches = new Double[values.size()];
        List<Double> range = null;
        int count = 0;
        int inspected = 0;
        boolean boundsFound = false;
        if (!sorted) {
            // Невпорядковані дані: перевіряємо кожне входження.
            // ListIterator проходить список послідовно, без повторних get(i)
            ListIterator<Double> cursor = values.listIterator();
            while (cursor.hasNext()) {
                Double value = cursor.next();
                inspected++;
                if (matchesCondition(value, lower, upper)) {
                    matches[count++] = value;
                }
            }
        } else {
            // Відсортований Vector: значення умови займають суцільний проміжок [from; to).
            // Vector має швидкий доступ за індексом, тому Collections.binarySearch() працює за O(log n).
            int lowerIndex = Collections.binarySearch(values, lower);
            int upperIndex = Collections.binarySearch(values, upper);
            if (lowerIndex >= 0 && upperIndex >= 0) {
                // Зсуваємось до першого входження нижньої межі і за останнє входження верхньої.
                int from = lowerIndex;
                while (from > 0 && values.get(from - 1).compareTo(lower) == 0) from--;
                int to = upperIndex + 1;
                while (to < values.size() && values.get(to).compareTo(upper) == 0) to++;
                // Копіюємо проміжок одним викликом, без перевірки кожного елемента.
                range = new ArrayList<>(values.subList(from, to));
                count = range.size();
                boundsFound = true;
            } else {
                // Межі немає в даних: реалізація з роботи №2.
                // Від початку; зупинка на NaN або на першому значенні > upper.
                ListIterator<Double> cursor = values.listIterator();
                while (cursor.hasNext()) {
                    Double value = cursor.next();
                    inspected++;
                    if (value.isNaN() || value > upper) {
                        break;
                    }
                    if (matchesCondition(value, lower, upper)) {
                        matches[count++] = value;
                    }
                }
            }
        }
        PerformanceTracker.displayOperationTime(timeStart, operationName);
        // Поза виміряним часом: повідомлення і запис вибірки у файл (на екран значення не виводяться).
        Double[] selection;
        if (boundsFound) {
            System.out.println("Межі вибірки знайдено методом Collections.binarySearch()");
            selection = range.toArray(new Double[0]);
        } else {
            System.out.println("Переглянуто елементів: " + inspected);
            selection = Arrays.copyOf(matches, count);
        }
        DataFileHandler.writeArrayToFile(selection,
                BasicDataOperations.SELECTION_FILE_PREFIX + ".list." + (sorted ? "after" : "before") + ".data");
        System.out.println("У List знайдено " + count + " входжень (повтори враховано). Умова: " + conditionDescription + ".");
        return count;
    }
    // END CONDITION
}
