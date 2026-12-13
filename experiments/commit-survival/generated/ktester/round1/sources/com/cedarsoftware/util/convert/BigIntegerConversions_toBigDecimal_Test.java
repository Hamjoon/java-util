package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import java.math.BigInteger;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BigIntegerConversions_toBigDecimal_Test {

    @Mock
    private Converter // not used by the method but required by signature
    mockConverter;

    /**
     * Simple stub implementation of {@link Converter} used only for tests where a concrete
     * instance is required. The class does not implement any behaviour because
     * {@code BigIntegerConversions.toBigDecimal} never invokes any method on the supplied
     * converter.
     */
//     static class MockConverter extends Converter {
        // No additional behaviour needed.
    }

    /* -------------------------------------------------------------
     *  Helper holder class for parameterised arguments
     * ------------------------------------------------------------- */
    private static final class ArgumentsHolder {

        final Object from;

        final Converter converter;

        // either BigDecimal or Class<? extends Throwable>
        final Object expected;

        final String description;

        ArgumentsHolder(Object from, Converter converter, Object expected, String description) {
            this.from = from;
            this.converter = converter;
            this.expected = expected;
            this.description = description;
        }

        // Convenience accessor for exception tests
        @SuppressWarnings("unchecked")
        Class<? extends Throwable> exceptionClass() {
            return (Class<? extends Throwable>) expected;
        }
    }

    /* -------------------------------------------------------------
     *  Valid conversions – parameterised
     * ------------------------------------------------------------- */
    private static Stream<ArgumentsHolder> validConversionProvider() {
        return Stream.of(new ArgumentsHolder(BigInteger.ZERO, null, BigDecimal.ZERO, "Convert a zero BigInteger to a BigDecimal; should return BigDecimal.ZERO."), new ArgumentsHolder(new BigInteger("12345678901234567890"), null, new BigDecimal("12345678901234567890"), "Convert a large positive BigInteger to a BigDecimal; the value must be preserved exactly."), new ArgumentsHolder(BigInteger.valueOf(-42), null, new BigDecimal("-42"), "Convert a negative BigInteger to a BigDecimal; sign must be retained."), // Use a Mockito mock to provide a non‑null Converter instance
        new ArgumentsHolder(BigInteger.TEN, mock(Converter.class), new BigDecimal("10"), "Pass a non‑null Converter instance (mock) to verify that the method ignores it and still converts correctly."));
    }

    /* -------------------------------------------------------------
     *  Null / type‑safety – parameterised
     * ------------------------------------------------------------- */
    private static Stream<ArgumentsHolder> exceptionProvider() {
        return Stream.of(new ArgumentsHolder(null, null, NullPointerException.class, "Passing a null `from` value should cause a NullPointerException."), new ArgumentsHolder("12345", null, ClassCastException.class, "Passing a String should result in a ClassCastException."), new ArgumentsHolder(new Object(), null, ClassCastException.class, "Passing a generic Object should also trigger a ClassCastException."));
    }

    /* -------------------------------------------------------------
     *  Extreme magnitude conversions – parameterised
     * ------------------------------------------------------------- */
    private static Stream<ArgumentsHolder> extremeMagnitudeProvider() {
        return Stream.of(new ArgumentsHolder(BigInteger.valueOf(Long.MAX_VALUE), null, new BigDecimal("9223372036854775807"), "Convert Long.MAX_VALUE wrapped in a BigInteger."), new ArgumentsHolder(BigInteger.valueOf(Long.MIN_VALUE), null, new BigDecimal("-9223372036854775808"), "Convert Long.MIN_VALUE wrapped in a BigInteger."), new ArgumentsHolder(new BigInteger("1".repeat(100)), null, new BigDecimal("1".repeat(100)), "Convert a 100‑digit BigInteger consisting solely of ones."), new ArgumentsHolder(BigInteger.ONE.shiftLeft(1024), null, new BigDecimal(BigInteger.ONE.shiftLeft(1024)), "Convert a BigInteger representing 2^1024."));
    }

    @Test
    void toBigDecimal_convertsPositiveBigInteger() {
        // given
        BigInteger source = BigInteger.valueOf(12345L);
        // when
        BigDecimal result = BigIntegerConversions.toBigDecimal(source, mockConverter);
        // then
        assertEquals(new BigDecimal("12345"), result);
    }

    @Test
    void toBigDecimal_convertsZero() {
        // given
        BigInteger source = BigInteger.ZERO;
        // when
        BigDecimal result = BigIntegerConversions.toBigDecimal(source, mockConverter);
        // then
        assertEquals(BigDecimal.ZERO, result);
    }

    @Test
    void toBigDecimal_convertsNegativeBigInteger() {
        // given
        BigInteger source = BigInteger.valueOf(-9876L);
        // when
        BigDecimal result = BigIntegerConversions.toBigDecimal(source, mockConverter);
        // then
        assertEquals(new BigDecimal("-9876"), result);
    }

    @Test
    void toBigDecimal_convertsVeryLargeBigInteger() {
        // given
        BigInteger source = new BigInteger("123456789012345678901234567890");
        // when
        BigDecimal result = BigIntegerConversions.toBigDecimal(source, mockConverter);
        // then
        assertEquals(new BigDecimal("123456789012345678901234567890"), result);
    }

    @Test
    void toBigDecimal_nullInput_throwsNullPointerException() {
        // given
        Object source = null;
        // when / then
        assertThrows(NullPointerException.class, () -> BigIntegerConversions.toBigDecimal(source, mockConverter));
    }

    @Test
    void toBigDecimal_nonBigIntegerInput_throwsClassCastException() {
        // given
        Object source = "not a BigInteger";
        // when / then
        assertThrows(ClassCastException.class, () -> BigIntegerConversions.toBigDecimal(source, mockConverter));
    }

    @ParameterizedTest(name = "{index}: {3}")
    @MethodSource("validConversionProvider")
    void toBigDecimal_validConversions(ArgumentsHolder holder) {
        // when
        BigDecimal result = BigIntegerConversions.toBigDecimal(holder.from, holder.converter);
        // then
        assertEquals(holder.expected, result);
    }

    @ParameterizedTest(name = "{index}: {3}")
    @MethodSource("exceptionProvider")
    void toBigDecimal_invalidInputs_throw(ArgumentsHolder holder) {
        // when / then
        assertThrows(holder.exceptionClass(), () -> BigIntegerConversions.toBigDecimal(holder.from, holder.converter));
    }

    @ParameterizedTest(name = "{index}: {3}")
    @MethodSource("extremeMagnitudeProvider")
    void toBigDecimal_extremeMagnitudes(ArgumentsHolder holder) {
        BigDecimal result = BigIntegerConversions.toBigDecimal(holder.from, holder.converter);
        assertEquals(holder.expected, result);
    }

    /* -------------------------------------------------------------
     *  Converter side‑effects – ensure the method truly ignores it
     * ------------------------------------------------------------- */
    @Test
    void toBigDecimal_converterThrowsButIsIgnored() {
        // Arrange – a Converter that would throw if any method were called
        Converter throwingConverter = mock(Converter.class);
        // (no stubbing needed; the test verifies that no interaction occurs)
        BigInteger source = BigInteger.valueOf(12345L);
        // Act – should succeed despite the throwing mock
        BigDecimal result = BigIntegerConversions.toBigDecimal(source, throwingConverter);
        // Assert
        assertEquals(new BigDecimal("12345"), result);
        // Verify that no method on the mock was invoked
        verifyNoInteractions(throwingConverter);
    }

    @Test
    void toBigDecimal_converterIsRecordedButNotUsed() {
        // Arrange – a Mockito mock that records interactions
        Converter recordingConverter = mock(Converter.class);
        BigInteger source = BigInteger.TEN;
        // Act
        BigDecimal result = BigIntegerConversions.toBigDecimal(source, recordingConverter);
        // Assert conversion result
        assertEquals(new BigDecimal("10"), result);
        // Verify that the converter was never touched
        verifyNoInteractions(recordingConverter);
    }
}