package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import java.math.BigDecimal;
import java.math.BigInteger;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import static org.mockito.Mockito.*;

class BigIntegerConversions_toBigDecimal_Test {

    // the Converter is not used by the method but required by the signature
    private static Converter converter;

    @BeforeAll
    static void setupBeforeAll() {
        // Use a Mockito mock – the conversion logic does not depend on the Converter.
        converter = mock(Converter.class);
    }

    @AfterAll
    static void teardownAfterAll() {
        converter = null;
    }

    private static Stream<Arguments> validConversionProvider() {
        return Stream.of(arguments(BigInteger.valueOf(12345), new BigDecimal(BigInteger.valueOf(12345)), "Converts a positive BigInteger to an equivalent BigDecimal."), arguments(BigInteger.ZERO, BigDecimal.ZERO, "Converts zero BigInteger to BigDecimal.ZERO."), arguments(BigInteger.valueOf(-98765), new BigDecimal(BigInteger.valueOf(-98765)), "Converts a negative BigInteger to an equivalent negative BigDecimal."));
    }

    private static Stream<Arguments> largeConversionProvider() {
        // Java 11+ provides String.repeat()
        String pos200 = "1".repeat(200);
        String neg150 = "-" + "9".repeat(150);
        return Stream.of(arguments(new BigInteger(pos200), new BigDecimal(new BigInteger(pos200)), "Converts a very large positive BigInteger (200 digits) without loss of precision."), arguments(new BigInteger(neg150), new BigDecimal(new BigInteger(neg150)), "Converts a very large negative BigInteger (150 digits) without loss of precision."));
    }

    private static Stream<Arguments> invalidInputProvider() {
        return Stream.of(arguments(null, NullPointerException.class, "null 'from' argument should result in NullPointerException."), arguments("12345", ClassCastException.class, "String input should cause ClassCastException."), arguments(new java.util.Date(), ClassCastException.class, "Date input should cause ClassCastException."), arguments(Integer.valueOf(10), ClassCastException.class, "Integer input should cause ClassCastException."), arguments(Long.valueOf(100L), ClassCastException.class, "Long input should cause ClassCastException."), arguments(Double.valueOf(1.23), ClassCastException.class, "Double input should cause ClassCastException."), arguments(Boolean.TRUE, ClassCastException.class, "Boolean input should cause ClassCastException."), arguments(new Object(), ClassCastException.class, "Generic Object input should cause ClassCastException."), arguments(new int[] { 1, 2, 3 }, ClassCastException.class, "int[] input should cause ClassCastException."), arguments(new BigDecimal("123.45"), ClassCastException.class, "BigDecimal input should cause ClassCastException."));
    }

    private static Stream<Arguments> scaleVerificationProvider() {
        return Stream.of(arguments(BigInteger.valueOf(999), "Resulting BigDecimal from a positive BigInteger must have scale 0."), arguments(new BigInteger("-5000"), "Resulting BigDecimal from a negative BigInteger must also have scale 0."));
    }

    @Test
    void toBigDecimal_convertsPositiveBigInteger() {
        // given
        BigInteger source = new BigInteger("12345678901234567890");
        // when
        BigDecimal result = BigIntegerConversions.toBigDecimal(source, converter);
        // then
        assertEquals(new BigDecimal(source), result);
    }

    @Test
    void toBigDecimal_convertsZero() {
        // given
        BigInteger source = BigInteger.ZERO;
        // when
        BigDecimal result = BigIntegerConversions.toBigDecimal(source, converter);
        // then
        assertEquals(BigDecimal.ZERO, result);
    }

    @Test
    void toBigDecimal_convertsNegativeBigInteger() {
        // given
        BigInteger source = new BigInteger("-987654321");
        // when
        BigDecimal result = BigIntegerConversions.toBigDecimal(source, converter);
        // then
        assertEquals(new BigDecimal(source), result);
    }

    @Test
    void toBigDecimal_nullInput_throwsNullPointerException() {
        // given
        Object source = null;
        // when / then
        assertThrows(NullPointerException.class, () -> BigIntegerConversions.toBigDecimal(source, converter));
    }

    @Test
    void toBigDecimal_nonBigIntegerInput_throwsClassCastException() {
        // given
        Object source = Integer.valueOf(42);
        // when / then
        assertThrows(ClassCastException.class, () -> BigIntegerConversions.toBigDecimal(source, converter));
    }

    /* -------------------------------------------------------------
     *  Valid conversions (positive, zero, negative)
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("validConversionProvider")
    void toBigDecimal_validConversions(BigInteger source, BigDecimal expected, String description) {
        // when
        BigDecimal result = BigIntegerConversions.toBigDecimal(source, converter);
        // then
        assertEquals(expected, result, description);
    }

    /* -------------------------------------------------------------
     *  Large BigInteger conversions
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("largeConversionProvider")
    void toBigDecimal_largeConversions(BigInteger source, BigDecimal expected, String description) {
        BigDecimal result = BigIntegerConversions.toBigDecimal(source, converter);
        assertEquals(expected, result, description);
    }

    /* -------------------------------------------------------------
     *  Invalid / exceptional inputs
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("invalidInputProvider")
    void toBigDecimal_invalidInputs(Object from, Class<? extends Throwable> expectedException, String description) {
        assertThrows(expectedException, () -> BigIntegerConversions.toBigDecimal(from, converter), description);
    }

    /* -------------------------------------------------------------
     *  Converter argument effect (should be ignored)
     * ------------------------------------------------------------- */
    @Test
    void toBigDecimal_converterIsIgnored_withAnonymousImplementation() {
        // Use a mock Converter – the method under test never calls it.
        Converter dummy = mock(Converter.class);
        BigInteger source = BigInteger.valueOf(42);
        BigDecimal result = BigIntegerConversions.toBigDecimal(source, dummy);
        assertEquals(new BigDecimal(source), result, "Even with a custom Converter implementation the conversion result must be unchanged.");
        verifyNoInteractions(dummy);
    }

    @Test
    void toBigDecimal_converterIsIgnored_withMock() {
        Converter mockConverter = mock(Converter.class);
        BigInteger source = BigInteger.ONE;
        BigDecimal result = BigIntegerConversions.toBigDecimal(source, mockConverter);
        assertEquals(BigDecimal.ONE, result, "A mocked Converter must not affect the conversion outcome.");
        // verify that the mock was never interacted with – the method does not use it.
        verifyNoInteractions(mockConverter);
    }

    /* -------------------------------------------------------------
     *  Immutability & identity check
     * ------------------------------------------------------------- */
    @Test
    void toBigDecimal_multipleCallsReturnDistinctInstances() {
        BigInteger source = new BigInteger("12345678901234567890");
        BigDecimal first = BigIntegerConversions.toBigDecimal(source, converter);
        BigDecimal second = BigIntegerConversions.toBigDecimal(source, converter);
        assertNotSame(first, second, "Each call should produce a new BigDecimal instance (no caching).");
        assertEquals(first, second, "Although distinct, the two results must be equal in value.");
    }

    /* -------------------------------------------------------------
     *  Scale verification (BigDecimal(BigInteger) should have scale 0)
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("scaleVerificationProvider")
    void toBigDecimal_scaleIsZero(BigInteger source, String description) {
        BigDecimal result = BigIntegerConversions.toBigDecimal(source, converter);
        assertEquals(0, result.scale(), description);
    }
}
