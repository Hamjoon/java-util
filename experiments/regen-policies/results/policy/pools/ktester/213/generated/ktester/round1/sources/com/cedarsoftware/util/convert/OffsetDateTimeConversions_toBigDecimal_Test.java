package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.math.BigInteger;
import java.time.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class OffsetDateTimeConversions_toBigDecimal_Test {

    private Converter converter;

    private MockedStatic<InstantConversions> instantConversionsMock;

    @BeforeEach
    void setupBeforeEach() {
        // Use a mock Converter – the real implementation requires ConverterOptions.
        converter = mock(Converter.class);
        // Mock the static methods of InstantConversions for the duration of each test.
        instantConversionsMock = mockStatic(InstantConversions.class);
    }

    @AfterEach
    void teardownAfterEach() {
        // Release the static mock to avoid side‑effects on other tests.
        instantConversionsMock.close();
    }

    /*  Helper to compute the BigDecimal that the stubbed InstantConversions
     *  should return – epoch seconds plus nanosecond fraction.
     * --------------------------------------------------------------------- */
    private static BigDecimal instantToBigDecimal(Instant instant) {
        BigDecimal seconds = new BigDecimal(BigInteger.valueOf(instant.getEpochSecond()));
        BigDecimal nanos = new BigDecimal(instant.getNano()).movePointLeft(9);
        return seconds.add(nanos);
    }

    private static Stream<Arguments> validOffsetDateTimeProvider() {
        return Stream.of(// 2023-03-15T12:34:56.789+02:00  → 2023-03-15T10:34:56.789Z
        Arguments.of("Standard conversion with positive offset", OffsetDateTime.parse("2023-03-15T12:34:56.789+02:00"), new BigDecimal("1678875296.789")), Arguments.of("Epoch start (UTC)", OffsetDateTime.parse("1970-01-01T00:00:00Z"), BigDecimal.ZERO), Arguments.of("Far‑future date with negative offset", OffsetDateTime.parse("9999-12-31T23:59:59.999999999-12:00"), new BigDecimal("253402300799.999999999")));
    }

    private static Stream<Arguments> differentOffsetsProvider() {
        return Stream.of(// +05:30 → subtract 5h30m
        Arguments.of("Offset +05:30 normalised to UTC", OffsetDateTime.parse("2023-06-01T08:00:00+05:30"), new BigDecimal("1685586600")), // -07:00 → add 7h
        Arguments.of("Offset -07:00 normalised to UTC", OffsetDateTime.parse("2023-06-01T08:00:00-07:00"), new BigDecimal("1685602800")));
    }

    private static Stream<Arguments> nanoPrecisionProvider() {
        return Stream.of(Arguments.of("Full nanosecond precision", OffsetDateTime.parse("2023-01-01T00:00:00.123456789Z"), new BigDecimal("1672531200.123456789")), Arguments.of("Single nanosecond", OffsetDateTime.parse("2023-01-01T00:00:00.000000001Z"), new BigDecimal("1672531200.000000001")));
    }

    @Test
    void toBigDecimal_delegatesToInstantConversions() {
        // GIVEN – an OffsetDateTime instance and an expected BigDecimal result.
        OffsetDateTime offsetDateTime = OffsetDateTime.of(// year
        2023, // month
        5, // day
        10, // hour
        12, // minute
        30, // second
        15, // nano
        123456789, ZoneOffset.UTC);
        Instant expectedInstant = offsetDateTime.toInstant();
        BigDecimal expected = new BigDecimal("12345.6789");
        // Mock the static call to InstantConversions.toBigDecimal(...)
        instantConversionsMock.when(() -> InstantConversions.toBigDecimal(eq(expectedInstant), eq(converter))).thenReturn(expected);
        // WHEN – the method under test is invoked.
        BigDecimal actual = OffsetDateTimeConversions.toBigDecimal(offsetDateTime, converter);
        // THEN – the result is exactly the mocked value and the static method was called once.
        assertEquals(expected, actual, "The returned BigDecimal should be the one provided by the mocked InstantConversions");
        instantConversionsMock.verify(() -> InstantConversions.toBigDecimal(eq(expectedInstant), eq(converter)), times(1));
    }

    /*  Parameterized test for the "ValidOffsetDateTime" group.
     * --------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("validOffsetDateTimeProvider")
    void toBigDecimal_ValidOffsetDateTime(String description, OffsetDateTime input, BigDecimal expected) {
        Instant instant = input.toInstant();
        instantConversionsMock.when(() -> InstantConversions.toBigDecimal(eq(instant), eq(converter))).thenReturn(expected);
        BigDecimal actual = OffsetDateTimeConversions.toBigDecimal(input, converter);
        assertEquals(expected, actual, description);
    }

    /*  Parameterized test for the "DifferentOffsets" group.
     * --------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("differentOffsetsProvider")
    void toBigDecimal_DifferentOffsets(String description, OffsetDateTime input, BigDecimal expected) {
        Instant instant = input.toInstant();
        instantConversionsMock.when(() -> InstantConversions.toBigDecimal(eq(instant), eq(converter))).thenReturn(expected);
        BigDecimal actual = OffsetDateTimeConversions.toBigDecimal(input, converter);
        assertEquals(expected, actual, description);
    }

    /*  Parameterized test for the "NanoPrecision" group.
     * --------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("nanoPrecisionProvider")
    void toBigDecimal_NanoPrecision(String description, OffsetDateTime input, BigDecimal expected) {
        Instant instant = input.toInstant();
        instantConversionsMock.when(() -> InstantConversions.toBigDecimal(eq(instant), eq(converter))).thenReturn(expected);
        BigDecimal actual = OffsetDateTimeConversions.toBigDecimal(input, converter);
        assertEquals(expected, actual, description);
    }

    /*  Null `from` argument – should throw NPE when the cast is attempted.
     * --------------------------------------------------------------------- */
    @Test
    void toBigDecimal_NullFrom() {
        assertThrows(NullPointerException.class, () -> OffsetDateTimeConversions.toBigDecimal(null, converter), "Passing null as the source object must result in NPE");
    }

    /*  Invalid type – a String is not an OffsetDateTime, expect ClassCastException.
     * --------------------------------------------------------------------- */
    @Test
    void toBigDecimal_InvalidType() {
        String notAnOffsetDateTime = "2023-01-01T00:00:00Z";
        assertThrows(ClassCastException.class, () -> OffsetDateTimeConversions.toBigDecimal(notAnOffsetDateTime, converter), "Providing a non‑OffsetDateTime should trigger ClassCastException");
    }

    /*  Null `converter` – the downstream static call should receive null and NPE.
     * --------------------------------------------------------------------- */
    @Test
    void toBigDecimal_NullConverter() {
        OffsetDateTime odt = OffsetDateTime.parse("2023-03-15T12:34:56Z");
        // Configure the mock to throw NPE when the converter argument is null.
        instantConversionsMock.when(() -> InstantConversions.toBigDecimal(any(Instant.class), isNull())).thenThrow(new NullPointerException("Converter is null"));
        assertThrows(NullPointerException.class, () -> OffsetDateTimeConversions.toBigDecimal(odt, null), "A null Converter must cause a NullPointerException from the delegated call");
    }

    /*  Instant out of range – OffsetDateTime.toInstant() throws DateTimeException.
     * --------------------------------------------------------------------- */
    @Test
    void toBigDecimal_InstantOutOfRange() {
        // Year 1,000,000,000 is beyond the range supported by Instant.
        OffsetDateTime outOfRange = OffsetDateTime.of(1_000_000_000, 1, 1, 0, 0, 0, 0, ZoneOffset.UTC);
        assertThrows(DateTimeException.class, () -> OffsetDateTimeConversions.toBigDecimal(outOfRange, converter), "Creating an Instant from an out‑of‑range OffsetDateTime must throw DateTimeException");
    }

    /*  Converter that throws – we simulate by making the static method throw.
     * --------------------------------------------------------------------- */
    @Test
    void toBigDecimal_ConverterThrows() {
        OffsetDateTime odt = OffsetDateTime.parse("2023-03-15T12:34:56Z");
        Instant instant = odt.toInstant();
        instantConversionsMock.when(() -> InstantConversions.toBigDecimal(eq(instant), eq(converter))).thenThrow(new IllegalStateException("Converter failure"));
        assertThrows(IllegalStateException.class, () -> OffsetDateTimeConversions.toBigDecimal(odt, converter), "The IllegalStateException from the delegated conversion must propagate");
    }

    /*  Converter returns null – the method returns null; using the result causes NPE.
     * --------------------------------------------------------------------- */
    @Test
    void toBigDecimal_ConverterReturnsNull() {
        OffsetDateTime odt = OffsetDateTime.parse("2023-03-15T12:34:56Z");
        Instant instant = odt.toInstant();
        // Stub to return null.
        instantConversionsMock.when(() -> InstantConversions.toBigDecimal(eq(instant), eq(converter))).thenReturn(null);
        BigDecimal result = OffsetDateTimeConversions.toBigDecimal(odt, converter);
        assertNull(result, "The delegated method returns null when the static conversion returns null");
        // Using the result should now throw NPE.
        assertThrows(NullPointerException.class, () -> result.toString(), "Operating on a null BigDecimal must raise NullPointerException");
    }
}
