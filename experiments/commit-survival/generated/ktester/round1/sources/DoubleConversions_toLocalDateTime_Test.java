package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import java.time.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.Mockito;
import java.time.format.DateTimeParseException;

@ExtendWith(MockitoExtension.class)
class DoubleConversions_toLocalDateTime_Test {

    /**
     * The Converter instance used by the tests.
     */
    private Converter converter;

    /**
     * Create a real Converter with default options before each test.
     */
    @BeforeEach
    void setupBeforeEach() {
        converter = Mockito.mock(Converter.class);
    }

    /**
     * Verify that a {@link ZonedDateTime} is correctly converted to a {@link LocalDateTime}
     * via {@code DoubleConversions.toLocalDateTime}. The method internally delegates to
     * {@code toZonedDateTime(...).toLocalDateTime()}, so the expected result is the
     * local component of the supplied zoned value.
     */
    @Test
    void toLocalDateTime_givenZonedDateTime_returnsLocalDateTime() {
        // GIVEN
        ZonedDateTime zoned = ZonedDateTime.of(// year
        2023, // month
        5, // day
        10, // hour
        12, // minute
        30, // second
        45, // nano‑of‑second
        0, ZoneId.of("UTC"));
        LocalDateTime expected = LocalDateTime.of(2023, 5, 10, 12, 30, 45);
        // WHEN
        LocalDateTime actual = DoubleConversions.toLocalDateTime(zoned, converter);
        // THEN
        assertEquals(expected, actual, "Conversion from ZonedDateTime to LocalDateTime should drop the zone information");
    }

    /**
     * Verify that a {@link LocalDateTime} instance is returned unchanged.
     * The internal {@code toZonedDateTime} conversion will treat a LocalDateTime as a
     * ZonedDateTime in the system default zone, then {@code toLocalDateTime()} will
     * produce the original value (ignoring the zone). This behaviour is documented
     * by the library and is exercised here.
     */
    @Test
    void toLocalDateTime_givenLocalDateTime_returnsSameLocalDateTime() {
        // GIVEN
        LocalDateTime input = LocalDateTime.of(2021, 12, 31, 23, 59, 59);
        // WHEN
        LocalDateTime result = DoubleConversions.toLocalDateTime(input, converter);
        // THEN
        assertEquals(input, result, "When the source is already a LocalDateTime, the conversion should return an equal value");
    }

    /**
     * {@code from} is {@code null}. The conversion logic cannot determine the source type,
     * therefore a {@link NullPointerException} is expected.
     */
    @Test
    void testToLocalDateTime_NullFrom_throwsNullPointerException() {
        // GIVEN
        Object from = null;
        Converter mockConverter = Mockito.mock(Converter.class);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> DoubleConversions.toLocalDateTime(from, mockConverter), "Passing a null source object should cause NullPointerException");
    }

    /**
     * {@code converter} is {@code null}. The method requires a non‑null {@link Converter}
     * to perform custom conversions, so a {@link NullPointerException} is expected.
     */
    @Test
    void testToLocalDateTime_NullConverter_throwsNullPointerException() {
        // GIVEN
        ZonedDateTime from = ZonedDateTime.now();
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> DoubleConversions.toLocalDateTime(from, null), "Passing a null Converter should cause NullPointerException");
    }

    /**
     * Providing a source object of an unsupported type (e.g., {@link Boolean})
     * should result in an {@link IllegalArgumentException}.
     */
    @Test
    void testToLocalDateTime_UnsupportedType_throwsIllegalArgumentException() {
        // GIVEN
        Boolean from = Boolean.TRUE;
        Converter mockConverter = Mockito.mock(Converter.class);
        // WHEN / THEN
        assertThrows(IllegalArgumentException.class, () -> DoubleConversions.toLocalDateTime(from, mockConverter), "Unsupported source type should trigger IllegalArgumentException");
    }

    /**
     * A string that cannot be parsed into a valid date‑time (e.g., impossible date/time)
     * should cause a {@link DateTimeParseException} during the internal ZonedDateTime parsing.
     */
    @Test
    void testToLocalDateTime_InvalidString_throwsDateTimeParseException() {
        // GIVEN
        String from = "2023-02-30T25:61:00";
        Converter mockConverter = Mockito.mock(Converter.class);
        // WHEN / THEN
        assertThrows(DateTimeParseException.class, () -> DoubleConversions.toLocalDateTime(from, mockConverter), "Invalid date‑time string should trigger DateTimeParseException");
    }

    /**
     * A non‑date string (e.g., "not-a-date") should also trigger a
     * {@link DateTimeParseException} when the conversion attempts to parse it as a
     * {@link ZonedDateTime}.
     */
    @Test
    void testToLocalDateTime_StringWithWrongPattern_throwsDateTimeParseException() {
        // GIVEN
        String from = "not-a-date";
        Converter mockConverter = Mockito.mock(Converter.class);
        // WHEN / THEN
        assertThrows(DateTimeParseException.class, () -> DoubleConversions.toLocalDateTime(from, mockConverter), "Non‑date string should trigger DateTimeParseException");
    }
}
