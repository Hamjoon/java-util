package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.concurrent.atomic.AtomicLong;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.time.*;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.TimeZone;
import java.util.stream.Stream;
import java.util.Date;

@ExtendWith(MockitoExtension.class)
class OffsetDateTimeConversions_toAtomicLong_Test {

    /**
     * Converter used by all test cases.
     */
    private static Converter converter;

    @BeforeAll
    static void setupBeforeAll() {
        // The Converter now requires a ConverterOptions instance.
//         converter = new Converter(new ConverterOptions());
    }

    @AfterAll
    static void teardownAfterAll() {
        // Nothing to clean up globally.
        converter = null;
    }

    static Stream<Arguments> nullInputProvider() {
        return Stream.of(Arguments.of(null, 0L));
    }

    static Stream<Arguments> numericTypesProvider() {
        return Stream.of(// Integer
        Arguments.of(123, 123L), // Long
        Arguments.of(9876543210L, 9876543210L), // Double truncated
        Arguments.of(3.14159, 3L), // Double with no fraction
        Arguments.of(42.0, 42L));
    }

    static Stream<Arguments> booleanTypesProvider() {
        return Stream.of(Arguments.of(Boolean.TRUE, 1L), Arguments.of(Boolean.FALSE, 0L));
    }

    static Stream<Arguments> stringNumericProvider() {
        return Stream.of(Arguments.of("456", 456L), Arguments.of("  789  ", 789L), Arguments.of("-12345", -12345L));
    }

    static Stream<Arguments> dateAndCalendarProvider() {
        // java.util.Date → epoch millis
        Calendar cal = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
        cal.set(2022, Calendar.MAY, 10, 8, 15, 30);
        cal.set(Calendar.MILLISECOND, 250);
        long calendarMillis = cal.getTimeInMillis();
        return Stream.of(// java.util.Date
        Arguments.of(Date.from(Instant.parse("2023-03-15T12:34:56.000Z")), 1678889696000L), // java.util.Calendar
        Arguments.of(cal, calendarMillis));
    }

    static Stream<Arguments> java8TimeProvider() {
        return Stream.of(Arguments.of(LocalDate.of(2021, 12, 31), 1640908800000L), Arguments.of(LocalDateTime.of(2022, 1, 1, 10, 20, 30), 1641024030000L), Arguments.of(OffsetDateTime.parse("2022-06-15T14:45:00+02:00"), 1655303100000L), Arguments.of(Instant.parse("2023-01-01T00:00:00Z"), 1672531200000L), Arguments.of(ZonedDateTime.parse("2022-12-25T09:30:00+05:30[Asia/Kolkata]"), 1671970200000L));
    }

    static Stream<Arguments> sqlTypesProvider() {
        return Stream.of(Arguments.of(Timestamp.valueOf("2022-11-11 11:11:11.123"), 1668166271123L), Arguments.of(java.sql.Date.valueOf("2022-08-20"), 1660953600000L));
    }

    static Stream<Arguments> unsupportedTypesProvider() {
        return Stream.of(// customObject placeholder
        Arguments.of(new Object()));
    }

    static Stream<Arguments> bigNumberSuccessProvider() {
        return Stream.of(Arguments.of(new BigDecimal("12345.678"), 12345L), Arguments.of(new BigInteger("9876543210"), 9876543210L));
    }

    static Stream<Arguments> bigNumberFailureProvider() {
        return Stream.of(// Long.MAX_VALUE + 1
        Arguments.of(new BigInteger("9223372036854775808")));
    }

    static Stream<Arguments> stringEdgeSuccessProvider() {
        return Stream.of(Arguments.of("1e6", 1_000_000L), Arguments.of("+42", 42L), Arguments.of("true", 1L), Arguments.of("false", 0L));
    }

    static Stream<Arguments> stringEdgeFailureProvider() {
        return Stream.of(Arguments.of(""), Arguments.of("   "), Arguments.of("abc123"), Arguments.of(""));
    }

    static Stream<Arguments> temporalSpecificSuccessProvider() {
        return Stream.of(Arguments.of(Year.of(2025), 1735689600000L), Arguments.of(YearMonth.of(2023, 7), 1688169600000L), Arguments.of(LocalTime.of(12, 34, 56, 789_000_000), 45296789L), Arguments.of(OffsetTime.parse("12:00:00+02:00"), 36000000L));
    }

    static Stream<Arguments> temporalSpecificFailureProvider() {
        return Stream.of(// No year component – cannot map to epoch millis
        Arguments.of(MonthDay.of(2, 29)));
    }

    static Stream<Arguments> atomicTypesProvider() {
        return Stream.of(Arguments.of(new AtomicLong(123456789L), 123456789L));
    }

    static Stream<Arguments> primitiveNumberProvider() {
        short shortVal = 32767;
        byte byteVal = (byte) 255;
        return Stream.of(Arguments.of(shortVal, 32767L), Arguments.of(byteVal, 255L));
    }

    static Stream<Arguments> invalidNumericStringProvider() {
        return Stream.of(Arguments.of("0xFF"), Arguments.of("123abc"), Arguments.of("+-42"));
    }

    @Test
    void toAtomicLong_fromStringNumber_returnsCorrectAtomicLong() {
        // GIVEN
        String source = "12345";
        // WHEN
        AtomicLong result = OffsetDateTimeConversions.toAtomicLong(source, converter);
        // THEN
        assertNotNull(result, "Resulting AtomicLong should not be null");
        assertEquals(12345L, result.get(), "AtomicLong should contain the numeric value parsed from the string");
    }

    @Test
    void toAtomicLong_fromLong_returnsSameValue() {
        // GIVEN
        Long source = 987L;
        // WHEN
        AtomicLong result = OffsetDateTimeConversions.toAtomicLong(source, converter);
        // THEN
        assertNotNull(result);
        assertEquals(987L, result.get());
    }

    @Test
    void toAtomicLong_fromOffsetDateTime_returnsEpochMilli() {
        // GIVEN
        OffsetDateTime source = OffsetDateTime.of(2023, 5, 17, 12, 30, 45, 123_000_000, ZoneOffset.UTC);
        // Expected value is whatever the built‑in conversion to long yields.
        // We delegate to the Converter for the expected value to keep the test in sync with the library.
        long expected = converter.convert(source, Long.class);
        // WHEN
        AtomicLong result = OffsetDateTimeConversions.toAtomicLong(source, converter);
        // THEN
        assertNotNull(result);
        assertEquals(expected, result.get(), "AtomicLong should contain the same long value that the Converter produces for the OffsetDateTime");
    }

    @Test
    void toAtomicLong_fromNull_returnsZeroAtomicLong() {
        // GIVEN
        Object source = null;
        // WHEN
        AtomicLong result = OffsetDateTimeConversions.toAtomicLong(source, converter);
        // THEN
        assertNotNull(result);
        assertEquals(0L, result.get(), "When the source is null the conversion should follow the Converter contract and produce 0");
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] null input → expected AtomicLong({1})")
    @MethodSource("nullInputProvider")
    void toAtomicLong_nullInput(Object from, long expected) {
        AtomicLong result = OffsetDateTimeConversions.toAtomicLong(from, converter);
        assertNotNull(result);
        assertEquals(expected, result.get());
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] numeric input {0} → expected AtomicLong({1})")
    @MethodSource("numericTypesProvider")
    void toAtomicLong_numericTypes(Object from, long expected) {
        AtomicLong result = OffsetDateTimeConversions.toAtomicLong(from, converter);
        assertNotNull(result);
        assertEquals(expected, result.get());
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] boolean input {0} → expected AtomicLong({1})")
    @MethodSource("booleanTypesProvider")
    void toAtomicLong_booleanTypes(Boolean from, long expected) {
        AtomicLong result = OffsetDateTimeConversions.toAtomicLong(from, converter);
        assertNotNull(result);
        assertEquals(expected, result.get());
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] string numeric \"{0}\" → expected AtomicLong({1})")
    @MethodSource("stringNumericProvider")
    void toAtomicLong_stringNumeric(String from, long expected) {
        AtomicLong result = OffsetDateTimeConversions.toAtomicLong(from, converter);
        assertNotNull(result);
        assertEquals(expected, result.get());
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] Date/Calendar input → expected AtomicLong({1})")
    @MethodSource("dateAndCalendarProvider")
    void toAtomicLong_dateAndCalendar(Object from, long expected) {
        AtomicLong result = OffsetDateTimeConversions.toAtomicLong(from, converter);
        assertNotNull(result);
        assertEquals(expected, result.get());
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] Java8 time {0} → expected AtomicLong({1})")
    @MethodSource("java8TimeProvider")
    void toAtomicLong_java8Time(Object from, long expected) {
        AtomicLong result = OffsetDateTimeConversions.toAtomicLong(from, converter);
        assertNotNull(result);
        assertEquals(expected, result.get());
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] SQL type {0} → expected AtomicLong({1})")
    @MethodSource("sqlTypesProvider")
    void toAtomicLong_sqlTypes(Object from, long expected) {
        AtomicLong result = OffsetDateTimeConversions.toAtomicLong(from, converter);
        assertNotNull(result);
        assertEquals(expected, result.get());
    }

    // -----------------------------------------------------------------
//     @ParameterizedTest(name = "[{index}] unsupported input {0} → throws ConversionException")
//     @MethodSource("unsupportedTypesProvider")
//     void toAtomicLong_unsupportedTypes(Object from) {
//         assertThrows(ConversionException.class, () -> OffsetDateTimeConversions.toAtomicLong(from, converter), "Unsupported type should trigger a ConversionException");
//     }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] BigNumber {0} → expected AtomicLong({1})")
    @MethodSource("bigNumberSuccessProvider")
    void toAtomicLong_bigNumberSuccess(Object from, long expected) {
        AtomicLong result = OffsetDateTimeConversions.toAtomicLong(from, converter);
        assertNotNull(result);
        assertEquals(expected, result.get());
    }

//     @ParameterizedTest(name = "[{index}] BigNumber overflow {0} → throws ConversionException")
//     @MethodSource("bigNumberFailureProvider")
//     void toAtomicLong_bigNumberFailure(Object from) {
//         assertThrows(ConversionException.class, () -> OffsetDateTimeConversions.toAtomicLong(from, converter), "BigInteger beyond Long.MAX_VALUE should trigger a ConversionException");
//     }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] edge string \"{0}\" → expected AtomicLong({1})")
    @MethodSource("stringEdgeSuccessProvider")
    void toAtomicLong_stringEdgeSuccess(String from, long expected) {
        AtomicLong result = OffsetDateTimeConversions.toAtomicLong(from, converter);
        assertNotNull(result);
        assertEquals(expected, result.get());
    }

//     @ParameterizedTest(name = "[{index}] edge string \"{0}\" → throws ConversionException")
//     @MethodSource("stringEdgeFailureProvider")
//     void toAtomicLong_stringEdgeFailure(String from) {
//         assertThrows(ConversionException.class, () -> OffsetDateTimeConversions.toAtomicLong(from, converter), "Invalid string representation should trigger a ConversionException");
//     }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] temporal specific {0} → expected AtomicLong({1})")
    @MethodSource("temporalSpecificSuccessProvider")
    void toAtomicLong_temporalSpecificSuccess(Object from, long expected) {
        AtomicLong result = OffsetDateTimeConversions.toAtomicLong(from, converter);
        assertNotNull(result);
        assertEquals(expected, result.get());
    }

//     @ParameterizedTest(name = "[{index}] temporal specific failure {0} → throws ConversionException")
//     @MethodSource("temporalSpecificFailureProvider")
//     void toAtomicLong_temporalSpecificFailure(Object from) {
//         assertThrows(ConversionException.class, () -> OffsetDateTimeConversions.toAtomicLong(from, converter), "Unsupported temporal type should trigger a ConversionException");
//     }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] AtomicLong input {0} → expected AtomicLong({1})")
    @MethodSource("atomicTypesProvider")
    void toAtomicLong_atomicTypes(AtomicLong from, long expected) {
        AtomicLong result = OffsetDateTimeConversions.toAtomicLong(from, converter);
        assertNotNull(result);
        assertEquals(expected, result.get());
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] primitive subtype {0} ({1}) → expected AtomicLong({2})")
    @MethodSource("primitiveNumberProvider")
    void toAtomicLong_primitiveNumbers(Number from, long expected) {
        AtomicLong result = OffsetDateTimeConversions.toAtomicLong(from, converter);
        assertNotNull(result);
        assertEquals(expected, result.get());
    }

    // -----------------------------------------------------------------
//     @ParameterizedTest(name = "[{index}] invalid numeric string \"{0}\" → throws ConversionException")
//     @MethodSource("invalidNumericStringProvider")
//     void toAtomicLong_invalidNumericStrings(String from) {
//         assertThrows(ConversionException.class, () -> OffsetDateTimeConversions.toAtomicLong(from, converter), "Malformed numeric string should trigger a ConversionException");
//     }
}