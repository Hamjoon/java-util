package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import java.time.*;
import java.util.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.format.DateTimeParseException;
import java.sql.Timestamp;

@ExtendWith(MockitoExtension.class)
class NumberConversions_toLocalDateTime_Test {

    /**
     * The Converter instance used for all tests.
     */
    private static Converter converter;

    /**
     * Mocked Converter used for tests that verify argument validation (null converter, etc.).
     */
    @Mock
    private Converter mockConverter;

    @BeforeAll
    static void setupBeforeAll() {
        // Initialise a Converter with its default configuration.
        // The Converter now requires a ConverterOptions instance.
//         converter = new Converter(new ConverterOptions());
    }

    @AfterAll
    static void teardownAfterAll() {
        // Release the static converter reference.
        converter = null;
    }

    /**
     * Verify that a {@link ZonedDateTime} is correctly converted to a {@link LocalDateTime}.
     */
    @Test
    void toLocalDateTime_fromZonedDateTime() {
        ZonedDateTime zdt = ZonedDateTime.of(2023, 5, 10, 12, 30, 45, 123_456_789, ZoneId.of("Europe/Paris"));
        LocalDateTime expected = zdt.toLocalDateTime();
        LocalDateTime result = NumberConversions.toLocalDateTime(zdt, converter);
        assertEquals(expected, result, "Conversion from ZonedDateTime should preserve the local date‑time component");
    }

    /**
     * Verify that an {@link Instant} is converted using the system default time‑zone.
     */
    @Test
    void toLocalDateTime_fromInstant() {
        Instant instant = Instant.parse("2022-01-15T08:15:30.000Z");
        // The conversion uses the system default zone; capture the expected value accordingly.
        LocalDateTime expected = LocalDateTime.ofInstant(instant, ZoneId.systemDefault());
        LocalDateTime result = NumberConversions.toLocalDateTime(instant, converter);
        assertEquals(expected, result, "Conversion from Instant should respect the system default zone");
    }

    /**
     * Verify that a {@link java.util.Date} is converted correctly.
     */
    @Test
    void toLocalDateTime_fromDate() {
        // Use a fixed epoch millisecond value to make the test deterministic.
        // 2022‑01‑15T08:00:00Z
        Date date = new Date(1_640_995_200_000L);
        LocalDateTime expected = LocalDateTime.ofInstant(date.toInstant(), ZoneId.systemDefault());
        LocalDateTime result = NumberConversions.toLocalDateTime(date, converter);
        assertEquals(expected, result, "Conversion from java.util.Date should produce the correct LocalDateTime");
    }

    /**
     * Verify that a {@link Calendar} instance is converted correctly.
     */
    @Test
    void toLocalDateTime_fromCalendar() {
        Calendar calendar = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        // 2022‑01‑15T08:00:00Z
        calendar.setTimeInMillis(1_640_995_200_000L);
        LocalDateTime expected = LocalDateTime.ofInstant(calendar.toInstant(), ZoneId.systemDefault());
        LocalDateTime result = NumberConversions.toLocalDateTime(calendar, converter);
        assertEquals(expected, result, "Conversion from Calendar should produce the correct LocalDateTime");
    }

    /**
     * Verify that a {@link java.sql.Timestamp} is converted correctly.
     */
    @Test
    void toLocalDateTime_fromTimestamp() {
        Timestamp ts = Timestamp.valueOf("2022-01-15 08:15:30.123456789");
        LocalDateTime expected = ts.toLocalDateTime();
        LocalDateTime result = NumberConversions.toLocalDateTime(ts, converter);
        assertEquals(expected, result, "Conversion from Timestamp should preserve the exact LocalDateTime");
    }

    /**
     * Verify that passing {@code null} returns {@code null}.
     */
    @Test
    void toLocalDateTime_fromNull() {
        assertNull(NumberConversions.toLocalDateTime(null, converter), "Conversion of null should return null");
    }

    /**
     * Verify that a {@link LocalDateTime} value is returned unchanged.
     */
    @Test
    void toLocalDateTime_fromLocalDateTime() {
        LocalDateTime ldt = LocalDateTime.of(2023, Month.DECEMBER, 31, 23, 59, 59);
        LocalDateTime result = NumberConversions.toLocalDateTime(ldt, converter);
        assertEquals(ldt, result, "Conversion from LocalDateTime should return the same instance");
    }

    @Test
    void toLocalDateTime_fromOffsetDateTime() {
        OffsetDateTime odt = OffsetDateTime.of(2021, 7, 4, 9, 15, 0, 0, ZoneOffset.ofHours(-5));
        LocalDateTime expected = odt.toLocalDateTime();
        LocalDateTime result = NumberConversions.toLocalDateTime(odt, converter);
        assertEquals(expected, result, "An OffsetDateTime should be converted to its LocalDateTime part, ignoring the offset.");
    }

    @Test
    void toLocalDateTime_fromEpochMillisLong() {
        // 2021-07-01T00:00:00Z
        long epochMillis = 1_625_097_600_000L;
        LocalDateTime expected = LocalDateTime.ofInstant(Instant.ofEpochMilli(epochMillis), ZoneId.systemDefault());
        LocalDateTime result = NumberConversions.toLocalDateTime(epochMillis, converter);
        assertEquals(expected, result, "A Long representing epoch milliseconds should be interpreted in the default zone.");
    }

    @Test
    void toLocalDateTime_nullInput() {
        assertThrows(NullPointerException.class, () -> NumberConversions.toLocalDateTime(null, mockConverter), "Passing null as the source object should result in a NullPointerException.");
    }

    @Test
    void toLocalDateTime_invalidType() {
        assertThrows(IllegalArgumentException.class, () -> NumberConversions.toLocalDateTime(Boolean.TRUE, mockConverter), "A type that cannot be converted to a date/time should cause IllegalArgumentException.");
    }

    @Test
    void toLocalDateTime_nullConverter() {
        LocalDateTime ldt = LocalDateTime.of(2023, 5, 17, 14, 30);
        assertThrows(NullPointerException.class, () -> NumberConversions.toLocalDateTime(ldt, null), "When the Converter argument is null the method should throw NullPointerException.");
    }

    @Test
    void toLocalDateTime_outOfRangeEpochMillis() {
        assertThrows(DateTimeException.class, () -> NumberConversions.toLocalDateTime(Long.MAX_VALUE, mockConverter), "A Long epoch millis that exceeds the supported range should cause DateTimeException.");
    }

    @Test
    void toLocalDateTime_unparsableString() {
        assertThrows(DateTimeParseException.class, () -> NumberConversions.toLocalDateTime("not-a-date-time", mockConverter), "A non‑parsable String should result in DateTimeParseException.");
    }

    @Test
    void toLocalDateTime_unsupportedNumberType() {
        assertThrows(IllegalArgumentException.class, () -> NumberConversions.toLocalDateTime(3.14159, mockConverter), "A numeric type that is not a supported epoch representation should trigger IllegalArgumentException.");
    }
}