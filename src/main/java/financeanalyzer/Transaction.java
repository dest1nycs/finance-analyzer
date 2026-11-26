package financeanalyzer;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * Модель однієї банківської транзакції.
 * Геттери, сеттери, конструктор і toString генерує Lombok.
 */
@Getter
@Setter
@AllArgsConstructor
@ToString
public class Transaction {
    /** Дата у форматі dd-MM-yyyy. */
    private String date;
    /** Сума: від'ємна — витрата, додатна — дохід. */
    private double amount;
    /** Категорія (опис) транзакції. */
    private String description;
}
