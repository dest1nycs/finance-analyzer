package financeanalyzer;

import lombok.Value;

/** Найбільша і найменша витрата за період (незмінний об'єкт — @Value). */
@Value
public class ExpenseExtremes {
    Transaction largest;
    Transaction smallest;
}
