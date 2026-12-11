package ru.spbgut.ib2514.elibrary.analysis;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Тесты расчёта индекса Хирша.
 */
class HirschIndexCalculatorTest {

    @Test
    @DisplayName("Пустой список публикаций даёт индекс 0")
    void shouldReturnZeroForEmptyList() {
        assertEquals(0, HirschIndexCalculator.calculate(List.of()));
    }

    @Test
    @DisplayName("Публикации без цитирований дают индекс 0")
    void shouldReturnZeroWhenNoCitations() {
        assertEquals(0, HirschIndexCalculator.calculate(List.of(0, 0, 0)));
    }

    @Test
    @DisplayName("Единственная цитируемая публикация даёт индекс 1")
    void shouldReturnOneForSingleCitedPublication() {
        assertEquals(1, HirschIndexCalculator.calculate(List.of(1)));
    }

    @Test
    @DisplayName("Индекс считается по числу публикаций с цитированиями не ниже номера")
    void shouldCalculateIndexForMixedCitations() {
        assertEquals(2, HirschIndexCalculator.calculate(List.of(5, 3, 0, 0)));
    }

    @Test
    @DisplayName("Порядок исходных значений не влияет на результат")
    void shouldNotDependOnInputOrder() {
        List<Integer> ascending = List.of(1, 2, 3, 4);
        List<Integer> descending = List.of(4, 3, 2, 1);
        assertEquals(HirschIndexCalculator.calculate(ascending),
                HirschIndexCalculator.calculate(descending));
        assertEquals(2, HirschIndexCalculator.calculate(ascending));
    }

    @Test
    @DisplayName("Равные цитирования дают индекс по количеству публикаций")
    void shouldCalculateIndexForEqualCitations() {
        assertEquals(3, HirschIndexCalculator.calculate(List.of(10, 10, 10)));
    }

    @Test
    @DisplayName("Большое число публикаций обрабатывается корректно")
    void shouldCalculateIndexForLargeValues() {
        assertEquals(4, HirschIndexCalculator.calculate(List.of(100, 50, 20, 4, 3, 2, 1)));
    }
}
