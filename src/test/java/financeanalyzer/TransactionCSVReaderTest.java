package financeanalyzer;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TransactionCSVReaderTest {

    @Test
    void shouldParseLinesAndSkipHeaderAndBlank() {
        List<String> lines = List.of(
                "Дата,Сума,Категорія",
                "05-12-2023,-450,Сільпо",
                "",
                "10-12-2023,8000,Зарплата",
                "сміття без коми");

        List<Transaction> result = TransactionCSVReader.parseLines(lines);

        assertEquals(2, result.size());
        Transaction first = result.get(0);
        assertEquals("05-12-2023", first.getDate());
        assertEquals(-450.0, first.getAmount(), 0.001);
        assertEquals("Сільпо", first.getDescription());
        assertEquals(8000.0, result.get(1).getAmount(), 0.001);
    }

    @Test
    void shouldReadFromLocalFile(@TempDir Path dir) throws IOException {
        Path file = dir.resolve("t.csv");
        Files.writeString(file, "Дата,Сума,Категорія\n07-12-2023,-120,Аптека\n");

        List<Transaction> result = TransactionCSVReader.readTransactions(file.toString());

        assertEquals(1, result.size());
        assertEquals("Аптека", result.get(0).getDescription());
    }
}
