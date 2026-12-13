package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Stream;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class NumberConversions_isIntTypeNotZero_Test {

    /* --------------------------------------------------------------------- *
     *  Helper functional interface to configure a mock Converter            *
     * --------------------------------------------------------------------- */
    @FunctionalInterface
    private interface MockConfigurer {

        void configure(Converter converter);
    }

    /**
     * Normal (non‑exception) cases.
     */
    private static Stream<Arguments> provideNormalCases() {
        return Stream.of(// 1) non‑zero integer value → true
        Arguments.of(5, (MockConfigurer) c -> when(c.convert(eq(5), eq(Long.class))).thenReturn(5L), true, null, "Non‑zero integer value should be converted to 5L and return true"), // 2) zero integer value → false
        Arguments.of(0, (MockConfigurer) c -> when(c.convert(eq(0), eq(Long.class))).thenReturn(0L), false, null, "Zero integer value should be converted to 0L and return false"), // 3) non‑zero numeric string → true
        Arguments.of("123", (MockConfigurer) c -> when(c.convert(eq("123"), eq(Long.class))).thenReturn(123L), true, null, "String \"123\" parses to 123L → true"), // 4) zero numeric string → false
        Arguments.of("0", (MockConfigurer) c -> when(c.convert(eq("0"), eq(Long.class))).thenReturn(0L), false, null, "String \"0\" parses to 0L → false"), // 5) null input with converter returning 0L → false
        Arguments.of(null, (MockConfigurer) c -> when(c.convert(isNull(), eq(Long.class))).thenReturn(0L), false, null, "Null input, converter returns 0L → false"), // 6) negative integer → true
        Arguments.of(-5, (MockConfigurer) c -> when(c.convert(eq(-5), eq(Long.class))).thenReturn(-5L), true, null, "Negative integer -5 converts to -5L → true"), // 7) Long.MAX_VALUE → true
        Arguments.of(Long.MAX_VALUE, (MockConfigurer) c -> when(c.convert(eq(Long.MAX_VALUE), eq(Long.class))).thenReturn(Long.MAX_VALUE), true, null, "Long.MAX_VALUE is non‑zero → true"), // 8) Long.MIN_VALUE → true
        Arguments.of(Long.MIN_VALUE, (MockConfigurer) c -> when(c.convert(eq(Long.MIN_VALUE), eq(Long.class))).thenReturn(Long.MIN_VALUE), true, null, "Long.MIN_VALUE is non‑zero → true"), // 9) AtomicInteger(0) → false
        Arguments.of(new AtomicInteger(0), (MockConfigurer) c -> when(c.convert(any(AtomicInteger.class), eq(Long.class))).thenReturn(0L), false, null, "AtomicInteger holding 0 converts to 0L → false"), //10) AtomicLong(42) → true
        Arguments.of(new AtomicLong(42L), (MockConfigurer) c -> when(c.convert(any(AtomicLong.class), eq(Long.class))).thenReturn(42L), true, null, "AtomicLong holding 42 converts to 42L → true"), //11) BigInteger(0) → false
        Arguments.of(new BigInteger("0"), (MockConfigurer) c -> when(c.convert(any(BigInteger.class), eq(Long.class))).thenReturn(0L), false, null, "BigInteger zero converts to 0L → false"), //12) BigDecimal(123.456) → true (truncates to 123L)
        Arguments.of(new BigDecimal("123.456"), (MockConfigurer) c -> when(c.convert(any(BigDecimal.class), eq(Long.class))).thenReturn(123L), true, null, "BigDecimal 123.456 truncates to 123L → true"), //13) String with whitespace → true
        Arguments.of("   7   ", (MockConfigurer) c -> when(c.convert(eq("   7   "), eq(Long.class))).thenReturn(7L), true, null, "String \"   7   \" trims and parses to 7L → true"), //14) Double.NaN → false (longValue() yields 0)
        Arguments.of(Double.NaN, (MockConfigurer) c -> when(c.convert(eq(Double.NaN), eq(Long.class))).thenReturn(0L), false, null, "Double.NaN converted via longValue() yields 0L → false"), //15) Converter always returns 0L regardless of input → false
        Arguments.of("anyObject", (MockConfigurer) c -> when(c.convert(any(), eq(Long.class))).thenReturn(0L), false, null, "Converter unconditionally returns 0L → false"));
    }

    /**
     * Cases where the Converter argument itself is null.
     */
    private static Stream<Arguments> provideNullConverterCases() {
        return Stream.of(// 16) non‑null from value, null converter → NPE
        Arguments.of(42, false, "Passing a null Converter should cause NullPointerException"), // 17) null from value, null converter → NPE (the method still tries to call the converter)
        Arguments.of(null, false, "Passing a null Converter with null input should cause NullPointerException"));
    }

    @Test
    @DisplayName("Returns true when the supplied value converts to a non‑zero long")
    void returnsTrueWhenNonZeroLong() {
        Long from = 5L;
        Converter converter = null;
        boolean result = NumberConversions.isIntTypeNotZero(from, converter);
        assertTrue(result, "Non‑zero long should be reported as not zero");
    }

    @Test
    @DisplayName("Returns false when the supplied value converts to zero long")
    void returnsFalseWhenZeroLong() {
        Long from = 0L;
        Converter converter = null;
        boolean result = NumberConversions.isIntTypeNotZero(from, converter);
        assertFalse(result, "Zero long should be reported as zero");
    }

    @Test
    @DisplayName("Returns false when the supplied value is null")
    void returnsFalseWhenNull() {
        Object from = null;
        Converter converter = null;
        boolean result = NumberConversions.isIntTypeNotZero(from, converter);
        assertFalse(result, "Null input should be treated as zero");
    }

    @Test
    @DisplayName("Works with Integer values (auto‑boxed to Long internally)")
    void worksWithIntegerValues() {
        Integer from = 42;
        Converter converter = null;
        boolean result = NumberConversions.isIntTypeNotZero(from, converter);
        assertTrue(result, "Non‑zero Integer should be reported as not zero");
    }

    /* --------------------------------------------------------------------- *
     *  Parameterized test covering all “normal” (non‑exception) cases       *
     * --------------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {4}")
    @MethodSource("provideNormalCases")
    void testIsIntTypeNotZero_normal(Object from, MockConfigurer configurer, Boolean expectedResult, Class<? extends Throwable> expectedException, String description) {
        Converter converter = mock(Converter.class);
        if (configurer != null) {
            configurer.configure(converter);
        }
        if (expectedException != null) {
            assertThrows(expectedException, () -> NumberConversions.isIntTypeNotZero(from, converter), description);
        } else {
            boolean actual = NumberConversions.isIntTypeNotZero(from, converter);
            assertEquals(expectedResult, actual, description);
        }
    }

    /* --------------------------------------------------------------------- *
     *  Parameterized test for cases where the Converter argument itself is *
     *  null – we expect a NullPointerException because toLong will try   *
     *  to invoke a method on the null reference.                           *
     * --------------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("provideNullConverterCases")
    void testIsIntTypeNotZero_nullConverter(Object from, Boolean expectedResult, String description) {
        assertThrows(NullPointerException.class, () -> NumberConversions.isIntTypeNotZero(from, null), description);
    }

    @Test
    @DisplayName("Exception from Converter propagates (IllegalArgumentException)")
    void exceptionPropagation_illegalArgument() {
        Object from = new Object();
        Converter converter = mock(Converter.class);
        when(converter.convert(eq(from), eq(Long.class))).thenThrow(new IllegalArgumentException("bad argument"));
        assertThrows(IllegalArgumentException.class, () -> NumberConversions.isIntTypeNotZero(from, converter), "IllegalArgumentException should propagate unchanged");
    }

    @Test
    @DisplayName("Converter returns null → NullPointerException due to unboxing")
    void converterReturnsNull_causesNPE() {
        Object from = 123;
        Converter converter = mock(Converter.class);
        when(converter.convert(eq(123), eq(Long.class))).thenReturn(null);
        assertThrows(NullPointerException.class, () -> NumberConversions.isIntTypeNotZero(from, converter), "Null return from converter should cause NPE when unboxed to primitive long");
    }

    @Test
    @DisplayName("Converter returns incompatible type → ClassCastException")
    void converterReturnsIncompatibleType() {
        Object from = new Object();
        Converter converter = mock(Converter.class);
        // Force a ClassCastException by returning a String cast to Long (unchecked)
        when(converter.convert(eq(from), eq(Long.class))).thenReturn((Long) (Object) "not-a-long");
        assertThrows(ClassCastException.class, () -> NumberConversions.isIntTypeNotZero(from, converter), "Returning a String instead of Long should cause ClassCastException");
    }

    @Test
    @DisplayName("Converter throws NumberFormatException for non‑numeric string")
    void converterThrowsNumberFormatException() {
        String from = "abc";
        Converter converter = mock(Converter.class);
        when(converter.convert(eq("abc"), eq(Long.class))).thenThrow(new NumberFormatException("For input string: \"abc\""));
        assertThrows(NumberFormatException.class, () -> NumberConversions.isIntTypeNotZero(from, converter), "NumberFormatException should propagate");
    }

    @Test
    @DisplayName("Converter throws unchecked IllegalStateException")
    void converterThrowsIllegalStateException() {
        AtomicInteger from = new AtomicInteger(5);
        Converter converter = mock(Converter.class);
        when(converter.convert(eq(from), eq(Long.class))).thenThrow(new IllegalStateException("illegal state"));
        assertThrows(IllegalStateException.class, () -> NumberConversions.isIntTypeNotZero(from, converter), "IllegalStateException should propagate unchanged");
    }
}
