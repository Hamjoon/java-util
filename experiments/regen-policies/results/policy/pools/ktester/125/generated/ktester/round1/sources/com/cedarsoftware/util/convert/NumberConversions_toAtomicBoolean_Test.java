package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import java.util.concurrent.atomic.AtomicBoolean;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.Date;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Stream;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class NumberConversions_toAtomicBoolean_Test {

    private Converter converter;

    /**
     * Simple wrapper used for custom‑converter test cases.
     */
    private static final class CustomNumber {

        private final long value;

        CustomNumber(long v) {
            this.value = v;
        }

        public long getValue() {
            return value;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Use a real Converter with default options – it contains the built‑in conversions
//         converter = new Converter(new ConverterOptions());
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up per‑test
        converter = null;
    }

    /**
     * Creates a Mockito mock of {@link Converter} that returns the supplied {@code longValue}
     * when a conversion to {@link Long} is requested.
     */
    private static Converter mockCustomConverter(long longValue) {
        Converter mock = mock(Converter.class);
        // The internal implementation of BooleanConversions eventually asks for a Long conversion.
        when(mock.convert(any(), eq(Long.class))).thenReturn(longValue);
        return mock;
    }

//     private static Stream<Arguments> zeroNonZeroProvider() {
//         // Re‑use the real converter for cases where "converter" is null
//         Converter real = new Converter(new ConverterOptions());
//         return Stream.of(// Integer zero / non‑zero
//         Arguments.of(0, real, new AtomicBoolean(false), "Integer zero should be false"), Arguments.of(5, real, new AtomicBoolean(true), "Integer non‑zero should be true"), // String zero / non‑zero
//         Arguments.of("0", real, new AtomicBoolean(false), "String \"0\" should be false"), Arguments.of("123", real, new AtomicBoolean(true), "String \"123\" should be true"), // Null input
//         Arguments.of(null, real, new AtomicBoolean(false), "Null input should be false"), // Boolean false / true
//         Arguments.of(Boolean.FALSE, real, new AtomicBoolean(false), "Boolean FALSE should be false"), Arguments.of(Boolean.TRUE, real, new AtomicBoolean(true), "Boolean TRUE should be true"), // CustomNumber with mocked converter returning 0L
//         Arguments.of(new CustomNumber(0L), mockCustomConverter(0L), new AtomicBoolean(false), "CustomNumber 0L via custom converter → false"), // CustomNumber with mocked converter returning 42L
//         Arguments.of(new CustomNumber(42L), mockCustomConverter(42L), new AtomicBoolean(true), "CustomNumber 42L via custom converter → true"));
//     }

//     private static Stream<Arguments> primitiveNumericProvider() {
//         Converter real = new Converter(new ConverterOptions());
//         return Stream.of(Arguments.of((byte) 0, real, new AtomicBoolean(false), "byte 0 → false"), Arguments.of((byte) 7, real, new AtomicBoolean(true), "byte 7 → true"), Arguments.of((short) 0, real, new AtomicBoolean(false), "short 0 → false"), Arguments.of((short) -3, real, new AtomicBoolean(true), "short -3 → true"), Arguments.of(0L, real, new AtomicBoolean(false), "long 0L → false"), Arguments.of(123456789L, real, new AtomicBoolean(true), "long 123456789L → true"));
//     }

//     private static Stream<Arguments> bigNumberProvider() {
//         Converter real = new Converter(new ConverterOptions());
//         return Stream.of(Arguments.of(new BigInteger("0"), real, new AtomicBoolean(false), "BigInteger 0 → false"), Arguments.of(new BigInteger("999"), real, new AtomicBoolean(true), "BigInteger 999 → true"), Arguments.of(new BigDecimal("0.0"), real, new AtomicBoolean(false), "BigDecimal 0.0 → false"), Arguments.of(new BigDecimal("0.001"), real, new AtomicBoolean(true), "BigDecimal 0.001 → true"));
//     }

//     private static Stream<Arguments> stringWhitespaceProvider() {
//         Converter real = new Converter(new ConverterOptions());
//         return Stream.of(Arguments.of("   0   ", real, new AtomicBoolean(false), "String \"   0   \" → false"), Arguments.of("   42  ", real, new AtomicBoolean(true), "String \"   42  \" → true"), Arguments.of("-5", real, new AtomicBoolean(true), "String \"-5\" → true"));
//     }

//     private static Stream<Arguments> invalidStringProvider() {
//         Converter real = new Converter(new ConverterOptions());
//         return Stream.of(Arguments.of("", real, NumberFormatException.class, "Empty string should throw NumberFormatException"), Arguments.of("abc", real, NumberFormatException.class, "Non‑numeric string should throw NumberFormatException"));
//     }

//     private static Stream<Arguments> characterProvider() {
//         Converter real = new Converter(new ConverterOptions());
//         return Stream.of(Arguments.of('0', real, new AtomicBoolean(true), "Character '0' (Unicode 48) → true"), Arguments.of('\u0000', real, new AtomicBoolean(false), "Null character '\\u0000' → false"));
//     }

//     private static Stream<Arguments> dateProvider() {
//         Converter real = new Converter(new ConverterOptions());
//         return Stream.of(Arguments.of(new Date(0L), real, new AtomicBoolean(false), "Date epoch (0 ms) → false"), Arguments.of(new Date(1000L), real, new AtomicBoolean(true), "Date 1000 ms → true"));
//     }

//     private static Stream<Arguments> atomicWrapperProvider() {
//         Converter real = new Converter(new ConverterOptions());
//         return Stream.of(Arguments.of(new AtomicInteger(0), real, new AtomicBoolean(false), "AtomicInteger 0 → false"), Arguments.of(new AtomicInteger(5), real, new AtomicBoolean(true), "AtomicInteger 5 → true"), Arguments.of(new AtomicLong(0L), real, new AtomicBoolean(false), "AtomicLong 0L → false"), Arguments.of(new AtomicLong(-1L), real, new AtomicBoolean(true), "AtomicLong -1L → true"));
//     }

//     private static Stream<Arguments> booleanWrapperProvider() {
//         Converter real = new Converter(new ConverterOptions());
//         return Stream.of(Arguments.of(Boolean.FALSE, real, new AtomicBoolean(false), "Boolean.FALSE → false"), Arguments.of(Boolean.TRUE, real, new AtomicBoolean(true), "Boolean.TRUE → true"));
//     }

    @Test
    void toAtomicBoolean_returnsTrueForNonZeroNumber() {
        Integer source = 42;
        AtomicBoolean result = BooleanConversions.toAtomicBoolean(source, converter);
        assertNotNull(result);
        assertTrue(result.get(), "AtomicBoolean should be true for non‑zero numeric values");
    }

    @Test
    void toAtomicBoolean_returnsFalseForZeroNumber() {
        Long source = 0L;
        AtomicBoolean result = BooleanConversions.toAtomicBoolean(source, converter);
        assertNotNull(result);
        assertFalse(result.get(), "AtomicBoolean should be false for zero numeric values");
    }

    @Test
    void toAtomicBoolean_returnsTrueForNonZeroString() {
        String source = "123";
        AtomicBoolean result = BooleanConversions.toAtomicBoolean(source, converter);
        assertNotNull(result);
        assertTrue(result.get(), "AtomicBoolean should be true for a non‑zero numeric string");
    }

    @Test
    void toAtomicBoolean_returnsFalseForZeroString() {
        String source = "0";
        AtomicBoolean result = BooleanConversions.toAtomicBoolean(source, converter);
        assertNotNull(result);
        assertFalse(result.get(), "AtomicBoolean should be false for a zero numeric string");
    }

    @Test
    void toAtomicBoolean_returnsTrueForBooleanTrue() {
        Boolean source = Boolean.TRUE;
        AtomicBoolean result = BooleanConversions.toAtomicBoolean(source, converter);
        assertNotNull(result);
        assertTrue(result.get(), "AtomicBoolean should be true when source is Boolean.TRUE");
    }

    @Test
    void toAtomicBoolean_returnsFalseForBooleanFalse() {
        Boolean source = Boolean.FALSE;
        AtomicBoolean result = BooleanConversions.toAtomicBoolean(source, converter);
        assertNotNull(result);
        assertFalse(result.get(), "AtomicBoolean should be false when source is Boolean.FALSE");
    }

    @Test
    void toAtomicBoolean_returnsFalseForNull() {
        Object source = null;
        AtomicBoolean result = BooleanConversions.toAtomicBoolean(source, converter);
        assertNotNull(result);
        assertFalse(result.get(), "AtomicBoolean should be false when source is null (converted to 0)");
    }

    // ---------- Group: zero vs non‑zero results ----------
    @ParameterizedTest(name = "{index}: {3}")
    @MethodSource("zeroNonZeroProvider")
    void toAtomicBoolean_zeroNonZeroTests(Object from, Converter conv, Object expected, String description) {
        if (expected instanceof Class) {
            // Expected an exception
            assertThrows((Class<? extends Throwable>) expected, () -> BooleanConversions.toAtomicBoolean(from, conv), description);
        } else {
            AtomicBoolean result = BooleanConversions.toAtomicBoolean(from, conv);
            assertNotNull(result, description);
            assertEquals(((AtomicBoolean) expected).get(), result.get(), description);
        }
    }

    // ---------- Group: primitive numeric types ----------
    @ParameterizedTest(name = "{index}: {3}")
    @MethodSource("primitiveNumericProvider")
    void toAtomicBoolean_primitiveNumericTests(Object from, Converter conv, AtomicBoolean expected, String description) {
        AtomicBoolean result = BooleanConversions.toAtomicBoolean(from, conv);
        assertNotNull(result, description);
        assertEquals(expected.get(), result.get(), description);
    }

    // ---------- Group: BigInteger and BigDecimal ----------
    @ParameterizedTest(name = "{index}: {3}")
    @MethodSource("bigNumberProvider")
    void toAtomicBoolean_bigNumberTests(Object from, Converter conv, AtomicBoolean expected, String description) {
        AtomicBoolean result = BooleanConversions.toAtomicBoolean(from, conv);
        assertNotNull(result, description);
        assertEquals(expected.get(), result.get(), description);
    }

    // ---------- Group: whitespace and sign handling ----------
    @ParameterizedTest(name = "{index}: {3}")
    @MethodSource("stringWhitespaceProvider")
    void toAtomicBoolean_stringWhitespaceTests(String from, Converter conv, AtomicBoolean expected, String description) {
        AtomicBoolean result = BooleanConversions.toAtomicBoolean(from, conv);
        assertNotNull(result, description);
        assertEquals(expected.get(), result.get(), description);
    }

    // ---------- Group: invalid numeric strings ----------
    @ParameterizedTest(name = "{index}: {3}")
    @MethodSource("invalidStringProvider")
    void toAtomicBoolean_invalidStringTests(String from, Converter conv, Class<? extends Throwable> expectedException, String description) {
        assertThrows(expectedException, () -> BooleanConversions.toAtomicBoolean(from, conv), description);
    }

    // ---------- Group: character inputs ----------
    @ParameterizedTest(name = "{index}: {3}")
    @MethodSource("characterProvider")
    void toAtomicBoolean_characterTests(Character from, Converter conv, AtomicBoolean expected, String description) {
        AtomicBoolean result = BooleanConversions.toAtomicBoolean(from, conv);
        assertNotNull(result, description);
        assertEquals(expected.get(), result.get(), description);
    }

    // ---------- Group: Date and temporal types ----------
    @ParameterizedTest(name = "{index}: {3}")
    @MethodSource("dateProvider")
    void toAtomicBoolean_dateTests(Date from, Converter conv, AtomicBoolean expected, String description) {
        AtomicBoolean result = BooleanConversions.toAtomicBoolean(from, conv);
        assertNotNull(result, description);
        assertEquals(expected.get(), result.get(), description);
    }

    // ---------- Group: atomic wrapper types ----------
    @ParameterizedTest(name = "{index}: {3}")
    @MethodSource("atomicWrapperProvider")
    void toAtomicBoolean_atomicWrapperTests(Object from, Converter conv, AtomicBoolean expected, String description) {
        AtomicBoolean result = BooleanConversions.toAtomicBoolean(from, conv);
        assertNotNull(result, description);
        assertEquals(expected.get(), result.get(), description);
    }

    // ---------- Group: Boolean wrapper objects ----------
    @ParameterizedTest(name = "{index}: {3}")
    @MethodSource("booleanWrapperProvider")
    void toAtomicBoolean_booleanWrapperTests(Boolean from, Converter conv, AtomicBoolean expected, String description) {
        AtomicBoolean result = BooleanConversions.toAtomicBoolean(from, conv);
        assertNotNull(result, description);
        assertEquals(expected.get(), result.get(), description);
    }

    // ---------- Group: unsupported object without converter ----------
    @Test
    void toAtomicBoolean_unsupportedObjectWithoutConverter() {
        Object unsupported = new Object();
        assertThrows(ClassCastException.class, () -> BooleanConversions.toAtomicBoolean(unsupported, null), "Unsupported object with null converter should throw ClassCastException");
    }

    // ---------- Group: converter throws unchecked exception ----------
    @Test
    void toAtomicBoolean_converterThrowsUncheckedException() {
        // Mock a converter that throws IllegalStateException on any conversion to Long
        Converter throwingConverter = mock(Converter.class);
        when(throwingConverter.convert(any(), eq(Long.class))).thenThrow(new IllegalStateException("Conversion failed"));
        assertThrows(IllegalStateException.class, () -> BooleanConversions.toAtomicBoolean("any", throwingConverter), "Exception from converter must propagate");
    }

    // ---------- Group: converter returns non‑numeric object ----------
    @Test
    void toAtomicBoolean_converterReturnsNonNumericObject() {
        // Mock a converter that incorrectly returns a String instead of a Number
        Converter badConverter = mock(Converter.class);
        when(badConverter.convert(any(), eq(Long.class))).thenAnswer(invocation -> "123");
        assertThrows(ClassCastException.class, () -> BooleanConversions.toAtomicBoolean("123", badConverter), "Returning non‑numeric object should cause ClassCastException");
    }

    // ---------- Group: numeric overflow in toLong ----------
    @Test
    void toAtomicBoolean_numericOverflowInToLong() {
        // Value larger than Long.MAX_VALUE
        BigDecimal overflow = new BigDecimal("9.223372036854775807E18");
        assertThrows(ArithmeticException.class, () -> BooleanConversions.toAtomicBoolean(overflow, converter), "Overflow should cause ArithmeticException");
    }

    // ---------- Group: unsupported array type without converter ----------
    @Test
    void toAtomicBoolean_unsupportedArrayWithoutConverter() {
        int[] array = new int[] { 1, 2, 3 };
        assertThrows(ClassCastException.class, () -> BooleanConversions.toAtomicBoolean(array, null), "Array input without converter should throw ClassCastException");
    }
}