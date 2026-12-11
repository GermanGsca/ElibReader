package ru.spbgut.ib2514.elibrary.analysis;

import java.util.Comparator;
import java.util.List;

/**
 * Расчёт индекса Хирша по совокупности чисел цитирования публикаций.
 * Индекс Хирша — наибольшее {@code h}, для которого существует {@code h}
 * публикаций, каждая из которых процитирована не менее {@code h} раз.
 */
public final class HirschIndexCalculator {

    private HirschIndexCalculator() {
        throw new UnsupportedOperationException("Класс содержит только статические методы");
    }

    /**
     * Вычисляет индекс Хирша.
     *
     * @param citationCounts числа цитирований публикаций
     * @return индекс Хирша, ноль для пустого набора данных
     */
    public static int calculate(List<Integer> citationCounts) {
        List<Integer> sortedDescending = citationCounts.stream()
                .sorted(Comparator.reverseOrder())
                .toList();
        int hIndex = 0;
        for (int position = 0; position < sortedDescending.size(); position++) {
            if (sortedDescending.get(position) < position + 1) {
                break;
            }
            hIndex = position + 1;
        }
        return hIndex;
    }
}
