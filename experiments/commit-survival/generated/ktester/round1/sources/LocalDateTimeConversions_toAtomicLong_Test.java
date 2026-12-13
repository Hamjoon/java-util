package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.time.*;
import java.util.concurrent.atomic.AtomicLong;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.util.*;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LocalDateTimeConversions_toAtomicLong_Test {

    /**
     * Shared Converter instance used by all tests.
     */
    private static Converter converter;

    @BeforeAll
    static void setupBeforeAll() {
        // ConverterOptions is abstract; use a mock for the required constructor argument.
        ConverterOptions options = mock(ConverterOptions.class);
        converter = new Converter(options);
    }

    @AfterAll
    static void teardownAfterAll() {
        // Release the shared Converter reference.
        converter = null;
    }

    /* -------------------------------------------------
     *  Primitive and wrapper numeric types
     * ------------------------------------------------- */
    private static Stream<Arguments> providePrimitiveNumericCases() {
        return Stream.of(Arguments.of("Long instance", 123L, 123L), Arguments.of("Integer instance", Integer.valueOf(456), 456L), Arguments.of("Short instance", Short.valueOf((short) 7), 7L), Arguments.of("Byte instance", Byte.valueOf((byte) 9), 9L));
    }

    /* -------------------------------------------------
     *  String inputs
     * ------------------------------------------------- */
    private static Stream<Arguments> provideStringCases() {
        return Stream.of(Arguments.of("Simple numeric string", "789", 789L), Arguments.of("String with surrounding whitespace", "  321  ", 321L), Arguments.of("Negative numeric string", "-42", -42L), Arguments.of("Leading plus and zeros", "+00100", 100L));
    }

    /* -------------------------------------------------
     *  Date‑time types
     * ------------------------------------------------- */
    private static Stream<Arguments> provideDateTimeCases() {
        return Stream.of(Arguments.of("java.util.Date epoch millis", new Date(1_000L), 1_000L), Arguments.of("Instant epoch millis", Instant.ofEpochMilli(5_555L), 5_555L), Arguments.of("Timestamp epoch millis", Timestamp.valueOf("1970-01-01 00:00:06.789"), 6_789L), Arguments.of("LocalDateTime interpreted as UTC", LocalDateTime.of(1970, 1, 1, 0, 0, 2, 0), 2_000L), Arguments.of("ZonedDateTime UTC", ZonedDateTime.of(1970, 1, 1, 0, 0, 3, 0, ZoneOffset.UTC), 3_000L), // offsets/sub‑day precision
        Arguments.of("OffsetDateTime zero offset", OffsetDateTime.of(1970, 1, 1, 0, 0, 4, 0, ZoneOffset.ofHours(0)), 4_000L), Arguments.of("ZonedDateTime +02:00 offset aligns with epoch", ZonedDateTime.of(1970, 1, 1, 2, 0, 0, 0, ZoneOffset.ofHours(2)), 0L), Arguments.of("OffsetDateTime +05:30 offset aligns with epoch", OffsetDateTime.of(1970, 1, 1, 5, 30, 0, 0, ZoneOffset.ofHoursMinutes(5, 30)), 0L), Arguments.of("LocalDate interpreted as midnight UTC", LocalDate.of(1970, 1, 2), 86_400_000L), Arguments.of("LocalTime as time‑of‑day on epoch date", LocalTime.of(1, 2, 3, 4_000_000), 3_723_004L), Arguments.of("java.sql.Date epoch millis", new java.sql.Date(2_000L), 2_000L), Arguments.of("LocalDateTime with nanoseconds", LocalDateTime.of(1970, 1, 1, 0, 0, 0, 123_456_789), 123L));
    }

    /* -------------------------------------------------
     *  Big number types
     * ------------------------------------------------- */
    private static Stream<Arguments> provideBigNumberCases() {
        return Stream.of(Arguments.of("BigDecimal truncates fraction", new BigDecimal("12345.67"), 12_345L), Arguments.of("BigInteger within range", new BigInteger("9876543210"), 9_876_543_210L), Arguments.of("BigDecimal scientific notation", new BigDecimal("1.23E4"), 12_300L), Arguments.of("BigInteger overflow (wraps to Long.MIN_VALUE)", new BigInteger("9223372036854775808"), Long.MIN_VALUE));
    }

    /* -------------------------------------------------
     *  Floating point numeric types
     * ------------------------------------------------- */
    private static Stream<Arguments> provideFloatingPointCases() {
        return Stream.of(Arguments.of("Double truncates fractional part", Double.valueOf(123.456), 123L), Arguments.of("Float truncates fractional part", Float.valueOf(-78.9f), -78L));
    }

    /* -------------------------------------------------
     *  String edge cases – expecting NumberFormatException
     * ------------------------------------------------- */
    private static Stream<Arguments> provideStringEdgeCases() {
        return Stream.of(Arguments.of("Scientific notation not accepted", "1.23e3"), Arguments.of("Empty string", ""), Arguments.of("Non‑numeric string", "abc123"), Arguments.of("Whitespace only", "   \t  "));
    }

    /* -------------------------------------------------
     *  Unsupported source types – expect IllegalArgumentException
     * ------------------------------------------------- */
    private static Stream<Arguments> provideUnsupportedSourceCases() {
        return Stream.of(Arguments.of("List source", Arrays.asList(1, 2, 3)), Arguments.of("Map source", new HashMap<>()), Arguments.of("Boolean source", Boolean.TRUE), Arguments.of("Character source", Character.valueOf('9')), Arguments.of("java.time.Duration source", Duration.ofSeconds(5)));
    }

    @Test
    void toAtomicLong_fromLong() {
        Long source = 123456789L;
        long expected = (Long) converter.convert(source, Long.class);
        AtomicLong result = LocalDateTimeConversions.toAtomicLong(source, converter);
        assertEquals(expected, result.get(), "AtomicLong value should match converted long");
    }

    @Test
    void toAtomicLong_fromStringNumber() {
        String source = "98765";
        long expected = (Long) converter.convert(source, Long.class);
        AtomicLong result = LocalDateTimeConversions.toAtomicLong(source, converter);
        assertEquals(expected, result.get(), "AtomicLong value should match numeric string conversion");
    }

    @Test
    void toAtomicLong_fromLocalDateTime() {
        LocalDateTime source = LocalDateTime.of(2023, Month.MARCH, 15, 12, 30, 45);
        long expected = (Long) converter.convert(source, Long.class);
        AtomicLong result = LocalDateTimeConversions.toAtomicLong(source, converter);
        assertEquals(expected, result.get(), "AtomicLong value should match LocalDateTime conversion");
    }

    @Test
    void toAtomicLong_fromInstant() {
        Instant source = Instant.now();
        long expected = (Long) converter.convert(source, Long.class);
        AtomicLong result = LocalDateTimeConversions.toAtomicLong(source, converter);
        assertEquals(expected, result.get(), "AtomicLong value should match Instant conversion");
    }

    @Test
    void toAtomicLong_fromDate() {
        Date source = new Date();
        long expected = (Long) converter.convert(source, Long.class);
        AtomicLong result = LocalDateTimeConversions.toAtomicLong(source, converter);
        assertEquals(expected, result.get(), "AtomicLong value should match java.util.Date conversion");
    }

    @Test
    void toAtomicLong_fromNull() {
        // According to Converter contract, null converts to zero for numeric types.
        long expected = (Long) converter.convert(null, Long.class);
        AtomicLong result = LocalDateTimeConversions.toAtomicLong(null, converter);
        assertEquals(expected, result.get(), "AtomicLong value should be zero when source is null");
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("providePrimitiveNumericCases")
    void toAtomicLong_primitiveAndWrapperNumeric(String description, Object source, long expected) {
        AtomicLong result = LocalDateTimeConversions.toAtomicLong(source, converter);
        assertEquals(expected, result.get(), description);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("provideStringCases")
    void toAtomicLong_stringInputs(String description, String source, long expected) {
        AtomicLong result = LocalDateTimeConversions.toAtomicLong(source, converter);
        assertEquals(expected, result.get(), description);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("provideDateTimeCases")
    void toAtomicLong_dateTimeTypes(String description, Object source, long expected) {
        AtomicLong result = LocalDateTimeConversions.toAtomicLong(source, converter);
        assertEquals(expected, result.get(), description);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("provideBigNumberCases")
    void toAtomicLong_bigNumberTypes(String description, Object source, long expected) {
        AtomicLong result = LocalDateTimeConversions.toAtomicLong(source, converter);
        assertEquals(expected, result.get(), description);
    }

    /* -------------------------------------------------
     *  Calendar
     * ------------------------------------------------- */
    @Test
    void toAtomicLong_calendar() {
        Calendar calendar = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        calendar.setTimeInMillis(12_345L);
        AtomicLong result = LocalDateTimeConversions.toAtomicLong(calendar, converter);
        assertEquals(12_345L, result.get(), "Calendar instance should be converted to its epoch‑millis");
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("provideFloatingPointCases")
    void toAtomicLong_floatingPoint(String description, Number source, long expected) {
        AtomicLong result = LocalDateTimeConversions.toAtomicLong(source, converter);
        assertEquals(expected, result.get(), description);
    }

    /* -------------------------------------------------
     *  Null handling – expecting NPE from toLong (as per spec)
     * ------------------------------------------------- */
    @Test
    void toAtomicLong_nullSource_throwsNPE() {
        assertThrows(NullPointerException.class, () -> LocalDateTimeConversions.toAtomicLong(null, converter), "Passing a null source should result in NullPointerException");
    }

    /* -------------------------------------------------
     *  Custom Converter influence
     * ------------------------------------------------- */
    @Test
    void toAtomicLong_customConverterOverridesString() {
        Converter custom = mock(Converter.class);
        when(custom.convert(any(), eq(Long.class))).thenReturn(9_999L);
        AtomicLong result = LocalDateTimeConversions.toAtomicLong("customValue", custom);
        assertEquals(9_999L, result.get(), "Custom converter should dictate the resulting long value");
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("provideStringEdgeCases")
    void toAtomicLong_stringEdgeCases(String description, String source) {
        assertThrows(NumberFormatException.class, () -> LocalDateTimeConversions.toAtomicLong(source, converter), description);
    }

    /* -------------------------------------------------
     *  Numeric overflow – string too large for long
     * ------------------------------------------------- */
    @Test
    void toAtomicLong_stringOverflow_throwsNumberFormatException() {
        assertThrows(NumberFormatException.class, () -> LocalDateTimeConversions.toAtomicLong("9223372036854775808", converter), "String larger than Long.MAX_VALUE should cause NumberFormatException");
    }

    /* -------------------------------------------------
     *  Custom Converter edge cases
     * ------------------------------------------------- */
    @Test
    void toAtomicLong_customConverterReturnsNull_throwsNPE() {
        Converter custom = mock(Converter.class);
        when(custom.convert(any(), eq(Long.class))).thenReturn(null);
        assertThrows(NullPointerException.class, () -> LocalDateTimeConversions.toAtomicLong("any", custom), "Converter returning null should lead to NullPointerException when constructing AtomicLong");
    }

    @Test
    void toAtomicLong_customConverterReturnsInteger() {
        Converter custom = mock(Converter.class);
        // Cast to Long via raw Object to satisfy the generic signature.
        when(custom.convert(any(), eq(Long.class))).thenReturn((Long) (Object) Integer.valueOf(555));
        AtomicLong result = LocalDateTimeConversions.toAtomicLong("ignore", custom);
        assertEquals(555L, result.get(), "Integer returned by custom converter should be converted to AtomicLong");
    }

    @Test
    void toAtomicLong_customConverterReturnsNumericString() {
        Converter custom = mock(Converter.class);
        // Cast to Long via raw Object to allow returning a String.
        when(custom.convert(any(), eq(Long.class))).thenReturn((Long) (Object) "777");
        AtomicLong result = LocalDateTimeConversions.toAtomicLong("ignore", custom);
        assertEquals(777L, result.get(), "String returned by custom converter should be parsed to long");
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("provideUnsupportedSourceCases")
    void toAtomicLong_unsupportedSources(String description, Object source) {
        assertThrows(IllegalArgumentException.class, () -> LocalDateTimeConversions.toAtomicLong(source, converter), description);
    }

    /* -------------------------------------------------
     *  AtomicLong source – should be unwrapped and re‑wrapped
     * ------------------------------------------------- */
    @Test
    void toAtomicLong_atomicLongSource() {
        AtomicLong original = new AtomicLong(42L);
        AtomicLong result = LocalDateTimeConversions.toAtomicLong(original, converter);
        assertEquals(42L, result.get(), "AtomicLong source should preserve its value");
    }

    /* -------------------------------------------------
     *  Converter exception propagation
     * ------------------------------------------------- */
    @Test
    void toAtomicLong_converterThrowsRuntimeException() {
        Converter exploding = mock(Converter.class);
        when(exploding.convert(any(), any())).thenThrow(new RuntimeException("converter failure"));
        RuntimeException ex = assertThrows(RuntimeException.class, () -> LocalDateTimeConversions.toAtomicLong("any", exploding), "RuntimeException from Converter should propagate");
        assertEquals("converter failure", ex.getMessage());
    }

    /* -------------------------------------------------
     *  Converter returns unsupported type – expect IllegalArgumentException
     * ------------------------------------------------- */
    @Test
    void toAtomicLong_converterReturnsUnsupportedObject() {
        Converter bad = mock(Converter.class);
        when(bad.convert(any(), any())).thenReturn(new Object());
        assertThrows(IllegalArgumentException.class, () -> LocalDateTimeConversions.toAtomicLong("any", bad), "Unsupported conversion result should trigger IllegalArgumentException");
    }
}
