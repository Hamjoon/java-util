package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Date;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.mockito.Mockito;

@ExtendWith(MockitoExtension.class)
class DoubleConversions_toDate_Test {

    // We provide a real instance (could also be a mock) to satisfy the contract.
    private Converter converter;

    /**
     * Mock converter – used only to verify that the method truly ignores it.
     */
    @Mock
    private Converter mockConverter;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a default Converter with default options.
//         converter = new Converter(new ConverterOptions());
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required.
        converter = null;
    }

//     private static Stream<Arguments> normalConversionProvider() {
//         return Stream.of(// Zero seconds since epoch
//         Arguments.of(0.0, new Converter(new ConverterOptions()), 0L, "Zero seconds since epoch should produce a Date with epoch milliseconds 0."), // 1.5 seconds -> 1500 ms
//         Arguments.of(1.5, new Converter(new ConverterOptions()), 1500L, "1.5 seconds should be converted to 1500 milliseconds."), // Negative seconds
//         Arguments.of(-10.0, new Converter(new ConverterOptions()), -10_000L, "Negative seconds should produce a Date before the epoch."), // Large typical double, using a mock converter to prove it is ignored
//         Arguments.of(123456789.123, Mockito.mock(Converter.class), 123_456_789_123L, "A typical large double value, multiplied by 1000 and truncated to long, yields the expected epoch milliseconds."));
//     }

//     private static Stream<Arguments> edgeCaseProvider() {
//         return Stream.of(// Fractional part that rounds down
//         Arguments.of(1.9999999999, new Converter(new ConverterOptions()), 1999L, "Fractional part that would be rounded down when casting to long."), // Value just below Long.MAX_VALUE/1000 – multiplication stays in range
//         Arguments.of(9_223_372_036_854_775.0, new Converter(new ConverterOptions()), 9_223_372_036_854_775_000L, "Value just below overflow threshold; multiplication stays within range and truncates fractional milliseconds."), // Positive overflow – cast yields Long.MAX_VALUE
//         Arguments.of(9_223_372_036_854_776.0, new Converter(new ConverterOptions()), Long.MAX_VALUE, "Value just above Long.MAX_VALUE/1000 overflows; cast to long yields Long.MAX_VALUE."), // Negative overflow – cast yields Long.MIN_VALUE
//         Arguments.of(-9_223_372_036_854_776.0, new Converter(new ConverterOptions()), Long.MIN_VALUE, "Negative overflow should clamp to Long.MIN_VALUE."), // Double.NaN -> cast to long yields 0
//         Arguments.of(Double.NaN, new Converter(new ConverterOptions()), 0L, "Double.NaN cast to long yields 0, resulting in epoch 0."), // Double.POSITIVE_INFINITY -> Long.MAX_VALUE
//         Arguments.of(Double.POSITIVE_INFINITY, new Converter(new ConverterOptions()), Long.MAX_VALUE, "Double.POSITIVE_INFINITY cast to long yields Long.MAX_VALUE."), // Double.NEGATIVE_INFINITY -> Long.MIN_VALUE
//         Arguments.of(Double.NEGATIVE_INFINITY, new Converter(new ConverterOptions()), Long.MIN_VALUE, "Double.NEGATIVE_INFINITY cast to long yields Long.MIN_VALUE."));
//     }

//     private static Stream<Arguments> smallFractionProvider() {
//         return Stream.of(// 4e-07 seconds = 0.0004 ms -> truncates to 0
//         Arguments.of(4e-07, new Converter(new ConverterOptions()), 0L, "Sub‑millisecond value rounds down to 0 milliseconds."), // Just under one second
//         Arguments.of(0.9999999, new Converter(new ConverterOptions()), 999L, "Just under one second; fractional milliseconds are truncated."));
//     }

//     private static Stream<Arguments> exactEpochProvider() {
//         return Stream.of(// 2021‑01‑01T00:00:00Z
//         Arguments.of(1_609_459_200.0, new Converter(new ConverterOptions()), 1_609_459_200_000L, "Exact Unix timestamp for 2021‑01‑01T00:00:00Z; verifies correct conversion to epoch milliseconds."), // One day before epoch
//         Arguments.of(-86_400.0, new Converter(new ConverterOptions()), -86_400_000L, "Exactly one day before the epoch; checks negative whole‑second handling."));
//     }

//     private static Stream<Arguments> extremeValuesProvider() {
//         return Stream.of(// Double.MAX_VALUE overflows -> Long.MAX_VALUE
//         Arguments.of(Double.MAX_VALUE, new Converter(new ConverterOptions()), Long.MAX_VALUE, "Double.MAX_VALUE overflows when multiplied; conversion should clamp to Long.MAX_VALUE."), // -Double.MAX_VALUE overflows -> Long.MIN_VALUE
//         Arguments.of(-Double.MAX_VALUE, new Converter(new ConverterOptions()), Long.MIN_VALUE, "Negative Double.MAX_VALUE overflows; conversion should clamp to Long.MIN_VALUE."));
//     }

    @Test
    void toDate_convertsPositiveDoubleToDate() {
        // given
        Double source = 1_234_567.89;
        long expectedMillis = (long) (source * 1000L);
        // when
        Date result = DoubleConversions.toDate(source, converter);
        // then
        assertNotNull(result, "Resulting Date should not be null");
        assertEquals(expectedMillis, result.getTime(), "Date milliseconds should equal double value multiplied by 1000");
    }

    @Test
    void toDate_convertsZeroDoubleToEpoch() {
        // given
        Double source = 0.0;
        long expectedMillis = 0L;
        // when
        Date result = DoubleConversions.toDate(source, converter);
        // then
        assertNotNull(result);
        assertEquals(expectedMillis, result.getTime(), "Zero double should convert to epoch (0 milliseconds)");
    }

    @Test
    void toDate_convertsNegativeDoubleToDate() {
        // given
        Double source = -12345.678;
        long expectedMillis = (long) (source * 1000L);
        // when
        Date result = DoubleConversions.toDate(source, converter);
        // then
        assertNotNull(result);
        assertEquals(expectedMillis, result.getTime(), "Negative double should be correctly converted to Date");
    }

    @Test
    void toDate_throwsClassCastExceptionWhenSourceIsNotDouble() {
        // given
        Object notADouble = "not a double";
        // when / then
        assertThrows(ClassCastException.class, () -> DoubleConversions.toDate(notADouble, converter), "Passing a non‑Double object should result in ClassCastException");
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("normalConversionProvider")
    void toDate_normalConversions(Object from, Converter usedConverter, long expectedMillis, String description) {
        Date result = DoubleConversions.toDate(from, usedConverter);
        assertNotNull(result, "Resulting Date should never be null");
        assertEquals(expectedMillis, result.getTime(), () -> "Failed: " + description);
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("edgeCaseProvider")
    void toDate_edgeCases(Object from, Converter usedConverter, long expectedMillis, String description) {
        Date result = DoubleConversions.toDate(from, usedConverter);
        assertNotNull(result);
        assertEquals(expectedMillis, result.getTime(), () -> "Failed: " + description);
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("smallFractionProvider")
    void toDate_smallFractions(Object from, Converter usedConverter, long expectedMillis, String description) {
        Date result = DoubleConversions.toDate(from, usedConverter);
        assertNotNull(result);
        assertEquals(expectedMillis, result.getTime(), () -> "Failed: " + description);
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("exactEpochProvider")
    void toDate_exactEpochConversions(Object from, Converter usedConverter, long expectedMillis, String description) {
        Date result = DoubleConversions.toDate(from, usedConverter);
        assertNotNull(result);
        assertEquals(expectedMillis, result.getTime(), () -> "Failed: " + description);
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("extremeValuesProvider")
    void toDate_extremeValues(Object from, Converter usedConverter, long expectedMillis, String description) {
        Date result = DoubleConversions.toDate(from, usedConverter);
        assertNotNull(result);
        assertEquals(expectedMillis, result.getTime(), () -> "Failed: " + description);
    }

    @Test
    void toDate_ignoresConverterWhenMocked() {
        // given
        Double source = 42.0;
        long expectedMillis = 42_000L;
        // when
        Date result = DoubleConversions.toDate(source, mockConverter);
        // then
        assertNotNull(result);
        assertEquals(expectedMillis, result.getTime(), "Method should ignore the converter (mocked) and produce correct milliseconds.");
    }

    @Test
    void toDate_nullSource_throwsNullPointerException() {
        // given
        Object nullSource = null;
        // when / then
        assertThrows(NullPointerException.class, () -> DoubleConversions.toDate(nullSource, converter), "Passing null for the 'from' argument should trigger NullPointerException.");
    }

    @Test
    void toDate_nonDoubleSource_throwsClassCastException() {
        // given
        Object notADouble = "123.45";
        // when / then
        assertThrows(ClassCastException.class, () -> DoubleConversions.toDate(notADouble, converter), "Providing a non‑Double object (String) should cause a ClassCastException.");
    }
}