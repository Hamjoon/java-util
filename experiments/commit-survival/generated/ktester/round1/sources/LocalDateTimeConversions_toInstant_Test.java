package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import java.util.Date;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mockito;
import java.time.*;
import java.time.format.DateTimeParseException;
import static org.mockito.Mockito.mock;

class LocalDateTimeConversions_toInstant_Test {

    /**
     * The shared Converter instance used by all tests.
     */
    private static Converter converter;

    /**
     * The shared real Converter instance used by the successful‑conversion tests.
     */
    private static Converter realConverter;

    /**
     * A mock Converter used for the negative‑scenario tests.
     */
    private static Converter mockConverter;

    @BeforeAll
    static void setupBeforeAll() {
        // Real converter – exercises the library's conversion logic.
        // The Converter class requires a ConverterOptions instance.
//         realConverter = new Converter(new ConverterOptions());
        // The test that needs a non‑null Converter can reuse the real one.
        converter = realConverter;
        // Mockito mock – we only need a non‑null instance; its behavior is irrelevant because
        // the method under test should fail before delegating to the converter.
        mockConverter = mock(Converter.class);
    }

    @AfterAll
    static void teardownAfterAll() {
        // Release the static references – not strictly necessary but keeps the pattern tidy.
        realConverter = null;
        mockConverter = null;
        converter = null;
    }

    @Test
    void toInstant_fromJavaUtilDate_returnsCorrectInstant() {
        // GIVEN
        // Epoch start
        Date date = new Date(0L);
        // WHEN
        Instant result = LocalDateTimeConversions.toInstant(date, realConverter);
        // THEN
        assertEquals(Instant.ofEpochMilli(0L), result, "Instant derived from java.util.Date should match the epoch instant");
    }

    @Test
    void toInstant_fromLongEpochMilli_returnsCorrectInstant() {
        // GIVEN
        // Arbitrary epoch milliseconds
        Long epochMilli = 1_620_000_000_000L;
        // WHEN
        Instant result = LocalDateTimeConversions.toInstant(epochMilli, realConverter);
        // THEN
        assertEquals(Instant.ofEpochMilli(epochMilli), result, "Instant derived from a Long representing epoch milliseconds should match");
    }

    @Test
    void toInstant_fromLocalDateTimeAssumingUtc_returnsCorrectInstant() {
        // GIVEN
        LocalDateTime ldt = LocalDateTime.of(2023, 1, 2, 3, 4, 5);
        // WHEN
        Instant result = LocalDateTimeConversions.toInstant(ldt, converter);
        // THEN
        // The conversion in this library treats a LocalDateTime as UTC when no zone is supplied.
        Instant expected = ldt.toInstant(ZoneOffset.UTC);
        assertEquals(expected, result, "Instant derived from LocalDateTime should be interpreted as UTC");
    }

    @Test
    void toInstant_fromIsoString_returnsCorrectInstant() {
        // GIVEN
        // ISO‑8601 UTC format
        String iso = "2023-01-02T03:04:05Z";
        // WHEN
        Instant result = LocalDateTimeConversions.toInstant(iso, realConverter);
        // THEN
        assertEquals(Instant.parse(iso), result, "Instant derived from an ISO‑8601 string should match Instant.parse result");
    }

    @Test
    void test_toInstant_nullFrom_throwsNullPointerException() {
        // GIVEN
        Object from = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> LocalDateTimeConversions.toInstant(from, mockConverter), "Calling toInstant with a null source object should throw NullPointerException");
    }

    @Test
    void test_toInstant_nullConverter_throwsNullPointerException() {
        // GIVEN
        Object from = Instant.now();
        Converter nullConverter = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> LocalDateTimeConversions.toInstant(from, nullConverter), "Passing a null Converter should cause a NullPointerException");
    }

    @Test
    void test_toInstant_unsupportedType_throwsIllegalArgumentException() {
        // GIVEN
        // not convertible to ZonedDateTime
        Object from = new Object();
        // WHEN / THEN
        assertThrows(IllegalArgumentException.class, () -> LocalDateTimeConversions.toInstant(from, mockConverter), "Unsupported source type should result in IllegalArgumentException");
    }

    @Test
    void test_toInstant_invalidStringFormat_throwsDateTimeParseException() {
        // GIVEN
        String from = "not-a-date-time";
        // WHEN / THEN
        assertThrows(DateTimeParseException.class, () -> LocalDateTimeConversions.toInstant(from, mockConverter), "Malformed date‑time string should cause DateTimeParseException");
    }

    @Test
    void test_toInstant_stringWithInvalidZoneOffset_throwsDateTimeException() {
        // GIVEN
        // illegal offset
        String from = "2023-01-01T12:00:00+99:00";
        // WHEN / THEN
        assertThrows(DateTimeException.class, () -> LocalDateTimeConversions.toInstant(from, mockConverter), "String with illegal zone offset should trigger DateTimeException");
    }

    @Test
    void test_toInstant_overflowInstant_throwsDateTimeException() {
        // GIVEN
        // far beyond Instant's supported range
        Long from = Long.MAX_VALUE;
        // WHEN / THEN
        assertThrows(DateTimeException.class, () -> LocalDateTimeConversions.toInstant(from, mockConverter), "Epoch millisecond value outside Instant range should cause DateTimeException");
    }
}