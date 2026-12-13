package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.*;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DoubleConversions_toOffsetTime_Test {

    private Converter converter;

    @BeforeEach
    void setupBeforeEach() {
        // Create a mock Converter that returns a mock ConverterOptions
        // whose getZoneId() yields the system default zone.
        ConverterOptions options = mock(ConverterOptions.class);
        // make the stubbing lenient – the mock may not be used in every test
        lenient().when(options.getZoneId()).thenReturn(ZoneId.systemDefault());
        converter = mock(Converter.class);
        lenient().when(converter.getOptions()).thenReturn(options);
    }

    /**
     * Creates a mock {@link Converter} that returns a {@link ConverterOptions}
     *  whose {@code getZoneId()} yields the supplied {@code zone}.
     */
    private static Converter mockConverterWithZone(ZoneId zone) {
        Converter converter = mock(Converter.class);
        ConverterOptions options = mock(ConverterOptions.class);
        when(converter.getOptions()).thenReturn(options);
        when(options.getZoneId()).thenReturn(zone);
        return converter;
    }

    /**
     * Creates a mock {@link Converter} whose {@code getOptions()} returns {@code null}.
     */
    private static Converter mockConverterWithNullOptions() {
        Converter converter = mock(Converter.class);
        when(converter.getOptions()).thenReturn(null);
        return converter;
    }

    /**
     * Creates a mock {@link Converter} whose {@code getOptions()} returns an
     *  options object whose {@code getZoneId()} returns {@code null}.
     */
    private static Converter mockConverterWithNullZone() {
        Converter converter = mock(Converter.class);
        ConverterOptions options = mock(ConverterOptions.class);
        when(converter.getOptions()).thenReturn(options);
        when(options.getZoneId()).thenReturn(null);
        return converter;
    }

    private static Stream<Arguments> validConversionProvider() {
        return Stream.of(// zero seconds, UTC
        Arguments.of(0.0, mockConverterWithZone(ZoneOffset.UTC), OffsetTime.of(0, 0, 0, 0, ZoneOffset.UTC), "Convert 0.0 seconds (midnight) to UTC OffsetTime"), // whole seconds only, UTC
        Arguments.of(3600.0, mockConverterWithZone(ZoneOffset.UTC), OffsetTime.of(1, 0, 0, 0, ZoneOffset.UTC), "Convert 3600.0 seconds (01:00:00) to UTC OffsetTime"), // fractional seconds, UTC
        Arguments.of(3661.5, mockConverterWithZone(ZoneOffset.UTC), OffsetTime.of(1, 1, 1, 500_000_000, ZoneOffset.UTC), "Convert 3661.5 seconds (01:01:01.5) to UTC OffsetTime"), // maximum allowed seconds, UTC
        Arguments.of(86_399.999_999_999, mockConverterWithZone(ZoneOffset.UTC), OffsetTime.of(23, 59, 59, 999_999_999, ZoneOffset.UTC), "Convert max valid seconds to UTC OffsetTime"), // different time zones – EST (UTC‑05:00)
        Arguments.of(43_200.0, mockConverterWithZone(ZoneOffset.ofHours(-5)), OffsetTime.of(12, 0, 0, 0, ZoneOffset.ofHours(-5)), "Convert 43200.0 seconds (12:00) using EST converter"), // different time zones – Kathmandu (UTC+05:45)
        Arguments.of(0.0, mockConverterWithZone(ZoneOffset.ofHoursMinutes(5, 45)), OffsetTime.of(0, 0, 0, 0, ZoneOffset.ofHoursMinutes(5, 45)), "Convert 0.0 seconds using Kathmandu converter"), // minimal positive nanosecond, UTC
        Arguments.of(1e-9, mockConverterWithZone(ZoneOffset.UTC), OffsetTime.of(0, 0, 0, 1, ZoneOffset.UTC), "Convert 1e-9 seconds (1 nanosecond) to UTC OffsetTime"), // just under one second, UTC
        Arguments.of(0.999_999_999, mockConverterWithZone(ZoneOffset.UTC), OffsetTime.of(0, 0, 0, 999_999_999, ZoneOffset.UTC), "Convert 0.999999999 seconds (just under 1s) to UTC OffsetTime"), // negative zero, UTC (treated as zero)
        Arguments.of(-0.0, mockConverterWithZone(ZoneOffset.UTC), OffsetTime.of(0, 0, 0, 0, ZoneOffset.UTC), "Convert -0.0 seconds (negative zero) to UTC OffsetTime"), // NaN handling – should resolve to midnight UTC
        Arguments.of(Double.NaN, mockConverterWithZone(ZoneOffset.UTC), OffsetTime.of(0, 0, 0, 0, ZoneOffset.UTC), "Convert Double.NaN to UTC OffsetTime (expected midnight)"));
    }

    private static Stream<Arguments> invalidConversionProvider() {
        return Stream.of(// negative seconds
        Arguments.of(-0.1, mockConverterWithZone(ZoneOffset.UTC), IllegalArgumentException.class, "must be >= 0 && <= 86399.999999999", "Negative seconds should trigger IllegalArgumentException"), // seconds exceed day limit
        Arguments.of(86_400.0, mockConverterWithZone(ZoneOffset.UTC), IllegalArgumentException.class, "must be >= 0 && <= 86399.999999999", "Exactly 24 hours should trigger IllegalArgumentException"), // non‑numeric object (String)
        Arguments.of("not a number", mockConverterWithZone(ZoneOffset.UTC), ClassCastException.class, null, "String input should cause ClassCastException"), // null from value
        Arguments.of(null, mockConverterWithZone(ZoneOffset.UTC), NullPointerException.class, null, "Null source value should cause NullPointerException"), // null converter
        Arguments.of(0.0, null, NullPointerException.class, null, "Null converter should cause NullPointerException"), // Float object (cannot cast to double)
        Arguments.of(Float.valueOf(123.45f), mockConverterWithZone(ZoneOffset.UTC), ClassCastException.class, null, "Float object should cause ClassCastException"), // Integer object
        Arguments.of(Integer.valueOf(42), mockConverterWithZone(ZoneOffset.UTC), ClassCastException.class, null, "Integer object should cause ClassCastException"), // Long object
        Arguments.of(Long.valueOf(123456789L), mockConverterWithZone(ZoneOffset.UTC), ClassCastException.class, null, "Long object should cause ClassCastException"), // positive infinity
        Arguments.of(Double.POSITIVE_INFINITY, mockConverterWithZone(ZoneOffset.UTC), IllegalArgumentException.class, "must be >= 0 && <= 86399.999999999", "Positive infinity should trigger IllegalArgumentException"), // negative infinity
        Arguments.of(Double.NEGATIVE_INFINITY, mockConverterWithZone(ZoneOffset.UTC), IllegalArgumentException.class, "must be >= 0 && <= 86399.999999999", "Negative infinity should trigger IllegalArgumentException"), // excessively large double
        Arguments.of(1e20, mockConverterWithZone(ZoneOffset.UTC), IllegalArgumentException.class, "must be >= 0 && <= 86399.999999999", "Huge double should trigger IllegalArgumentException"), // just over day limit
        Arguments.of(86_399.999_999_9995, mockConverterWithZone(ZoneOffset.UTC), IllegalArgumentException.class, "must be >= 0 && <= 86399.999999999", "Value slightly above max should trigger IllegalArgumentException"), // converter with null ZoneId
        Arguments.of(3600.0, mockConverterWithNullZone(), NullPointerException.class, null, "Converter returning null ZoneId should cause NullPointerException"), // converter with null Options
        Arguments.of(7200.0, mockConverterWithNullOptions(), NullPointerException.class, null, "Converter returning null Options should cause NullPointerException"));
    }

    @Test
    void toOffsetTime_validSeconds_returnsExpectedOffsetTime() {
        // given
        // 1 hour + 0.5 seconds
        double seconds = 3600.5;
        // whole seconds part
        long wholeSecs = (long) seconds;
        // fractional part
        double fractional = seconds - wholeSecs;
        // nanos from fractional part
        long nanos = (long) (fractional * 1_000_000_000L);
        Instant instant = Instant.ofEpochSecond(wholeSecs, nanos);
        ZoneId zone = converter.getOptions().getZoneId();
        OffsetTime expected = OffsetTime.ofInstant(instant, zone);
        // when
        OffsetTime actual = DoubleConversions.toOffsetTime(seconds, converter);
        // then
        assertEquals(expected, actual, "OffsetTime should be calculated from the double seconds value");
    }

    @Test
    void toOffsetTime_negativeSeconds_throwsIllegalArgumentException() {
        // given
        double seconds = -1.0;
        // when / then
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> DoubleConversions.toOffsetTime(seconds, converter));
        assertTrue(ex.getMessage().contains("Input value [-1.0]"), "Exception message should contain the offending input value");
    }

    @Test
    void toOffsetTime_secondsExceedingOneDay_throwsIllegalArgumentException() {
        // given
        double seconds = 86_400.0;
        // when / then
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> DoubleConversions.toOffsetTime(seconds, converter));
        assertTrue(ex.getMessage().contains("Input value [86400.0]"), "Exception message should contain the offending input value");
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("validConversionProvider")
    void toOffsetTime_validConversions(Object from, Converter converter, OffsetTime expected, String description) {
        // when
        OffsetTime actual = DoubleConversions.toOffsetTime(from, converter);
        // then
        assertEquals(expected, actual, description);
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("invalidConversionProvider")
    void toOffsetTime_invalidConversions(Object from, Converter converter, Class<? extends Throwable> expectedException, String expectedMessagePart, String description) {
        // when / then
        Throwable ex = assertThrows(expectedException, () -> DoubleConversions.toOffsetTime(from, converter), description);
        if (expectedMessagePart != null) {
            assertTrue(ex.getMessage().contains(expectedMessagePart), "Exception message should contain expected fragment");
        }
    }
}
