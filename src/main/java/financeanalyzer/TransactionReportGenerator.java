package financeanalyzer;

import lombok.NonNull;

import java.util.List;
import java.util.Map;

/** Виведення звітів. Абстрактний клас зі статичними методами. */
public abstract class TransactionReportGenerator {

    public static void printBalanceReport(double totalBalance) {
        System.out.println("Загальний баланс: " + totalBalance);
    }

    public static void printTransactionsCountByMonth(String monthYear, int count) {
        System.out.println("Кількість транзакцій за " + monthYear + ": " + count);
    }

    public static void printTopExpensesReport(@NonNull List<Transaction> topExpenses) {
        System.out.println("10 найбільших витрат:");
        for (Transaction expense : topExpenses) {
            System.out.println(expense.getDescription() + ": " + expense.getAmount());
        }
    }

    public static void printExtremeExpensesReport(String from, String to, ExpenseExtremes extremes) {
        System.out.println("Витрати за період " + from + " — " + to + ":");
        if (extremes == null) {
            System.out.println("  витрат за цей період немає");
            return;
        }
        Transaction max = extremes.getLargest();
        Transaction min = extremes.getSmallest();
        System.out.println("  Найбільша: " + max.getDescription() + " (" + max.getDate() + "): " + max.getAmount());
        System.out.println("  Найменша:  " + min.getDescription() + " (" + min.getDate() + "): " + min.getAmount());
    }

    /**
     * Текстова діаграма: один символ '*' = unit грошей (напр. 1000 грн).
     * Ненульова сума завжди отримує хоча б один символ.
     */
    public static void printBarChart(String title, @NonNull Map<String, Double> data, double unit) {
        System.out.println(title + " (1 * = " + (long) unit + " грн):");
        int labelWidth = data.keySet().stream().mapToInt(String::length).max().orElse(0);
        for (Map.Entry<String, Double> e : data.entrySet()) {
            long stars = Math.round(e.getValue() / unit);
            if (stars == 0 && e.getValue() > 0) {
                stars = 1;
            }
            System.out.printf("%-" + labelWidth + "s | %s %.0f%n",
                    e.getKey(), "*".repeat((int) stars), e.getValue());
        }
    }
}
