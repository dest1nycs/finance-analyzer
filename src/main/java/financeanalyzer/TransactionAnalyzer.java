package financeanalyzer;

import lombok.NonNull;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.Function;
import java.util.stream.Collectors;

/** Аналіз транзакцій. Абстрактний клас зі статичними методами. */
public abstract class TransactionAnalyzer {

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd-MM-yyyy");
    private static final DateTimeFormatter MONTH_YEAR_FORMAT = DateTimeFormatter.ofPattern("MM-yyyy");
    private static final DateTimeFormatter SORTABLE_MONTH_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM");

    private static LocalDate parseDate(Transaction t) {
        return LocalDate.parse(t.getDate(), DATE_FORMAT);
    }

    /** Задача 2: загальний баланс. */
    public static double calculateTotalBalance(@NonNull List<Transaction> transactions) {
        double balance = 0;
        for (Transaction t : transactions) {
            balance += t.getAmount();
        }
        return balance;
    }

    /** Задача 3: кількість транзакцій за місяць у форматі "MM-yyyy". */
    public static int countTransactionsByMonth(@NonNull List<Transaction> transactions, @NonNull String monthYear) {
        int count = 0;
        for (Transaction t : transactions) {
            if (parseDate(t).format(MONTH_YEAR_FORMAT).equals(monthYear)) {
                count++;
            }
        }
        return count;
    }

    /** Задача 5: 10 найбільших витрат (від найбільшої). */
    public static List<Transaction> findTopExpenses(@NonNull List<Transaction> transactions) {
        return findTopExpenses(transactions, 10);
    }

    public static List<Transaction> findTopExpenses(@NonNull List<Transaction> transactions, int limit) {
        return transactions.stream()
                .filter(t -> t.getAmount() < 0)
                .sorted(Comparator.comparingDouble(Transaction::getAmount)) // найбільша за модулем — першою
                .limit(limit)
                .collect(Collectors.toList());
    }

    /**
     * Самостійна: найбільша і найменша витрата за період (обидві межі включно).
     * @param from початок періоду, dd-MM-yyyy
     * @param to   кінець періоду, dd-MM-yyyy
     * @return екстремуми або null, якщо за період витрат немає
     */
    public static ExpenseExtremes findExtremeExpenses(@NonNull List<Transaction> transactions,
                                                      @NonNull String from, @NonNull String to) {
        LocalDate start = LocalDate.parse(from, DATE_FORMAT);
        LocalDate end = LocalDate.parse(to, DATE_FORMAT);

        List<Transaction> expenses = transactions.stream()
                .filter(t -> t.getAmount() < 0)
                .filter(t -> {
                    LocalDate d = parseDate(t);
                    return !d.isBefore(start) && !d.isAfter(end);
                })
                .toList();
        if (expenses.isEmpty()) {
            return null;
        }
        Transaction largest = expenses.stream().min(Comparator.comparingDouble(Transaction::getAmount)).get();
        Transaction smallest = expenses.stream().max(Comparator.comparingDouble(Transaction::getAmount)).get();
        return new ExpenseExtremes(largest, smallest);
    }

    /** Самостійна: сума витрат по категоріях (додатні числа), за спаданням. */
    public static Map<String, Double> sumExpensesByCategory(@NonNull List<Transaction> transactions) {
        Map<String, Double> sums = transactions.stream()
                .filter(t -> t.getAmount() < 0)
                .collect(Collectors.groupingBy(Transaction::getDescription,
                        Collectors.summingDouble(t -> -t.getAmount())));
        return sums.entrySet().stream()
                .sorted(Map.Entry.<String, Double>comparingByValue().reversed())
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue,
                        (a, b) -> a, java.util.LinkedHashMap::new));
    }

    /** Самостійна: сума витрат по місяцях. Ключ "yyyy-MM" — щоб місяці йшли в хронологічному порядку. */
    public static Map<String, Double> sumExpensesByMonth(@NonNull List<Transaction> transactions) {
        return transactions.stream()
                .filter(t -> t.getAmount() < 0)
                .collect(Collectors.groupingBy(
                        t -> parseDate(t).format(SORTABLE_MONTH_FORMAT),
                        TreeMap::new,
                        Collectors.summingDouble(t -> -t.getAmount())));
    }
}
