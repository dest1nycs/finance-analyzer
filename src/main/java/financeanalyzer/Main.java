package financeanalyzer;

import java.util.List;

public class Main {
    private static final String DEFAULT_SOURCE = "https://informer.com.ua/dut/java/pr2.csv";

    public static void main(String[] args) {
        String source = args.length > 0 ? args[0] : DEFAULT_SOURCE;

        List<Transaction> transactions = TransactionCSVReader.readTransactions(source);
        System.out.println("Прочитано транзакцій: " + transactions.size());
        transactions.forEach(System.out::println);
        System.out.println();

        TransactionReportGenerator.printBalanceReport(TransactionAnalyzer.calculateTotalBalance(transactions));

        String monthYear = "01-2024";
        TransactionReportGenerator.printTransactionsCountByMonth(monthYear,
                TransactionAnalyzer.countTransactionsByMonth(transactions, monthYear));
        System.out.println();

        TransactionReportGenerator.printTopExpensesReport(TransactionAnalyzer.findTopExpenses(transactions));
        System.out.println();

        String from = "01-12-2023";
        String to = "31-12-2023";
        TransactionReportGenerator.printExtremeExpensesReport(from, to,
                TransactionAnalyzer.findExtremeExpenses(transactions, from, to));
        System.out.println();

        TransactionReportGenerator.printBarChart("Витрати по категоріях",
                TransactionAnalyzer.sumExpensesByCategory(transactions), 1000);
        System.out.println();
        TransactionReportGenerator.printBarChart("Витрати по місяцях (рік-місяць)",
                TransactionAnalyzer.sumExpensesByMonth(transactions), 1000);
    }
}
