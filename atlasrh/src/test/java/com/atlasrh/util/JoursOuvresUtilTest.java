package com.atlasrh.util;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class JoursOuvresUtilTest {

    @Test
    public void devraitCompter5JoursPourUneSemaineLundiAVendredi() {
        LocalDate lundi = LocalDate.of(2026, 11, 9);
        LocalDate vendredi = LocalDate.of(2026, 11, 13);

        assertEquals(5, JoursOuvresUtil.calculer(lundi, vendredi));
    }

    @Test
    public void devraitCompter0JourPourUnWeekEnd() {
        LocalDate samedi = LocalDate.of(2026, 11, 14);
        LocalDate dimanche = LocalDate.of(2026, 11, 15);

        assertEquals(0, JoursOuvresUtil.calculer(samedi, dimanche));
    }

    @Test
    public void devraitCompter2JoursDuVendrediAuLundi() {
        LocalDate vendredi = LocalDate.of(2026, 11, 13);
        LocalDate lundi = LocalDate.of(2026, 11, 16);

        assertEquals(2, JoursOuvresUtil.calculer(vendredi, lundi));
    }

    @Test
    public void devraitCompter1JourPourUnSeulJourOuvre() {
        LocalDate mercredi = LocalDate.of(2026, 11, 11);

        assertEquals(1, JoursOuvresUtil.calculer(mercredi, mercredi));
    }
}
