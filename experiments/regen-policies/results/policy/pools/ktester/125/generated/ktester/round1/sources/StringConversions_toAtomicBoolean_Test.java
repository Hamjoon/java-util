package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.concurrent.atomic.AtomicBoolean;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class StringConversions_toAtomicBoolean_Test {

    /**
     * The {@link Converter} instance used for all tests.
     */
    private Converter converter;

    /**
     * Dummy class that should be converted to {@code true}.
     */
    static final class CustomTrue {
    }

    /**
     * Dummy class that should be converted to {@code false}.
     */
    static final class CustomFalse {
    }

    /**
     * Dummy class that the default converter cannot handle.
     */
    static final class CustomUnsupported {
    }

    /**
     * Dummy class that forces the supplied converter to throw a runtime exception.
     */
    static final class CustomExceptionThrower {
    }

    @BeforeEach
    void setupBeforeEach() {
        // The library’s Converter now requires a ConverterOptions instance.
        // Using a fresh, default‑configured options object gives us the standard conversion rules.
//         converter = new Converter(new ConverterOptions());
    }

    /**
     * Provides a stream of arguments covering all cases described in the supplied JSON.
     * Each argument consists of:
     *   - the source object (may be null)
     *   - a {@link Converter} (real, null, or a Mockito mock)
     *   - the expected outcome: either an {@link AtomicBoolean} with a specific value
     *     or a {@link Class} representing an expected exception type.
     */
//     static Stream<org.junit.jupiter.params.provider.Arguments> conversionCases() {
//         // Real converter for the majority of cases – using default options.
//         Converter realConverter = new Converter(new ConverterOptions());
//         // Mock converters for custom‑type scenarios
//         Converter trueMock = mock(Converter.class);
//         when(trueMock.convert(any(CustomTrue.class), eq(Boolean.class))).thenReturn(Boolean.TRUE);
//         when(trueMock.convert(any(CustomFalse.class), eq(Boolean.class))).thenReturn(Boolean.FALSE);
//         when(trueMock.convert(any(CustomExceptionThrower.class), eq(Boolean.class))).thenThrow(new RuntimeException("forced exception"));
//         // A mock that simply throws IllegalArgumentException for unsupported types
//         Converter unsupportedMock = mock(Converter.class);
//         when(unsupportedMock.convert(any(CustomUnsupported.class), eq(Boolean.class))).thenThrow(new IllegalArgumentException("unsupported type"));
//         return Stream.of(// Null source, null converter
//         org.junit.jupiter.params.provider.Arguments.of(null, null, new AtomicBoolean(false)), // Boolean true/false with null converter (real conversion path)
//         org.junit.jupiter.params.provider.Arguments.of(Boolean.TRUE, null, new AtomicBoolean(true)), org.junit.jupiter.params.provider.Arguments.of(Boolean.FALSE, null, new AtomicBoolean(false)), // Various string cases (case‑insensitive)
//         org.junit.jupiter.params.provider.Arguments.of("true", null, new AtomicBoolean(true)), org.junit.jupiter.params.provider.Arguments.of("FALSE", null, new AtomicBoolean(false)), org.junit.jupiter.params.provider.Arguments.of("TrUe", null, new AtomicBoolean(true)), org.junit.jupiter.params.provider.Arguments.of("yes", null, new AtomicBoolean(false)), // Numeric primitives and wrappers
//         org.junit.jupiter.params.provider.Arguments.of(Integer.valueOf(1), null, new AtomicBoolean(true)), org.junit.jupiter.params.provider.Arguments.of(Integer.valueOf(0), null, new AtomicBoolean(false)), org.junit.jupiter.params.provider.Arguments.of(Long.valueOf(0L), null, new AtomicBoolean(false)), org.junit.jupiter.params.provider.Arguments.of(Long.valueOf(5L), null, new AtomicBoolean(true)), org.junit.jupiter.params.provider.Arguments.of(Double.valueOf(0.0), null, new AtomicBoolean(false)), org.junit.jupiter.params.provider.Arguments.of(Double.valueOf(-2.5), null, new AtomicBoolean(true)), org.junit.jupiter.params.provider.Arguments.of(Short.valueOf((short) 0), null, new AtomicBoolean(false)), org.junit.jupiter.params.provider.Arguments.of(Short.valueOf((short) 2), null, new AtomicBoolean(true)), // BigInteger / BigDecimal
//         org.junit.jupiter.params.provider.Arguments.of(BigInteger.ZERO, null, new AtomicBoolean(false)), org.junit.jupiter.params.provider.Arguments.of(BigInteger.ONE, null, new AtomicBoolean(true)), org.junit.jupiter.params.provider.Arguments.of(BigDecimal.ZERO, null, new AtomicBoolean(false)), org.junit.jupiter.params.provider.Arguments.of(BigDecimal.ONE, null, new AtomicBoolean(true)), // Empty / whitespace strings
//         org.junit.jupiter.params.provider.Arguments.of("", null, new AtomicBoolean(false)), org.junit.jupiter.params.provider.Arguments.of("   ", null, new AtomicBoolean(false)), org.junit.jupiter.params.provider.Arguments.of(" true ", null, new AtomicBoolean(false)), org.junit.jupiter.params.provider.Arguments.of("false ", null, new AtomicBoolean(false)), // Custom objects with supplied mock converters
//         org.junit.jupiter.params.provider.Arguments.of(new CustomTrue(), trueMock, new AtomicBoolean(true)), org.junit.jupiter.params.provider.Arguments.of(new CustomFalse(), trueMock, new AtomicBoolean(false)), org.junit.jupiter.params.provider.Arguments.of(new CustomExceptionThrower(), trueMock, RuntimeException.class), // Unsupported custom object without a converter – expect IllegalArgumentException
//         org.junit.jupiter.params.provider.Arguments.of(new CustomUnsupported(), null, IllegalArgumentException.class), // Source already an AtomicBoolean – should be interpreted as true
//         org.junit.jupiter.params.provider.Arguments.of(new AtomicBoolean(true), null, new AtomicBoolean(true)));
//     }

    @Test
    void toAtomicBoolean_fromBooleanTrue_returnsTrue() {
        Boolean source = Boolean.TRUE;
        AtomicBoolean result = StringConversions.toAtomicBoolean(source, converter);
        assertNotNull(result);
        assertTrue(result.get(), "AtomicBoolean should contain true for Boolean.TRUE");
    }

    @Test
    void toAtomicBoolean_fromStringTrue_returnsTrue() {
        String source = "true";
        AtomicBoolean result = StringConversions.toAtomicBoolean(source, converter);
        assertNotNull(result);
        assertTrue(result.get(), "AtomicBoolean should contain true for \"true\" string");
    }

    @Test
    void toAtomicBoolean_fromIntegerOne_returnsTrue() {
        Integer source = 1;
        AtomicBoolean result = StringConversions.toAtomicBoolean(source, converter);
        assertNotNull(result);
        assertTrue(result.get(), "AtomicBoolean should contain true for integer 1");
    }

    @Test
    void toAtomicBoolean_fromBooleanFalse_returnsFalse() {
        Boolean source = Boolean.FALSE;
        AtomicBoolean result = StringConversions.toAtomicBoolean(source, converter);
        assertNotNull(result);
        assertFalse(result.get(), "AtomicBoolean should contain false for Boolean.FALSE");
    }

    @Test
    void toAtomicBoolean_fromStringFalse_returnsFalse() {
        String source = "false";
        AtomicBoolean result = StringConversions.toAtomicBoolean(source, converter);
        assertNotNull(result);
        assertFalse(result.get(), "AtomicBoolean should contain false for \"false\" string");
    }

    @Test
    void toAtomicBoolean_fromIntegerZero_returnsFalse() {
        Integer source = 0;
        AtomicBoolean result = StringConversions.toAtomicBoolean(source, converter);
        assertNotNull(result);
        assertFalse(result.get(), "AtomicBoolean should contain false for integer 0");
    }

    @Test
    void toAtomicBoolean_fromNull_returnsFalseAtomicBoolean() {
        Object source = null;
        AtomicBoolean result = StringConversions.toAtomicBoolean(source, converter);
        assertNotNull(result);
        assertFalse(result.get(), "AtomicBoolean should be false when source is null (per Converter contract)");
    }

    @Test
    void toAtomicBoolean_fromStringNumericOne_returnsTrue() {
        String source = "1";
        AtomicBoolean result = StringConversions.toAtomicBoolean(source, converter);
        assertNotNull(result);
        assertTrue(result.get(), "AtomicBoolean should interpret numeric string \"1\" as true");
    }

    @Test
    void toAtomicBoolean_fromStringNumericZero_returnsFalse() {
        String source = "0";
        AtomicBoolean result = StringConversions.toAtomicBoolean(source, converter);
        assertNotNull(result);
        assertFalse(result.get(), "AtomicBoolean should interpret numeric string \"0\" as false");
    }

    @ParameterizedTest(name = "[{index}] from={0}, converter={1}")
    @MethodSource("conversionCases")
    void toAtomicBoolean_parameterized(Object from, Converter suppliedConverter, Object expected) {
        // -------------------------------------------------
        // Arrange
        // -------------------------------------------------
        Converter usedConverter = suppliedConverter;
        // -------------------------------------------------
        // Act / Assert
        // -------------------------------------------------
        if (expected instanceof Class && Throwable.class.isAssignableFrom((Class<?>) expected)) {
            // Expected an exception – verify that it propagates
            Class<? extends Throwable> exClass = (Class<? extends Throwable>) expected;
            Throwable thrown = assertThrows(exClass, () -> StringConversions.toAtomicBoolean(from, usedConverter), () -> "Expected exception " + exClass.getSimpleName() + " for input: " + from);
            assertNotNull(thrown.getMessage());
        } else {
            AtomicBoolean result = StringConversions.toAtomicBoolean(from, usedConverter);
            assertNotNull(result, "Resulting AtomicBoolean must not be null");
            AtomicBoolean expectedAtomic = (AtomicBoolean) expected;
            assertEquals(expectedAtomic.get(), result.get(), () -> "AtomicBoolean value mismatch for input: " + from);
        }
    }
}