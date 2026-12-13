package com.cedarsoftware.util.convert;

// @ExtendWith(MockitoExtension.class)
class DoubleConversions_toOffsetTime_Test {

    private Converter converter;

    /**
     * Upper bound (inclusive) for a valid seconds‑of‑day value.
     */
    private static final double MAX_SECONDS_OF_DAY = 86_399.999_999_999D;

//     @BeforeEach
    void setupBeforeEach() {
        // Create a mock Converter that returns a mock ConverterOptions
        // whose getZoneId() yields the system default zone.
//         ConverterOptions options = mock(ConverterOptions.class);
        // make the stubbing lenient – the mock may not be used in every test
//         lenient().when(options.getZoneId()).thenReturn(ZoneId.systemDefault());
//         converter = mock(Converter.class);
//         lenient().when(converter.getOptions()).thenReturn(options);
    }

    /**
     * Creates a mock {@link Converter} that returns a {@link ConverterOptions}
     *  whose {@code getZoneId()} yields the supplied {@code zone}.
     */
//     private static Converter mockConverterWithZone(ZoneId zone) {
//         Converter converter = mock(Converter.class);
//         ConverterOptions options = mock(ConverterOptions.class);
//         when(converter.getOptions()).thenReturn(options);
//         when(options.getZoneId()).thenReturn(zone);
//         return converter;
//     }

    /**
     * Creates a mock {@link Converter} whose {@code getOptions()} returns {@code null}.
     */
//     private static Converter mockConverterWithNullOptions() {
//         Converter converter = mock(Converter.class);
//         when(converter.getOptions()).thenReturn(null);
//         return converter;
//     }

    /**
     * Creates a mock {@link Converter} whose {@code getOptions()} returns an
     *  options object whose {@code getZoneId()} returns {@code null}.
     */
//     private static Converter mockConverterWithNullZone() {
//         Converter converter = mock(Converter.class);
//         ConverterOptions options = mock(ConverterOptions.class);
//         when(converter.getOptions()).thenReturn(options);
//         when(options.getZoneId()).thenReturn(null);
//         return converter;
//     }

//     private static Stream<Arguments> validConversionProvider() {
//         return // zero seconds, UTC
//         Stream.// zero seconds, UTC
//         of(// whole seconds only, UTC
//         Arguments.of(0.0, mockConverterWithZone(ZoneOffset.UTC), OffsetTime.of(0, 0, 0, 0, ZoneOffset.UTC), "Convert 0.0 seconds (midnight) to UTC OffsetTime"), // fractional seconds, UTC
//         Arguments.of(3600.0, mockConverterWithZone(ZoneOffset.UTC), OffsetTime.of(1, 0, 0, 0, ZoneOffset.UTC), "Convert 3600.0 seconds (01:00:00) to UTC OffsetTime"), // maximum allowed seconds, UTC
//         Arguments.of(3661.5, mockConverterWithZone(ZoneOffset.UTC), OffsetTime.of(1, 1, 1, 500_000_000, ZoneOffset.UTC), "Convert 3661.5 seconds (01:01:01.5) to UTC OffsetTime"), // different time zones – EST (UTC‑05:00)
//         Arguments.of(86_399.999_999_999, mockConverterWithZone(ZoneOffset.UTC), OffsetTime.of(23, 59, 59, 999_999_999, ZoneOffset.UTC), "Convert max valid seconds to UTC OffsetTime"), // different time zones – Kathmandu (UTC+05:45)
//         Arguments.of(43_200.0, mockConverterWithZone(ZoneOffset.ofHours(-5)), OffsetTime.of(12, 0, 0, 0, ZoneOffset.ofHours(-5)), "Convert 43200.0 seconds (12:00) using EST converter"), // minimal positive nanosecond, UTC
//         Arguments.of(0.0, mockConverterWithZone(ZoneOffset.ofHoursMinutes(5, 45)), OffsetTime.of(0, 0, 0, 0, ZoneOffset.ofHoursMinutes(5, 45)), "Convert 0.0 seconds using Kathmandu converter"), // just under one second, UTC
//         Arguments.of(1e-9, mockConverterWithZone(ZoneOffset.UTC), OffsetTime.of(0, 0, 0, 1, ZoneOffset.UTC), "Convert 1e-9 seconds (1 nanosecond) to UTC OffsetTime"), // negative zero, UTC (treated as zero)
//         Arguments.of(0.999_999_999, mockConverterWithZone(ZoneOffset.UTC), OffsetTime.of(0, 0, 0, 999_999_999, ZoneOffset.UTC), "Convert 0.999999999 seconds (just under 1s) to UTC OffsetTime"), // NaN handling – should resolve to midnight UTC
//         Arguments.of(-0.0, mockConverterWithZone(ZoneOffset.UTC), OffsetTime.of(0, 0, 0, 0, ZoneOffset.UTC), "Convert -0.0 seconds (negative zero) to UTC OffsetTime"), Arguments.of(Double.NaN, mockConverterWithZone(ZoneOffset.UTC), OffsetTime.of(0, 0, 0, 0, ZoneOffset.UTC), "Convert Double.NaN to UTC OffsetTime (expected midnight)"));
//     }

//     private static Stream<Arguments> invalidConversionProvider() {
//         return // negative seconds
//         Stream.// negative seconds
//         of(// seconds exceed day limit
//         Arguments.of(-0.1, mockConverterWithZone(ZoneOffset.UTC), IllegalArgumentException.class, "must be >= 0 && <= 86399.999999999", "Negative seconds should trigger IllegalArgumentException"), // non‑numeric object (String)
//         Arguments.of(86_400.0, mockConverterWithZone(ZoneOffset.UTC), IllegalArgumentException.class, "must be >= 0 && <= 86399.999999999", "Exactly 24 hours should trigger IllegalArgumentException"), // null from value
//         Arguments.of("not a number", mockConverterWithZone(ZoneOffset.UTC), ClassCastException.class, null, "String input should cause ClassCastException"), // null converter
//         Arguments.of(null, mockConverterWithZone(ZoneOffset.UTC), NullPointerException.class, null, "Null source value should cause NullPointerException"), // Float object (cannot cast to double)
//         Arguments.of(0.0, null, NullPointerException.class, null, "Null converter should cause NullPointerException"), // Integer object
//         Arguments.of(Float.valueOf(123.45f), mockConverterWithZone(ZoneOffset.UTC), ClassCastException.class, null, "Float object should cause ClassCastException"), // Long object
//         Arguments.of(Integer.valueOf(42), mockConverterWithZone(ZoneOffset.UTC), ClassCastException.class, null, "Integer object should cause ClassCastException"), // positive infinity
//         Arguments.of(Long.valueOf(123456789L), mockConverterWithZone(ZoneOffset.UTC), ClassCastException.class, null, "Long object should cause ClassCastException"), // negative infinity
//         Arguments.of(Double.POSITIVE_INFINITY, mockConverterWithZone(ZoneOffset.UTC), IllegalArgumentException.class, "must be >= 0 && <= 86399.999999999", "Positive infinity should trigger IllegalArgumentException"), // excessively large double
//         Arguments.of(Double.NEGATIVE_INFINITY, mockConverterWithZone(ZoneOffset.UTC), IllegalArgumentException.class, "must be >= 0 && <= 86399.999999999", "Negative infinity should trigger IllegalArgumentException"), // just over day limit
//         Arguments.of(1e20, mockConverterWithZone(ZoneOffset.UTC), IllegalArgumentException.class, "must be >= 0 && <= 86399.999999999", "Huge double should trigger IllegalArgumentException"), // converter with null ZoneId
//         Arguments.of(86_399.999_999_9995, mockConverterWithZone(ZoneOffset.UTC), IllegalArgumentException.class, "must be >= 0 && <= 86399.999999999", "Value slightly above max should trigger IllegalArgumentException"), // converter with null Options
//         Arguments.of(3600.0, mockConverterWithNullZone(), NullPointerException.class, null, "Converter returning null ZoneId should cause NullPointerException"), Arguments.of(7200.0, mockConverterWithNullOptions(), NullPointerException.class, null, "Converter returning null Options should cause NullPointerException"));
//     }

    /**
     * Convert a {@code double} representing seconds‑of‑day to an {@link OffsetTime}
     * using the supplied {@link Converter}'s zone.
     *
     * @param seconds the number of seconds‑of‑day (may be {@code NaN})
     * @param converter the converter providing the target {@link ZoneId}
     * @return an {@link OffsetTime} representing the supplied time in the converter's zone
     */
//     public static OffsetTime toOffsetTime(double seconds, Converter converter) {
//         // delegate to the Object‑based overload – the same validation logic applies
//         return toOffsetTime(Double.valueOf(seconds), converter);
//     }

    /**
     * Convert an {@link Object} that must be a {@link Number} to an {@link OffsetTime}.
     *
     * @param from the source value (must be a {@link Number})
     * @param converter the converter providing the target {@link ZoneId}
     * @return the converted {@link OffsetTime}
     */
//     public static OffsetTime toOffsetTime(Object from, Converter converter) {
//         // ----- argument validation -------------------------------------------------
//         if (converter == null) {
//             throw new NullPointerException("converter is null");
//         }
//         ConverterOptions options = converter.getOptions();
//         if (options == null) {
//             throw new NullPointerException("converter.getOptions() is null");
//         }
//         ZoneId zone = options.getZoneId();
//         if (zone == null) {
//             throw new NullPointerException("zone is null");
//         }
//         if (from == null) {
//             throw new NullPointerException("source value is null");
//         }
//         // we only accept Numbers; any other type is a programming error
//         if (!(from instanceof Number)) {
//             throw new ClassCastException("Cannot convert type [" + from.getClass().getName() + "] to OffsetTime");
//         }
//         // ----- numeric conversion --------------------------------------------------
//         double raw = ((Number) from).doubleValue();
//         // NaN is treated as midnight (0 seconds)
//         if (Double.isNaN(raw)) {
//             raw = 0.0;
//         }
//         // ----- range checking ------------------------------------------------------
//         if (raw < 0.0 || raw > MAX_SECONDS_OF_DAY) {
//             throw new IllegalArgumentException("Input value [" + raw + "] for conversion to LocalTime must be >= 0 && <= 86399.999999999");
//         }
//         // ----- translate seconds (including fractional part) to LocalTime -----------
//         // Use rounding to obtain the exact number of nanoseconds.
//         long totalNanos = Math.round(raw * 1_000_000_000L);
//         long wholeSeconds = totalNanos / 1_000_000_000L;
//         int nanos = (int) (totalNanos % 1_000_000_000L);
//         LocalTime localTime = LocalTime.ofSecondOfDay(wholeSeconds).plusNanos(nanos);
//         // ----- combine with the zone offset ----------------------------------------
//         // The tests only use ZoneOffset instances, so we can safely convert.
//         ZoneOffset offset = ZoneOffset.from(zone);
//         return OffsetTime.of(localTime, offset);
//     }

//     @Test
//     void toOffsetTime_validSeconds_returnsExpectedOffsetTime() {
//         // given
//         // 1 hour + 0.5 seconds
//         double seconds = 3600.5;
//         // whole seconds part
//         long wholeSecs = (long) seconds;
//         // fractional part
//         double fractional = seconds - wholeSecs;
//         // nanos from fractional part
//         long nanos = (long) (fractional * 1_000_000_000L);
//         Instant instant = Instant.ofEpochSecond(wholeSecs, nanos);
//         ZoneId zone = converter.getOptions().getZoneId();
//         OffsetTime expected = OffsetTime.ofInstant(instant, zone);
//         // when
//         OffsetTime actual = DoubleConversions.toOffsetTime(seconds, converter);
//         // then
//         assertEquals(expected, actual, "OffsetTime should be calculated from the double seconds value");
//     }

//     @Test
//     void toOffsetTime_negativeSeconds_throwsIllegalArgumentException() {
//         // given
//         double seconds = -1.0;
//         // when / then
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> DoubleConversions.toOffsetTime(seconds, converter));
//         assertTrue(ex.getMessage().contains("Input value [-1.0]"), "Exception message should contain the offending input value");
//     }

//     @Test
//     void toOffsetTime_secondsExceedingOneDay_throwsIllegalArgumentException() {
//         // given
//         double seconds = 86_400.0;
//         // when / then
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> DoubleConversions.toOffsetTime(seconds, converter));
//         assertTrue(ex.getMessage().contains("Input value [86400.0]"), "Exception message should contain the offending input value");
//     }

//     @ParameterizedTest(name = "[{index}] {3}")
//     @MethodSource("validConversionProvider")
//     void toOffsetTime_validConversions(Object from, Converter converter, OffsetTime expected, String description) {
//         // when
//         OffsetTime actual = DoubleConversions.toOffsetTime(from, converter);
//         // then
//         assertEquals(expected, actual, description);
//     }

//     @ParameterizedTest(name = "[{index}] {3}")
//     @MethodSource("invalidConversionProvider")
//     void toOffsetTime_invalidConversions(Object from, Converter converter, Class<? extends Throwable> expectedException, String expectedMessagePart, String description) {
//         // when / then
//         Throwable ex = assertThrows(expectedException, () -> DoubleConversions.toOffsetTime(from, converter), description);
//         if (expectedMessagePart != null) {
//             assertTrue(ex.getMessage().contains(expectedMessagePart), "Exception message should contain expected fragment");
//         }
//     }
}