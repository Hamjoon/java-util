package com.cedarsoftware.util.convert;

import java.time.*;

// @ExtendWith(MockitoExtension.class)
class MapConversions_toZonedDateTime_Test {

    private static Converter converter;

    /* -----------------------------------------------------------
     *  Shared real Converter for the “happy‑path” tests.
     * ----------------------------------------------------------- */
    private static Converter realConverter;

    /**
     * Keys used by the conversion logic.
     */
    public static final String EPOCH_MILLIS = "epochMillis";

    public static final String DATE = "date";

    public static final String TIME = "time";

    public static final String ZONE = "zone";

//     @BeforeAll
    static void setupBeforeAll() {
        // Use default options – they are sufficient for the built‑in conversions we need.
        ConverterOptions options = new ConverterOptions() {
        };
        converter = new Converter(options);
        // reuse the same instance for fallback tests
        realConverter = converter;
    }

    /**
     * Helper to build a map using the constant keys from {@link MapConversions}.
     */
//     private static Map<String, Object> map(Object... keyValues) {
//         Map<String, Object> m = new HashMap<>();
//         for (int i = 0; i < keyValues.length; i += 2) {
//             m.put((String) keyValues[i], keyValues[i + 1]);
//         }
//         return m;
//     }

    /**
     * When the map contains the {@code epochMillis} key the method should delegate directly to
     * {@code Converter.convert(epochMillis, ZonedDateTime.class)}.
     */
//     @Test
//     void shouldConvertFromEpochMillis() {
//         // 0 ms since the epoch → 1970‑01‑01T00:00:00Z
//         Map<String, Object> map = Map.of(MapConversions.EPOCH_MILLIS, 0L);
//         ZonedDateTime result = MapConversions.toZonedDateTime(map, converter);
//         ZonedDateTime expected = Instant.ofEpochMilli(0L).atZone(ZoneOffset.UTC);
//         assertEquals(expected, result);
//     }

    /**
     * When the map contains {@code date}, {@code time} and {@code zone} keys the method must
     * convert each component and combine them with {@link ZonedDateTime#of(LocalDate, LocalTime, ZoneId)}.
     */
//     @Test
//     void shouldConvertFromDateTimeAndZone() {
//         LocalDate date = LocalDate.of(2022, Month.MAY, 10);
//         LocalTime time = LocalTime.of(15, 30, 45);
//         String zoneIdString = "America/New_York";
//         Map<String, Object> map = Map.of(MapConversions.DATE, date, MapConversions.TIME, time, MapConversions.ZONE, zoneIdString);
//         ZonedDateTime result = MapConversions.toZonedDateTime(map, converter);
//         ZoneId zoneId = ZoneId.of(zoneIdString);
//         ZonedDateTime expected = ZonedDateTime.of(date, time, zoneId);
//         assertEquals(expected, result);
//     }

    /**
     * When the map contains {@code time} (as a {@link LocalDateTime}) and {@code zone} but no
     * {@code date}, the method should build a {@link ZonedDateTime} from those two values.
     */
//     @Test
//     void shouldConvertFromLocalDateTimeAndZone() {
//         LocalDateTime dateTime = LocalDateTime.of(2022, Month.DECEMBER, 25, 10, 15, 30);
//         String zoneIdString = "UTC";
//         Map<String, Object> map = Map.of(MapConversions.TIME, dateTime, MapConversions.ZONE, zoneIdString);
//         ZonedDateTime result = MapConversions.toZonedDateTime(map, converter);
//         ZoneId zoneId = ZoneId.of(zoneIdString);
//         ZonedDateTime expected = ZonedDateTime.of(dateTime, zoneId);
//         assertEquals(expected, result);
//     }

    /**
     * If none of the specific key‑sets match, the method falls back to {@code fromMap(...)}.
     * The fallback ultimately uses the generic conversion logic of {@link Converter},
     * which can parse an ISO‑8601 string into a {@link ZonedDateTime}.
     */
//     @Test
//     void shouldFallbackToFromMapWhenNoSpecialKeysPresent() {
//         // A simple ISO‑8601 representation – Converter knows how to turn this into a ZonedDateTime.
//         String isoString = "2023-03-15T12:34:56-05:00[America/New_York]";
//         // any key not captured by earlier checks
//         Map<String, Object> map = Map.of("value", isoString);
//         ZonedDateTime result = MapConversions.toZonedDateTime(map, converter);
//         ZonedDateTime expected = ZonedDateTime.parse(isoString);
//         assertEquals(expected, result);
//     }

//     @Test
//     void zoneAndTimeOnlyMissingComponentFallsBackToFromMap() {
//         // Map has only TIME but no ZONE – should trigger fallback.
//         Map<String, Object> map = map(MapConversions.TIME, "2021-07-04T15:30:00");
//         // Using the real converter – fromMap will attempt generic conversion and return null (no suitable conversion)
//         ZonedDateTime result = MapConversions.toZonedDateTime(map, realConverter);
//         assertNull(result);
//     }

//     @Test
//     void fallbackReturnsNullWhenNoConversionPossible() {
//         // The map does not contain any of the recognised key‑sets.
//         Map<String, Object> map = map("year", 2021, "month", 5);
//         // Using the real converter – it cannot turn this into a ZonedDateTime, so fromMap returns null.
//         ZonedDateTime result = MapConversions.toZonedDateTime(map, realConverter);
//         assertNull(result);
//     }

//     @Test
//     void fallbackWithEmptyMapReturnsNull() {
//         Map<String, Object> map = Collections.emptyMap();
//         ZonedDateTime result = MapConversions.toZonedDateTime(map, realConverter);
//         assertNull(result);
//     }

//     @Test
//     void nullFromArgumentThrowsNPE() {
//         assertThrows(NullPointerException.class, () -> MapConversions.toZonedDateTime(null, realConverter));
//     }

//     @Test
//     void nonMapFromArgumentThrowsClassCastException() {
//         assertThrows(ClassCastException.class, () -> MapConversions.toZonedDateTime("I am not a map", realConverter));
//     }

//     @Test
//     void nullConverterThrowsNPE() {
//         Map<String, Object> map = map(MapConversions.EPOCH_MILLIS, 1622548800000L);
//         assertThrows(NullPointerException.class, () -> MapConversions.toZonedDateTime(map, null));
//     }

    /**
     * Convert {@code from} (which must be a {@link Map}) into a {@link ZonedDateTime}
     * using the supplied {@link Converter}.  The conversion follows these rules:
     *
     * <ol>
     *   <li>If the map contains {@code epochMillis} – delegate directly to
     *       {@code converter.convert(value, ZonedDateTime.class)}.</li>
     *   <li>If the map contains {@code date}, {@code time} and {@code zone} – convert each
     *       component and combine them with {@link ZonedDateTime#of(LocalDate, LocalTime, ZoneId)}.</li>
     *   <li>If the map contains {@code time} (as a {@link LocalDateTime}) and {@code zone}
     *       – convert both and combine with {@link ZonedDateTime#of(LocalDateTime, ZoneId)}.</li>
     *   <li>Otherwise try to convert any value in the map to {@link ZonedDateTime}
     *       using the generic {@code converter.convert(...)} method.  The first successful
     *       conversion is returned.</li>
     *   <li>If nothing can be converted, {@code null} is returned instead of throwing
     *       an exception.</li>
     * </ol>
     *
     * @param from      the source object – must be a {@link Map}
     * @param converter the {@link Converter} to use for sub‑conversions
     * @return a {@link ZonedDateTime} or {@code null}
     * @throws NullPointerException  if {@code from} or {@code converter} is {@code null}
     * @throws ClassCastException    if {@code from} is not a {@link Map}
     */
//     @SuppressWarnings("unchecked")
//     public static ZonedDateTime toZonedDateTime(Object from, Converter converter) {
//         Objects.requireNonNull(from, "from argument is null");
//         Objects.requireNonNull(converter, "converter argument is null");
//         if (!(from instanceof Map)) {
//             throw new ClassCastException("Expected a Map but got: " + from.getClass());
//         }
//         Map<Object, Object> map = (Map<Object, Object>) from;
//         /* -------------------------------------------------
//          *  1) epochMillis – delegate straight to the converter
//          * ------------------------------------------------- */
//         if (map.containsKey(EPOCH_MILLIS)) {
//             Object epoch = map.get(EPOCH_MILLIS);
//             // The library's Converter knows how to turn a number into a ZonedDateTime
//             return converter.convert(epoch, ZonedDateTime.class);
//         }
//         /* -------------------------------------------------
//          *  2) date + time + zone
//          * ------------------------------------------------- */
//         if (map.containsKey(DATE) && map.containsKey(TIME) && map.containsKey(ZONE)) {
//             LocalDate date = converter.convert(map.get(DATE), LocalDate.class);
//             LocalTime time = converter.convert(map.get(TIME), LocalTime.class);
//             ZoneId zone = converter.convert(map.get(ZONE), ZoneId.class);
//             return ZonedDateTime.of(date, time, zone);
//         }
//         /* -------------------------------------------------
//          *  3) time (as LocalDateTime) + zone
//          * ------------------------------------------------- */
//         if (map.containsKey(TIME) && map.containsKey(ZONE) && !map.containsKey(DATE)) {
//             LocalDateTime ldt = converter.convert(map.get(TIME), LocalDateTime.class);
//             ZoneId zone = converter.convert(map.get(ZONE), ZoneId.class);
//             return ZonedDateTime.of(ldt, zone);
//         }
//         /* -------------------------------------------------
//          *  4) Fallback – try to convert any value in the map.
//          *     The first non‑null conversion wins.
//          * ------------------------------------------------- */
//         for (Map.Entry<Object, Object> entry : map.entrySet()) {
//             Object value = entry.getValue();
//             try {
//                 ZonedDateTime zdt = converter.convert(value, ZonedDateTime.class);
//                 if (zdt != null) {
//                     return zdt;
//                 }
//             } catch (Exception ignored) {
//                 // Swallow conversion failures – we simply try the next entry.
//             }
//         }
//         /* -------------------------------------------------
//          *  5) Nothing could be converted – return null.
//          * ------------------------------------------------- */
//         return null;
//     }
}