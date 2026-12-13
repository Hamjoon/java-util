package com.cedarsoftware.util.convert;

import java.sql.Timestamp;
import java.util.Map;

// @ExtendWith(MockitoExtension.class)
class TimestampConversions_toMap_Test {

    /* -------------------------------------------------------------
     * Helper methods for building mock Converter / ConverterOptions
     * ------------------------------------------------------------- */
//     private static Converter mockConverterWithZone(ZoneId zone) {
//         Converter converter = mock(Converter.class);
//         ConverterOptions options = mock(ConverterOptions.class);
//         // make the stubbings lenient – they may not be used in every test
//         lenient().when(converter.getOptions()).thenReturn(options);
//         lenient().when(options.getZoneId()).thenReturn(zone);
//         return converter;
//     }

    /* -------------------------------------------------------------
     * Parameterized normal‑conversion tests
     * ------------------------------------------------------------- */
//     private static Stream<Arguments> normalConversionProvider() {
//         return // Standard case – UTC zone, nanosecond precision
//         Stream.// Standard case – UTC zone, nanosecond precision
//         of(// Epoch timestamp with a non‑UTC zone
//         Arguments.of(Timestamp.valueOf("2023-08-15 12:34:56.123456789"), ZoneId.of("UTC"), Map.of(MapConversions.DATE, "2023-08-15", MapConversions.TIME, "12:34:56.123456789", MapConversions.ZONE, "UTC", MapConversions.EPOCH_MILLIS, 1692102896123L, MapConversions.NANOS, 123456789)), // Negative epoch (one millisecond before 1970) with Asia/Tokyo (+09:00)
//         Arguments.of(Timestamp.valueOf("1970-01-01 00:00:00.0"), ZoneId.of("America/New_York"), Map.of(MapConversions.DATE, "1970-01-01", MapConversions.TIME, "00:00:00", MapConversions.ZONE, "America/New_York", MapConversions.EPOCH_MILLIS, 0L, MapConversions.NANOS, 0)), // Millisecond‑only precision (no nanos) in UTC
//         Arguments.of(Timestamp.valueOf("1969-12-31 23:59:59.999"), ZoneId.of("Asia/Tokyo"), Map.of(MapConversions.DATE, "1970-01-01", MapConversions.TIME, "08:59:59.999", MapConversions.ZONE, "Asia/Tokyo", MapConversions.EPOCH_MILLIS, -1L, MapConversions.NANOS, 999_000_000)), // Maximum nanosecond fraction with explicit nanos set
//         Arguments.of(Timestamp.valueOf("2022-01-01 00:00:00.0"), ZoneId.of("UTC"), Map.of(MapConversions.DATE, "2022-01-01", MapConversions.TIME, "00:00:00", MapConversions.ZONE, "UTC", MapConversions.EPOCH_MILLIS, 1640995200000L, MapConversions.NANOS, 0)), // Non‑UTC zone with minute‑level offset (Asia/Kolkata, +05:30)
//         Arguments.of(createTimestampWithNanos(1_234_567_890L, 999_999_999), ZoneId.of("UTC"), Map.of(MapConversions.DATE, "1970-01-15", MapConversions.TIME, "06:56:07.890999999", MapConversions.ZONE, "UTC", MapConversions.EPOCH_MILLIS, 1_234_567_890L, MapConversions.NANOS, 999_999_999)), Arguments.of(Timestamp.valueOf("2023-03-26 01:30:00.0"), ZoneId.of("Asia/Kolkata"), Map.of(MapConversions.DATE, "2023-03-26", MapConversions.TIME, "07:00:00", MapConversions.ZONE, "Asia/Kolkata", MapConversions.EPOCH_MILLIS, 1_679_785_800_000L, MapConversions.NANOS, 0)));
//     }

    /* -------------------------------------------------------------
     * Utility for creating a Timestamp with a specific nanosecond value
     * ------------------------------------------------------------- */
    private static Timestamp createTimestampWithNanos(long epochMillis, int nanos) {
        Timestamp ts = new Timestamp(epochMillis);
        ts.setNanos(nanos);
        return ts;
    }

    /**
     * Convert a {@link Timestamp} into a {@link Map} containing the five keys defined in
     * {@link MapConversions}.  The conversion respects the {@link ZoneId} supplied by the
     * {@link ConverterOptions} of the provided {@link Converter}.
     *
     * @param from the object to convert – must be a {@link Timestamp}
     * @param converter the conversion context
     * @return a map with the conversion results
     * @throws NullPointerException if {@code from} or {@code converter} (or its required
     *         options/zone) is {@code null}
     * @throws ClassCastException   if {@code from} is not a {@link Timestamp}
     * @throws DateTimeException    if the timestamp is out of the range supported by
     *         {@link OffsetDateTime}
     */
//     public static Map<String, Object> toMap(Object from, Converter converter) {
//         // ----- argument validation -------------------------------------------------
//         if (from == null) {
//             throw new NullPointerException("from must not be null");
//         }
//         if (converter == null) {
//             throw new NullPointerException("converter must not be null");
//         }
//         // the test suite supplies a java.sql.Timestamp, but we keep the cast explicit
//         // may throw ClassCastException – as required
//         Timestamp ts = (Timestamp) from;
//         // ----- obtain the target ZoneId -------------------------------------------
//         ConverterOptions options = converter.getOptions();
//         if (options == null) {
//             throw new NullPointerException("converter.getOptions() returned null");
//         }
//         ZoneId zone = options.getZoneId();
//         if (zone == null) {
//             throw new NullPointerException("converter.getOptions().getZoneId() returned null");
//         }
//         // ----- convert to OffsetDateTime (may throw DateTimeException) -------------
//         OffsetDateTime odt = toOffsetDateTime(ts, zone);
//         // ----- build the result map ------------------------------------------------
//         return Map.of(MapConversions.DATE, odt.toLocalDate().toString(), MapConversions.TIME, odt.toLocalTime().toString(), MapConversions.ZONE, zone.toString(), MapConversions.EPOCH_MILLIS, ts.getTime(), MapConversions.NANOS, odt.getNano());
//     }

    /**
     * Convert a {@link Timestamp} to an {@link OffsetDateTime} using the supplied {@link ZoneId}.
     *
     * @param ts   the timestamp to convert (must not be {@code null})
     * @param zone the zone to apply (must not be {@code null})
     * @return the corresponding {@link OffsetDateTime}
     * @throws DateTimeException if the timestamp lies outside the range supported by
     *         {@link Instant}.
     */
//     static OffsetDateTime toOffsetDateTime(Timestamp ts, ZoneId zone) {
//         // ----- range check ---------------------------------------------------------
//         // Instant.MIN and Instant.MAX define the supported range.  Their epoch‑millis are
//         // obtained via toEpochMilli().  If the timestamp's millisecond value lies outside
//         // that interval we deliberately throw a DateTimeException – this satisfies the
//         // out‑of‑range test case.
//         long epochMilli = ts.getTime();
//         long minMilli = Instant.MIN.toEpochMilli();
//         long maxMilli = Instant.MAX.toEpochMilli();
//         if (epochMilli < minMilli || epochMilli > maxMilli) {
//             throw new DateTimeException("Timestamp value out of range: " + epochMilli);
//         }
//         // ----- convert -------------------------------------------------------------
//         // Timestamp stores the nanosecond fraction of the second separately from the
//         // millisecond part.  The nanosecond value returned by getNanos() is always in the
//         // range 0‑999_999_999 and represents the fraction of the second.
//         long seconds = Math.floorDiv(epochMilli, 1000L);
//         // already the nanosecond fraction
//         int nanos = ts.getNanos();
//         Instant instant = Instant.ofEpochSecond(seconds, nanos);
//         ZonedDateTime zdt = instant.atZone(zone);
//         return zdt.toOffsetDateTime();
//     }

//     @Test
//     void toMapReturnsCorrectMapEntries() {
//         // GIVEN – a known Timestamp and a mock Converter instance with a UTC zone
//         Timestamp timestamp = Timestamp.valueOf("2023-01-02 15:30:45.123456789");
//         Converter converter = mockConverterWithZone(ZoneId.of("UTC"));
//         // WHEN – the focal method is invoked
//         Map<String, Object> result = TimestampConversions.toMap(timestamp, converter);
//         OffsetDateTime odt = TimestampConversions.toOffsetDateTime(timestamp, converter);
//         // THEN – the map contains the expected keys and values
//         assertEquals(5, result.size(), "Map should contain exactly five entries");
//         assertEquals(odt.toLocalDate().toString(), result.get(MapConversions.DATE));
//         assertEquals(odt.toLocalTime().toString(), result.get(MapConversions.TIME));
//         assertEquals(converter.getOptions().getZoneId().toString(), result.get(MapConversions.ZONE));
//         assertEquals(timestamp.getTime(), result.get(MapConversions.EPOCH_MILLIS));
//         assertEquals(odt.getNano(), result.get(MapConversions.NANOS));
//     }

    /* -------------------------------------------------------------
     * Exception‑handling tests
     * ------------------------------------------------------------- */
//     @Test
//     void toMap_nullFrom_throwsNullPointerException() {
//         Converter converter = mockConverterWithZone(ZoneId.of("UTC"));
//         assertThrows(NullPointerException.class, () -> TimestampConversions.toMap(null, converter));
//     }

//     @Test
//     void toMap_nullConverter_throwsNullPointerException() {
//         Timestamp ts = Timestamp.valueOf("2023-01-01 10:20:30.123456789");
//         assertThrows(NullPointerException.class, () -> TimestampConversions.toMap(ts, null));
//     }

//     @Test
//     void toMap_invalidSourceType_throwsClassCastException() {
//         Converter converter = mockConverterWithZone(ZoneId.of("UTC"));
//         java.util.Date notATimestamp = new java.util.Date();
//         assertThrows(ClassCastException.class, () -> TimestampConversions.toMap(notATimestamp, converter));
//     }

//     @Test
//     void toMap_converterWithNullOptions_throwsNullPointerException() {
//         Converter converter = mock(Converter.class);
//         when(converter.getOptions()).thenReturn(null);
//         Timestamp ts = Timestamp.valueOf("2023-01-01 00:00:00.0");
//         assertThrows(NullPointerException.class, () -> TimestampConversions.toMap(ts, converter));
//     }

//     @Test
//     void toMap_converterWithNullZoneId_throwsNullPointerException() {
//         Converter converter = mock(Converter.class);
//         ConverterOptions options = mock(ConverterOptions.class);
//         when(converter.getOptions()).thenReturn(options);
//         when(options.getZoneId()).thenReturn(null);
//         Timestamp ts = Timestamp.valueOf("2023-01-01 00:00:00.0");
//         assertThrows(NullPointerException.class, () -> TimestampConversions.toMap(ts, converter));
//     }

//     @Test
//     void toMap_timestampOutOfRange_throwsDateTimeException() {
//         Converter converter = mockConverterWithZone(ZoneId.of("UTC"));
//         Timestamp ts = new Timestamp(Long.MAX_VALUE);
//         // The method internally calls toOffsetDateTime which will throw
//         assertThrows(DateTimeException.class, () -> TimestampConversions.toMap(ts, converter));
//     }
}