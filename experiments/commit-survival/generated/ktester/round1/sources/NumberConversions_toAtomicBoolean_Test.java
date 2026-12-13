package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.concurrent.atomic.AtomicBoolean;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.api.extension.ExtendWith;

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

    /**
     * Mockito mock that can be programmed per‑test.
     */
    @Mock
    private Converter mockConverter;

    @BeforeAll
    static void setupBeforeAll() {
        // ConverterOptions is abstract; we create an anonymous concrete subclass.
        realConverter = new Converter(new ConverterOptions() {
        });
        // Use the same instance for the tests that rely on the static 'converter' field.
        converter = realConverter;
    }

    @AfterAll
    static void teardownAfterAll() {
        // Release static references
        converter = null;
        realConverter = null;
    }

    private static Stream<Arguments> zeroValueProvider() {
        // Mock converter that always returns 0L for any input
        Converter alwaysZero = mock(Converter.class);
        when(alwaysZero.convert(any(), eq(Long.class))).thenReturn(0L);
        return Stream.of(// numeric zero (Integer)
        Arguments.of(0, realConverter), // numeric zero (String)
        Arguments.of("0", realConverter), // mock‑zero for any object (demonstrates the “converter returns 0” case)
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
        // GIVEN a non‑zero numeric value
        Integer source = 42;
        // WHEN converting to AtomicBoolean
        AtomicBoolean result = NumberConversions.toAtomicBoolean(source, converter);
        // THEN the result should be true
        assertNotNull(result, "Result must not be null");
        assertTrue(result.get(), "AtomicBoolean should be true for non‑zero numbers");
    }

    @Test
    void toAtomicBoolean_ZeroNumber_ReturnsFalse() {
        // GIVEN a zero numeric value
        Long source = 0L;
        // WHEN converting to AtomicBoolean
        AtomicBoolean result = NumberConversions.toAtomicBoolean(source, converter);
        // THEN the result should be false
        assertNotNull(result, "Result must not be null");
        assertFalse(result.get(), "AtomicBoolean should be false for zero numbers");
    }

    @Test
    void toAtomicBoolean_StringNumber_ReturnsTrue() {
        // GIVEN a numeric string that represents a non‑zero value
        String source = "123";
        // WHEN converting to AtomicBoolean
        AtomicBoolean result = NumberConversions.toAtomicBoolean(source, converter);
        // THEN the result should be true
        assertNotNull(result);
        assertTrue(result.get());
    }

    @Test
    void toAtomicBoolean_StringZero_ReturnsFalse() {
        // GIVEN a numeric string that represents zero
        String source = "0";
        // WHEN converting to AtomicBoolean
        AtomicBoolean result = NumberConversions.toAtomicBoolean(source, converter);
        // THEN the result should be false
        assertNotNull(result);
        assertFalse(result.get());
    }

    @Test
    void toAtomicBoolean_Null_ReturnsFalse() {
        // GIVEN a null source value
        Object source = null;
        // WHEN converting to AtomicBoolean
        AtomicBoolean result = NumberConversions.toAtomicBoolean(source, converter);
        // THEN the result should be false (toLong(null) yields 0)
        assertNotNull(result);
        assertFalse(result.get());
    }

    /* --------------------------------------------------------------
     *  Zero‑value group
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: from={0}")
    @MethodSource("zeroValueProvider")
    void toAtomicBoolean_ZeroValues(Object from, Converter converter) {
        // WHEN converting
        AtomicBoolean result = NumberConversions.toAtomicBoolean(from, converter);
        // THEN the result must be false
        assertNotNull(result, "Result must not be null");
        assertFalse(result.get(), "AtomicBoolean should be false for zero conversion");
    }

    /* --------------------------------------------------------------
     *  Non‑zero numeric values group
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: from={0}")
    @MethodSource("nonZeroNumericProvider")
    void toAtomicBoolean_NonZeroNumeric(Object from, Converter converter) {
        // WHEN converting
        AtomicBoolean result = NumberConversions.toAtomicBoolean(from, converter);
        // THEN the result must be true
        assertNotNull(result);
        assertTrue(result.get(), "AtomicBoolean should be true for non‑zero conversion");
    }

    /* --------------------------------------------------------------
     *  Boolean inputs group
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: from={0}")
    @MethodSource("booleanInputProvider")
    void toAtomicBoolean_BooleanInputs(Object from, Converter converter, boolean expected) {
        AtomicBoolean result = NumberConversions.toAtomicBoolean(from, converter);
        assertNotNull(result);
        assertEquals(expected, result.get(), "AtomicBoolean should reflect Boolean→long conversion (true→1, false→0)");
    }

    /* --------------------------------------------------------------
     *  Null input group
     * -------------------------------------------------------------- */
    @Test
    void toAtomicBoolean_NullInput_ReturnsFalse() {
        // GIVEN a null source value and a real converter (which treats null as 0)
        Object source = null;
        // WHEN converting
        AtomicBoolean result = NumberConversions.toAtomicBoolean(source, realConverter);
        // THEN false
        assertNotNull(result);
        assertFalse(result.get(), "Null source should be interpreted as 0 → false");
    }

    /* --------------------------------------------------------------
     *  Converter returns constant non‑zero
     * -------------------------------------------------------------- */
    @Test
    void toAtomicBoolean_ConverterReturnsConstantNonZero_AlwaysTrue() {
        // Mock converter that always yields 42L irrespective of the input
        when(mockConverter.convert(any(), eq(Long.class))).thenReturn(42L);
        AtomicBoolean result = NumberConversions.toAtomicBoolean("any value", mockConverter);
        assertNotNull(result);
        assertTrue(result.get(), "Constant non‑zero conversion must produce true");
    }

    /* --------------------------------------------------------------
     *  Converter throws exception
     * -------------------------------------------------------------- */
    @Test
    void toAtomicBoolean_ConverterThrowsException_Propagates() {
        // Mock converter that throws NumberFormatException for a specific bad input
        when(mockConverter.convert(eq("bad number"), eq(Long.class))).thenThrow(new NumberFormatException("Invalid number"));
        // The exception should propagate out of toAtomicBoolean
        assertThrows(NumberFormatException.class, () -> NumberConversions.toAtomicBoolean("bad number", mockConverter), "Conversion exception must not be swallowed");
    }

    @Test
    void toAtomicBoolean_NullConverter_ThrowsNullPointerException() {
        // Passing a null Converter should cause an NPE when NumberConversions tries to use it
        assertThrows(NullPointerException.class, () -> NumberConversions.toAtomicBoolean("anything", null), "Null Converter must result in NullPointerException");
    }
}
