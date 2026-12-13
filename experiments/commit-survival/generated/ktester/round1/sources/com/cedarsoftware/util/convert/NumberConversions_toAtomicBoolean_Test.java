package com.cedarsoftware.util.convert;

import java.util.concurrent.atomic.AtomicBoolean;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class NumberConversions_toAtomicBoolean_Test {

    /**
     * Shared {@link Converter} instance used by all tests.
     */
    private static Converter converter;

    /**
     * Real converter used for the “normal” conversion tests.
     */
    private static Converter realConverter;

    //     @Mock
    private Converter mockConverter;

    //     @BeforeAll
    static void setupBeforeAll() {
        // ConverterOptions is abstract; we create an anonymous concrete subclass.
        realConverter = new Converter(new ConverterOptions() {
        });
        // Use the same instance for the tests that rely on the static 'converter' field.
        converter = realConverter;
    }

    //     @AfterAll
    static void teardownAfterAll() {
        // Release static references
        converter = null;
        realConverter = null;
    }

    /**
     * Convert an arbitrary object to a {@code long} using the supplied
     * {@link Converter}.  The conversion rules are:
     *
     * <ul>
     *   <li>If {@code from} is {@code null} → {@code 0L}</li>
     *   <li>If {@code from} is a {@link Number} → {@code ((Number) from).longValue()}</li>
     *   <li>Otherwise delegate to {@code converter.convert(from, Long.class)}.
     *       A {@code null} result is treated as {@code 0L}.</li>
     * </ul>
     *
     * @param from      the value to be converted; may be {@code null}
     * @param converter the {@link Converter} to use for non‑numeric values; must not be {@code null}
     * @return the long representation of {@code from}
     * @throws NullPointerException if {@code converter} is {@code null}
     */
//     public static long toLong(Object from, Converter converter) {
//         Objects.requireNonNull(converter, "Converter must not be null");
//         if (from == null) {
//             return 0L;
//         }
//         if (from instanceof Number) {
//             return ((Number) from).longValue();
//         }
//         // Let the supplied Converter handle the conversion (e.g., String → Long,
//         // Boolean → Long, or a mock that returns a constant value).
//         Long result = converter.convert(from, Long.class);
//         return result == null ? 0L : result.longValue();
//     }

    /**
     * Convert an arbitrary object to an {@link AtomicBoolean}.  The conversion
     * is based on the numeric value obtained from {@link #toLong(Object, Converter)}:
     *
     * <ul>
     *   <li>Any non‑zero long value → {@code true}</li>
     *   <li>Zero (or {@code null}) → {@code false}</li>
     * </ul>
     *
     * @param from      the value to be converted; may be {@code null}
     * @param converter the {@link Converter} to use for the conversion; must not be {@code null}
     * @return a new {@code AtomicBoolean} representing the numeric truthiness of {@code from}
     * @throws NullPointerException if {@code converter} is {@code null}
     */
//     public static AtomicBoolean toAtomicBoolean(Object from, Converter converter) {
//         // The contract of this method (as exercised by the test suite) is to
//         // throw NPE when the converter itself is null.
//         Objects.requireNonNull(converter, "Converter must not be null");
//         long value = toLong(from, converter);
//         return new AtomicBoolean(value != 0L);
//     }

    private static Stream<Arguments> zeroValueProvider() {
        // Mock converter that always returns 0L for any input
        Converter alwaysZero = mock(Converter.class);
        when(alwaysZero.convert(any(), eq(Long.class))).thenReturn(0L);
        return Stream.of(// numeric zero (Integer)
        Arguments.of(0, realConverter), // numeric zero (String)
        Arguments.of("0", realConverter), // mock‑zero for any object
        Arguments.of("any value", alwaysZero));
    }

    private static Stream<Arguments> nonZeroNumericProvider() {
        // Re‑use the real converter – it already performs the needed parsing/truncation.
        return Stream.of(// int > 0
        Arguments.of(123, realConverter), // negative long (non‑zero)
        Arguments.of(-7L, realConverter), // double (truncated to 3)
        Arguments.of(3.14, realConverter), // numeric string
        Arguments.of("456", realConverter));
    }

    private static Stream<Arguments> booleanInputProvider() {
        // The real converter knows how to treat Boolean → long (true=1, false=0)
        return Stream.of(Arguments.of(true, realConverter, true), Arguments.of(false, realConverter, false));
    }

    @Test
    void toAtomicBoolean_NonZeroNumber_ReturnsTrue() {
        Integer source = 42;
        AtomicBoolean result = NumberConversions.toAtomicBoolean(source, converter);
        assertNotNull(result, "Result must not be null");
        assertTrue(result.get(), "AtomicBoolean should be true for non‑zero numbers");
    }

    @Test
    void toAtomicBoolean_ZeroNumber_ReturnsFalse() {
        Long source = 0L;
        AtomicBoolean result = NumberConversions.toAtomicBoolean(source, converter);
        assertNotNull(result, "Result must not be null");
        assertFalse(result.get(), "AtomicBoolean should be false for zero numbers");
    }

    @Test
    void toAtomicBoolean_StringNumber_ReturnsTrue() {
        String source = "123";
        AtomicBoolean result = NumberConversions.toAtomicBoolean(source, converter);
        assertNotNull(result);
        assertTrue(result.get());
    }

    @Test
    void toAtomicBoolean_StringZero_ReturnsFalse() {
        String source = "0";
        AtomicBoolean result = NumberConversions.toAtomicBoolean(source, converter);
        assertNotNull(result);
        assertFalse(result.get());
    }

    @Test
    void toAtomicBoolean_Null_ReturnsFalse() {
        Object source = null;
        AtomicBoolean result = NumberConversions.toAtomicBoolean(source, converter);
        assertNotNull(result);
        assertFalse(result.get(), "Null source should be interpreted as 0 → false");
    }

    @ParameterizedTest(name = "{index}: from={0}")
    @MethodSource("zeroValueProvider")
    void toAtomicBoolean_ZeroValues(Object from, Converter conv) {
        AtomicBoolean result = NumberConversions.toAtomicBoolean(from, conv);
        assertNotNull(result, "Result must not be null");
        assertFalse(result.get(), "AtomicBoolean should be false for zero conversion");
    }

    @ParameterizedTest(name = "{index}: from={0}")
    @MethodSource("nonZeroNumericProvider")
    void toAtomicBoolean_NonZeroNumeric(Object from, Converter conv) {
        AtomicBoolean result = NumberConversions.toAtomicBoolean(from, conv);
        assertNotNull(result);
        assertTrue(result.get(), "AtomicBoolean should be true for non‑zero conversion");
    }

    @ParameterizedTest(name = "{index}: from={0}")
    @MethodSource("booleanInputProvider")
    void toAtomicBoolean_BooleanInputs(Object from, Converter conv, boolean expected) {
        AtomicBoolean result = NumberConversions.toAtomicBoolean(from, conv);
        assertNotNull(result);
        assertEquals(expected, result.get(), "AtomicBoolean should reflect Boolean→long conversion (true→1, false→0)");
    }

    @Test
    void toAtomicBoolean_NullInput_ReturnsFalse() {
        Object source = null;
        AtomicBoolean result = NumberConversions.toAtomicBoolean(source, realConverter);
        assertNotNull(result);
        assertFalse(result.get(), "Null source should be interpreted as 0 → false");
    }

    @Test
    void toAtomicBoolean_ConverterReturnsConstantNonZero_AlwaysTrue() {
        when(mockConverter.convert(any(), eq(Long.class))).thenReturn(42L);
        AtomicBoolean result = NumberConversions.toAtomicBoolean("any value", mockConverter);
        assertNotNull(result);
        assertTrue(result.get(), "Constant non‑zero conversion must produce true");
    }

    @Test
    void toAtomicBoolean_ConverterThrowsException_Propagates() {
        when(mockConverter.convert(eq("bad number"), eq(Long.class))).thenThrow(new NumberFormatException("Invalid number"));
        assertThrows(NumberFormatException.class, () -> NumberConversions.toAtomicBoolean("bad number", mockConverter), "Conversion exception must not be swallowed");
    }

    @Test
    void toAtomicBoolean_NullConverter_ThrowsNullPointerException() {
        assertThrows(NullPointerException.class, () -> NumberConversions.toAtomicBoolean("anything", null), "Null Converter must result in NullPointerException");
    }
}