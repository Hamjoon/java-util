package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.Mockito;
import java.time.*;
import java.time.format.DateTimeParseException;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class OffsetDateTimeConversions_toDouble_Test {

    /**
     * The {@link Converter} instance required by the method under test.
     */
    private Converter converter;

    @BeforeEach
    void setupBeforeEach() {
        // The method does not use the Converter, but a non‑null instance is required.
        // Using a real Converter with default options keeps the test simple.
//         converter = new Converter(new ConverterOptions());
    }

    static Stream<Arguments> validTypicalProvider() {
        return Stream.of(arguments("Epoch start – both seconds and nanos are zero, result must be 0.0", OffsetDateTime.parse("1970-01-01T00:00:00Z"), 0.0), arguments("Positive epoch seconds with a non‑zero nanosecond fraction", OffsetDateTime.parse("2020-01-01T12:34:56.123456789Z"), // Compute expected via Instant to avoid hard‑coded rounding differences
        computeExpectedDouble(OffsetDateTime.parse("2020-01-01T12:34:56.123456789Z"))), arguments("Negative epoch seconds (date before 1970) with zero nanos", OffsetDateTime.parse("1960-01-01T00:00:00Z"), computeExpectedDouble(OffsetDateTime.parse("1960-01-01T00:00:00Z"))), arguments("Leap‑year date with maximum nanosecond fraction and a non‑UTC offset", OffsetDateTime.parse("2000-02-29T23:59:59.999999999+05:30"), computeExpectedDouble(OffsetDateTime.parse("2000-02-29T23:59:59.999999999+05:30"))), arguments("Very large future date – still representable as double", OffsetDateTime.parse("3000-01-01T00:00:00Z"), computeExpectedDouble(OffsetDateTime.parse("3000-01-01T00:00:00Z"))));
    }

    static Stream<Arguments> offsetHandlingProvider() {
        return Stream.of(arguments("Offset +02:00 shifts the instant two hours earlier, yielding -7200 seconds", OffsetDateTime.parse("1970-01-01T00:00:00+02:00"), -7200.0), arguments("Offset -02:00 shifts the instant two hours later, yielding +7200 seconds", OffsetDateTime.parse("1970-01-01T00:00:00-02:00"), 7200.0));
    }

    static Stream<Arguments> nanosecondRoundingProvider() {
        return Stream.of(arguments("Half‑second fraction (500 000 000 ns) → 0.5", OffsetDateTime.parse("1970-01-01T00:00:00.500Z"), 0.5), arguments("Instant just before the epoch with 500 ms fraction → -0.5", OffsetDateTime.parse("1969-12-31T23:59:59.500Z"), -0.5), arguments("Maximum nanosecond fraction (0.999999999) → 0.999999999", OffsetDateTime.parse("1970-01-01T00:00:00.999999999Z"), 0.999999999));
    }

    static Stream<Arguments> overflowProvider() {
        return Stream.of(arguments("OffsetDateTime beyond Instant.MAX should throw DateTimeException", OffsetDateTime.of(1_000_000_001, 1, 1, 0, 0, 0, 0, ZoneOffset.UTC)), arguments("OffsetDateTime before Instant.MIN should throw DateTimeException", OffsetDateTime.of(-1_000_000_001, 1, 1, 0, 0, 0, 0, ZoneOffset.UTC)));
    }

    /**
     * Computes the double representation used by {@link OffsetDateTimeConversions#toDouble(Object, Converter)}.
     *
     * @param odt the source OffsetDateTime
     * @return seconds since the epoch plus fractional nanoseconds as a double
     */
    private static double computeExpectedDouble(OffsetDateTime odt) {
        Instant instant = odt.toInstant();
        return instant.getEpochSecond() + instant.getNano() / 1_000_000_000d;
    }

    @Test
    @DisplayName("toDouble converts a plain UTC OffsetDateTime to the correct double value")
    void toDouble_UtcOffsetDateTime_ReturnsExactDouble() {
        // GIVEN
        OffsetDateTime odt = OffsetDateTime.of(2020, 1, 1, 0, 0, 0, 0, ZoneOffset.UTC);
        Instant instant = odt.toInstant();
        // Expected value calculated directly from epoch seconds and nanos.
        double expected = instant.getEpochSecond() + instant.getNano() / 1_000_000_000d;
        // WHEN
        double result = OffsetDateTimeConversions.toDouble(odt, converter);
        // THEN
        assertEquals(expected, result, 1e-12, "The double representation of the OffsetDateTime should match the epoch seconds plus nanos");
    }

    @Test
    @DisplayName("toDouble includes nanoseconds in the resulting double")
    void toDouble_UtcOffsetDateTimeWithNanos_ReturnsPreciseDouble() {
        // GIVEN
        // 123,456,789 nanoseconds = 0.123456789 seconds
        OffsetDateTime odt = OffsetDateTime.of(2020, 1, 1, 12, 30, 15, 123_456_789, ZoneOffset.UTC);
        Instant instant = odt.toInstant();
        double expected = instant.getEpochSecond() + instant.getNano() / 1_000_000_000d;
        // WHEN
        double result = OffsetDateTimeConversions.toDouble(odt, converter);
        // THEN
        assertEquals(expected, result, 1e-12, "The double value should correctly incorporate the nanosecond component");
    }

    @Test
    @DisplayName("toDouble works with negative epoch seconds (pre‑1970 dates)")
    void toDouble_NegativeEpoch_ReturnsCorrectDouble() {
        // GIVEN
        OffsetDateTime odt = OffsetDateTime.of(1965, 5, 15, 8, 45, 30, 500_000_000, ZoneOffset.ofHours(-5));
        Instant instant = odt.toInstant();
        double expected = instant.getEpochSecond() + instant.getNano() / 1_000_000_000d;
        // WHEN
        double result = OffsetDateTimeConversions.toDouble(odt, converter);
        // THEN
        assertEquals(expected, result, 1e-12, "Conversion should correctly handle dates before the Unix epoch");
    }

    @Test
    @DisplayName("toDouble throws ClassCastException when source is not an OffsetDateTime")
    void toDouble_NonOffsetDateTime_ThrowsClassCastException() {
        // GIVEN
        Object notAnOffsetDateTime = "2020-01-01T00:00:00Z";
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> OffsetDateTimeConversions.toDouble(notAnOffsetDateTime, converter), "A non‑OffsetDateTime argument should result in a ClassCastException");
    }

    @Test
    @DisplayName("toDouble throws NullPointerException when source is null")
    void toDouble_NullSource_ThrowsNullPointerException() {
        // GIVEN
        Object nullSource = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> OffsetDateTimeConversions.toDouble(nullSource, converter), "Passing null as the source should result in a NullPointerException");
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("validTypicalProvider")
    void toDouble_ValidTypicalValues(String description, OffsetDateTime input, Double expected) {
        // The converter is deliberately set to null to verify that the method truly ignores it.
        double result = OffsetDateTimeConversions.toDouble(input, null);
        assertEquals(expected, result, 1e-12, description);
    }

    // -----------------------------------------------------------------
    @Test
    @DisplayName("Invalid input – null source throws NullPointerException")
    void toDouble_Invalid_NullSource() {
        assertThrows(NullPointerException.class, () -> OffsetDateTimeConversions.toDouble(null, null), "Passing a null `from` value should cause a NullPointerException");
    }

    @Test
    @DisplayName("Invalid input – wrong type throws ClassCastException")
    void toDouble_Invalid_WrongType() {
        assertThrows(ClassCastException.class, () -> OffsetDateTimeConversions.toDouble("2020-01-01", null), "Providing a non‑OffsetDateTime object must result in a ClassCastException");
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("offsetHandlingProvider")
    void toDouble_OffsetHandling(String description, OffsetDateTime input, double expected) {
        double result = OffsetDateTimeConversions.toDouble(input, null);
        assertEquals(expected, result, 1e-12, description);
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("nanosecondRoundingProvider")
    void toDouble_NanosecondRounding(String description, OffsetDateTime input, double expected) {
        double result = OffsetDateTimeConversions.toDouble(input, null);
        assertEquals(expected, result, 1e-12, description);
    }

    // -----------------------------------------------------------------
    @Test
    @DisplayName("Converter argument is ignored – any non‑null Converter yields same result")
    void toDouble_ConverterIgnored() {
        OffsetDateTime odt = OffsetDateTime.parse("2021-03-14T01:59:59Z");
        // Use a Mockito mock to emphasise that the method does not touch the converter.
        Converter mockConverter = Mockito.mock(Converter.class);
        double expected = computeExpectedDouble(odt);
        double result = OffsetDateTimeConversions.toDouble(odt, mockConverter);
        assertEquals(expected, result, 1e-12, "Result must be independent of the Converter instance supplied");
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("overflowProvider")
    void toDouble_Overflow(String description, OffsetDateTime input) {
        assertThrows(DateTimeException.class, () -> OffsetDateTimeConversions.toDouble(input, null), description);
    }
}