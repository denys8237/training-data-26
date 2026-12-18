Навчальний проєкт з прикладами виконання практичних робіт з дисципліни "Програмування мовою Java":

- [Головна сторінка](https://github.com/chdbc-samples/training-data-26)


# Практична робота №4 «Функціональне програмування в Java»

Варіант 22, Шиян Денис Сергійович, група КІ-26.

Гілка `lesson-4` містить програми практичних робіт №2 і №3 мого варіанта, у яких цикли
та методи `Arrays.sort()`, `Collections.sort()`, `Collections.min()/max()`, `Collections.binarySearch()`
замінено лямбда-виразами, посиланнями на методи і конвеєрами Stream API.

## Варіант програми BasicDataOperations (робота №2)

- Тип: `Double`
- Дані: `list/double.data`
- List: `Vector`
- Set: `TreeSet`
- Queue: `PriorityQueue`
- Точне значення для пошуку: `-1.14`
- Умова вибірки даних: скінченні значення в інтервалі від -1.0 до 1.0 включно
- Параметри вибірки даних: lower = -1.0; upper = 1.0

## Варіант програми BasicDataOperationsUsingMap (робота №3)

```text
Назва record-класу рослини: Wheat (пшениця озима)
Характеристики рослини: сорт (String variety), дата посіву (LocalDate sowingDate)
Сортування: сорт - за спаданням, дата посіву - за спаданням

Map<рослина, фермерське господарство>:
  Wheat{variety='Подолянка', sowingDate=2025-09-25} -> Колосок
  Wheat{variety='Богдана', sowingDate=2025-10-02} -> Зерно
  Wheat{variety='Смуглянка', sowingDate=2025-09-20} -> Агроекологія
  Wheat{variety='Подолянка', sowingDate=2025-10-05} -> Степ
  Wheat{variety='Кольчуга', sowingDate=2025-09-28} -> Колосок
  Wheat{variety='Мирхад', sowingDate=2025-10-10} -> Пшеничне поле
  Wheat{variety='Богдана', sowingDate=2025-09-22} -> Лан
  Wheat{variety='Шестопалівка', sowingDate=2025-09-30} -> Чорнозем
  Wheat{variety='Золотоколоса', sowingDate=2025-10-07} -> Жнива
  Wheat{variety='Смуглянка', sowingDate=2025-10-01} -> Хлібодар

Ключ/значення для додавання: Wheat{variety='Скаген', sowingDate=2025-09-27} -> Зерно
Ключ для пошуку і видалення: Wheat{variety='Богдана', sowingDate=2025-10-02}
Значення для пошуку і видалення: Колосок
Порівняти продуктивність: TreeMap з LinkedHashMap
```

## Що замінено на Stream API

| Файл | Заміна |
|---|---|
| `DataFileHandler.java` | читання: `lines().map().filter().map(Double::valueOf).toArray(Double[]::new)`; запис: `Arrays.stream().map(String::valueOf).collect(Collectors.joining(...))` |
| `BasicDataOperationsUsingList.java` | сортування `sorted()` (масив - `toArray(Double[]::new)`, Vector - `Collectors.toCollection(Vector::new)`); пошук до сортування - `IntStream.range()...findFirst()` (масив) і `takeWhile().count()` (Vector); min/max - `min()/max(Double::compareTo)`; вибірка - `filter()` до сортування, `dropWhile(value -> value < lower).takeWhile(value -> value <= upper)` після |
| `BasicDataOperationsUsingSet.java`, `BasicDataOperationsUsingQueue.java` | `contains()` → `anyMatch()`; `Collections.min/max` → `stream().min/max()`; `Arrays.sort()` → `stream().sorted().toArray(Double[]::new)` |
| `BasicDataOperationsUsingMap.java` | виведення - `entrySet().forEach(...)`; сортування LinkedHashMap - `sorted(Map.Entry.comparingByKey())` + `Collectors.toMap(..., LinkedHashMap::new)`; пошук за значенням - `filter().findFirst()` → `Optional`; min/max ключ - `keySet().stream().min/max(Wheat::compareTo)`; видалення за значенням - `filter().map(Map.Entry::getKey).toList()` + `forEach(linkedHashMap::remove)` |

Без змін залишено: бінарний пошук і min/max на кінцях відсортованих даних, `peek()`/`poll()`,
пошук за ключем, додавання і видалення за ключем, `firstEntry()/lastEntry()` для TreeMap
і відсортованої LinkedHashMap, `BasicDataOperations.java` і `PerformanceTracker.java`.

## Як запустити

```powershell
chcp 65001
[Console]::OutputEncoding = [System.Text.Encoding]::UTF8

javac *.java
java "-Dstdout.encoding=UTF-8" BasicDataOperations "-1.14" "-1.0" "1.0"
java "-Dstdout.encoding=UTF-8" BasicDataOperationsUsingMap
```

Результати першої програми: `list/Double.sorted.list.data`, `list/Double.sorted.set.data`,
`list/Double.sorted.queue.data` (збігаються з роботою №2).

## Логи

- `log-before-bdo.txt`, `log-before-map.txt` - запуск програм робіт №2 і №3 до заміни циклів;
- `log-after-bdo.txt`, `log-after-map.txt` - запуск програм після заміни циклів на Stream API.
