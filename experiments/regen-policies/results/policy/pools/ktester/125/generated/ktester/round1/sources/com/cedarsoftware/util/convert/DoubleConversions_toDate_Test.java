package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Date;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.Instant;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class DoubleConversions_toDate_Test {

    /**
     * A real {@link Converter} instance – not used by the method but supplied for completeness.
     */
    private static Converter realConverter;

    /**
     * A mock {@link Converter} – also not used, but demonstrates that the method does not interact with it.
     */
    @Mock
    private Converter mockConverter;

    @BeforeAll
    static void setupBeforeAll() {
        // Initialise a real Converter with default options.
        // The Converter class requires a ConverterOptions instance.
//         realConverter = new Converter(new ConverterOptions());
    }

    @AfterAll
    static void teardownAfterAll() {
        // Null out the static converter reference to aid GC.
        realConverter = null;
    }

    private static Stream<Arguments> normalValuesProvider() {
        return Stream.of(// Zero double should produce the epoch date.
        Arguments.of(0.0, null, "1970-01-01T00:00:00.000Z"), // Positive fractional seconds are correctly converted to milliseconds.
        Arguments.of(1.5, null, "1970-01-01T00:00:01.500Z"), // Negative double yields a date before the epoch.
        Arguments.of(-2.0, null, "1969-12-31T23:59:58.000Z"));
    }

    private static Stream<Arguments> exceptionScenariosProvider() {
        return Stream.of(// Passing a null `from` argument causes unboxing of a null Double → NPE.
        Arguments.of(null, null, NullPointerException.class), // Providing an Integer instead of a Double triggers a ClassCastException.
        Arguments.of(5, null, ClassCastException.class), // Providing a String that cannot be cast to Double results in a ClassCastException.
        Arguments.of("123.45", null, ClassCastException.class));
    }

    @Test
    void toDate_convertsPositiveWholeSeconds() {
        // 42 seconds
        Double input = 42.0;
        Date result = DoubleConversions.toDate(input, realConverter);
        assertEquals(42_000L, result.getTime(), "42 seconds should become 42,000 milliseconds");
    }

    @Test
    void toDate_convertsZero() {
        Double input = 0.0;
        Date result = DoubleConversions.toDate(input, mockConverter);
        assertEquals(0L, result.getTime(), "Zero seconds must result in epoch start (0 ms)");
    }

    @Test
    void toDate_convertsNegativeValue() {
        // -3.5 seconds
        Double input = -3.5;
        Date result = DoubleConversions.toDate(input, null);
        assertEquals(-3_500L, result.getTime(), "Negative seconds should be correctly converted to negative milliseconds");
    }

    @Test
    void toDate_convertsFractionalSeconds() {
        // 1.234 seconds
        Double input = 1.234;
        Date result = DoubleConversions.toDate(input, realConverter);
        assertEquals(1_234L, result.getTime(), "Fractional seconds must be multiplied by 1000 and truncated to long");
    }

    @Test
    void toDate_throwsClassCastExceptionWhenNotDouble() {
        // String, not Double
        Object notADouble = "123.45";
        assertThrows(ClassCastException.class, () -> DoubleConversions.toDate(notADouble, realConverter), "Passing a non‑Double should result in ClassCastException");
    }

    @Test
    void toDate_usesConverterArgumentEvenIfNull() {
        // The method does not use the Converter, so passing null is safe.
        Double input = 2.0;
        Date result = DoubleConversions.toDate(input, null);
        assertEquals(2_000L, result.getTime(), "Converter argument being null must not affect conversion");
    }

    /**
     * Parameterized test covering normal conversion scenarios.
     *
     * <p>The expected value is expressed as an ISO‑8601 instant (UTC). The test
     * parses it to an {@link Instant} and compares the epoch‑millisecond value
     * with the {@link Date} returned by {@code toDate}.</p>
     */
    @ParameterizedTest(name = "[{index}] from={0}, expected={2}")
    @MethodSource("normalValuesProvider")
    void toDate_normalValues(Object from, Converter converter, String expectedIso) {
        Date result = DoubleConversions.toDate(from, converter);
        long expectedMs = Instant.parse(expectedIso).toEpochMilli();
        assertEquals(expectedMs, result.getTime(), () -> String.format("Input %s should produce %s (ms=%d)", from, expectedIso, expectedMs));
    }

    /**
     * Parameterized test covering exceptional scenarios.
     *
     * <p>Each case supplies an input that should cause the method to throw a
     * specific exception (either {@link NullPointerException} or
     * {@link ClassCastException}). The {@code Converter} argument is irrelevant
     * for the failure mode and is passed as {@code null}.</p>
     */
    @ParameterizedTest(name = "[{index}] from={0}, expects={2}")
    @MethodSource("exceptionScenariosProvider")
    void toDate_exceptionScenarios(Object from, Converter converter, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> DoubleConversions.toDate(from, converter), () -> String.format("Input %s should throw %s", from, expectedException.getSimpleName()));
    }
}