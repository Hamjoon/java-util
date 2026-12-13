package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class NumberConversions_toShortZero_Test {

    /**
     * Mocked Converter – the method under test does not use it, but it must be supplied.
     */
    @Mock
    private Converter mockConverter;

    /**
     * Supplies all test cases.  Each {@link Arguments} entry contains:
     * <ul>
     *   <li>the {@code from} argument (may be {@code null})</li>
     *   <li>a {@code boolean} indicating whether to use the mocked {@link Converter}</li>
     *   <li>a human‑readable description (used as the parameterized test name)</li>
     * </ul>
     *
     * @return a stream of arguments for the parameterized test
     */
    static Stream<Arguments> toShortZeroProvider() {
        return Stream.of(// Both arguments are null
        Arguments.of(null, false, "Both arguments are null"), // Numeric source (Integer) with null converter
        Arguments.of(123, false, "Integer source, null converter"), // String that could be parsed as a number, null converter
        Arguments.of("45", false, "String source, null converter"), // Arbitrary custom object, null converter
        Arguments.of(new Object(), false, "Custom object, null converter"), // Valid numeric source with a non‑null Converter (mocked)
        Arguments.of(9999, true, "Integer source, mock converter"), // Null source with a non‑null Converter (mocked)
        Arguments.of(null, true, "Null source, mock converter"), // Source is a Short (wrapped) value
        Arguments.of(Short.valueOf((short) 5), false, "Short source, null converter"), // Source is a Byte object
        Arguments.of(Byte.valueOf((byte) 10), false, "Byte source, null converter"), // Source is a Long value exceeding Short range
        Arguments.of(10_000_000_000L, false, "Long source out of range, null converter"), // Source is a Double
        Arguments.of(12.34, false, "Double source, null converter"), // Source is a BigInteger
        Arguments.of(new BigInteger("10"), false, "BigInteger source, null converter"), // Source is a BigDecimal
        Arguments.of(new BigDecimal("10.0"), false, "BigDecimal source, null converter"), // Source is a Boolean true
        Arguments.of(Boolean.TRUE, false, "Boolean true source, null converter"), // Source is an int array
        Arguments.of(new int[] { 1, 2, 3 }, false, "int[] source, null converter"), // Source is a List
        Arguments.of(Arrays.asList("a", "b"), false, "List source, null converter"), // Arbitrary custom object with a non‑null Converter (mocked)
        Arguments.of(new Object(), true, "Custom object, mock converter"), // String that looks like zero with a non‑null Converter (mocked)
        Arguments.of("0", true, "String \"0\", mock converter"));
    }

    @Test
    void toShortZero_returnsConstantWhenInputIsNull() {
        // GIVEN
        Object input = null;
        // WHEN
        Short result = NumberConversions.toShortZero(input, mockConverter);
        // THEN
        assertNotNull(result, "Result should never be null");
        assertEquals(CommonValues.SHORT_ZERO, result, "Method should return the constant SHORT_ZERO for null input");
    }

    @Test
    void toShortZero_returnsConstantWhenInputIsNumber() {
        // GIVEN
        // any Integer value
        Object input = 12345;
        // WHEN
        Short result = NumberConversions.toShortZero(input, mockConverter);
        // THEN
        assertEquals(CommonValues.SHORT_ZERO, result, "Method should return the constant SHORT_ZERO for numeric input");
    }

    @Test
    void toShortZero_returnsConstantWhenInputIsString() {
        // GIVEN
        Object input = "some text";
        // WHEN
        Short result = NumberConversions.toShortZero(input, mockConverter);
        // THEN
        assertEquals(CommonValues.SHORT_ZERO, result, "Method should return the constant SHORT_ZERO for string input");
    }

    @Test
    void toShortZero_returnsSameInstanceAsConstant() {
        // GIVEN
        Object input = new Object();
        // WHEN
        Short result = NumberConversions.toShortZero(input, mockConverter);
        // THEN
        // The method returns a shared constant; we verify reference equality.
        assertSame(CommonValues.SHORT_ZERO, result, "Method should return the exact constant instance (reference equality)");
    }

    /**
     * Parameterized test that runs the method with every input scenario described
     * in the supplied JSON test cases.  The {@code useMock} flag determines whether
     * the {@code Converter} argument is {@code null} or the {@code mockConverter}
     * instance.
     *
     * @param from    the source object passed to {@code toShortZero}
     * @param useMock {@code true} to pass the mocked {@link Converter}, {@code false} for {@code null}
     * @param description a short description used as the test name
     */
    @ParameterizedTest(name = "{2}")
    @MethodSource("toShortZeroProvider")
    void toShortZero_returnsConstant(Object from, boolean useMock, String description) {
        // GIVEN
        Converter converter = useMock ? mockConverter : null;
        // WHEN
        Short result = NumberConversions.toShortZero(from, converter);
        // THEN
        assertNotNull(result, "Result must never be null");
        // The method returns a shared constant; we verify reference equality.
        assertSame(CommonValues.SHORT_ZERO, result, "Method should return the exact constant instance for: " + description);
    }
}
