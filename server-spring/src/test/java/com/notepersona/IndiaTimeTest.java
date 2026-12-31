package com.notepersona;

import com.notepersona.config.IndiaTime;
import com.notepersona.enums.SolvedDay;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

import static org.assertj.core.api.Assertions.assertThat;

/** Tests that a problem belongs to the correct Indian day, also close to midnight. */
class IndiaTimeTest {

    // 11:59 PM and 12:01 AM in India are 18:29 and 18:31 in UTC
    private static final Instant BEFORE_MIDNIGHT = Instant.parse("2026-12-30T18:29:00Z");
    private static final Instant AFTER_MIDNIGHT = Instant.parse("2026-12-30T18:31:00Z");
    private static final LocalDate DEC_31 = LocalDate.of(2026, 12, 31);

    @Test
    void aNewDayStartsAtMidnightInIndia() {
        assertThat(IndiaTime.toDay(BEFORE_MIDNIGHT)).isEqualTo(LocalDate.of(2026, 12, 30));
        assertThat(IndiaTime.toDay(AFTER_MIDNIGHT)).isEqualTo(DEC_31);
        assertThat(IndiaTime.startOf(DEC_31)).isEqualTo(Instant.parse("2026-12-30T18:30:00Z"));
    }

    @Test
    void aProblemIsFromTodayYesterdayOrEarlier() {
        Instant oneDayBefore = BEFORE_MIDNIGHT.minus(1, ChronoUnit.DAYS);

        assertThat(SolvedDay.of(AFTER_MIDNIGHT, DEC_31)).isEqualTo(SolvedDay.TODAY);
        assertThat(SolvedDay.of(BEFORE_MIDNIGHT, DEC_31)).isEqualTo(SolvedDay.YESTERDAY);
        assertThat(SolvedDay.of(oneDayBefore, DEC_31)).isEqualTo(SolvedDay.EARLIER);
    }
}
