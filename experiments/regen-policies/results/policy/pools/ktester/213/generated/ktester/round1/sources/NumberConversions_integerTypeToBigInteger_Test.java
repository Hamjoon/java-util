package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.math.BigInteger;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import java.time.*;
import java.util.Calendar;
import java.util.Date;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;
import java.util.TimeZone;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class NumberConversions_integerTypeToBigInteger_Test {

    /**
     * Converter used for all tests – created once because it has no mutable state that affects the tests.
     */
    private static Converter converter;

    @BeforeAll
    static void setupBeforeAll() {
        // The Converter now requires a ConverterOptions instance.
//         converter = new Converter(new ConverterOptions());
    }

    @AfterAll
    static void teardownAfterAll() {
        // Nothing to clean up for the static Converter.
        converter = null;
    }

    private static Stream<Arguments> validConversionProvider() {
        // Helper to obtain the system default zone once.
        ZoneId defaultZone = ZoneId.systemDefault();
        // Prepare reusable objects.
        Calendar calendar = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        calendar.setTimeInMillis(1_600_000_000_000L);
        Date date = Date.from(Instant.ofEpochMilli(1_600_000_000_000L));
        Instant instant = Instant.ofEpochSecond(1_600_000_000L);
        LocalDateTime ldt = LocalDateTime.of(2020, 1, 1, 0, 0);
        LocalDate ld = LocalDate.of(2020, 1, 1);
        LocalTime lt = LocalTime.of(12, 34, 56);
        ZonedDateTime zdt = ZonedDateTime.parse("2020-01-01T00:00:00Z");
        OffsetDateTime odt = OffsetDateTime.parse("2020-01-01T00:00:00+02:00");
        OffsetTime ot = OffsetTime.parse("12:34:56+02:00");
        Year year = Year.of(2020);
        Duration duration = Duration.ofSeconds(12_345);
        BigInteger bigInt = BigInteger.valueOf(9_876_543_210L);
        BigDecimal bigDec = BigDecimal.valueOf(12_345.678);
        return Stream.of(// Direct Long instance
        Arguments.of(123L, BigInteger.valueOf(123L), "Direct Long instance – toLong should recognize a Number and return its long value."), // Integer instance
        Arguments.of(Integer.valueOf(456), BigInteger.valueOf(456L), "Integer instance – verifies a Number branch for primitive wrappers."), // String that can be parsed
        Arguments.of("789", BigInteger.valueOf(789L), "String that can be parsed as a number – tests the String‑parsing branch."), // java.util.Date
        Arguments.of(date, BigInteger.valueOf(date.getTime()), "java.util.Date – tests the Date branch where toLong returns date.getTime()."), // Calendar instance
        Arguments.of(calendar, BigInteger.valueOf(calendar.getTimeInMillis()), "Calendar instance – verifies the Calendar branch."), // Instant
        Arguments.of(instant, BigInteger.valueOf(instant.toEpochMilli()), "Instant – tests the branch that extracts epoch milli from a java.time.Instant."), // LocalDateTime (system default zone)
        Arguments.of(ldt, BigInteger.valueOf(ldt.atZone(defaultZone).toInstant().toEpochMilli()), "LocalDateTime – ensures conversion via the system default zone to epoch milliseconds."), // LocalDate (system default zone)
        Arguments.of(ld, BigInteger.valueOf(ld.atStartOfDay(defaultZone).toInstant().toEpochMilli()), "LocalDate – tests conversion of a date without time component."), // LocalTime (today's date in default zone)
        Arguments.of(lt, BigInteger.valueOf(lt.atDate(LocalDate.ofEpochDay(0)).atZone(defaultZone).toInstant().toEpochMilli()), "LocalTime – conversion should treat the time as today’s date in the default zone."), // ZonedDateTime
        Arguments.of(zdt, BigInteger.valueOf(zdt.toInstant().toEpochMilli()), "ZonedDateTime – verifies the branch handling a fully‑qualified date‑time with zone."), // OffsetDateTime
        Arguments.of(odt, BigInteger.valueOf(odt.toInstant().toEpochMilli()), "OffsetDateTime – tests conversion of an offset‑aware date‑time."), // OffsetTime (epoch day 0)
        Arguments.of(ot, BigInteger.valueOf(ot.atDate(LocalDate.ofEpochDay(0)).toInstant().toEpochMilli()), "OffsetTime – conversion should combine with epoch day and convert to epoch millis."), // Year (first day of year at start of day)
        Arguments.of(year, BigInteger.valueOf(year.atDay(1).atStartOfDay(defaultZone).toInstant().toEpochMilli()), "Year – conversion should treat the first day of the year at start of day."), // Duration (milliseconds)
        Arguments.of(duration, BigInteger.valueOf(duration.toMillis()), "Duration – toLong should return the duration in milliseconds."), // BigInteger input (should be returned unchanged)
        Arguments.of(bigInt, bigInt, "BigInteger input – the method should simply return the same value wrapped again (valueOf)."), // BigDecimal input (truncates/floors)
        Arguments.of(bigDec, BigInteger.valueOf(bigDec.longValue()), "BigDecimal – conversion should truncate/floor to long before creating BigInteger."));
    }

    @Test
    void shouldConvertIntegerToBigInteger() {
        Integer source = 42;
        BigInteger result = NumberConversions.integerTypeToBigInteger(source, converter);
        assertEquals(BigInteger.valueOf(42L), result);
    }

    @Test
    void shouldConvertLongToBigInteger() {
        Long source = 1234567890123L;
        BigInteger result = NumberConversions.integerTypeToBigInteger(source, converter);
        assertEquals(BigInteger.valueOf(1234567890123L), result);
    }

    @Test
    void shouldConvertShortToBigInteger() {
        Short source = (short) 7;
        BigInteger result = NumberConversions.integerTypeToBigInteger(source, converter);
        assertEquals(BigInteger.valueOf(7L), result);
    }

    @Test
    void shouldConvertByteToBigInteger() {
        Byte source = (byte) 5;
        BigInteger result = NumberConversions.integerTypeToBigInteger(source, converter);
        assertEquals(BigInteger.valueOf(5L), result);
    }

    @Test
    void shouldConvertAtomicIntegerToBigInteger() {
        AtomicInteger source = new AtomicInteger(99);
        BigInteger result = NumberConversions.integerTypeToBigInteger(source, converter);
        assertEquals(BigInteger.valueOf(99L), result);
    }

    @Test
    void shouldConvertAtomicLongToBigInteger() {
        AtomicLong source = new AtomicLong(777L);
        BigInteger result = NumberConversions.integerTypeToBigInteger(source, converter);
        assertEquals(BigInteger.valueOf(777L), result);
    }

    @Test
    void shouldReturnZeroWhenSourceIsNull() {
        BigInteger result = NumberConversions.integerTypeToBigInteger(null, converter);
        // According to Converter's null handling, numeric primitives become 0,
        // therefore integerTypeToBigInteger should produce BigInteger.ZERO.
        assertEquals(BigInteger.ZERO, result);
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("validConversionProvider")
    void shouldConvertVariousTypesToBigInteger(Object from, BigInteger expected, String description) {
        // The method under test does not use the converter for the supplied values,
        // but we still pass the shared instance for completeness.
        BigInteger result = NumberConversions.integerTypeToBigInteger(from, converter);
        assertEquals(expected, result, description);
    }

    @Test
    void shouldThrowNumberFormatExceptionForNonNumericString() {
        String source = "notANumber";
        assertThrows(NumberFormatException.class, () -> NumberConversions.integerTypeToBigInteger(source, converter), "Non‑numeric String – toLong should throw NumberFormatException which propagates.");
    }

    @Test
    void shouldThrowNullPointerExceptionWhenFromIsNull() {
        assertThrows(NullPointerException.class, () -> NumberConversions.integerTypeToBigInteger(null, converter), "Passing a null source object should cause a NullPointerException because toLong cannot determine a value to convert.");
    }

    @Test
    void shouldThrowIllegalArgumentExceptionForUnsupportedType() {
        Object source = new Object();
        assertThrows(IllegalArgumentException.class, () -> NumberConversions.integerTypeToBigInteger(source, converter), "An object of a type that has no conversion rule should trigger an IllegalArgumentException.");
    }

    @Test
    void shouldThrowNumberFormatExceptionForStringOutOfLongRange() {
        // Long.MAX_VALUE + 1
        String source = "9223372036854775808";
        assertThrows(NumberFormatException.class, () -> NumberConversions.integerTypeToBigInteger(source, converter), "String representation of a number larger than Long.MAX_VALUE should cause NumberFormatException during parsing.");
    }

    @Test
    void shouldThrowArithmeticExceptionForBigDecimalOverflow() {
        // exceeds long range
        BigDecimal source = new BigDecimal("9223372036854775808");
        assertThrows(ArithmeticException.class, () -> NumberConversions.integerTypeToBigInteger(source, converter), "BigDecimal value exceeding the range of a long should raise ArithmeticException when toLong attempts the conversion.");
    }

    @Test
    void shouldThrowIllegalArgumentExceptionForBooleanInput() {
        Boolean source = Boolean.TRUE;
        assertThrows(IllegalArgumentException.class, () -> NumberConversions.integerTypeToBigInteger(source, converter), "Boolean values are not convertible to a numeric long, so the method should throw IllegalArgumentException.");
    }

    @Test
    void shouldThrowIllegalArgumentExceptionForDoubleNaN() {
        Double source = Double.NaN;
        assertThrows(IllegalArgumentException.class, () -> NumberConversions.integerTypeToBigInteger(source, converter), "NaN (Not‑a‑Number) cannot be represented as a long; conversion should fail with IllegalArgumentException.");
    }

    @Test
    void shouldThrowIllegalArgumentExceptionForDoubleInfinity() {
        Double source = Double.POSITIVE_INFINITY;
        assertThrows(IllegalArgumentException.class, () -> NumberConversions.integerTypeToBigInteger(source, converter), "Infinite double values are not convertible to a finite long; the method should throw IllegalArgumentException.");
    }

    @Test
    void shouldThrowNumberFormatExceptionForEmptyString() {
        String source = "";
        assertThrows(NumberFormatException.class, () -> NumberConversions.integerTypeToBigInteger(source, converter), "An empty string cannot be parsed as a number and should result in NumberFormatException.");
    }

    @Test
    void shouldPropagateRuntimeExceptionFromFaultyConverter(@Mock Converter faultyConverter) {
        // Simulate a converter that throws a RuntimeException for any conversion attempt.
        doThrow(new RuntimeException("Conversion failed")).when(faultyConverter).convert(any(), any());
        String source = "123";
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> NumberConversions.integerTypeToBigInteger(source, faultyConverter), "If the supplied Converter implementation throws a RuntimeException during conversion, the exception should propagate out of integerTypeToBigInteger.");
        assertEquals("Conversion failed", thrown.getMessage());
    }

    @Test
    void shouldConvertAtomicIntegerViaAtomicGroup() {
        AtomicInteger source = new AtomicInteger(321);
        BigInteger result = NumberConversions.integerTypeToBigInteger(source, converter);
        assertEquals(BigInteger.valueOf(321L), result);
    }

    @Test
    void shouldConvertAtomicLongViaAtomicGroup() {
        AtomicLong source = new AtomicLong(9_876_543_210L);
        BigInteger result = NumberConversions.integerTypeToBigInteger(source, converter);
        assertEquals(BigInteger.valueOf(9_876_543_210L), result);
    }
}