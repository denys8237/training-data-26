import java.time.LocalDate;
import java.util.AbstractMap;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.TreeMap;

/**
 * Клас BasicDataOperationsUsingMap реалізує операції з колекціями типу Map для зберігання пар ключ-значення.
 *
 * <p>Ключ - record {@link Wheat} з характеристиками пшениці озимої, значення - фермерське господарство.</p>
 *
 * <p>Операції, які виконуються для кожного типу Map:</p>
 * <ul>
 *   <li>пошук за ключем;</li>
 *   <li>пошук за значенням (сортування списку пар + binarySearch);</li>
 *   <li>виведення пар ключ-значення на консоль до і після сортування;</li>
 *   <li>сортування за ключами;</li>
 *   <li>визначення найменшого й найбільшого ключа;</li>
 *   <li>додавання пари ключ-значення;</li>
 *   <li>видалення за ключем;</li>
 *   <li>видалення за значенням.</li>
 * </ul>
 */
public class BasicDataOperationsUsingMap {
    private static final Wheat KEY_TO_SEARCH_AND_DELETE = new Wheat("Богдана", LocalDate.parse("2025-10-02"));
    private static final Wheat KEY_TO_ADD = new Wheat("Скаген", LocalDate.parse("2025-09-27"));

    private static final String VALUE_TO_SEARCH_AND_DELETE = "Колосок";
    private static final String VALUE_TO_ADD = "Зерно";

    /**
     * Компаратор для сортування Map.Entry за значеннями String (назвою фермерського господарства).
     * Використовує природний порядок рядків - String.compareTo().
     */
    private static final Comparator<Map.Entry<Wheat, String>> CUSTOM_COMPARATOR = Map.Entry.comparingByValue();

    private LinkedHashMap<Wheat, String> linkedHashMap;
    private TreeMap<Wheat, String> treeMap;

    /**
     * Прапорець: чи додано пари в LinkedHashMap у порядку ключів (після sortLinkedHashMap()).
     * Лише тоді firstEntry() і lastEntry() повертають найменший і найбільший ключі.
     */
    private boolean linkedHashMapSorted = false;

    /**
     * Record Wheat зберігає характеристики пшениці озимої: сорт (variety) і дату посіву (sowingDate).
     *
     * <p>Record автоматично генерує:</p>
     * <ul>
     *   <li>приватні final поля variety і sowingDate та канонічний конструктор;</li>
     *   <li>методи доступу variety() і sowingDate();</li>
     *   <li>equals() і hashCode(), які враховують усі компоненти record (variety і sowingDate).</li>
     * </ul>
     *
     * <p>Вручну реалізовано:</p>
     * <ul>
     *   <li>compareTo() - природний порядок: сорт за спаданням, потім дата посіву за спаданням;</li>
     *   <li>toString() - формат Wheat{variety='...', sowingDate=...}, доповнений хеш-кодом.</li>
     * </ul>
     *
     * @param variety сорт пшениці, наприклад "Подолянка"
     * @param sowingDate дата посіву
     */
    public record Wheat(String variety, LocalDate sowingDate) implements Comparable<Wheat> {

        /**
         * Компактний конструктор перевіряє, що характеристики задані.
         * Завдяки цьому в compareTo() не потрібно окремо обробляти значення null.
         */
        public Wheat {
            Objects.requireNonNull(variety, "variety не може бути null");
            Objects.requireNonNull(sowingDate, "sowingDate не може бути null");
        }

        /**
         * Порівнює цю пшеницю з іншою для визначення природного порядку сортування.
         *
         * <p>Критерій порівняння: сорт (variety) за спаданням, а для однакових сортів -
         * дата посіву (sowingDate) за спаданням (пізніша дата йде раніше).</p>
         *
         * <p>Метод використовується:</p>
         * <ul>
         *   <li>TreeMap - для автоматичного впорядкування ключів;</li>
         *   <li>Collections.sort() - для сортування списку ключів.</li>
         * </ul>
         *
         * <p>Метод узгоджений з equals(): compareTo() повертає 0 тоді й лише тоді,
         * коли variety і sowingDate однакові, тобто коли equals() повертає true.</p>
         *
         * @param other пшениця для порівняння
         * @return від'ємне число, якщо ця пшениця іде раніше за other; 0, якщо вони рівні;
         *         додатне число, якщо ця пшениця іде пізніше за other
         */
        @Override
        public int compareTo(Wheat other) {
            // Спочатку порівнюємо за сортом (за спаданням - other порівнюється з this)
            int varietyComparison = other.variety.compareTo(this.variety);
            if (varietyComparison != 0) {
                return varietyComparison;
            }
            // Якщо сорти однакові, порівнюємо за датою посіву (за спаданням - other порівнюється з this)
            return other.sowingDate.compareTo(this.sowingDate);
        }

        /**
         * Повертає рядкове представлення пшениці.
         * Хеш-код додано, щоб у логах було видно, від чого залежить розміщення ключів у кошиках LinkedHashMap.
         *
         * @return рядок у форматі Wheat{variety='...', sowingDate=..., hashCode=...}
         */
        @Override
        public String toString() {
            return "Wheat{variety='" + variety + "', sowingDate=" + sowingDate + ", hashCode=" + hashCode() + "}";
        }
    }

    /**
     * Конструктор, який ініціалізує об'єкт готовими даними.
     *
     * @param linkedHashMap LinkedHashMap з початковими даними (ключ: Wheat, значення: фермерське господарство)
     * @param treeMap TreeMap з початковими даними (ключ: Wheat, значення: фермерське господарство)
     */
    BasicDataOperationsUsingMap(LinkedHashMap<Wheat, String> linkedHashMap, TreeMap<Wheat, String> treeMap) {
        this.linkedHashMap = linkedHashMap;
        this.treeMap = treeMap;
    }

    /**
     * Виконує комплекс операцій з LinkedHashMap і TreeMap: пошук, виведення, сортування, додавання, видалення.
     */
    public void executeDataOperations() {
        // Спочатку працюємо з LinkedHashMap
        System.out.println("========= Операції з LinkedHashMap =========");
        System.out.println("Початковий розмір LinkedHashMap: " + linkedHashMap.size());

        // Пошук до сортування
        findByKeyInLinkedHashMap();
        findByValueInLinkedHashMap();
        findMinMaxKeyInLinkedHashMap();

        printLinkedHashMap();
        sortLinkedHashMap();
        printLinkedHashMap();

        // Пошук після сортування
        findByKeyInLinkedHashMap();
        findByValueInLinkedHashMap();
        findMinMaxKeyInLinkedHashMap();

        addEntryToLinkedHashMap();

        removeByKeyFromLinkedHashMap();
        removeByValueFromLinkedHashMap();

        System.out.println("Кінцевий розмір LinkedHashMap: " + linkedHashMap.size());

        // Потім обробляємо TreeMap
        System.out.println("\n\n========= Операції з TreeMap =========");
        System.out.println("Початковий розмір TreeMap: " + treeMap.size());

        findByKeyInTreeMap();
        findByValueInTreeMap();
        findMinMaxKeyInTreeMap();

        printTreeMap();

        addEntryToTreeMap();

        removeByKeyFromTreeMap();
        removeByValueFromTreeMap();

        System.out.println("Кінцевий розмір TreeMap: " + treeMap.size());
    }

    // ===== Методи для LinkedHashMap =====

    /**
     * Виводить вміст LinkedHashMap.
     * LinkedHashMap виводить пари в порядку їх додавання.
     */
    private void printLinkedHashMap() {
        System.out.println("\n=== Пари ключ-значення в LinkedHashMap ===");
        long timeStart = System.nanoTime();

        for (Map.Entry<Wheat, String> entry : linkedHashMap.entrySet()) {
            System.out.println("  " + entry.getKey() + " -> " + entry.getValue());
        }

        PerformanceTracker.displayOperationTime(timeStart, "виведення пар ключ-значення в LinkedHashMap");
    }

    /**
     * Сортує LinkedHashMap за ключами.
     * Використовує Collections.sort() з природним порядком Wheat (Wheat.compareTo())
     * і перезаписує linkedHashMap новою LinkedHashMap, заповненою у відсортованому порядку.
     *
     * <p>LinkedHashMap запам'ятовує порядок додавання, тому після сортування
     * пари виводяться в порядку ключів.</p>
     */
    private void sortLinkedHashMap() {
        long timeStart = System.nanoTime();

        // Створюємо список ключів і сортуємо за природним порядком Wheat
        List<Wheat> sortedKeys = new ArrayList<>(linkedHashMap.keySet());
        Collections.sort(sortedKeys);

        // Створюємо нову LinkedHashMap і додаємо пари у порядку відсортованих ключів
        LinkedHashMap<Wheat, String> sortedLinkedHashMap = new LinkedHashMap<>();
        for (Wheat key : sortedKeys) {
            sortedLinkedHashMap.put(key, linkedHashMap.get(key));
        }

        // Перезаписуємо оригінальну linkedHashMap
        linkedHashMap = sortedLinkedHashMap;

        PerformanceTracker.displayOperationTime(timeStart, "сортування LinkedHashMap за ключами");

        // Тепер порядок додавання збігається з порядком ключів
        linkedHashMapSorted = true;
    }

    /**
     * Здійснює пошук елемента за ключем в LinkedHashMap.
     * Використовує Wheat.hashCode() для вибору кошика та Wheat.equals() для порівняння ключів.
     */
    void findByKeyInLinkedHashMap() {
        long timeStart = System.nanoTime();

        boolean found = linkedHashMap.containsKey(KEY_TO_SEARCH_AND_DELETE);

        PerformanceTracker.displayOperationTime(timeStart, "пошук за ключем в LinkedHashMap");

        if (found) {
            String value = linkedHashMap.get(KEY_TO_SEARCH_AND_DELETE);
            System.out.println("Елемент з ключем '" + KEY_TO_SEARCH_AND_DELETE + "' знайдено. Господарство: " + value);
        } else {
            System.out.println("Елемент з ключем '" + KEY_TO_SEARCH_AND_DELETE + "' відсутній в LinkedHashMap.");
        }
    }

    /**
     * Здійснює пошук елемента за значенням в LinkedHashMap.
     * Сортує список Map.Entry за значеннями та використовує бінарний пошук.
     */
    void findByValueInLinkedHashMap() {
        long timeStart = System.nanoTime();

        // Створюємо список пар та сортуємо його за значеннями
        List<Map.Entry<Wheat, String>> entries = new ArrayList<>(linkedHashMap.entrySet());
        Collections.sort(entries, CUSTOM_COMPARATOR);

        // Тимчасова пара для пошуку: ключ не потрібен, порівнюється лише значення
        Map.Entry<Wheat, String> searchEntry = new AbstractMap.SimpleEntry<>(null, VALUE_TO_SEARCH_AND_DELETE);

        int position = Collections.binarySearch(entries, searchEntry, CUSTOM_COMPARATOR);

        PerformanceTracker.displayOperationTime(timeStart, "бінарний пошук за значенням в LinkedHashMap");

        if (position >= 0) {
            Map.Entry<Wheat, String> foundEntry = entries.get(position);
            System.out.println("Господарство '" + VALUE_TO_SEARCH_AND_DELETE + "' знайдено. Пшениця: " + foundEntry.getKey());
        } else {
            System.out.println("Господарство '" + VALUE_TO_SEARCH_AND_DELETE + "' відсутнє в LinkedHashMap.");
        }
    }

    /**
     * Визначає найменший і найбільший ключі в LinkedHashMap.
     * До сортування порядок додавання не пов'язаний з compareTo(), тому потрібен перебір - O(n).
     * Після сортування перший і останній записи (SequencedMap) - це найменший і найбільший ключі.
     */
    void findMinMaxKeyInLinkedHashMap() {
        if (linkedHashMap.isEmpty()) {
            System.out.println("LinkedHashMap порожня: найменшого й найбільшого ключа немає.");
            return;
        }

        long timeStart = System.nanoTime();

        Wheat minKey;
        Wheat maxKey;
        if (linkedHashMapSorted) {
            // Порядок додавання збігається з порядком ключів - перебір не потрібен
            minKey = linkedHashMap.firstEntry().getKey();
            maxKey = linkedHashMap.lastEntry().getKey();
        } else {
            // Порядок додавання не пов'язаний з compareTo() - потрібен перебір
            minKey = Collections.min(linkedHashMap.keySet());
            maxKey = Collections.max(linkedHashMap.keySet());
        }

        PerformanceTracker.displayOperationTime(timeStart, "визначення найменшого й найбільшого ключа в LinkedHashMap");

        System.out.println("Найменший ключ: " + minKey + ", найбільший ключ: " + maxKey);
    }

    /**
     * Додає новий запис до LinkedHashMap.
     * Новий ключ додається в кінець, тому порядок ключів порушується.
     */
    void addEntryToLinkedHashMap() {
        long timeStart = System.nanoTime();

        linkedHashMap.put(KEY_TO_ADD, VALUE_TO_ADD);

        PerformanceTracker.displayOperationTime(timeStart, "додавання запису до LinkedHashMap");

        // Новий ключ стоїть в кінці, а не на своєму місці за compareTo()
        linkedHashMapSorted = false;

        System.out.println("Додано новий запис: пшениця='" + KEY_TO_ADD + "', господарство='" + VALUE_TO_ADD + "'");
    }

    /**
     * Видаляє запис з LinkedHashMap за ключем.
     */
    void removeByKeyFromLinkedHashMap() {
        long timeStart = System.nanoTime();

        String removedValue = linkedHashMap.remove(KEY_TO_SEARCH_AND_DELETE);

        PerformanceTracker.displayOperationTime(timeStart, "видалення за ключем з LinkedHashMap");

        if (removedValue != null) {
            System.out.println("Видалено запис з ключем '" + KEY_TO_SEARCH_AND_DELETE + "'. Господарство було: " + removedValue);
        } else {
            System.out.println("Ключ '" + KEY_TO_SEARCH_AND_DELETE + "' не знайдено для видалення.");
        }
    }

    /**
     * Видаляє записи з LinkedHashMap за значенням.
     */
    void removeByValueFromLinkedHashMap() {
        long timeStart = System.nanoTime();

        List<Wheat> keysToRemove = new ArrayList<>();
        for (Map.Entry<Wheat, String> entry : linkedHashMap.entrySet()) {
            if (VALUE_TO_SEARCH_AND_DELETE.equals(entry.getValue())) {
                keysToRemove.add(entry.getKey());
            }
        }

        for (Wheat key : keysToRemove) {
            linkedHashMap.remove(key);
        }

        PerformanceTracker.displayOperationTime(timeStart, "видалення за значенням з LinkedHashMap");

        System.out.println("Видалено " + keysToRemove.size() + " записів з господарством '" + VALUE_TO_SEARCH_AND_DELETE + "'");
    }

    // ===== Методи для TreeMap =====

    /**
     * Виводить вміст TreeMap.
     * TreeMap завжди впорядкована за ключами (сорт за спаданням, дата посіву за спаданням).
     */
    private void printTreeMap() {
        System.out.println("\n=== Пари ключ-значення в TreeMap ===");
        long timeStart = System.nanoTime();

        for (Map.Entry<Wheat, String> entry : treeMap.entrySet()) {
            System.out.println("  " + entry.getKey() + " -> " + entry.getValue());
        }

        PerformanceTracker.displayOperationTime(timeStart, "виведення пар ключ-значення в TreeMap");
    }

    /**
     * Здійснює пошук елемента за ключем в TreeMap.
     * Використовує Wheat.compareTo() для навігації по червоно-чорному дереву.
     */
    void findByKeyInTreeMap() {
        long timeStart = System.nanoTime();

        boolean found = treeMap.containsKey(KEY_TO_SEARCH_AND_DELETE);

        PerformanceTracker.displayOperationTime(timeStart, "пошук за ключем в TreeMap");

        if (found) {
            String value = treeMap.get(KEY_TO_SEARCH_AND_DELETE);
            System.out.println("Елемент з ключем '" + KEY_TO_SEARCH_AND_DELETE + "' знайдено. Господарство: " + value);
        } else {
            System.out.println("Елемент з ключем '" + KEY_TO_SEARCH_AND_DELETE + "' відсутній в TreeMap.");
        }
    }

    /**
     * Здійснює пошук елемента за значенням в TreeMap.
     * Сортує список Map.Entry за значеннями та використовує бінарний пошук.
     */
    void findByValueInTreeMap() {
        long timeStart = System.nanoTime();

        List<Map.Entry<Wheat, String>> entries = new ArrayList<>(treeMap.entrySet());
        Collections.sort(entries, CUSTOM_COMPARATOR);

        Map.Entry<Wheat, String> searchEntry = new AbstractMap.SimpleEntry<>(null, VALUE_TO_SEARCH_AND_DELETE);

        int position = Collections.binarySearch(entries, searchEntry, CUSTOM_COMPARATOR);

        PerformanceTracker.displayOperationTime(timeStart, "бінарний пошук за значенням в TreeMap");

        if (position >= 0) {
            Map.Entry<Wheat, String> foundEntry = entries.get(position);
            System.out.println("Господарство '" + VALUE_TO_SEARCH_AND_DELETE + "' знайдено. Пшениця: " + foundEntry.getKey());
        } else {
            System.out.println("Господарство '" + VALUE_TO_SEARCH_AND_DELETE + "' відсутнє в TreeMap.");
        }
    }

    /**
     * Визначає найменший і найбільший ключі в TreeMap.
     * TreeMap реалізує SequencedMap (Java 21) і впорядкована за Wheat.compareTo(),
     * тому перший і останній записи - це найменший і найбільший ключі; перебір не потрібен.
     */
    void findMinMaxKeyInTreeMap() {
        if (treeMap.isEmpty()) {
            System.out.println("TreeMap порожня: найменшого й найбільшого ключа немає.");
            return;
        }

        long timeStart = System.nanoTime();

        Wheat minKey = treeMap.firstEntry().getKey();
        Wheat maxKey = treeMap.lastEntry().getKey();

        PerformanceTracker.displayOperationTime(timeStart, "визначення найменшого й найбільшого ключа в TreeMap");

        System.out.println("Найменший ключ: " + minKey + ", найбільший ключ: " + maxKey);
    }

    /**
     * Додає новий запис до TreeMap.
     */
    void addEntryToTreeMap() {
        long timeStart = System.nanoTime();

        treeMap.put(KEY_TO_ADD, VALUE_TO_ADD);

        PerformanceTracker.displayOperationTime(timeStart, "додавання запису до TreeMap");

        System.out.println("Додано новий запис: пшениця='" + KEY_TO_ADD + "', господарство='" + VALUE_TO_ADD + "'");
    }

    /**
     * Видаляє запис з TreeMap за ключем.
     */
    void removeByKeyFromTreeMap() {
        long timeStart = System.nanoTime();

        String removedValue = treeMap.remove(KEY_TO_SEARCH_AND_DELETE);

        PerformanceTracker.displayOperationTime(timeStart, "видалення за ключем з TreeMap");

        if (removedValue != null) {
            System.out.println("Видалено запис з ключем '" + KEY_TO_SEARCH_AND_DELETE + "'. Господарство було: " + removedValue);
        } else {
            System.out.println("Ключ '" + KEY_TO_SEARCH_AND_DELETE + "' не знайдено для видалення.");
        }
    }

    /**
     * Видаляє записи з TreeMap за значенням.
     */
    void removeByValueFromTreeMap() {
        long timeStart = System.nanoTime();

        List<Wheat> keysToRemove = new ArrayList<>();
        for (Map.Entry<Wheat, String> entry : treeMap.entrySet()) {
            if (VALUE_TO_SEARCH_AND_DELETE.equals(entry.getValue())) {
                keysToRemove.add(entry.getKey());
            }
        }

        for (Wheat key : keysToRemove) {
            treeMap.remove(key);
        }

        PerformanceTracker.displayOperationTime(timeStart, "видалення за значенням з TreeMap");

        System.out.println("Видалено " + keysToRemove.size() + " записів з господарством '" + VALUE_TO_SEARCH_AND_DELETE + "'");
    }

    /**
     * Головний метод для запуску програми.
     */
    public static void main(String[] args) {
        // Початкові дані (ключ: Wheat, значення: фермерське господарство).
        // Map.of() створює незмінну Map, тому з неї створюються копії, які можна змінювати.
        Map<Wheat, String> wheats = Map.of(
            new Wheat("Подолянка", LocalDate.parse("2025-09-25")), "Колосок",
            new Wheat("Богдана", LocalDate.parse("2025-10-02")), "Зерно",
            new Wheat("Смуглянка", LocalDate.parse("2025-09-20")), "Агроекологія",
            new Wheat("Подолянка", LocalDate.parse("2025-10-05")), "Степ",
            new Wheat("Кольчуга", LocalDate.parse("2025-09-28")), "Колосок",
            new Wheat("Мирхад", LocalDate.parse("2025-10-10")), "Пшеничне поле",
            new Wheat("Богдана", LocalDate.parse("2025-09-22")), "Лан",
            new Wheat("Шестопалівка", LocalDate.parse("2025-09-30")), "Чорнозем",
            new Wheat("Золотоколоса", LocalDate.parse("2025-10-07")), "Жнива",
            new Wheat("Смуглянка", LocalDate.parse("2025-10-01")), "Хлібодар"
        );

        LinkedHashMap<Wheat, String> linkedHashMap = new LinkedHashMap<>(wheats);
        TreeMap<Wheat, String> treeMap = new TreeMap<>(wheats);

        // Створюємо об'єкт і виконуємо операції
        BasicDataOperationsUsingMap operations = new BasicDataOperationsUsingMap(linkedHashMap, treeMap);
        operations.executeDataOperations();
    }
}
