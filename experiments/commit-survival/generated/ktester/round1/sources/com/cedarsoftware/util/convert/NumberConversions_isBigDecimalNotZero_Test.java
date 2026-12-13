package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class NumberConversions_isBigDecimalNotZero_Test {

    @Mock
    private Converter // Converter is not used by the method, but required by signature
    mockConverter;

    /**
     * Supplies the various BigDecimal scenarios described in the JSON test cases.
     *
     * @return a stream of arguments: (BigDecimal value, expected boolean)
     */
    private static Stream<Arguments> provideBigDecimalValues() {
        return Stream.of(// Zero value – should be false
        Arguments.of(new BigDecimal("0"), false), // Positive non‑zero – should be true
        Arguments.of(new BigDecimal("123.45"), true), // Negative non‑zero – should be true
        Arguments.of(new BigDecimal("-0.001"), true), // Very small magnitude but not zero – should be true
        Arguments.of(new BigDecimal("0.0000000000000000000000001"), true), // Very large magnitude – should be true
        Arguments.of(new BigDecimal("1E+100"), true));
    }

    @Test
    void givenZeroBigDecimal_returnsFalse() {
        // given
        BigDecimal zero = BigDecimal.ZERO;
        // when
        boolean result = NumberConversions.isBigDecimalNotZero(zero, mockConverter);
        // then
        assertFalse(result, "Zero should be considered not‑non‑zero (i.e., false)");
    }

    @Test
    void givenPositiveBigDecimal_returnsTrue() {
        // given
        BigDecimal positive = new BigDecimal("123.45");
        // when
        boolean result = NumberConversions.isBigDecimalNotZero(positive, mockConverter);
        // then
        assertTrue(result, "Positive value should be reported as non‑zero");
    }

    @Test
    void givenNegativeBigDecimal_returnsTrue() {
        // given
        BigDecimal negative = new BigDecimal("-0.001");
        // when
        boolean result = NumberConversions.isBigDecimalNotZero(negative, mockConverter);
        // then
        assertTrue(result, "Negative value should be reported as non‑zero");
    }

    @Test
    void givenNull_throwsNullPointerException() {
        // given
        Object nullObj = null;
        // when / then
        assertThrows(NullPointerException.class, () -> NumberConversions.isBigDecimalNotZero(nullObj, mockConverter), "Passing null should result in NullPointerException because the method dereferences the cast value");
    }

    @Test
    void givenNonBigDecimal_throwsClassCastException() {
        // given
        Object notABigDecimal = "not a number";
        // when / then
        assertThrows(ClassCastException.class, () -> NumberConversions.isBigDecimalNotZero(notABigDecimal, mockConverter), "Passing an object that is not a BigDecimal should cause a ClassCastException");
    }

    /**
     * Parameterised test covering all "normal" BigDecimal inputs.
     *
     * @param from     the BigDecimal value to test
     * @param expected the expected boolean result
     */
    @ParameterizedTest(name = "{index} => from={0}, expected={1}")
    @MethodSource("provideBigDecimalValues")
    void givenBigDecimal_returnsExpected(BigDecimal from, boolean expected) {
        // when
        // converter is irrelevant
        boolean result = NumberConversions.isBigDecimalNotZero(from, null);
        // then
        assertEquals(expected, result, () -> "BigDecimal value " + from + " should produce " + expected);
    }
}
