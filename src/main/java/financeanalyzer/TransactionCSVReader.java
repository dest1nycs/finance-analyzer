package financeanalyzer;

import lombok.NonNull;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Читання транзакцій. Абстрактний клас лише зі статичними методами —
 * створити його екземпляр неможливо.
 * Завдання 1.2: читання рядків (джерело) відокремлене від розбору (формат).
 */
public abstract class TransactionCSVReader {

    /** Повний цикл: джерело -> рядки -> транзакції. */
    public static List<Transaction> readTransactions(@NonNull String source) {
        return parseLines(readLines(source));
    }

    /** Частина 1: отримання рядків. Джерело — URL (http/https) або шлях до локального файлу. */
    public static List<String> readLines(@NonNull String source) {
        try {
            if (source.startsWith("http://") || source.startsWith("https://")) {
                try (BufferedReader br = new BufferedReader(new InputStreamReader(
                        URI.create(source).toURL().openStream(), StandardCharsets.UTF_8))) {
                    return br.lines().toList();
                }
            }
            return Files.readAllLines(Path.of(source), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException("Не вдалося прочитати джерело: " + source, e);
        }
    }

    /** Частина 2: розбір рядків CSV у Transaction. Порожні та некоректні рядки (у т.ч. заголовок) пропускаються. */
    public static List<Transaction> parseLines(@NonNull List<String> lines) {
        List<Transaction> result = new ArrayList<>();
        for (String raw : lines) {
            String line = raw.replace("\uFEFF", "").trim(); // прибираємо BOM
            if (line.isEmpty()) {
                continue;
            }
            String[] values = line.split(",", 3); // категорія може містити кому
            if (values.length < 3) {
                continue;
            }
            try {
                double amount = Double.parseDouble(values[1].trim());
                result.add(new Transaction(values[0].trim(), amount, values[2].trim()));
            } catch (NumberFormatException e) {
                // Рядок заголовка "Дата,Сума,Категорія" або сміття — пропускаємо
            }
        }
        return result;
    }
}
