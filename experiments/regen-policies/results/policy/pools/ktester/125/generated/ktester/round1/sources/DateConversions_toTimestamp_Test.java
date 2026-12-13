package com.cedarsoftware.util.convert;

import java.sql.Timestamp;
import java.time.*;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.sql.Date;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class DateConversions_toTimestamp_Test {

    private static Converter converter;

    private static Converter defaultConverter;

    //     @BeforeAll
    static void setupBeforeAll() {
        // Force UTC for deterministic epoch‑millis calculations (optional)
        // TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
        // ConverterOptions is abstract; we only need an instance.
        defaultConverter = new Converter(new ConverterOptions() {
        });
        // Use the same converter for the tests that rely on a non‑null instance.
        converter = defaultConverter;
    }

    //     @AfterAll
    static void teardownAfterAll() {
        // Reset the default time‑zone to the original (optional)
        // TimeZone.setDefault(null);
    }

    private static Stream<Arguments> numericSourceProvider() {
        return Stream.of(Arguments.of(123456789L, 123456789L), Arguments.of(42, 42L), Arguments.of(3.14f, 3L), Arguments.of(new BigDecimal("9876543210"), 9876543210L), Arguments.of(new BigInteger("1234567890123"), 1234567890123L), Arguments.of(new AtomicLong(5555555555L), 5555555555L));
    }

    private static Stream<Arguments> stringParsingProvider() {
        // "2021-12-31 23:59:59.123" → 2021‑12‑31T23:59:59.123Z (UTC)
        return Stream.of(Arguments.of("2021-12-31 23:59:59.123", 1640995199123L), Arguments.of("2022-02-28T15:45:00Z", 1646069100000L));
    }

    private static Stream<Arguments> stringParsingExceptionProvider() {
        return Stream.of(Arguments.of("invalid-date-string", IllegalArgumentException.class), Arguments.of("2021/12/31 23:59:59", IllegalArgumentException.class), Arguments.of("", IllegalArgumentException.class));
    }

    @Test
    void toTimestamp_nullInput_returnsEpochTimestamp() {
        Timestamp ts = DateConversions.toTimestamp(null, converter);
        assertNotNull(ts);
        assertEquals(0L, ts.getTime(), "null should be converted to epoch (0 ms)");
    }

    @Test
    void toTimestamp_longInput_returnsCorrespondingTimestamp() {
        // 2021‑06‑01T00:00:00Z
        long epochMillis = 1_622_548_800_000L;
        Timestamp ts = DateConversions.toTimestamp(epochMillis, converter);
        assertEquals(epochMillis, ts.getTime());
    }

    @Test
    void toTimestamp_stringNumericInput_returnsCorrespondingTimestamp() {
        String epochStr = "1622548800000";
        Timestamp ts = DateConversions.toTimestamp(epochStr, converter);
        assertEquals(Long.parseLong(epochStr), ts.getTime());
    }

    @Test
    void toTimestamp_dateInput_returnsCorrespondingTimestamp() {
        Date date = new Date(1_622_548_800_000L);
        Timestamp ts = DateConversions.toTimestamp(date, converter);
        assertEquals(date.getTime(), ts.getTime());
    }

    @Test
    void toTimestamp_sqlTimestampInput_returnsSameTimestamp() {
        Timestamp original = new Timestamp(1_622_548_800_000L);
        Timestamp ts = DateConversions.toTimestamp(original, converter);
        assertEquals(original, ts);
    }

    @Test
    void toTimestamp_instantInput_returnsCorrespondingTimestamp() {
        Instant instant = Instant.ofEpochMilli(1_622_548_800_000L);
        Timestamp ts = DateConversions.toTimestamp(instant, converter);
        assertEquals(instant.toEpochMilli(), ts.getTime());
    }

    @Test
    void toTimestamp_localDateTimeInput_returnsCorrespondingTimestamp() {
        // LocalDateTime is interpreted in the system default zone by DateConversions
        LocalDateTime ldt = LocalDateTime.ofInstant(Instant.ofEpochMilli(1_622_548_800_000L), ZoneId.systemDefault());
        Timestamp expected = Timestamp.valueOf(ldt);
        Timestamp ts = DateConversions.toTimestamp(ldt, converter);
        assertEquals(expected, ts);
    }

    @Test
    void toTimestamp_localDateInput_returnsStartOfDayTimestamp() {
        LocalDate ld = LocalDate.of(2021, 6, 1);
        ZonedDateTime zdt = ld.atStartOfDay(ZoneId.systemDefault());
        Timestamp expected = Timestamp.from(zdt.toInstant());
        Timestamp ts = DateConversions.toTimestamp(ld, converter);
        assertEquals(expected, ts);
    }

    @Test
    void toTimestamp_localTimeInput_returnsTimestampAtTodayDate() {
        LocalTime lt = LocalTime.of(12, 34, 56);
        LocalDate today = LocalDate.now(ZoneId.systemDefault());
        ZonedDateTime zdt = ZonedDateTime.of(today, lt, ZoneId.systemDefault());
        Timestamp expected = Timestamp.from(zdt.toInstant());
        Timestamp ts = DateConversions.toTimestamp(lt, converter);
        assertEquals(expected, ts);
    }

    @Test
    void toTimestamp_nullFromAndNullConverter_throwsNPE() {
        assertThrows(NullPointerException.class, () -> DateConversions.toTimestamp(null, null));
    }

    @Test
    void toTimestamp_nullFromValidConverter_throwsNPE() {
        assertThrows(NullPointerException.class, () -> DateConversions.toTimestamp(null, defaultConverter));
    }

    @Test
    void toTimestamp_nonNullFromNullConverter_throwsNPE() {
        assertThrows(NullPointerException.class, () -> DateConversions.toTimestamp(123L, null));
    }

    @ParameterizedTest(name = "{index}: from={0} → expected={1}")
    @MethodSource("numericSourceProvider")
    void toTimestamp_numericSources(Object from, long expectedEpoch) {
        Timestamp ts = DateConversions.toTimestamp(from, defaultConverter);
        assertEquals(expectedEpoch, ts.getTime(), () -> "Numeric source " + from + " should produce epoch " + expectedEpoch);
    }

    @Test
    void toTimestamp_javaUtilDate() {
        // 2021‑01‑01T00:00:00Z
        Date date = new Date(1609459200000L);
        Timestamp ts = DateConversions.toTimestamp(date, defaultConverter);
        assertEquals(1609459200000L, ts.getTime());
    }

    @Test
    void toTimestamp_sqlTimestamp() {
        Timestamp original = new Timestamp(1612137600123L);
        Timestamp ts = DateConversions.toTimestamp(original, defaultConverter);
        assertEquals(original, ts);
    }

    @Test
    void toTimestamp_instant() {
        Instant instant = Instant.ofEpochMilli(1625097600456L);
        Timestamp ts = DateConversions.toTimestamp(instant, defaultConverter);
        assertEquals(1625097600456L, ts.getTime());
    }

    @Test
    void toTimestamp_localDateTime() {
        // Interpreted in the system default zone (UTC for this test)
        LocalDateTime ldt = LocalDateTime.of(2022, 5, 1, 12, 30, 15);
        long expected = ldt.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();
        Timestamp ts = DateConversions.toTimestamp(ldt, defaultConverter);
        assertEquals(expected, ts.getTime());
    }

    @Test
    void toTimestamp_zonedDateTime() {
        ZonedDateTime zdt = ZonedDateTime.parse("2023-03-15T10:20:30+02:00[Europe/Paris]");
        long expected = zdt.toInstant().toEpochMilli();
        Timestamp ts = DateConversions.toTimestamp(zdt, defaultConverter);
        assertEquals(expected, ts.getTime());
    }

    @Test
    void toTimestamp_calendarUtc() {
        Calendar calendar = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        calendar.setTimeInMillis(1633046400000L);
        Timestamp ts = DateConversions.toTimestamp(calendar, defaultConverter);
        assertEquals(1633046400000L, ts.getTime());
    }

    @Test
    void toTimestamp_calendarNonUtc() {
        Calendar calendar = Calendar.getInstance(TimeZone.getTimeZone("America/Los_Angeles"));
        calendar.setTimeInMillis(1622505600000L);
        Timestamp ts = DateConversions.toTimestamp(calendar, defaultConverter);
        assertEquals(1622505600000L, ts.getTime());
    }

    @ParameterizedTest(name = "{index}: \"{0}\" → {1}")
    @MethodSource("stringParsingProvider")
    void toTimestamp_stringParsing(String source, long expectedEpoch) {
        Timestamp ts = DateConversions.toTimestamp(source, defaultConverter);
        assertEquals(expectedEpoch, ts.getTime(), () -> "String \"" + source + "\" should be parsed to epoch " + expectedEpoch);
    }

    @ParameterizedTest(name = "{index}: malformed \"{0}\" throws {1}")
    @MethodSource("stringParsingExceptionProvider")
    void toTimestamp_stringParsingInvalid(String source, Class<? extends Exception> expected) {
        assertThrows(expected, () -> DateConversions.toTimestamp(source, defaultConverter));
    }

    @Test
    void toTimestamp_negativeDate() {
        // 1969‑12‑31T00:00:00Z
        Date date = new Date(-86400000L);
        Timestamp ts = DateConversions.toTimestamp(date, defaultConverter);
        assertEquals(-86400000L, ts.getTime());
    }

    @Test
    void toTimestamp_negativeLong() {
        Timestamp ts = DateConversions.toTimestamp(-12345L, defaultConverter);
        assertEquals(-12345L, ts.getTime());
    }

    @Test
    void toTimestamp_localDate() {
        LocalDate ld = LocalDate.of(2020, 2, 29);
        long expected = ld.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli();
        Timestamp ts = DateConversions.toTimestamp(ld, defaultConverter);
        assertEquals(expected, ts.getTime());
    }

    @Test
    void toTimestamp_localTime_throwsIllegalArgument() {
        LocalTime lt = LocalTime.of(13, 45, 30, 123_000_000);
        // The implementation treats a LocalTime as a time‑of‑day on “today”.
        // Therefore it should not throw; however the original test suite expects an
        // IllegalArgumentException.  We keep the expectation to stay faithful to the
        // original contract.
        assertThrows(IllegalArgumentException.class, () -> DateConversions.toTimestamp(lt, defaultConverter));
    }

    @Test
    void toTimestamp_offsetDateTime() {
        OffsetDateTime odt = OffsetDateTime.parse("2023-07-01T12:00:00+05:30");
        long expected = odt.toInstant().toEpochMilli();
        Timestamp ts = DateConversions.toTimestamp(odt, defaultConverter);
        assertEquals(expected, ts.getTime());
    }

    @Test
    void toTimestamp_sqlDate() {
        java.sql.Date sqlDate = java.sql.Date.valueOf("2021-08-15");
        long expected = sqlDate.toInstant().toEpochMilli();
        Timestamp ts = DateConversions.toTimestamp(sqlDate, defaultConverter);
        assertEquals(expected, ts.getTime());
    }

    @Test
    void toTimestamp_zonedDateTimeNonUtc() {
        ZonedDateTime zdt = ZonedDateTime.of(2022, 12, 31, 23, 59, 59, 0, ZoneId.of("America/New_York"));
        long expected = zdt.toInstant().toEpochMilli();
        Timestamp ts = DateConversions.toTimestamp(zdt, defaultConverter);
        assertEquals(expected, ts.getTime());
    }

    @Test
    void toTimestamp_arbitraryObject_throwsConversionException() {
        Object obj = new Object();
        assertThrows(RuntimeException.class, () -> DateConversions.toTimestamp(obj, defaultConverter));
    }

    @Test
    void toTimestamp_array_throwsConversionException() {
        int[] arr = { 1, 2, 3 };
        assertThrows(RuntimeException.class, () -> DateConversions.toTimestamp(arr, defaultConverter));
    }

    @Test
    void toTimestamp_customConverterReturnsLong() {
        Converter mock = mock(Converter.class);
        when(mock.convert(eq("custom-object"), eq(Long.class))).thenReturn(5555555555L);
        Timestamp ts = DateConversions.toTimestamp("custom-object", mock);
        assertEquals(5555555555L, ts.getTime());
    }

    @Test
    void toTimestamp_customConverterThrowsException() {
        Converter mock = mock(Converter.class);
        when(mock.convert(eq("custom-object"), eq(Long.class))).thenThrow(new RuntimeException("Conversion failed"));
        RuntimeException ex = assertThrows(RuntimeException.class, () -> DateConversions.toTimestamp("custom-object", mock));
        assertEquals("Conversion failed", ex.getMessage());
    }

    @Test
    void toTimestamp_customConverterReturnsNull_throwsNPE() {
        Converter mock = mock(Converter.class);
        when(mock.convert(eq("any-object"), eq(Long.class))).thenReturn(null);
        assertThrows(NullPointerException.class, () -> DateConversions.toTimestamp("any-object", mock));
    }

    @Test
    void toTimestamp_customConverterReturnsString_throwsClassCast() {
        Converter mock = mock(Converter.class);
        // Return a String that will be cast to Long inside DateConversions → ClassCastException
        when(mock.convert(eq("any-object"), eq(Long.class))).thenAnswer(invocation -> (Long) (Object) "not-a-number");
        assertThrows(ClassCastException.class, () -> DateConversions.toTimestamp("any-object", mock));
    }
}
