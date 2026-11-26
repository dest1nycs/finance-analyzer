# Фінансовий аналізатор (практична робота 2)

Maven + Java 21 + Lombok + JUnit 5.

    mvn test
    mvn compile exec:java                     # читає CSV з URL за замовчуванням
    mvn compile exec:java -Dexec.args="data.csv"   # або локальний файл
