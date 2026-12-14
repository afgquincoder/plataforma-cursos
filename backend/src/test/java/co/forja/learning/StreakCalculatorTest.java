package co.forja.learning;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;

class StreakCalculatorTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 12, 14);

    @Test
    void sinActividadNoHayRacha() {
        var streak = StreakCalculator.calculate(List.of(), TODAY);
        assertThat(streak.current()).isZero();
        assertThat(streak.longest()).isZero();
        assertThat(streak.activeToday()).isFalse();
    }

    @Test
    void cuentaDiasSeguidosHastaHoy() {
        var streak = StreakCalculator.calculate(List.of(TODAY.minusDays(2), TODAY.minusDays(1), TODAY), TODAY);
        assertThat(streak.current()).isEqualTo(3);
        assertThat(streak.activeToday()).isTrue();
    }

    @Test
    void laRachaSigueVivaSiPracticoAyer() {
        var streak = StreakCalculator.calculate(List.of(TODAY.minusDays(2), TODAY.minusDays(1)), TODAY);
        assertThat(streak.current()).isEqualTo(2);
        assertThat(streak.activeToday()).isFalse();
    }

    @Test
    void laRachaSeRompeSiFalteUnDia() {
        var streak = StreakCalculator.calculate(List.of(TODAY.minusDays(5), TODAY.minusDays(4), TODAY.minusDays(3), TODAY.minusDays(2)), TODAY);
        assertThat(streak.current()).isZero();
        assertThat(streak.longest()).isEqualTo(4);
    }
}
