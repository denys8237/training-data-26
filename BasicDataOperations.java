/**
 * Координатор: точний пошук значення Double та вибірка скінченних значень
 * в інтервалі [lower; upper] включно.
 * Варіант: Double, list/double.data, Vector, TreeSet, PriorityQueue.
 */
public class BasicDataOperations {
    static final String PATH_TO_DATA_FILE = "list/double.data";
    static final String SORTED_FILE_PREFIX = "list/Double.sorted";
    static final String SELECTION_FILE_PREFIX = "list/Double.selection";

    public static void main(String[] args) {
        if (args.length != 3 && args.length != 4) {
            System.err.println("Використання: java BasicDataOperations <значення> <нижня-межа> <верхня-межа> [файл-даних]");
            System.err.println("Приклад: java BasicDataOperations \"-1.14\" \"-1.0\" \"1.0\"");
            System.exit(1);
            return;
        }
        Double valueToSearch;
        Double lower;
        Double upper;
        try {
            valueToSearch = Double.valueOf(args[0]);
            lower = Double.valueOf(args[1]);
            upper = Double.valueOf(args[2]);
            // межі інтервалу мають бути скінченними числами (не NaN і не нескінченність)
            if (!Double.isFinite(lower) || !Double.isFinite(upper)) {
                throw new IllegalArgumentException("Межі інтервалу мають бути скінченними числами");
            }
            if (lower.compareTo(upper) > 0) {
                throw new IllegalArgumentException("Нижня межа перевищує верхню");
            }
        } catch (NumberFormatException exception) {
            System.err.println("Некоректні аргументи: очікується число Double, отримано " + exception.getMessage());
            System.exit(1);
            return;
        } catch (IllegalArgumentException exception) {
            System.err.println("Некоректні аргументи: " + exception.getMessage());
            System.exit(1);
            return;
        }

        String file = args.length == 4 ? args[3] : PATH_TO_DATA_FILE;
        try {
            Double[] values = DataFileHandler.loadArrayFromFile(file);
            System.out.println("Точне значення для пошуку: " + valueToSearch);
            System.out.println("Межі вибірки: lower = " + lower + "; upper = " + upper);
            System.out.println("Завантажено значень: " + values.length);
            System.out.println("LIST");
            new BasicDataOperationsUsingList(valueToSearch, values).executeDataOperations(lower, upper);
            System.out.println("SET");
            new BasicDataOperationsUsingSet(valueToSearch, values).executeDataAnalysis();
            System.out.println("QUEUE");
            new BasicDataOperationsUsingQueue(valueToSearch, values).runDataProcessing();
        } catch (Exception exception) {
            System.err.println("Помилка обробки даних: " + exception.getMessage());
            System.exit(1);
        }
    }
}
