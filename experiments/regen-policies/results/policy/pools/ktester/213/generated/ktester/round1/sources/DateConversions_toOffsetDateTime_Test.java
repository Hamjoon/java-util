package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.*;
import java.util.Date;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class DateConversions_toOffsetDateTime_Test {

    /**
     * Shared Converter used by all tests.
     */
    private static Converter converter;

    @BeforeAll
    static void setupBeforeAll() {
        // The Converter now requires a ConverterOptions instance.
        // Using the default options is sufficient for these tests.
//         converter = new Converter(new ConverterOptions());
    }

    @Test
    void toOffsetDateTime_fromInstant_returnsCorrectOffsetDateTime() {
        // GIVEN
        Instant instant = Instant.parse("2023-01-02T03:04:05.123Z");
        OffsetDateTime expected = instant.atZone(ZoneId.of("UTC")).toOffsetDateTime();
        // WHEN
        OffsetDateTime actual = DateConversions.toOffsetDateTime(instant, converter);
        // THEN
        assertEquals(expected, actual, "OffsetDateTime derived from Instant should match expected value");
    }

    @Test
    void toOffsetDateTime_fromDate_returnsCorrectOffsetDateTime() {
        // GIVEN
        Instant instant = Instant.parse("2023-06-15T12:30:45.000Z");
        Date date = Date.from(instant);
        OffsetDateTime expected = instant.atZone(ZoneId.of("UTC")).toOffsetDateTime();
        // WHEN
        OffsetDateTime actual = DateConversions.toOffsetDateTime(date, converter);
        // THEN
        assertEquals(expected, actual, "OffsetDateTime derived from java.util.Date should match expected value");
    }

    @Test
    void toOffsetDateTime_fromLocalDateTime_returnsCorrectOffsetDateTime() {
        // GIVEN
        LocalDateTime ldt = LocalDateTime.of(2022, Month.DECEMBER, 31, 23, 59, 59, 999_000_000);
        OffsetDateTime expected = ldt.atZone(ZoneId.of("UTC")).toOffsetDateTime();
        // WHEN
        OffsetDateTime actual = DateConversions.toOffsetDateTime(ldt, converter);
        // THEN
        assertEquals(expected, actual, "OffsetDateTime derived from LocalDateTime should match expected value");
    }

    @Test
    void toOffsetDateTime_nullFrom_throwsNullPointerException() {
        // GIVEN
        Object nullSource = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> DateConversions.toOffsetDateTime(nullSource, converter), "Calling toOffsetDateTime with a null source object should throw NullPointerException");
    }
}