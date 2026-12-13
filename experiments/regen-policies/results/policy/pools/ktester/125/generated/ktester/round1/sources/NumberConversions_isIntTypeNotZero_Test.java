package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import java.math.BigDecimal;
import java.util.Date;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Stream;
import static org.mockito.ArgumentMatchers.any;
import org.junit.jupiter.params.provider.Arguments;

class NumberConversions_isIntTypeNotZero_Test {

    private static Converter converter;

    /**
     * Helper holder for a single test case.
     */
    private static final class TestCase {

        final Object from;

        // null when we want to throw instead
        final Long mockedToLongResult;

        // non‑null when we expect an exception
        final Class<? extends Throwable> exception;

        // null when exception is expected
        final Boolean expectedResult;

        final String description;

        TestCase(Object from, Long mockedToLongResult, Class<? extends Throwable> exception, Boolean expectedResult, String description) {
            this.from = from;
            this.mockedToLongResult = mockedToLongResult;
            this.exception = exception;
            this.expectedResult = expectedResult;
            this.description = description;
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        // Use default options – the Converter works out‑of‑the‑box for the
        // primitive and wrapper types we are testing.
//         converter = new Converter(new ConverterOptions());
    }

    /* -------------------- Zero values – should return false -------------------- */
    private static Stream<Arguments> zeroValuesProvider() {
        return Stream.of(Arguments.of(new TestCase(null, 0L, null, false, "null source – mocked toLong returns 0")), Arguments.of(new TestCase(Integer.valueOf(0), 0L, null, false, "Integer zero – toLong returns 0")), Arguments.of(new TestCase("0", 0L, null, false, "String \"0\" – toLong returns 0")), Arguments.of(new TestCase(BigDecimal.ZERO, 0L, null, false, "BigDecimal.ZERO – toLong returns 0")), Arguments.of(new TestCase(Short.valueOf((short) 0), 0L, null, false, "Short zero – toLong returns 0")), Arguments.of(new TestCase(Byte.valueOf((byte) 0), 0L, null, false, "Byte zero – toLong returns 0")), Arguments.of(new TestCase(Long.valueOf(0L), 0L, null, false, "Long zero – toLong returns 0")), Arguments.of(new TestCase(new AtomicInteger(0), 0L, null, false, "AtomicInteger zero – toLong returns 0")));
    }

    /* -------------------- Non‑zero values – should return true -------------------- */
    private static Stream<Arguments> nonZeroValuesProvider() {
        return Stream.of(Arguments.of(new TestCase(Integer.valueOf(42), 42L, null, true, "Integer 42 – toLong returns 42")), Arguments.of(new TestCase(Long.valueOf(-7L), -7L, null, true, "Long -7 – toLong returns -7")), Arguments.of(new TestCase("12345", 12345L, null, true, "String \"12345\" – toLong returns 12345")), Arguments.of(new TestCase(new AtomicLong(99L), 99L, null, true, "AtomicLong 99 – toLong returns 99")), Arguments.of(new TestCase(new Date(1L), 1L, null, true, "Date epoch 1 – toLong returns 1")), Arguments.of(new TestCase(Long.MAX_VALUE, Long.MAX_VALUE, null, true, "Long.MAX_VALUE – toLong returns Long.MAX_VALUE")), Arguments.of(new TestCase(Long.MIN_VALUE, Long.MIN_VALUE, null, true, "Long.MIN_VALUE – toLong returns Long.MIN_VALUE")), Arguments.of(new TestCase(new AtomicInteger(-1), -1L, null, true, "AtomicInteger -1 – toLong returns -1")), Arguments.of(new TestCase(new AtomicLong(Long.MIN_VALUE), Long.MIN_VALUE, null, true, "AtomicLong Long.MIN_VALUE – toLong returns Long.MIN_VALUE")));
    }

    /* -------------------- Converter overrides – custom mapping -------------------- */
    private static Stream<Arguments> converterOverrideProvider() {
        return Stream.of(// null input, but converter forces a non‑zero long
        Arguments.of(new TestCase(null, 5L, null, true, "null source – mock forces 5L (non‑zero)")), // non‑zero input, but converter forces zero
        Arguments.of(new TestCase(Integer.valueOf(99), 0L, null, false, "Integer 99 – mock forces 0L (zero)")));
    }

    /* -------------------- Exception handling – propagate -------------------- */
    private static Stream<Arguments> exceptionPropagationProvider() {
        return Stream.of(Arguments.of(new TestCase("not-a-number", null, NumberFormatException.class, null, "String not-a-number – toLong throws NumberFormatException")), Arguments.of(new TestCase(new Object(), null, IllegalArgumentException.class, null, "Unsupported object – toLong throws IllegalArgumentException")), Arguments.of(new TestCase("123", null, IllegalStateException.class, null, "Any input – toLong throws IllegalStateException")), Arguments.of(new TestCase(Integer.valueOf(1), null, NullPointerException.class, null, "Null converter – invoking isIntTypeNotZero leads to NPE")), Arguments.of(new TestCase(null, null, NullPointerException.class, null, "Null source with converter that throws NPE")));
    }

    @Test
    void returnsTrueForNonZeroInteger() {
        assertTrue(NumberConversions.isIntTypeNotZero(5, converter));
    }

    @Test
    void returnsFalseForZeroInteger() {
        assertFalse(NumberConversions.isIntTypeNotZero(0, converter));
    }

    @Test
    void returnsFalseForZeroLong() {
        assertFalse(NumberConversions.isIntTypeNotZero(0L, converter));
    }

    @Test
    void returnsTrueForNonZeroLong() {
        assertTrue(NumberConversions.isIntTypeNotZero(123L, converter));
    }

    @Test
    void returnsTrueForNumericString() {
        assertTrue(NumberConversions.isIntTypeNotZero("42", converter));
    }

    @Test
    void returnsFalseForZeroString() {
        assertFalse(NumberConversions.isIntTypeNotZero("0", converter));
    }

    @Test
    void returnsFalseForNull() {
        assertFalse(NumberConversions.isIntTypeNotZero(null, converter));
    }

    @Test
    void returnsTrueForNonZeroDouble() {
        assertTrue(NumberConversions.isIntTypeNotZero(2.5, converter));
    }

    @Test
    void returnsFalseForZeroDouble() {
        assertFalse(NumberConversions.isIntTypeNotZero(0.0, converter));
    }

    @Test
    void returnsTrueForAtomicIntegerNonZero() {
        assertTrue(NumberConversions.isIntTypeNotZero(new java.util.concurrent.atomic.AtomicInteger(7), converter));
    }

    @Test
    void returnsFalseForAtomicIntegerZero() {
        assertFalse(NumberConversions.isIntTypeNotZero(new java.util.concurrent.atomic.AtomicInteger(0), converter));
    }

//     @ParameterizedTest(name = "{index}: {0.description}")
//     @MethodSource("zeroValuesProvider")
//     void testZeroValues(TestCase tc) {
//         try (MockedStatic<NumberConversions> mocked = Mockito.mockStatic(NumberConversions.class)) {
//             mocked.when(() -> NumberConversions.toLong(any(), any())).thenReturn(tc.mockedToLongResult);
//             boolean result = NumberConversions.isIntTypeNotZero(tc.from, new Converter(new ConverterOptions()));
//             assertEquals(tc.expectedResult, result, tc.description);
//         }
//     }

//     @ParameterizedTest(name = "{index}: {0.description}")
//     @MethodSource("nonZeroValuesProvider")
//     void testNonZeroValues(TestCase tc) {
//         try (MockedStatic<NumberConversions> mocked = Mockito.mockStatic(NumberConversions.class)) {
//             mocked.when(() -> NumberConversions.toLong(any(), any())).thenReturn(tc.mockedToLongResult);
//             boolean result = NumberConversions.isIntTypeNotZero(tc.from, new Converter(new ConverterOptions()));
//             assertEquals(tc.expectedResult, result, tc.description);
//         }
//     }

//     @ParameterizedTest(name = "{index}: {0.description}")
//     @MethodSource("converterOverrideProvider")
//     void testConverterOverrides(TestCase tc) {
//         try (MockedStatic<NumberConversions> mocked = Mockito.mockStatic(NumberConversions.class)) {
//             mocked.when(() -> NumberConversions.toLong(any(), any())).thenReturn(tc.mockedToLongResult);
//             boolean result = NumberConversions.isIntTypeNotZero(tc.from, new Converter(new ConverterOptions()));
//             assertEquals(tc.expectedResult, result, tc.description);
//         }
//     }

//     @ParameterizedTest(name = "{index}: {0.description}")
//     @MethodSource("exceptionPropagationProvider")
//     void testExceptionPropagation(TestCase tc) {
//         // Special handling for the "null converter" case – we pass null as the converter.
//         Converter usedConverter = (tc.description.contains("Null converter")) ? null : new Converter(new ConverterOptions());
//         try (MockedStatic<NumberConversions> mocked = Mockito.mockStatic(NumberConversions.class)) {
//             if (tc.exception != null) {
//                 mocked.when(() -> NumberConversions.toLong(any(), any())).thenThrow(tc.exception);
//             } else {
//                 // If we reach here we didn't intend to throw; this shouldn't happen.
//                 fail("Test case mis‑configured: expected an exception but none was set.");
//             }
//             if (tc.exception == NullPointerException.class && tc.description.contains("null converter")) {
//                 // The NPE originates from passing a null converter, not from toLong.
//                 assertThrows(NullPointerException.class, () -> NumberConversions.isIntTypeNotZero(tc.from, usedConverter), tc.description);
//             } else {
//                 assertThrows(tc.exception, () -> NumberConversions.isIntTypeNotZero(tc.from, usedConverter), tc.description);
//             }
//         }
//     }
}