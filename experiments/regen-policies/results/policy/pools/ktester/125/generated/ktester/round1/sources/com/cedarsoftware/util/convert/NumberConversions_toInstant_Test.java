package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.time.Instant;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class NumberConversions_toInstant_Test {

    /**
     * The {@link Converter} used for all test cases.
     */
    private Converter converter;

    /**
     * A minimal {@link Converter} that throws a {@link RuntimeException} for any call.
     */
//     private static class ThrowingConverter extends Converter {

        ThrowingConverter() {
//             super(new ConverterOptions());
        }

//         @Override
//         public Object convert(Object from, Class<?> to) {
//             throw new RuntimeException("Intentional failure from ThrowingConverter");
//         }

        // If other overloads are used internally they can delegate to the above.
//         @Override
//         public <T> T convert(Object from, Class<T> to, T defaultValue) {
//             throw new RuntimeException("Intentional failure from ThrowingConverter");
//         }
    }

    @BeforeEach
    void setupBeforeEach() {
        // The Converter class requires a ConverterOptions instance.
        // ConverterOptions is abstract, so we instantiate an anonymous subclass.
        converter = new Converter(new ConverterOptions() {
        });
    }

    private static Stream<Arguments> validConversionProvider() {
        return Stream.of(// Valid conversions – numeric primitives & wrappers
        Arguments.of("Long value should be interpreted directly as epoch milliseconds.", 123456789L, Instant.ofEpochMilli(123456789L)), Arguments.of("Integer is converted to long via Number.longValue().", Integer.valueOf(987654321), Instant.ofEpochMilli(987654321L)), Arguments.of("String containing a numeric epoch millisecond should be parsed to long.", "1609459200000", Instant.ofEpochMilli(1609459200000L)), Arguments.of("java.util.Date is converted using Date.getTime().", new Date(1622505600000L), Instant.ofEpochMilli(1622505600000L)), Arguments.of("Calendar instance provides epoch milliseconds via getTimeInMillis().", calendarWithMillis(1633046400000L), Instant.ofEpochMilli(1633046400000L)), Arguments.of("Instant is already an instant; toLong should return its epoch milli.", Instant.ofEpochMilli(1640995200_000L), Instant.ofEpochMilli(1640995200_000L)), // Additional numeric types
        Arguments.of("Short should be promoted to long via Number.longValue() and interpreted as epoch milliseconds.", Short.valueOf((short) 3210), Instant.ofEpochMilli(3210L)), Arguments.of("Byte (including negative) is converted to long and yields a negative epoch instant.", Byte.valueOf((byte) -55), Instant.ofEpochMilli(-55L)), Arguments.of("BigInteger is converted to long; value fits within long range.", new BigInteger("9876543210"), Instant.ofEpochMilli(9876543210L)), Arguments.of("BigDecimal with a fractional part is truncated to its long value before creating the Instant.", new BigDecimal("12345.678"), Instant.ofEpochMilli(12345L)), Arguments.of("AtomicLong's get() value is used as the epoch millisecond.", new AtomicLong(5555555L), Instant.ofEpochMilli(5555555L)), Arguments.of("AtomicInteger is converted via Number.longValue() to epoch milliseconds.", new AtomicInteger(777777), Instant.ofEpochMilli(777777L)), // Boundary and special values
        Arguments.of("Zero epoch milliseconds should produce the Unix epoch instant.", 0L, Instant.ofEpochMilli(0L)), Arguments.of("Negative epoch milliseconds represent instants before the Unix epoch.", -1L, Instant.ofEpochMilli(-1L)), Arguments.of("Maximum long value should be accepted and converted to the far‑future instant.", Long.MAX_VALUE, Instant.ofEpochMilli(Long.MAX_VALUE)), Arguments.of("Minimum long value should be accepted and converted to the far‑past instant.", Long.MIN_VALUE, Instant.ofEpochMilli(Long.MIN_VALUE)), // String parsing variations
        Arguments.of("String with leading/trailing whitespace should be trimmed and parsed correctly.", "   1620000000000   ", Instant.ofEpochMilli(1620000000000L)), Arguments.of("String with an explicit plus sign should be parsed as a positive epoch millisecond.", "+1234567890", Instant.ofEpochMilli(1234567890L)), Arguments.of("String with a minus sign should be parsed as a negative epoch millisecond.", "-987654321", Instant.ofEpochMilli(-987654321L)));
    }

    private static Stream<Arguments> unsupportedTypeProvider() {
        return Stream.of(Arguments.of("Boolean is not a supported numeric type; conversion should fail with ClassCastException.", Boolean.TRUE), Arguments.of("Arbitrary Object that cannot be interpreted as a number should trigger a ClassCastException.", new Object()), Arguments.of("LocalDate is not a numeric type; conversion to long should fail with ClassCastException.", java.time.LocalDate.now()), Arguments.of("LocalDateTime cannot be interpreted as a number, leading to ClassCastException.", java.time.LocalDateTime.now()), Arguments.of("Year is not a numeric value for epoch milliseconds; conversion should throw ClassCastException.", java.time.Year.now()), Arguments.of("ZonedDateTime is unsupported for direct numeric conversion; expect ClassCastException.", java.time.ZonedDateTime.now()), Arguments.of("AtomicBoolean does not implement Number; conversion to long should raise ClassCastException.", new java.util.concurrent.atomic.AtomicBoolean(true)));
    }

    private static Stream<Arguments> invalidStringProvider() {
        return Stream.of(Arguments.of("String that cannot be parsed as a number should cause NumberFormatException.", "notANumber"), Arguments.of("Empty string should trigger NumberFormatException when parsing to long.", ""), Arguments.of("String containing only whitespace should be considered invalid and throw NumberFormatException.", "   "), Arguments.of("String with a decimal point is not a valid integer epoch millisecond representation and should cause NumberFormatException.", "12345.67"), Arguments.of("String with a leading plus sign but non‑numeric characters should result in NumberFormatException.", "+abc"));
    }

    /**
     * Creates a {@link Calendar} set to the given epoch‑millisecond value in UTC.
     */
    private static Calendar calendarWithMillis(long epochMilli) {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.setTimeInMillis(epochMilli);
        return cal;
    }

    @Test
    void toInstant_fromLong_returnsCorrectInstant() {
        Long epochMilli = 1_620_000_000_000L;
        Instant result = NumberConversions.toInstant(epochMilli, converter);
        assertEquals(Instant.ofEpochMilli(epochMilli), result, "Instant should be created from the supplied long value");
    }

    @Test
    void toInstant_fromDate_returnsCorrectInstant() {
        Date date = new Date(1_620_000_123_456L);
        Instant result = NumberConversions.toInstant(date, converter);
        assertEquals(Instant.ofEpochMilli(date.getTime()), result, "Instant should be created from the Date's millisecond value");
    }

    @Test
    void toInstant_fromStringNumber_returnsCorrectInstant() {
        String numericString = "1620000456000";
        Instant result = NumberConversions.toInstant(numericString, converter);
        assertEquals(Instant.ofEpochMilli(Long.parseLong(numericString)), result, "String containing a numeric value should be converted to the corresponding Instant");
    }

    @Test
    void toInstant_fromNull_returnsEpochZeroInstant() {
        Object nullValue = null;
        Instant result = NumberConversions.toInstant(nullValue, converter);
        assertEquals(Instant.ofEpochMilli(0L), result, "Null input should be treated as 0 milliseconds (epoch start)");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("validConversionProvider")
    void toInstant_validConversions(String description, Object from, Instant expected) {
        Instant result = NumberConversions.toInstant(from, converter);
        assertEquals(expected, result, description);
    }

    @Test
    void toInstant_nullSource_throwsNullPointerException() {
        Object nullValue = null;
        assertThrows(NullPointerException.class, () -> NumberConversions.toInstant(nullValue, converter), "Passing a null source object should result in a NullPointerException.");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("unsupportedTypeProvider")
    void toInstant_unsupportedTypes_throwClassCastException(String description, Object from) {
        assertThrows(ClassCastException.class, () -> NumberConversions.toInstant(from, converter), description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("invalidStringProvider")
    void toInstant_invalidStringParsing_throwNumberFormatException(String description, String input) {
        assertThrows(NumberFormatException.class, () -> NumberConversions.toInstant(input, converter), description);
    }

//     @Test
//     void toInstant_converterInducedFailure_propagatesRuntimeException() {
//         // Create a mock Converter that throws RuntimeException for any conversion attempt.
//         Converter throwingConverter = mock(Converter.class);
//         when(throwingConverter.convert(any(), any())).thenThrow(new RuntimeException("Intentional failure from ThrowingConverter"));
//         // Stub the three‑argument overload using explicit generic type hints.
//         doThrow(new RuntimeException("Intentional failure from ThrowingConverter")).when(throwingConverter).convert(Mockito.<Object>any(), Mockito.<Class<?>>any(), Mockito.<Object>any());
//         String validNumberString = "1609459200000";
//         assertThrows(RuntimeException.class, () -> NumberConversions.toInstant(validNumberString, throwingConverter), "A RuntimeException thrown by the Converter should propagate out of toInstant.");
//     }

    @Test
    void toInstant_nullConverterWithLong_throwsNullPointerException() {
        Long source = 123L;
        assertThrows(NullPointerException.class, () -> NumberConversions.toInstant(source, null), "If the internal toLong implementation uses the converter without null‑checking, a null converter should cause NPE.");
    }
}