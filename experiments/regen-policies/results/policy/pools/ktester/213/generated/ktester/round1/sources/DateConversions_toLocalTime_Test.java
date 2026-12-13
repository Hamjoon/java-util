package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.*;
import java.util.Date;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import java.time.format.DateTimeParseException;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DateConversions_toLocalTime_Test {

    /**
     * Converter used for all tests – created once for the whole test run.
     */
    private static Converter converter;

    /**
     * The ZoneId that the Converter will use – we pick UTC to make expectations deterministic.
     */
    private static final ZoneId TEST_ZONE = ZoneId.of("UTC");

    @BeforeAll
    static void setupBeforeAll() {
        // Mock a ConverterOptions that returns the desired ZoneId (UTC).
        ConverterOptions mockOptions = mock(ConverterOptions.class);
        when(mockOptions.getZoneId()).thenReturn(TEST_ZONE);
        // Build the Converter with the mocked options.
        converter = new Converter(mockOptions);
    }

    /**
     * Verify that a {@link java.util.Date} (epoch millisecond) is correctly converted to a {@link LocalTime}
     * using the UTC zone.
     */
    @Test
    void toLocalTime_fromDate_epochZero() {
        // GIVEN
        // 1970‑01‑01T00:00:00Z
        Date epochDate = new Date(0L);
        Instant expectedInstant = Instant.ofEpochMilli(0L);
        LocalTime expected = LocalDateTime.ofInstant(expectedInstant, TEST_ZONE).toLocalTime();
        // WHEN
        LocalTime actual = DateConversions.toLocalTime(epochDate, converter);
        // THEN
        assertEquals(expected, actual, "LocalTime derived from epoch Date should match expected UTC time");
    }

    /**
     * Verify that a {@link java.sql.Timestamp} is correctly converted to a {@link LocalTime}.
     */
    @Test
    void toLocalTime_fromTimestamp() {
        // GIVEN
        // 2023‑03‑15T12:45:30.123Z  (UTC)
        long epochMilli = Instant.parse("2023-03-15T12:45:30.123Z").toEpochMilli();
        java.sql.Timestamp ts = new java.sql.Timestamp(epochMilli);
        Instant expectedInstant = ts.toInstant();
        LocalTime expected = LocalDateTime.ofInstant(expectedInstant, TEST_ZONE).toLocalTime();
        // WHEN
        LocalTime actual = DateConversions.toLocalTime(ts, converter);
        // THEN
        assertEquals(expected, actual, "LocalTime derived from Timestamp should match expected UTC time");
    }

    /**
     * Verify that a numeric epoch millisecond value (Long) is correctly converted.
     */
    @Test
    void toLocalTime_fromLongEpochMilli() {
        // GIVEN
        long epochMilli = Instant.parse("2021-07-01T08:15:45.000Z").toEpochMilli();
        Long source = Long.valueOf(epochMilli);
        Instant expectedInstant = Instant.ofEpochMilli(epochMilli);
        LocalTime expected = LocalDateTime.ofInstant(expectedInstant, TEST_ZONE).toLocalTime();
        // WHEN
        LocalTime actual = DateConversions.toLocalTime(source, converter);
        // THEN
        assertEquals(expected, actual, "LocalTime derived from epoch milliseconds should match expected UTC time");
    }

    /**
     * Verify that an ISO‑8601 date‑time {@link String} is correctly converted.
     */
    @Test
    void toLocalTime_fromIsoString() {
        // GIVEN
        // UTC
        String iso = "2022-11-05T23:59:59.999Z";
        Instant expectedInstant = Instant.parse(iso);
        LocalTime expected = LocalDateTime.ofInstant(expectedInstant, TEST_ZONE).toLocalTime();
        // WHEN
        LocalTime actual = DateConversions.toLocalTime(iso, converter);
        // THEN
        assertEquals(expected, actual, "LocalTime derived from ISO‑8601 string should match expected UTC time");
    }

    /**
     * {@code from} argument is {@code null}. The implementation ultimately calls
     * {@code toInstant(null, converter)} which should throw {@link NullPointerException}.
     */
    @Test
    void testToLocalTime_NullFrom() {
        // GIVEN
        Object nullFrom = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> DateConversions.toLocalTime(nullFrom, converter), "Passing a null source object should result in NullPointerException");
    }

    /**
     * {@code converter} argument is {@code null}. The method tries to call
     * {@code converter.getOptions()} and therefore throws {@link NullPointerException}.
     */
    @Test
    void testToLocalTime_NullConverter() {
        // GIVEN
        String validSource = "2023-01-01T12:34:56Z";
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> DateConversions.toLocalTime(validSource, null), "When the Converter argument is null, a NullPointerException should be thrown");
    }

    /**
     * Converter returns {@code null} for {@code getOptions()}. Accessing
     * {@code options.getZoneId()} therefore triggers a {@link NullPointerException}.
     */
    @Test
    void testToLocalTime_NullOptions() {
        // GIVEN
        // Mock a Converter that returns null options
        Converter mockConverter = mock(Converter.class);
        when(mockConverter.getOptions()).thenReturn(null);
        String validSource = "2023-01-01T12:34:56Z";
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> DateConversions.toLocalTime(validSource, mockConverter), "If converter.getOptions() returns null, a NullPointerException should be thrown");
    }

    /**
     * ConverterOptions returns {@code null} {@link ZoneId}. The call to
     * {@code LocalDateTime.ofInstant(..., null)} results in a {@link NullPointerException}.
     */
    @Test
    void testToLocalTime_NullZoneId() {
        // GIVEN
        // Mock ConverterOptions with a null ZoneId
        ConverterOptions mockOptions = mock(ConverterOptions.class);
        when(mockOptions.getZoneId()).thenReturn(null);
        // Mock Converter to return the above options
        Converter mockConverter = mock(Converter.class);
        when(mockConverter.getOptions()).thenReturn(mockOptions);
        String validSource = "2023-01-01T12:34:56Z";
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> DateConversions.toLocalTime(validSource, mockConverter), "When the Options object returns a null ZoneId, a NullPointerException should be thrown");
    }

    /**
     * Source string cannot be parsed as an {@link Instant}. The underlying
     * {@code toInstant} method throws {@link DateTimeParseException},
     * which propagates out of {@code toLocalTime}.
     */
    @Test
    void testToLocalTime_InvalidFromType() {
        // GIVEN
        String invalidString = "not-a-valid-instant";
        // WHEN / THEN
        assertThrows(DateTimeParseException.class, () -> DateConversions.toLocalTime(invalidString, converter), "Providing a non‑parseable string should cause DateTimeParseException");
    }
}
