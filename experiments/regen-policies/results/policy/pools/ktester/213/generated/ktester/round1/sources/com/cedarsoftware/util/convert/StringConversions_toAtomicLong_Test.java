package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.concurrent.atomic.AtomicLong;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.Instant;
import java.util.Calendar;
import java.util.Date;
import java.util.TimeZone;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StringConversions_toAtomicLong_Test {

    /**
     * Shared Converter instance used by all tests.
     */
    private static Converter converter;

    /**
     * Custom converter that returns a Long derived from Foo.toString().
     */
//     static class FooToLongConverter extends Converter {

        FooToLongConverter() {
//             super(new ConverterOptions());
        }

//         @Override
//         public Object convert(Object source, Class<?> targetClass) {
//             if (source instanceof Foo && targetClass == Long.class) {
//                 return Long.valueOf(source.toString());
//             }
//             return super.convert(source, targetClass);
//         }
    }

    /**
     * Custom converter that returns {@code null}.
     */
//     static class NullReturningConverter extends Converter {

        NullReturningConverter() {
//             super(new ConverterOptions());
        }

//         @Override
//         public Object convert(Object source, Class<?> targetClass) {
//             // intentional null
//             return null;
//         }
    }

    /**
     * Custom converter that throws a RuntimeException.
     */
//     static class ThrowingConverter extends Converter {

        ThrowingConverter() {
//             super(new ConverterOptions());
        }

//         @Override
//         public Object convert(Object source, Class<?> targetClass) {
//             throw new RuntimeException("converter failure");
//         }
    }

    /**
     * Custom converter that returns an incompatible type (Boolean).
     */
//     static class IncompatibleReturnConverter extends Converter {

        IncompatibleReturnConverter() {
//             super(new ConverterOptions());
        }

//         @Override
//         public Object convert(Object source, Class<?> targetClass) {
//             // not a Number/Long
//             return Boolean.TRUE;
//         }
    }

    /**
     * Simple Foo class used by a custom converter test.
     */
    static class Foo {

        @Override
        public String toString() {
            return "555";
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        // ConverterOptions is abstract in this version of the library, so we provide an anonymous
        // concrete implementation.  The default behaviour of Converter does not depend on any
        // overridden methods of ConverterOptions.
        converter = new Converter(new ConverterOptions() {
        });
    }

    private static Stream<Arguments> validConversionProvider() {
        return Stream.of(// Null source
        Arguments.of("Null source should be converted to 0 (default long value).", null, 0L), // Numbers
        Arguments.of("Long (or any Number) is directly used as the atomic long value.", 123L, 123L), Arguments.of("Integer is converted via Number.longValue().", 45, 45L), Arguments.of("Double is truncated to its long component.", 12.9, 12L), // Strings
        Arguments.of("String containing a valid decimal number is parsed.", "9876543210", 9_876_543_210L), Arguments.of("Negative numeric string is parsed correctly.", "-42", -42L), Arguments.of("String with surrounding whitespace is trimmed before parsing.", "  123  ", 123L), Arguments.of("String with explicit plus sign is parsed.", "+77", 77L), Arguments.of("String with leading zeros is parsed as a normal number.", "00123", 123L), // Booleans
        Arguments.of("Boolean true maps to 1.", true, 1L), Arguments.of("Boolean false maps to 0.", false, 0L), // CharSequence other than String
        Arguments.of("StringBuilder is treated like a String and trimmed before parsing.", new StringBuilder("  42  "), 42L), // AtomicLong source
        Arguments.of("An existing AtomicLong is unwrapped to its long value.", new AtomicLong(777L), 777L), // Date / Instant / Calendar
        Arguments.of("java.util.Date is converted to its epoch milliseconds.", new Date(1_609_459_200_000L), 1_609_459_200_000L), Arguments.of("java.time.Instant is converted to epoch milliseconds.", Instant.ofEpochMilli(1_609_459_200_000L), 1_609_459_200_000L), Arguments.of("java.util.Calendar (UTC) yields the same epoch milliseconds.", utcCalendar(1_609_459_200_000L), 1_609_459_200_000L), // Boolean strings
        Arguments.of("String \"true\" is interpreted as boolean true → 1.", "true", 1L), Arguments.of("String \"false\" is interpreted as boolean false → 0.", "false", 0L), // BigDecimal / BigInteger within range
        Arguments.of("BigDecimal is truncated to its long component.", new BigDecimal("12345.67"), 12_345L), Arguments.of("BigInteger within long range converts directly.", new BigInteger("987654321098765432"), 987_654_321_098_765_432L), // Boundary values
        Arguments.of("Maximum long value is converted correctly.", Long.MAX_VALUE, Long.MAX_VALUE), Arguments.of("Minimum long value is converted correctly.", Long.MIN_VALUE, Long.MIN_VALUE), Arguments.of("String representation of Long.MAX_VALUE parses correctly.", String.valueOf(Long.MAX_VALUE), Long.MAX_VALUE));
    }

    private static Stream<Arguments> numberFormatExceptionProvider() {
        return Stream.of(Arguments.of("String exceeding Long.MAX_VALUE causes a NumberFormatException.", "9223372036854775808"), Arguments.of("String containing non‑numeric characters cannot be parsed.", "abc123"), Arguments.of("Empty string is not a valid number and should raise an exception.", ""), Arguments.of("String containing only whitespace is trimmed to an empty string and cannot be parsed as a number.", "   "), Arguments.of("String consisting of only a plus sign has no numeric digits and should raise NumberFormatException.", "+"), Arguments.of("String consisting of only a minus sign has no numeric digits and should raise NumberFormatException.", "-"));
    }

    /**
     * Creates a UTC {@link Calendar} set to the supplied epoch milliseconds.
     */
    private static Calendar utcCalendar(long epochMillis) {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.setTimeInMillis(epochMillis);
        return cal;
    }

    @Test
    void toAtomicLong_fromLong_returnsSameValue() {
        Long source = 123L;
        AtomicLong result = StringConversions.toAtomicLong(source, converter);
        assertNotNull(result);
        assertEquals(123L, result.get());
    }

    @Test
    void toAtomicLong_fromInteger_isConvertedToLong() {
        Integer source = 45;
        AtomicLong result = StringConversions.toAtomicLong(source, converter);
        assertNotNull(result);
        assertEquals(45L, result.get());
    }

    @Test
    void toAtomicLong_fromNumericString_isParsed() {
        String source = "987";
        AtomicLong result = StringConversions.toAtomicLong(source, converter);
        assertNotNull(result);
        assertEquals(987L, result.get());
    }

    @Test
    void toAtomicLong_fromNonNumericString_throwsNumberFormatException() {
        String source = "not-a-number";
        assertThrows(NumberFormatException.class, () -> StringConversions.toAtomicLong(source, converter));
    }

    @Test
    void toAtomicLong_fromNull_returnsZero() {
        Object source = null;
        AtomicLong result = StringConversions.toAtomicLong(source, converter);
        assertNotNull(result);
        assertEquals(0L, result.get());
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("validConversionProvider")
    void toAtomicLong_validConversions(String description, Object from, long expected) {
        AtomicLong result = StringConversions.toAtomicLong(from, converter);
        assertNotNull(result, "Result must not be null");
        assertEquals(expected, result.get(), description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("numberFormatExceptionProvider")
    void toAtomicLong_numberFormatException(String description, Object from) {
        assertThrows(NumberFormatException.class, () -> StringConversions.toAtomicLong(from, converter), description);
    }

    @Test
    void toAtomicLong_unsupportedSource_throwsIllegalArgumentException() {
        // plain Object, no conversion rules
        Object unsupported = new Object();
        assertThrows(IllegalArgumentException.class, () -> StringConversions.toAtomicLong(unsupported, converter), "Unsupported source type should raise IllegalArgumentException");
    }

    @Test
    void toAtomicLong_bigIntegerOutOfRange_throwsNumberFormatException() {
        // Long.MAX_VALUE + 1
        BigInteger tooBig = new BigInteger("9223372036854775808");
        assertThrows(NumberFormatException.class, () -> StringConversions.toAtomicLong(tooBig, converter), "BigInteger exceeding Long.MAX_VALUE should trigger NumberFormatException");
    }

    @Test
    void toAtomicLong_customConverter_fooToLong() {
        Foo foo = new Foo();
        // Mock a Converter that knows how to turn a Foo into a Long.
        Converter custom = mock(Converter.class);
        when(custom.convert(eq(foo), eq(Long.class))).thenReturn(555L);
        AtomicLong result = StringConversions.toAtomicLong(foo, custom);
        assertNotNull(result);
        assertEquals(555L, result.get(), "Custom converter should translate Foo to Long 555");
    }

    @Test
    void toAtomicLong_customConverter_returnsNull_fallbackToZero() {
        Object source = new Object();
        // Mock a Converter that returns null for any conversion.
        Converter custom = mock(Converter.class);
        when(custom.convert(any(), any())).thenReturn(null);
        AtomicLong result = StringConversions.toAtomicLong(source, custom);
        assertNotNull(result);
        assertEquals(0L, result.get(), "When custom converter returns null, fallback should be 0");
    }

    @Test
    void toAtomicLong_customConverter_throwsRuntimeException_propagates() {
        // Mock a Converter that throws a RuntimeException.
        Converter custom = mock(Converter.class);
        when(custom.convert(any(), any())).thenThrow(new RuntimeException("converter failure"));
        RuntimeException ex = assertThrows(RuntimeException.class, () -> StringConversions.toAtomicLong("123", custom), "Exception from custom converter should propagate");
        assertEquals("converter failure", ex.getMessage());
    }

    @Test
    void toAtomicLong_customConverter_returnsIncompatibleType_throwsClassCastException() {
        // Mock a Converter that returns an incompatible type (Boolean).
        Converter custom = mock(Converter.class);
        when(custom.convert(any(), any())).thenReturn(Boolean.TRUE);
        assertThrows(ClassCastException.class, () -> StringConversions.toAtomicLong("123", custom), "Returning an incompatible type should cause ClassCastException");
    }
}