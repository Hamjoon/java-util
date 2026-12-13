package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.LocalDate;
import java.time.MonthDay;

/**
 * Tests for {@link OffsetDateTimeConversions#toMonthDay(Object, Converter)}.
 */
public class OffsetDateTimeConversions_toMonthDay_18_STest {

    /**
     * A minimal {@link Converter} instance used for the tests.
     * The default constructor provides a functional converter whose
     * {@code getOptions()} method returns an empty map, satisfying the
     * internal null‑check performed by {@code OffsetDateTimeConversions}.
     */
    private static final Converter CONVERTER = new Converter();

    @Test
    public void testToMonthDay() {
        // 1. Convert from OffsetDateTime – month and day should be extracted.
        OffsetDateTime odt = OffsetDateTime.of(2022, 12, 31, 23, 59, 59, 0, ZoneOffset.ofHours(-5));
        MonthDay expectedFromOdt = MonthDay.of(12, 31);
        MonthDay actualFromOdt = OffsetDateTimeConversions.toMonthDay(odt, CONVERTER);
        assertEquals("OffsetDateTime conversion failed", expectedFromOdt, actualFromOdt);

        // 2. Convert from LocalDate – should produce the same month‑day.
        LocalDate ld = LocalDate.of(2021, 2, 28);
        MonthDay expectedFromLd = MonthDay.of(2, 28);
        MonthDay actualFromLd = OffsetDateTimeConversions.toMonthDay(ld, CONVERTER);
        assertEquals("LocalDate conversion failed", expectedFromLd, actualFromLd);

        // 3. Convert from an existing MonthDay – should return an equal MonthDay (identity not required).
        MonthDay md = MonthDay.of(7, 4);
        MonthDay actualFromMd = OffsetDateTimeConversions.toMonthDay(md, CONVERTER);
        assertEquals("MonthDay conversion failed", md, actualFromMd);

        // 4. Null input should safely return null.
        assertNull("Null input should return null", OffsetDateTimeConversions.toMonthDay(null, CONVERTER));
    }
}
