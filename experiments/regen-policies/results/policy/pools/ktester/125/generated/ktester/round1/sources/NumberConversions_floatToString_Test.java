package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

class NumberConversions_floatToString_Test {

    private static Converter converter;

    /**
     * A regular, harmless converter – the method does not use it at all.
     */
    private static Converter defaultConverter;

    /**
     * A Mockito mock that throws on any interaction – verifies the method never calls the converter.
     */
    private static Converter throwingConverter;

    @BeforeAll
    static void setupBeforeAll() {
        // Use the no‑arg constructor of ConverterOptions to obtain default options.
//         defaultConverter = new Converter(new ConverterOptions());
        // Mockito is used to create a mock that throws if any method is invoked.
        // The method under test must never touch the converter, so no exception should be raised.
        throwingConverter = org.mockito.Mockito.mock(Converter.class, invocation -> {
            throw new AssertionError("Converter should not be used");
        });
    }

    @AfterAll
    static void teardownAfterAll() {
        defaultConverter = null;
        throwingConverter = null;
    }

    private static Stream<org.junit.jupiter.params.provider.Arguments> provideSuccessfulCases() {
        return Stream.of(// zero‑branch
        arguments(0.0f, defaultConverter, "0"), arguments(-0.0f, defaultConverter, "0"), // regular values
        arguments(1.23f, defaultConverter, "1.23"), arguments(-4.56f, defaultConverter, "-4.56"), arguments(Float.NaN, defaultConverter, "NaN"), arguments(Float.POSITIVE_INFINITY, defaultConverter, "Infinity"), arguments(Float.NEGATIVE_INFINITY, defaultConverter, "-Infinity"), // edge values
        arguments(Float.MIN_VALUE, defaultConverter, "1.4E-45"), arguments(Float.MAX_VALUE, defaultConverter, "3.4028235E38"), arguments(Float.MIN_NORMAL, defaultConverter, "1.17549435E-38"), // using a non‑null converter – method must ignore it
        arguments(Float.valueOf(0.0f), defaultConverter, "0"), arguments(Float.valueOf(2.5f), throwingConverter, "2.5"));
    }

    private static Stream<org.junit.jupiter.params.provider.Arguments> provideExceptionCases() {
        return Stream.of(// null argument – NPE from unboxing
        arguments(null, defaultConverter, NullPointerException.class), // non‑float types – ClassCastException from the cast
        arguments("not a float", defaultConverter, ClassCastException.class), arguments(Double.valueOf(1.0), defaultConverter, ClassCastException.class), arguments(Integer.valueOf(5), defaultConverter, ClassCastException.class), arguments(Long.valueOf(10L), defaultConverter, ClassCastException.class), arguments(Boolean.TRUE, defaultConverter, ClassCastException.class), arguments(new Object(), defaultConverter, ClassCastException.class), arguments(new int[] { 1, 2, 3 }, defaultConverter, ClassCastException.class));
    }

    @Test
    void zeroFloatReturnsStringZero() {
        Float zero = 0.0f;
        String result = NumberConversions.floatToString(zero, defaultConverter);
        assertEquals("0", result, "When the float value is exactly 0.0F the method must return the literal \"0\"");
    }

    @Test
    void nonZeroFloatReturnsObjectToString() {
        Float value = 3.14159f;
        String result = NumberConversions.floatToString(value, defaultConverter);
        assertEquals(value.toString(), result, "For any non‑zero float the method should delegate to Object.toString()");
    }

    @Test
    void nullArgumentThrowsNullPointerException() {
        assertThrows(NullPointerException.class, () -> NumberConversions.floatToString(null, defaultConverter), "Casting a null reference to a primitive should throw NPE");
    }

    @Test
    void incompatibleTypeThrowsClassCastException() {
        Double notAFloat = 1.23;
        assertThrows(ClassCastException.class, () -> NumberConversions.floatToString(notAFloat, defaultConverter), "Casting a Double to float via Object should result in ClassCastException");
    }

    @ParameterizedTest(name = "[{index}] from={0} → expected={2}")
    @MethodSource("provideSuccessfulCases")
    void testSuccessfulFloatToString(Object from, Converter converter, String expected) {
        String result = NumberConversions.floatToString(from, converter);
        assertEquals(expected, result, () -> "floatToString should return \"" + expected + "\" for input " + from);
    }

    @ParameterizedTest(name = "[{index}] from={0} expects {2}")
    @MethodSource("provideExceptionCases")
    void testExceptionFloatToString(Object from, Converter converter, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> NumberConversions.floatToString(from, converter), () -> "Expected " + expectedException.getSimpleName() + " for input: " + from);
    }
}