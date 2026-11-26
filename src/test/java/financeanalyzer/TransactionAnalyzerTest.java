package financeanalyzer;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class TransactionAnalyzerTest {

    @Test
    void testCalculateTotalBalance() {
        List<Transaction> list = List.of(
                new Transaction("01-01-2023", 100.0, "Дохід"),
                new Transaction("02-01-2023", -50.0, "Витрата"),
                new Transaction("03-01-2023", 150.0, "Дохід"));
        assertEquals(200.0, TransactionAnalyzer.calculateTotalBalance(list), 0.001,
                "Розрахунок загального балансу неправильний");
    }

    @Test
    void testCountTransactionsByMonth() {
        List<Transaction> list = List.of(
                new Transaction("01-02-2023", 50.0, "Дохід"),
                new Transaction("15-02-2023", -20.0, "Витрата"),
                new Transaction("05-03-2023", 100.0, "Дохід"));
        assertEquals(2, TransactionAnalyzer.countTransactionsByMonth(list, "02-2023"));
        assertEquals(1, TransactionAnalyzer.countTransactionsByMonth(list, "03-2023"));
        assertEquals(0, TransactionAnalyzer.countTransactionsByMonth(list, "04-2023"));
    }

    @Test
    void testFindTopExpensesReturnsTenLargestSorted() {
        List<Transaction> list = new ArrayList<>();
        for (int i = 1; i <= 12; i++) {
            list.add(new Transaction("01-01-2024", -100.0 * i, "Витрата" + i));
        }
        list.add(new Transaction("02-01-2024", 99999.0, "Зарплата")); // дохід не має потрапити

        List<Transaction> top = TransactionAnalyzer.findTopExpenses(list);

        assertEquals(10, top.size());
        assertEquals(-1200.0, top.get(0).getAmount(), 0.001);
        assertEquals(-300.0, top.get(9).getAmount(), 0.001);
        assertTrue(top.stream().allMatch(t -> t.getAmount() < 0));
    }

    @Test
    void testFindExtremeExpensesInPeriod() {
        List<Transaction> list = List.of(
                new Transaction("05-12-2023", -450.0, "Сільпо"),
                new Transaction("14-12-2023", -3200.0, "Оренда квартири"),
                new Transaction("18-12-2023", -200.0, "Кав'ярня"),
                new Transaction("10-12-2023", 8000.0, "Зарплата"),
                new Transaction("05-01-2024", -9000.0, "Поза періодом"));

        ExpenseExtremes e = TransactionAnalyzer.findExtremeExpenses(list, "01-12-2023", "31-12-2023");

        assertEquals("Оренда квартири", e.getLargest().getDescription());
        assertEquals("Кав'ярня", e.getSmallest().getDescription());
        assertNull(TransactionAnalyzer.findExtremeExpenses(list, "01-06-2023", "30-06-2023"));
    }

    @Test
    void testSumExpensesByCategoryAndMonth() {
        List<Transaction> list = List.of(
                new Transaction("05-12-2023", -450.0, "Сільпо"),
                new Transaction("20-12-2023", -550.0, "Сільпо"),
                new Transaction("05-01-2024", -500.0, "Сільпо"),
                new Transaction("07-12-2023", -120.0, "Аптека"),
                new Transaction("10-12-2023", 8000.0, "Зарплата"));

        Map<String, Double> byCategory = TransactionAnalyzer.sumExpensesByCategory(list);
        assertEquals(1500.0, byCategory.get("Сільпо"), 0.001);
        assertEquals(120.0, byCategory.get("Аптека"), 0.001);
        assertFalse(byCategory.containsKey("Зарплата"));
        assertEquals("Сільпо", byCategory.keySet().iterator().next()); // найбільша категорія — першою

        Map<String, Double> byMonth = TransactionAnalyzer.sumExpensesByMonth(list);
        assertEquals(1120.0, byMonth.get("2023-12"), 0.001);
        assertEquals(500.0, byMonth.get("2024-01"), 0.001);
    }
}
