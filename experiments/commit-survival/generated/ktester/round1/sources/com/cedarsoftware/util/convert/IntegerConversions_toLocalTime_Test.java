package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import java.time.LocalTime;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigInteger;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class IntegerConversions_toLocalTime_Test {

    private Converter converter;

    @BeforeEach
    void setupBeforeEach() {
        // Use a Converter with default options (no explicit ConverterOptions needed).
//         converter = new Converter();
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up after each test.
        converter = null;
    }

    /**
     * Helper that creates a new Converter instance for each parameterized test.
     */
//     private static Converter freshConverter() {
//         return new Converter();
//     }

    static Stream<Arguments> validIntegerConversionProvider() {
        return Stream.of(Arguments.of("When `from` is an Integer 0 the method should delegate to LongConversions and return LocalTime MIDNIGHT.", 0, "00:00"), Arguments.of("When `from` is a positive Integer the milliseconds are cast to long and converted to the corresponding LocalTime.", 12_345_678, "03:25:45.678"), Arguments.of("Negative millisecond values should also be converted correctly via LongConversions.", -9_876_543, "21:12:34.457"));
    }

    static Stream<Arguments> boundaryValuesProvider() {
        return Stream.of(Arguments.of("Maximum millisecond value within a day should convert to 23:59:59.999.", 86_399_999, "23:59:59.999"), Arguments.of("Exactly one day in milliseconds should wrap to midnight.", 86_400_000, "00:00"));
    }

    static Stream<Arguments> extremeValuesProvider() {
        return Stream.of(Arguments.of("Integer.MAX_VALUE milliseconds wraps correctly within the 24‑hour range.", Integer.MAX_VALUE, "20:31:23.647"), Arguments.of("Integer.MIN_VALUE milliseconds wraps correctly within the 24‑hour range.", Integer.MIN_VALUE, "03:28:36.352"));
    }

    static Stream<Arguments> invalidInputProvider() {
        return Stream.of(Arguments.of("Null `from` should cause NPE due to unboxing of a null Integer.", null, NullPointerException.class), Arguments.of("Non‑Integer `from` (a String) should cause ClassCastException when casting to Integer.", "123", ClassCastException.class), Arguments.of("A non‑Integer numeric type (String representing a double) cannot be cast to Integer, causing ClassCastException.", "123.45", ClassCastException.class), Arguments.of("A Boolean value cannot be cast to Integer, resulting in ClassCastException.", true, ClassCastException.class), Arguments.of("An arbitrary Object instance is not an Integer; casting triggers ClassCastException.", new Object(), ClassCastException.class), Arguments.of("A BigInteger cannot be cast to Integer, leading to ClassCastException.", BigInteger.ONE, ClassCastException.class));
    }

    @Test
    void toLocalTime_delegatesCorrectly_forPositiveMilliseconds() {
        // GIVEN
        Integer millis = 12_345;
        // WHEN
        LocalTime fromInteger = IntegerConversions.toLocalTime(millis, converter);
        // THEN – compare with the direct LongConversions call
        LocalTime expected = LongConversions.toLocalTime(millis.longValue(), converter);
        assertEquals(expected, fromInteger, "IntegerConversions should delegate to LongConversions preserving the result");
    }

    @Test
    void toLocalTime_delegatesCorrectly_forZeroMilliseconds() {
        // GIVEN
        Integer millis = 0;
        // WHEN
        LocalTime fromInteger = IntegerConversions.toLocalTime(millis, converter);
        // THEN
        LocalTime expected = LongConversions.toLocalTime(0L, converter);
        assertEquals(expected, fromInteger, "Zero milliseconds should be converted to the start of the day");
    }

    @Test
    void toLocalTime_delegatesCorrectly_forNegativeMilliseconds() {
        // GIVEN
        Integer millis = -1_000;
        // WHEN
        LocalTime fromInteger = IntegerConversions.toLocalTime(millis, converter);
        // THEN
        LocalTime expected = LongConversions.toLocalTime(millis.longValue(), converter);
        assertEquals(expected, fromInteger, "Negative milliseconds should be handled identically by both conversion paths");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("validIntegerConversionProvider")
    void toLocalTime_validIntegers(String description, Object from, String expectedString) {
        // GIVEN
        Converter conv = freshConverter();
        // WHEN
        LocalTime actual = IntegerConversions.toLocalTime(from, conv);
        // THEN – the result must be identical to the LongConversions delegate
        LocalTime expected = LongConversions.toLocalTime(((Number) from).longValue(), conv);
        assertEquals(expected, actual, description);
        // Additionally verify that the expected string representation matches the conversion.
        assertEquals(LocalTime.parse(expectedString), expected, "The expected string does not correspond to the conversion logic.");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("boundaryValuesProvider")
    void toLocalTime_boundaryValues(String description, Object from, String expectedString) {
        Converter conv = freshConverter();
        LocalTime actual = IntegerConversions.toLocalTime(from, conv);
        LocalTime expected = LongConversions.toLocalTime(((Number) from).longValue(), conv);
        assertEquals(expected, actual, description);
        assertEquals(LocalTime.parse(expectedString), expected);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("extremeValuesProvider")
    void toLocalTime_extremeIntegers(String description, Object from, String expectedString) {
        Converter conv = freshConverter();
        LocalTime actual = IntegerConversions.toLocalTime(from, conv);
        LocalTime expected = LongConversions.toLocalTime(((Number) from).longValue(), conv);
        assertEquals(expected, actual, description);
        assertEquals(LocalTime.parse(expectedString), expected);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("invalidInputProvider")
    void toLocalTime_invalidInputs(String description, Object from, Class<? extends Throwable> expectedException) {
        Converter conv = freshConverter();
        assertThrows(expectedException, () -> IntegerConversions.toLocalTime(from, conv), description);
    }

    @Test
    void toLocalTime_nullConverter_validFrom_throwsNPE() {
        Integer from = 12_345;
        Converter nullConverter = null;
        assertThrows(NullPointerException.class, () -> IntegerConversions.toLocalTime(from, nullConverter), "Passing a null converter may trigger a NullPointerException inside LongConversions.");
    }

    @Test
    void toLocalTime_nullConverter_invalidFrom_throwsClassCastException() {
        Object from = "123";
        Converter nullConverter = null;
        // The cast to Integer fails before LongConversions is invoked.
        assertThrows(ClassCastException.class, () -> IntegerConversions.toLocalTime(from, nullConverter), "`from` is a String, so the cast to Integer fails before the method reaches the converter; expected ClassCastException.");
    }
}