package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.mockito.MockedStatic;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class BigDecimalConversions_toUUID_Test {

    private Converter converter;

    @BeforeEach
    void setupBeforeEach() {
        // Converter can be instantiated with default options – no external resources are required.
        // ConverterOptions is abstract, so we create an anonymous concrete subclass.
        converter = new Converter(new ConverterOptions() {
        });
    }

    /**
     * Supplies arguments for {@link #toUUID_ValidConversions}.
     */
    private static Stream<Arguments> validConversionProvider() {
        // Positive number – the exact UUID value is irrelevant, we just need a non‑null instance.
        UUID positiveUuid = UUID.randomUUID();
        // Zero – a UUID with both long components equal to 0.
        UUID zeroUuid = new UUID(0L, 0L);
        // Negative number – again any non‑null UUID is acceptable.
        UUID negativeUuid = UUID.randomUUID();
        return Stream.of(Arguments.of("Positive BigDecimal conversion", new BigDecimal("12345678901234567890"), mock(Converter.class), positiveUuid), Arguments.of("Zero BigDecimal conversion (non‑null converter)", BigDecimal.ZERO, mock(Converter.class), zeroUuid), Arguments.of("Negative BigDecimal conversion", new BigDecimal("-9876543210987654321"), mock(Converter.class), negativeUuid), Arguments.of("Zero BigDecimal conversion with null converter", BigDecimal.ZERO, null, zeroUuid));
    }

    private static Stream<Arguments> errorHandlingProvider() {
        return Stream.of(Arguments.of("Null 'from' argument should cause NullPointerException", null, mock(Converter.class), NullPointerException.class), Arguments.of("Non‑BigDecimal 'from' argument should cause ClassCastException", Integer.valueOf(42), mock(Converter.class), ClassCastException.class));
    }

    @Test
    void toUUID_WithValidBigDecimal_DelegatesToBigIntegerConversions() {
        // GIVEN
        BigDecimal source = new BigDecimal("12345678901234567890");
        BigInteger expectedBigInt = source.toBigInteger();
        UUID expectedUuid = UUID.randomUUID();
        // Mock the static method BigIntegerConversions.toUUID(...)
        try (MockedStatic<BigIntegerConversions> mocked = mockStatic(BigIntegerConversions.class)) {
            // WHEN the static method is called, return the expected UUID
            mocked.when(() -> BigIntegerConversions.toUUID(expectedBigInt, converter)).thenReturn(expectedUuid);
            // WHEN
            UUID actual = BigDecimalConversions.toUUID(source, converter);
            // THEN
            assertEquals(expectedUuid, actual, "The UUID returned by toUUID should match the mocked value");
            // Verify that the static method was invoked exactly once with the correct arguments
            mocked.verify(() -> BigIntegerConversions.toUUID(expectedBigInt, converter), times(1));
        }
    }

    @Test
    void toUUID_WithNullSource_ThrowsNullPointerException() {
        // GIVEN
        BigDecimal source = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> BigDecimalConversions.toUUID(source, converter), "Calling toUUID with a null source should throw NullPointerException");
    }

    /**
     * Parameterized test covering the four “valid conversion” scenarios described
     * in the JSON test matrix:
     * <ul>
     *   <li>positive BigDecimal</li>
     *   <li>zero BigDecimal</li>
     *   <li>negative BigDecimal</li>
     *   <li>zero BigDecimal with a {@code null} converter</li>
     * </ul>
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("validConversionProvider")
    void toUUID_ValidConversions(String description, BigDecimal from, Converter suppliedConverter, UUID expectedUuid) {
        // -----------------------------------------------------------------
        // GIVEN – mock the static delegation method
        // -----------------------------------------------------------------
        BigInteger expectedBigInt = from.toBigInteger();
        try (MockedStatic<BigIntegerConversions> mocked = mockStatic(BigIntegerConversions.class)) {
            mocked.when(() -> BigIntegerConversions.toUUID(expectedBigInt, suppliedConverter)).thenReturn(expectedUuid);
            // -----------------------------------------------------------------
            // WHEN
            // -----------------------------------------------------------------
            UUID actual = BigDecimalConversions.toUUID(from, suppliedConverter);
            // -----------------------------------------------------------------
            // THEN
            // -----------------------------------------------------------------
            assertEquals(expectedUuid, actual, "The UUID returned by toUUID must match the value supplied by the mocked BigIntegerConversions");
            mocked.verify(() -> BigIntegerConversions.toUUID(expectedBigInt, suppliedConverter), times(1));
        }
    }

    /**
     * Parameterized test for error scenarios where the method should throw
     * either {@link NullPointerException} or {@link ClassCastException}.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("errorHandlingProvider")
    void toUUID_ErrorHandling(String description, Object from, Converter suppliedConverter, Class<? extends Throwable> expectedException) {
        // -----------------------------------------------------------------
        // WHEN / THEN
        // -----------------------------------------------------------------
        assertThrows(expectedException, () -> BigDecimalConversions.toUUID(from, suppliedConverter), description);
    }

    /**
     * Verifies that an exception thrown by the delegated static method propagates
     * unchanged out of {@code BigDecimalConversions.toUUID}.
     */
    @Test
    void toUUID_ConverterExceptionPropagation() {
        // -----------------------------------------------------------------
        // GIVEN
        // -----------------------------------------------------------------
        BigDecimal source = new BigDecimal("123.456");
        Converter mockConverter = mock(Converter.class);
        BigInteger sourceBigInt = source.toBigInteger();
        IllegalStateException expected = new IllegalStateException("converter failure");
        try (MockedStatic<BigIntegerConversions> mocked = mockStatic(BigIntegerConversions.class)) {
            mocked.when(() -> BigIntegerConversions.toUUID(sourceBigInt, mockConverter)).thenThrow(expected);
            // -----------------------------------------------------------------
            // WHEN / THEN
            // -----------------------------------------------------------------
            IllegalStateException actual = assertThrows(IllegalStateException.class, () -> BigDecimalConversions.toUUID(source, mockConverter), "The IllegalStateException from the static delegate must propagate");
            assertSame(expected, actual, "Propagated exception instance should be the same as the one thrown by the mock");
        }
    }
}
