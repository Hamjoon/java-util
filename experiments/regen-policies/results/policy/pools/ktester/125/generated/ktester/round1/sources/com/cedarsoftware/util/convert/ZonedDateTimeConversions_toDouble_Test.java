package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.*;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class ZonedDateTimeConversions_toDouble_Test {

    private ConverterOptions options;

    private Converter converter;

    @BeforeEach
    void setupBeforeEach() {
        // The Converter now requires a ConverterOptions instance.
        // <-- initialise options
//         options = new ConverterOptions();
        converter = new Converter(options);
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly required.
        converter = null;
        options = null;
    }

    /**
     * Supplies test data for {@link #toDouble_validConversion}.
     */
//     private static Stream<Arguments> validConversionProvider() {
//         // Create a default options instance for the Converter used in the provider.
//         ConverterOptions defaultOpts = new ConverterOptions();
//         Converter defaultConv = new Converter(defaultOpts);
//         ZonedDateTime zdt = ZonedDateTime.of(2023, 1, 1, 12, 30, 45, 0, ZoneId.of("UTC"));
//         // Compute the expected double: seconds since epoch + nanosecond fraction.
//         Instant instant = zdt.toInstant();
//         double expected = instant.getEpochSecond() + instant.getNano() / 1_000_000_000.0;
//         return Stream.of(Arguments.of(zdt, defaultConv, expected));
//     }

    @Test
    void toDouble_returnsSameValueAsConverterConvert() {
        // GIVEN a known ZonedDateTime instance
        // 2021‑06‑01T12:00:00.123456789Z
        Instant instant = Instant.ofEpochSecond(1_622_548_800L, 123_456_789);
        ZonedDateTime zdt = ZonedDateTime.ofInstant(instant, ZoneOffset.UTC);
        // WHEN the static conversion method is invoked
        double actual = ZonedDateTimeConversions.toDouble(zdt, converter);
        // THEN the result must match the value produced by the public Converter API
        double expected = converter.convert(zdt, Double.class);
        assertEquals(expected, actual, "ZonedDateTimeConversions.toDouble should delegate to InstantConversions");
    }

    @Test
    void toDouble_invalidSource_throwsClassCastException() {
        // GIVEN an object that is NOT a ZonedDateTime
        Object notAZonedDateTime = "2021-06-01T12:00:00Z";
        // WHEN/THEN a ClassCastException is expected because the method casts directly
        assertThrows(ClassCastException.class, () -> ZonedDateTimeConversions.toDouble(notAZonedDateTime, converter), "Passing a non‑ZonedDateTime should result in ClassCastException");
    }

    /**
     * Parameterized test for valid conversions.
     * The expected double value is the epoch‑second representation of the supplied ZonedDateTime
     * (including fractional seconds derived from nanoseconds).
     */
    @ParameterizedTest(name = "{index}: toDouble({0}) == {2}")
    @MethodSource("validConversionProvider")
    void toDouble_validConversion(ZonedDateTime input, Converter conv, double expected) {
        double actual = ZonedDateTimeConversions.toDouble(input, conv);
        // Use a small delta because floating‑point arithmetic may introduce rounding noise
        assertEquals(expected, actual, 1e-12, "Conversion of ZonedDateTime to double should equal its epoch‑second value");
    }
}