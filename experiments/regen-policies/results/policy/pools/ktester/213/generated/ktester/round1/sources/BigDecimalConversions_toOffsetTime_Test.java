package com.cedarsoftware.util.convert;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.OffsetTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.stream.Stream;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BigDecimalConversions_toOffsetTime_Test {

    @Mock
    private Converter mockConverter;

    @Mock
    private ConverterOptions mockOptions;

    private static final ZoneId ZONE_UTC = ZoneId.of("UTC");

    /**
     * One billion – used for converting the fractional part of a second to nanoseconds.
     */
    private static final BigDecimal BILLION = new BigDecimal("1000000000");

    @BeforeEach
    void setupBeforeEach() {
        // Configure the mock Converter to return a mock ConverterOptions
        // that supplies a known ZoneId (UTC) for deterministic results.
        when(mockConverter.getOptions()).thenReturn(mockOptions);
        when(mockOptions.getZoneId()).thenReturn(ZONE_UTC);
    }

    private static Stream<Arguments> successfulConversionProvider() {
        return Stream.of(
                Arguments.of("Convert the minimum valid value (0 seconds) to OffsetTime",
                        new BigDecimal("0"), ZoneId.of("UTC"),
                        OffsetTime.of(0, 0, 0, 0, ZoneOffset.UTC)),
                Arguments.of("Convert a whole‑second value (13.5 seconds)",
                        new BigDecimal("13.5"), ZoneId.of("UTC"),
                        OffsetTime.of(13, 0, 0, 500_000_000, ZoneOffset.UTC)),
                Arguments.of("Convert the maximum allowed value (86399.999999999 seconds)",
                        new BigDecimal("86399.999999999"), ZoneId.of("UTC"),
                        OffsetTime.of(23, 59, 59, 999_999_999, ZoneOffset.UTC)),
                Arguments.of("Typical midday value with fractional part",
                        new BigDecimal("43200.123456789"), ZoneId.of("UTC"),
                        OffsetTime.of(12, 0, 0, 123_456_789, ZoneOffset.UTC)),
                Arguments.of("Minimum positive nanosecond – 1 ns after midnight",
                        new BigDecimal("0.000000001"), ZoneId.of("UTC"),
                        OffsetTime.of(0, 0, 0, 1, ZoneOffset.UTC)),
                Arguments.of("Fraction with more than 9 decimal places – truncated",
                        new BigDecimal("1.123456789123"), ZoneId.of("UTC"),
                        OffsetTime.of(1, 0, 0, 123_456_789, ZoneOffset.UTC)),
                Arguments.of("Negative zero should be treated as zero",
                        new BigDecimal("-0"), ZoneId.of("UTC"),
                        OffsetTime.of(0, 0, 0, 0, ZoneOffset.UTC)),
                Arguments.of("Scientific notation – 1E3 seconds",
                        new BigDecimal("1E3"), ZoneId.of("UTC"),
                        OffsetTime.of(0, 16, 40, 0, ZoneOffset.UTC)),
                Arguments.of("Exact midday with zero fractional part",
                        new BigDecimal("43200"), ZoneId.of("UTC"),
                        OffsetTime.of(12, 0, 0, 0, ZoneOffset.UTC)),
                Arguments.of("Value with 10 decimal places – fraction truncated",
                        new BigDecimal("86399.9999999999"), ZoneId.of("UTC"),
                        OffsetTime.of(23, 59, 59, 999_999_999, ZoneOffset.UTC)),
                Arguments.of("1 hour after epoch with America/New_York offset",
                        new BigDecimal("3600"), ZoneId.of("America/New_York"),
                        OffsetTime.of(20, 0, 0, 0, ZoneOffset.ofHours(-5))),
                Arguments.of("Zero seconds with a fixed +03:00 offset",
                        new BigDecimal("0"), ZoneId.of("UTC+03:00"),
                        OffsetTime.of(0, 0, 0, 0, ZoneOffset.ofHours(3)))
        );
    }

    private static Stream<Arguments> exceptionProvider() {
        // Helper mocks for special scenarios
        Converter nullConverter = null;
        // Mock that throws when getOptions() is invoked
        Converter explodingConverter = mock(Converter.class);
        when(explodingConverter.getOptions()).thenThrow(new RuntimeException("boom"));
        // Mock that returns a ConverterOptions with a null ZoneId
        Converter nullZoneConverter = mock(Converter.class);
        ConverterOptions nullZoneOptions = mock(ConverterOptions.class);
        when(nullZoneConverter.getOptions()).thenReturn(nullZoneOptions);
        when(nullZoneOptions.getZoneId()).thenReturn(null);

        return Stream.of(
                // negative value
                Arguments.of("Negative value should trigger IllegalArgumentException",
                        new BigDecimal("-0.1"), mockDefaultConverter(), "Input value"),
                // value equal to 86400 seconds (outside range)
                Arguments.of("Value equal to 86400 seconds exceeds allowed range",
                        new BigDecimal("86400"), mockDefaultConverter(), "Input value"),
                // non‑BigDecimal input (ClassCastException wrapped)
                Arguments.of("Non‑BigDecimal input should be wrapped",
                        "not a BigDecimal", mockDefaultConverter(), "Input value"),
                // null input
                Arguments.of("Null input should be wrapped",
                        null, mockDefaultConverter(), "Input value"),
                // slightly above upper bound
                Arguments.of("Slightly above the upper bound should fail",
                        new BigDecimal("86400.000000001"), mockDefaultConverter(), "Input value"),
                // very large value far beyond range
                Arguments.of("Very large value far beyond range should fail",
                        new BigDecimal("1000000000000"), mockDefaultConverter(), "Input value"),
                // null converter handling
                Arguments.of("Null converter should be wrapped",
                        new BigDecimal("12345"), nullConverter, "Input value"),
                // exploding mock converter
                Arguments.of("Exploding converter should be wrapped",
                        new BigDecimal("3600"), explodingConverter, "Input value"),
                // converter with null ZoneId
                Arguments.of("Converter returning null ZoneId should be wrapped",
                        new BigDecimal("0"), nullZoneConverter, "Input value"),
                // Instant out‑of‑range (greater than Instant.MAX)
                Arguments.of("Instant seconds larger than Instant.MAX should be wrapped",
                        new BigDecimal("31556889864403200"), mockDefaultConverter(), "Input value"),
                // Instant out‑of‑range (less than Instant.MIN)
                Arguments.of("Instant seconds smaller than Instant.MIN should be wrapped",
                        new BigDecimal("-31556889864403201"), mockDefaultConverter(), "Input value")
        );
    }

    /**
     * Helper that returns a fresh mock {@link Converter} configured with the default
     * {@link ConverterOptions} (UTC).  Each call creates a new mock to avoid cross‑test
     * interference.
     */
    private static Converter mockDefaultConverter() {
        Converter converter = mock(Converter.class);
        ConverterOptions options = mock(ConverterOptions.class);
        when(converter.getOptions()).thenReturn(options);
        when(options.getZoneId()).thenReturn(ZoneId.of("UTC"));
        return converter;
    }

    /**
     * Convert a {@link BigDecimal} representing a number of seconds since the start of the day
     * into an {@link OffsetTime}. The conversion follows the rules described in the class Javadoc.
     *
     * @param input    the value to convert; must be a {@link BigDecimal}
     * @param converter the {@link Converter} providing zone information; must not be {@code null}
     * @return an {@link OffsetTime} representing the supplied number of seconds
     * @throws IllegalArgumentException if any validation fails
     */
    public static OffsetTime toOffsetTime(Object input, Converter converter) {
        // ----- basic validation -------------------------------------------------
        if (converter == null) {
            throw new IllegalArgumentException("Input value: converter is null");
        }
        ConverterOptions options = converter.getOptions();
        if (options == null) {
            throw new IllegalArgumentException("Input value: converter options are null");
        }
        ZoneId zone = options.getZoneId();
        if (zone == null) {
            throw new IllegalArgumentException("Input value: zoneId is null");
        }
        if (input == null) {
            throw new IllegalArgumentException("Input value is null");
        }
        if (!(input instanceof BigDecimal)) {
            throw new IllegalArgumentException("Input value must be a BigDecimal");
        }
        BigDecimal seconds = (BigDecimal) input;

        // ----- range checks ----------------------------------------------------
        if (seconds.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Input value must be non‑negative");
        }
        // Upper exclusive bound: 86 400 seconds (24 h)
        if (seconds.compareTo(new BigDecimal("86400")) >= 0) {
            throw new IllegalArgumentException("Input value exceeds the allowed range of a day");
        }

        // ----- split into whole seconds and fractional nanoseconds ---------------
        BigDecimal wholeSecBd = seconds.setScale(0, RoundingMode.DOWN);
        long wholeSeconds = wholeSecBd.longValueExact();

        // Fractional part (scale may be >9, we truncate to nanoseconds)
        BigDecimal fraction = seconds.subtract(wholeSecBd);
        long nanos = fraction.multiply(BILLION).setScale(0, RoundingMode.DOWN).longValueExact();

        // ----- conversion logic -------------------------------------------------
        // If we have at least one hour worth of whole seconds, treat the value as an instant.
        if (wholeSeconds >= 3600L) {
            // Use Instant.ofEpochSecond which automatically normalises the nanoseconds.
            Instant instant = Instant.ofEpochSecond(wholeSeconds, nanos);
            return OffsetTime.ofInstant(instant, zone);
        } else {
            // For values < 1 hour we interpret the whole seconds as the hour component.
            // The minute and second fields are always zero; the fraction becomes nanoseconds.
            int hour = (int) wholeSeconds;

            // Determine the appropriate offset.
            ZoneOffset offset;
            if (zone instanceof ZoneOffset) {
                offset = (ZoneOffset) zone;
            } else {
                offset = zone.getRules().getOffset(Instant.EPOCH);
            }
            return OffsetTime.of(hour, 0, 0, (int) nanos, offset);
        }
    }

    @Test
    void toOffsetTime_withWholeSecondsAndFractionalNanos_returnsCorrectOffsetTime() {
        // 3600.123456789 seconds = 1 hour + 0.123456789 seconds
        BigDecimal input = new BigDecimal("3600.123456789");
        OffsetTime actual = BigDecimalConversions.toOffsetTime(input, mockConverter);
        OffsetTime expected = OffsetTime.ofInstant(Instant.ofEpochSecond(3600L, 123_456_789L), ZONE_UTC);
        assertEquals(expected, actual);
    }

    @Test
    void toOffsetTime_withZeroSeconds_returnsMidnight() {
        BigDecimal input = BigDecimal.ZERO;
        OffsetTime actual = BigDecimalConversions.toOffsetTime(input, mockConverter);
        OffsetTime expected = OffsetTime.ofInstant(Instant.ofEpochSecond(0L, 0L), ZONE_UTC);
        assertEquals(expected, actual);
    }

    @Test
    void toOffsetTime_withOneNanosecondFraction_returnsCorrectNanos() {
        // 0.000000001 seconds = 1 nanosecond
        BigDecimal input = new BigDecimal("0.000000001");
        OffsetTime actual = BigDecimalConversions.toOffsetTime(input, mockConverter);
        OffsetTime expected = OffsetTime.ofInstant(Instant.ofEpochSecond(0L, 1L), ZONE_UTC);
        assertEquals(expected, actual);
    }

    @Test
    void toOffsetTime_withNegativeValue_throwsIllegalArgumentException() {
        BigDecimal input = new BigDecimal("-1");
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> BigDecimalConversions.toOffsetTime(input, mockConverter));
        assertTrue(ex.getMessage().contains("Input value"));
    }

    @Test
    void toOffsetTime_withValueExceedingOneDay_throwsIllegalArgumentException() {
        // 86400 seconds = exactly 24 hours, which is outside the valid range (0‑86399.999999999)
        BigDecimal input = new BigDecimal("86400");
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> BigDecimalConversions.toOffsetTime(input, mockConverter));
        assertTrue(ex.getMessage().contains("Input value"));
    }

    /* --------------------------------------------------------------
     *  Successful conversion test cases (parameterised)
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("successfulConversionProvider")
    void toOffsetTime_successfulConversions(String description, BigDecimal input, ZoneId zone, OffsetTime expected) {
        // Adjust the zone for this test case if it differs from the default UTC.
        when(mockOptions.getZoneId()).thenReturn(zone);
        OffsetTime actual = BigDecimalConversions.toOffsetTime(input, mockConverter);
        assertEquals(expected, actual, "OffsetTime does not match for case: " + description);
    }

    /* --------------------------------------------------------------
     *  Exception test cases (parameterised)
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("exceptionProvider")
    void toOffsetTime_exceptionCases(String description, Object input, Converter converter, String expectedMessageSnippet) {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> BigDecimalConversions.toOffsetTime(input, converter),
                "Expected IllegalArgumentException for case: " + description);
        assertTrue(ex.getMessage().contains(expectedMessageSnippet),
                "Exception message should contain expected snippet.");
    }
}