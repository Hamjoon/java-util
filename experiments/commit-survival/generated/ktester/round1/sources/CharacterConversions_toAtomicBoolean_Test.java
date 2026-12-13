package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.concurrent.atomic.AtomicBoolean;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CharacterConversions_toAtomicBoolean_Test {

    /**
     * A shared {@link Converter} instance used for all tests.
     */
    private static Converter converter;

    /**
     * A shared real {@link Converter} instance used for the majority of tests.
     */
    private static Converter defaultConverter;

    /**
     * Simple placeholder class used to represent a user‑defined type.
     */
    private static final class CustomObject {
        // No fields or methods – just a distinct type for testing.
    }

    @BeforeAll
    static void setupBeforeAll() {
        // The Converter now requires a ConverterOptions instance.
        // An empty options object gives the default behaviour.
//         converter = new Converter(new ConverterOptions());
    }

    /**
     * Supplies the standard conversion scenarios extracted from the JSON test matrix.
     */
    private static Stream<Arguments> provideStandardConversionCases() {
        return Stream.of(// null input (converter may be null)
        Arguments.of(null, null, false, "null source should be treated as false"), // Boolean literals
        Arguments.of(Boolean.TRUE, null, true, "Boolean.TRUE should propagate as true"), Arguments.of(Boolean.FALSE, null, false, "Boolean.FALSE should propagate as false"), // String literals (case‑insensitive)
        Arguments.of("true", null, true, "\"true\" (any case) should be true"), Arguments.of("TRUE", null, true, "\"TRUE\" should be true"), Arguments.of("false", null, false, "\"false\" (any case) should be false"), Arguments.of("FALSE", null, false, "\"FALSE\" should be false"), Arguments.of("TrUe", null, true, "Mixed‑case \"TrUe\" should be true"), Arguments.of("yes", null, false, "\"yes\" is not a boolean literal, should be false"), Arguments.of("1", null, false, "Numeric string \"1\" is not a boolean literal, should be false"), Arguments.of("", null, false, "Empty string should be false"), Arguments.of("   true   ", null, false, "String with surrounding whitespace is not a strict literal, should be false"), // Numeric types
        Arguments.of(0, null, false, "Integer zero should be false"), Arguments.of(1, null, true, "Integer non‑zero should be true"), Arguments.of(42, null, true, "Any non‑zero Integer should be true"), Arguments.of(0L, null, false, "Long zero should be false"), Arguments.of(123L, null, true, "Non‑zero Long should be true"), Arguments.of(0.0d, null, false, "Double zero should be false"), Arguments.of(-0.0d, null, false, "Negative zero double should be false"), Arguments.of(3.14d, null, true, "Non‑zero Double should be true"), // BigInteger / BigDecimal
        Arguments.of(new BigInteger("0"), null, false, "BigInteger zero should be false"), Arguments.of(new BigInteger("12345678901234567890"), null, true, "Non‑zero BigInteger should be true"), Arguments.of(new BigDecimal("0.0"), null, false, "BigDecimal zero should be false"), Arguments.of(new BigDecimal("0.0001"), null, true, "Non‑zero BigDecimal should be true"), // AtomicBoolean (not a Boolean)
        Arguments.of(new AtomicBoolean(true), null, false, "AtomicBoolean instance should be treated as unsupported, thus false"), // Arbitrary object without a converter
        Arguments.of(new Object(), null, false, "Plain Object without converter should be false"));
    }

    private static Stream<Arguments> provideMockConverterCases() {
        // The source object is a custom type that the built‑in conversion does not handle.
        CustomObject custom = new CustomObject();
        return Stream.of(Arguments.of(custom, mock(Converter.class), true, true, "Mock converter returns true for unsupported object"), Arguments.of(custom, mock(Converter.class), false, false, "Mock converter returns false for unsupported object"));
    }

    @Test
    void toAtomicBoolean_fromBooleanTrue_returnsTrue() {
        AtomicBoolean result = CharacterConversions.toAtomicBoolean(Boolean.TRUE, converter);
        assertNotNull(result);
        assertTrue(result.get(), "AtomicBoolean should contain true for Boolean.TRUE input");
    }

    @Test
    void toAtomicBoolean_fromBooleanFalse_returnsFalse() {
        AtomicBoolean result = CharacterConversions.toAtomicBoolean(Boolean.FALSE, converter);
        assertNotNull(result);
        assertFalse(result.get(), "AtomicBoolean should contain false for Boolean.FALSE input");
    }

    @Test
    void toAtomicBoolean_fromStringTrue_returnsTrue() {
        AtomicBoolean result = CharacterConversions.toAtomicBoolean("true", converter);
        assertNotNull(result);
        assertTrue(result.get(), "AtomicBoolean should contain true for \"true\" string input");
    }

    @Test
    void toAtomicBoolean_fromStringFalse_returnsFalse() {
        AtomicBoolean result = CharacterConversions.toAtomicBoolean("false", converter);
        assertNotNull(result);
        assertFalse(result.get(), "AtomicBoolean should contain false for \"false\" string input");
    }

    @Test
    void toAtomicBoolean_fromIntegerOne_returnsTrue() {
        AtomicBoolean result = CharacterConversions.toAtomicBoolean(1, converter);
        assertNotNull(result);
        assertTrue(result.get(), "AtomicBoolean should contain true for integer 1 input");
    }

    @Test
    void toAtomicBoolean_fromIntegerZero_returnsFalse() {
        AtomicBoolean result = CharacterConversions.toAtomicBoolean(0, converter);
        assertNotNull(result);
        assertFalse(result.get(), "AtomicBoolean should contain false for integer 0 input");
    }

    @Test
    void toAtomicBoolean_fromNull_returnsFalse() {
        AtomicBoolean result = CharacterConversions.toAtomicBoolean(null, converter);
        assertNotNull(result);
        assertFalse(result.get(), "AtomicBoolean should contain false when source is null");
    }

    @Test
    void toAtomicBoolean_fromUnsupportedObject_returnsFalse() {
        // An object that has no explicit boolean conversion; the default conversion yields false.
        Object unknown = new Object();
        AtomicBoolean result = CharacterConversions.toAtomicBoolean(unknown, converter);
        assertNotNull(result);
        assertFalse(result.get(), "AtomicBoolean should contain false for an unsupported object");
    }

    /**
     * Parameterized test covering all inputs that rely solely on the internal
     * {@code toBoolean} logic (i.e., no custom {@link Converter} is consulted).
     */
    @ParameterizedTest(name = "{index}: {4}")
    @MethodSource("provideStandardConversionCases")
    void toAtomicBoolean_standardConversions(Object from, Converter converter, boolean expectedValue, String description) {
        AtomicBoolean result = CharacterConversions.toAtomicBoolean(from, converter);
        assertNotNull(result, "Resulting AtomicBoolean must never be null");
        assertEquals(expectedValue, result.get(), () -> "Unexpected boolean value for case: " + description);
    }

    /**
     * Tests that a supplied {@link Converter} is consulted when the source
     * object cannot be directly converted. The mock returns {@code Boolean.TRUE}
     * or {@code Boolean.FALSE} as configured.
     */
    @ParameterizedTest(name = "{index}: mock returns {2}")
    @MethodSource("provideMockConverterCases")
    void toAtomicBoolean_withMockConverter(Object from, Converter mockConverter, boolean mockResult, boolean expectedAtomicValue, String description) {
        // Configure the mock to return the desired Boolean when its convert method is called.
        when(mockConverter.convert(eq(from), eq(Boolean.class))).thenReturn(mockResult);
        AtomicBoolean result = CharacterConversions.toAtomicBoolean(from, mockConverter);
        assertNotNull(result, "Result should never be null");
        assertEquals(expectedAtomicValue, result.get(), () -> "Unexpected result for case: " + description);
    }

    @Test
    void toAtomicBoolean_converterThrowsRuntimeException_propagates() {
        Converter mock = mock(Converter.class);
        CustomObject src = new CustomObject();
        when(mock.convert(eq(src), eq(Boolean.class))).thenThrow(new RuntimeException("boom"));
        RuntimeException ex = assertThrows(RuntimeException.class, () -> CharacterConversions.toAtomicBoolean(src, mock));
        assertEquals("boom", ex.getMessage());
    }

    @Test
    void toAtomicBoolean_converterReturnsNull_throwsNullPointerException() {
        Converter mock = mock(Converter.class);
        CustomObject src = new CustomObject();
        // Simulate a converter that returns null (illegal for Boolean conversion)
        when(mock.convert(eq(src), eq(Boolean.class))).thenReturn(null);
        assertThrows(NullPointerException.class, () -> CharacterConversions.toAtomicBoolean(src, mock));
    }

    @Test
    void toAtomicBoolean_converterThrowsIllegalArgumentException_propagates() {
        Converter mock = mock(Converter.class);
        CustomObject src = new CustomObject();
        when(mock.convert(eq(src), eq(Boolean.class))).thenThrow(new IllegalArgumentException("bad arg"));
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> CharacterConversions.toAtomicBoolean(src, mock));
        assertEquals("bad arg", ex.getMessage());
    }

    @Test
    void toAtomicBoolean_converterThrowsError_propagates() {
        Converter mock = mock(Converter.class);
        CustomObject src = new CustomObject();
        when(mock.convert(eq(src), eq(Boolean.class))).thenThrow(new AssertionError("assertion failed"));
        AssertionError err = assertThrows(AssertionError.class, () -> CharacterConversions.toAtomicBoolean(src, mock));
        assertEquals("assertion failed", err.getMessage());
    }
}