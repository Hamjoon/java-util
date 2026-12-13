package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.math.BigInteger;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.*;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Stream;
import static org.mockito.ArgumentMatchers.*;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class DateConversions_toBigInteger_Test {

    private Converter converter;

    @BeforeEach
    void setupBeforeEach() {
        // Use the default Converter constructor (no need to pass ConverterOptions directly).
//         converter = new Converter();
    }

    private static Stream<Arguments> successfulConversionProvider() {
        return Stream.of(// instant_input
        Arguments.of("Instant input – epoch milli wrapped in BigInteger", Instant.ofEpochMilli(123_456_789L), BigInteger.valueOf(123_456_789L)), // date_input
        Arguments.of("java.util.Date input", Date.from(Instant.ofEpochMilli(987_654_321L)), BigInteger.valueOf(987_654_321L)), // calendar_input
        Arguments.of("Calendar input (millis = 555_555_555)", createCalendar(555_555_555L), BigInteger.valueOf(555_555_555L)), // long_input
        Arguments.of("Long input representing epoch millis", Long.valueOf(111_222_333L), BigInteger.valueOf(111_222_333L)), // string_iso_input
        Arguments.of("ISO‑8601 UTC string", "1970-01-01T00:00:01.123Z", BigInteger.valueOf(1_123L)), // string_epoch_millis_input
        Arguments.of("Numeric string interpreted as epoch millis", "999999999", BigInteger.valueOf(999_999_999L)), // zonedDateTime_input
        Arguments.of("ZonedDateTime (UTC) input", ZonedDateTime.of(2020, 5, 4, 12, 30, 15, 0, ZoneId.of("UTC")), BigInteger.valueOf(1588591815000L)), // offsetDateTime_input
        Arguments.of("OffsetDateTime with -05:00 offset", OffsetDateTime.of(2021, 12, 31, 23, 59, 59, 0, ZoneOffset.ofHours(-5)), BigInteger.valueOf(1641017999000L)), // timestamp_input
        Arguments.of("java.sql.Timestamp input", new Timestamp(222_333_444L), BigInteger.valueOf(222_333_444L)), // bigDecimal_input
        Arguments.of("BigDecimal input – fractional part truncated", new BigDecimal("12345.678"), BigInteger.valueOf(12_345L)), // bigInteger_input
        Arguments.of("BigInteger input – returned unchanged", new BigInteger("777888999"), new BigInteger("777888999")), // atomicLong_input
        Arguments.of("AtomicLong input – value used as epoch millis", new AtomicLong(333_444_555L), BigInteger.valueOf(333_444_555L)));
    }

    private static Calendar createCalendar(long epochMilli) {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.setTimeInMillis(epochMilli);
        return cal;
    }

    private static Stream<Arguments> exceptionProvider() {
        // Helper mocks for custom converter scenarios
        Converter instantReturningConverter = mockConverterReturningInstant(777L);
        Converter throwingConverter = mockConverterThrowingRuntimeException();
        Converter nullReturningConverter = mockConverterReturningNull();
        return Stream.of(// null_input – both parameters null
        Arguments.of("Null source & null converter → NullPointerException", null, null, NullPointerException.class), // unsupported_type_without_converter
        Arguments.of("Unsupported type without converter → IllegalArgumentException", new Object(), null, IllegalArgumentException.class), // invalid_iso_string
        Arguments.of("Invalid ISO‑8601 string → DateTimeParseException", "2020-13-01T00:00:00Z", null, DateTimeParseException.class), // invalid_numeric_string – non‑numeric
        Arguments.of("Non‑numeric string → NumberFormatException", "not-a-number", null, NumberFormatException.class), // invalid_numeric_string – overflow
        Arguments.of("Numeric string overflow → NumberFormatException", "9223372036854775808", null, NumberFormatException.class), // converter throws exception
        Arguments.of("Converter throws RuntimeException → RuntimeException", new Object(), throwingConverter, RuntimeException.class), // converter returns null
        Arguments.of("Converter returns null → NullPointerException", new Object(), nullReturningConverter, NullPointerException.class));
    }

    /* -------------------------------------------------------
     *  Mockito helper factories
     * ------------------------------------------------------- */
//     private static Converter mockConverterReturningInstant(long epochMilli) {
//         Converter mock = mock(Converter.class);
//         // Assume the internal conversion logic calls converter.convert(source, Instant.class)
//         when(mock.convert(any(), eq(Instant.class))).thenReturn(Instant.ofEpochMilli(epochMilli));
//         return mock;
//     }

//     private static Converter mockConverterThrowingRuntimeException() {
//         Converter mock = mock(Converter.class);
//         when(mock.convert(any(), eq(Instant.class))).thenThrow(new RuntimeException("converter failure"));
//         return mock;
//     }

//     private static Converter mockConverterReturningNull() {
//         Converter mock = mock(Converter.class);
//         when(mock.convert(any(), eq(Instant.class))).thenReturn(null);
//         return mock;
//     }

    @Test
    void toBigInteger_nullInput_returnsNull() {
        // given
        Object from = null;
        // when
        BigInteger result = DateConversions.toBigInteger(from, converter);
        // then
        assertNull(result, "Converting a null source should yield null");
    }

    @Test
    void toBigInteger_instantInput_returnsExpectedBigInteger() {
        // given
        Instant instant = Instant.parse("2023-01-01T12:34:56Z");
        // The expected value is produced by the public InstantConversions API.
        BigInteger expected = InstantConversions.toBigInteger(instant, converter);
        // when
        BigInteger actual = DateConversions.toBigInteger(instant, converter);
        // then
        assertEquals(expected, actual, "BigInteger conversion of an Instant is incorrect");
    }

    @Test
    void toBigInteger_dateInput_returnsExpectedBigInteger() {
        // given
        Instant instant = Instant.parse("2022-06-15T08:00:00Z");
        Date date = Date.from(instant);
        BigInteger expected = InstantConversions.toBigInteger(instant, converter);
        // when
        BigInteger actual = DateConversions.toBigInteger(date, converter);
        // then
        assertEquals(expected, actual, "BigInteger conversion of a java.util.Date is incorrect");
    }

    @Test
    void toBigInteger_stringInput_returnsExpectedBigInteger() {
        // given
        String isoString = "2021-12-31T23:59:59Z";
        Instant instant = Instant.parse(isoString);
        BigInteger expected = InstantConversions.toBigInteger(instant, converter);
        // when
        BigInteger actual = DateConversions.toBigInteger(isoString, converter);
        // then
        assertEquals(expected, actual, "BigInteger conversion of an ISO‑8601 String is incorrect");
    }

    /* -------------------------------------------------------
     *  Successful conversion test cases (return a BigInteger)
     * ------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("successfulConversionProvider")
    void toBigInteger_successfulConversions(String description, Object from, BigInteger expected) {
        // when
        BigInteger actual = DateConversions.toBigInteger(from, converter);
        // then
        assertEquals(expected, actual, description);
    }

    /* -------------------------------------------------------
     *  Exception test cases
     * ------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("exceptionProvider")
    void toBigInteger_exceptions(String description, Object from, Converter customConverter, Class<? extends Throwable> expectedException) {
        // when / then
        Throwable thrown = assertThrows(expectedException, () -> DateConversions.toBigInteger(from, customConverter));
        // optional: verify message contains something useful
        assertNotNull(thrown.getMessage(), description + " – exception message should not be null");
    }

    /* -------------------------------------------------------
     *  Additional test for the custom converter success case
     * ------------------------------------------------------- */
    @Test
    void toBigInteger_customConverterReturnsInstant_success() {
        // given
        // type not natively supported
        Object source = new Object();
        Converter custom = mockConverterReturningInstant(777L);
        BigInteger expected = BigInteger.valueOf(777L);
        // when
        BigInteger actual = DateConversions.toBigInteger(source, custom);
        // then
        assertEquals(expected, actual, "Custom converter that returns an Instant should produce the corresponding BigInteger");
    }
}