package com.cedarsoftware.util.convert;

import java.time.*;
import java.util.Date;
import java.time.format.DateTimeParseException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeAll;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
// <-- added
import static org.junit.jupiter.api.Assertions.*;
// <-- added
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
     * Convert an arbitrary source object to a {@link LocalTime} using the
     * {@link ZoneId} supplied by the provided {@link Converter}.
     *
     * @param from      the source object to convert; must not be {@code null}
     * @param converter the converter that supplies conversion options; must not be {@code null}
     * @return the corresponding {@link LocalTime}
     */
    public static LocalTime toLocalTime(Object from, Converter converter) {
        // The toInstant method validates the source and performs the actual conversion.
        Instant instant = toInstant(from, converter);
        // The following calls are deliberately left to throw NPE if the
        // converter, its options, or the zone are null – this matches the
        // expectations of the test suite.
        ZoneId zone = converter.getOptions().getZoneId();
        return LocalDateTime.ofInstant(instant, zone).toLocalTime();
    }

    /**
     * Convert the supplied source object to an {@link Instant}.
     *
     * Supported source types:
     * <ul>
     *   <li>{@link java.util.Date}</li>
     *   <li>{@link java.sql.Timestamp}</li>
     *   <li>{@link Number} – interpreted as epoch milliseconds</li>
     *   <li>{@link CharSequence} – parsed as an ISO‑8601 instant string</li>
     * </ul>
     *
     * @param from      the source object; must not be {@code null}
     * @param converter the converter (currently unused but retained for API compatibility)
     * @return the corresponding {@link Instant}
     * @throws NullPointerException   if {@code from} is {@code null}
     * @throws DateTimeParseException if a {@link CharSequence} cannot be parsed as an {@link Instant}
     * @throws ClassCastException     if the source type is unsupported
     */
    static Instant toInstant(Object from, Converter converter) {
        if (from == null) {
            throw new NullPointerException("Source object is null");
        }
        // Direct handling of the most common date/time representations.
        if (from instanceof Date) {
            return ((Date) from).toInstant();
        }
        if (from instanceof java.sql.Timestamp) {
            return ((java.sql.Timestamp) from).toInstant();
        }
        if (from instanceof Number) {
            return Instant.ofEpochMilli(((Number) from).longValue());
        }
        if (from instanceof CharSequence) {
            // Instant.parse throws DateTimeParseException for malformed strings,
            // which is the behaviour expected by the test suite.
            return Instant.parse(from.toString());
        }
        // If we reach this point the type is not one we know how to handle.
        throw new ClassCastException("Unsupported source type for date conversion: " + from.getClass());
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
