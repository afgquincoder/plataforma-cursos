package co.forja.learning;

import java.time.LocalDate;
import java.util.List;
import java.util.NavigableSet;
import java.util.TreeSet;

/**
 * Calcula rachas a partir de los días con actividad.
 * La racha actual sigue viva si hubo actividad hoy o ayer (todavía puedes salvarla hoy).
 */
public final class StreakCalculator {

    public record Streak(int current, int longest, boolean activeToday) {
    }

    private StreakCalculator() {
    }

    public static Streak calculate(List<LocalDate> days, LocalDate today) {
        NavigableSet<LocalDate> set = new TreeSet<>(days);
        boolean activeToday = set.contains(today);

        int current = 0;
        LocalDate cursor = activeToday ? today : today.minusDays(1);
        while (set.contains(cursor)) {
            current++;
            cursor = cursor.minusDays(1);
        }

        int longest = 0;
        int run = 0;
        LocalDate previous = null;
        for (LocalDate day : set) {
            run = (previous != null && previous.plusDays(1).equals(day)) ? run + 1 : 1;
            longest = Math.max(longest, run);
            previous = day;
        }
        return new Streak(current, longest, activeToday);
    }
}
