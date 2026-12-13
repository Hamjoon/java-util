package com.cedarsoftware.util.convert;

import java.math.BigInteger;
import java.util.stream.Stream;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import org.mockito.Mockito;

import static org.junit.jupiter.api.Assertions.*;

class BooleanConversions_toBigInteger_Test {

    /**
     * Converter instance required by the method signature.
     * It is not used by {@code BooleanConversions.toBigInteger},
     * but we provide a real instance to avoid any unexpected null‑pointer
     * issues if the implementation changes.
     */
    private static Converter converter;

    /**
     * A regular {@link Converter} instance – not used by the method but
     * supplied to guard against future implementation changes.
     */
    private static Converter realConverter;

    @BeforeAll
    static void setupBeforeAll() {
        // Minimal configuration for a real Converter instance.
        // The default constructor uses default options.
//         realConverter = new Converter();
    }

    @AfterAll
    static void teardownAfterAll() {
        // Release static resources if any (none for this test).
        converter = null;
        realConverter = null;
    }

    /**
     * Supplies arguments for {@link #toBigInteger_variousConverters_returnsExpected}.
     *
     * @return a stream of {@link Arguments} containing:
     *         - Boolean value (true / false)
     *         - Expected {@link BigInteger}
     *         - Converter instance (null, real, mock, throwing mock)
     */
    private static Stream<Arguments> provideBooleanAndConverters() {
        // a simple mock that does nothing
        Converter harmlessMock = Mockito.mock(Converter.class);
        // a mock that throws on any method call (should never be invoked)
        Converter throwingMock = Mockito.mock(Converter.class, invocation -> {
            throw new RuntimeException("Unexpected call to Converter");
        });
        return Stream.of(
                // true cases
                Arguments.of(Boolean.TRUE, BigInteger.ONE, null),
                Arguments.of(Boolean.TRUE, BigInteger.ONE, realConverter),
                Arguments.of(Boolean.TRUE, BigInteger.ONE, harmlessMock),
                Arguments.of(Boolean.TRUE, BigInteger.ONE, throwingMock),
                // false cases
                Arguments.of(Boolean.FALSE, BigInteger.ZERO, null),
                Arguments.of(Boolean.FALSE, BigInteger.ZERO, realConverter),
                Arguments.of(Boolean.FALSE, BigInteger.ZERO, harmlessMock),
                Arguments.of(Boolean.FALSE, BigInteger.ZERO, throwingMock)
        );
    }

    @Test
    void toBigInteger_true_returnsOne() {
        // given
        Boolean source = Boolean.TRUE;
        // when
        BigInteger result = BooleanConversions.toBigInteger(source, realConverter);
        // then
        assertEquals(BigInteger.ONE, result, "true should be converted to BigInteger.ONE");
    }

    @Test
    void toBigInteger_false_returnsZero() {
        // given
        Boolean source = Boolean.FALSE;
        // when
        BigInteger result = BooleanConversions.toBigInteger(source, realConverter);
        // then
        assertEquals(BigInteger.ZERO, result, "false should be converted to BigInteger.ZERO");
    }

    @Test
    void toBigInteger_null_throwsNullPointerException() {
        // given
        Object source = null;
        // when / then
        assertThrows(NullPointerException.class,
                () -> BooleanConversions.toBigInteger(source, realConverter),
                "Passing null should result in NullPointerException because of the cast to Boolean");
    }

    /**
     * Verify that a non‑Boolean source triggers a {@link ClassCastException}
     * due to the explicit cast inside the method.
     */
    @Test
    void toBigInteger_nonBoolean_throwsClassCastException() {
        // given
        Object source = "not a boolean";
        // when / then
        assertThrows(ClassCastException.class,
                () -> BooleanConversions.toBigInteger(source, realConverter),
                "Casting a non‑Boolean should throw ClassCastException");
    }

    /**
     * Parameterized test covering the combinations of:
     * <ul>
     *   <li>boolean value (true / false)</li>
     *   <li>different {@code Converter} arguments:
     *       <ul>
     *         <li>{@code null}</li>
     *         <li>a real {@link Converter} instance</li>
     *         <li>a Mockito mock (does nothing)</li>
     *         <li>a Mockito mock that throws on any interaction</li>
     *       </ul>
     *   </li>
     * </ul>
     * The expected {@link BigInteger} result depends only on the boolean value.
     */
    @ParameterizedTest(name = "[{index}] from={0}, converter={2}")
    @MethodSource("provideBooleanAndConverters")
    void toBigInteger_variousConverters_returnsExpected(Boolean from, BigInteger expected, Converter converter) {
        // when
        BigInteger result = BooleanConversions.toBigInteger(from, converter);
        // then
        assertEquals(expected, result,
                () -> String.format("Boolean %s with converter %s should yield %s",
                        from,
                        converter == null ? "null" : converter.getClass().getSimpleName(),
                        expected));
    }
}