package br.gov.bcb.cotacoes;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

final class DateUtil {
    private static final DateTimeFormatter BASIC = DateTimeFormatter.BASIC_ISO_DATE; // yyyyMMdd

    private DateUtil() {}

    static String todayYyyyMmDd() {
        return LocalDate.now().format(BASIC);
    }

    static String lastBusinessDayYyyyMmDd() {
        LocalDate d = LocalDate.now().minusDays(1);
        while (d.getDayOfWeek() == DayOfWeek.SATURDAY || d.getDayOfWeek() == DayOfWeek.SUNDAY) {
            d = d.minusDays(1);
        }
        return d.format(BASIC);
    }

    static boolean isValidYyyyMmDd(String value) {
        if (value == null || value.length() != 8) return false;
        try {
            LocalDate.parse(value, BASIC);
            return true;
        } catch (DateTimeParseException e) {
            return false;
        }
    }
}
