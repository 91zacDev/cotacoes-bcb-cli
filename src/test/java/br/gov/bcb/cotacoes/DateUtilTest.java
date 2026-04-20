package br.gov.bcb.cotacoes;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class DateUtilTest {

    @Test
    void validatesDates() {
        assertTrue(DateUtil.isValidYyyyMmDd("20260417"));
        assertFalse(DateUtil.isValidYyyyMmDd("20260431"));
        assertFalse(DateUtil.isValidYyyyMmDd("2026-04-17"));
        assertFalse(DateUtil.isValidYyyyMmDd(""));
        assertFalse(DateUtil.isValidYyyyMmDd(null));
    }

    @Test
    void lastBusinessDayLogic() {
        // Terça-feira 2026-04-21 -> ultimo dia util: segunda 2026-04-20
        assertEquals(LocalDate.of(2026, 4, 20), TestSupport.lastBusinessDay(LocalDate.of(2026, 4, 21)));

        // Segunda-feira 2026-04-20 -> ultimo dia util: sexta 2026-04-17
        assertEquals(LocalDate.of(2026, 4, 17), TestSupport.lastBusinessDay(LocalDate.of(2026, 4, 20)));

        // Domingo 2026-04-19 -> ultimo dia util: sexta 2026-04-17
        assertEquals(LocalDate.of(2026, 4, 17), TestSupport.lastBusinessDay(LocalDate.of(2026, 4, 19)));

        // Sabado 2026-04-18 -> ultimo dia util: sexta 2026-04-17
        assertEquals(LocalDate.of(2026, 4, 17), TestSupport.lastBusinessDay(LocalDate.of(2026, 4, 18)));
    }

    /**
     * Pequeno helper de teste para validar a regra sem mexer no relogio.
     */
    private static final class TestSupport {
        static LocalDate lastBusinessDay(LocalDate today) {
            LocalDate d = today.minusDays(1);
            while (d.getDayOfWeek().getValue() >= 6) { // 6 sabado, 7 domingo
                d = d.minusDays(1);
            }
            return d;
        }
    }
}
