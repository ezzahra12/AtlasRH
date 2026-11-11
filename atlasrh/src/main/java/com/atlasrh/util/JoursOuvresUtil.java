package com.atlasrh.util;

import java.time.DayOfWeek;
import java.time.LocalDate;

public class JoursOuvresUtil {

    private JoursOuvresUtil() {
    }

    public static long calculer(LocalDate debut, LocalDate fin) {
        long nbJours = 0;

        for (LocalDate date = debut; !date.isAfter(fin); date = date.plusDays(1)) {
            if (date.getDayOfWeek() != DayOfWeek.SATURDAY
                    && date.getDayOfWeek() != DayOfWeek.SUNDAY) {
                nbJours++;
            }
        }

        return nbJours;
    }
}
