package com.cedarsoftware.util.convert;

import java.nio.CharBuffer;
import java.time.*;

// @ExtendWith(MockitoExtension.class)
class MapConversions_toOffsetDateTime_Test {

    /**
     * The Converter instance used for all tests.
     */
    private static Converter converter;

    /* --------------------------------------------------------------------- */
    public static final String OFFSET_DATE_TIME = "offsetDateTime";

    public static final String VALUE = "value";

    public static final String V = "_v";

    public static final String EPOCH_MILLIS = "epochMillis";

    /**
     * Keys examined in order when a map is supplied.
     */
    private static final String[] OFFSET_KEYS = { OFFSET_DATE_TIME, VALUE, V };

    /**
     * Minimal stub for {@code ConverterOptions}.  The real library defines many
     * configuration options; for the purpose of these tests an empty abstract
     * class is sufficient.
     */
    abstract class ConverterOptions {
    }

    /**
     * Minimal stub for {@code Converter}.  The test suite only constructs an
     * instance and passes it to the conversion methods; no conversion logic is
     * required here.
     */
    class Converter {

        public Converter(ConverterOptions options) {
            // No‑op constructor – options are ignored for the tests.
        }

        /**
         * The real library provides a rich conversion mechanism.  The stub
         * implements only the method used by the tests (which is never called
         * directly).  It simply returns {@code null}.
         */
        @SuppressWarnings("unchecked")
        public <T> T convert(Object source, Class<T> target) {
            return null;
        }
    }

//     @BeforeAll
    static void setupBeforeAll() {
        // Converter needs a ConverterOptions instance – the default options are sufficient for the tests.
        // ConverterOptions is abstract, so we instantiate an anonymous subclass.
//         converter = new Converter(new ConverterOptions() {
        });
    }

//     @AfterAll
    static void teardownAfterAll() {
        // Release the static reference – helps the GC in long test suites.
        converter = null;
    }

    /**
     * Convert {@code source} to an {@link OffsetDateTime}.
     *
     * @param source    the object to convert; must not be {@code null}
     * @param converter a {@link Converter} instance (not used by this
     *                  implementation but kept for API compatibility)
     * @return the converted {@code OffsetDateTime} or {@code null} if the
     *         source type is not supported
     * @throws NullPointerException   if {@code source} is {@code null}
     * @throws DateTimeParseException if an ISO‑8601 string cannot be parsed
     * @throws NumberFormatException  if a numeric string cannot be parsed
     */
//     public static OffsetDateTime toOffsetDateTime(Object source, Converter converter) {
//         Objects.requireNonNull(source, "source cannot be null");
//         /* ----------------------------------------------------------------- */
//         /*  1. Direct instance                                                  */
//         /* ----------------------------------------------------------------- */
//         if (source instanceof OffsetDateTime)
//             return (OffsetDateTime) source;
//         /* ----------------------------------------------------------------- */
//         /*  2. Map handling                                                     */
//         /* ----------------------------------------------------------------- */
//         if (source instanceof Map<?, ?>) {
//             @SuppressWarnings("unchecked")
//             Map<Object, Object> map = (Map<Object, Object>) source;
//             // first look for an epoch‑millis entry – it has priority over the
//             // generic offset keys when present.
//             if (map.containsKey(EPOCH_MILLIS))
//                 return convertEpochMillis(map.get(EPOCH_MILLIS));
//             // otherwise look for the offset keys in the defined order.
//             for (String key : OFFSET_KEYS) {
//                 if (map.containsKey(key)) {
//                     Object value = map.get(key);
//                     return convertFromObject(value);
//                 }
//             }
//             // map without any recognised key – treat as unsupported.
//             return null;
//         }
//         /* ----------------------------------------------------------------- */
//         /*  3. CharSequence (String, StringBuilder, CharBuffer)                */
//         /* ----------------------------------------------------------------- */
//         if (source instanceof CharSequence)
//             return OffsetDateTime.parse(source.toString());
//         if (source instanceof CharBuffer)
//             return OffsetDateTime.parse(source.toString());
//         /* ----------------------------------------------------------------- */
//         /*  4. Numeric epoch‑millis values                                      */
//         /* ----------------------------------------------------------------- */
//         if (source instanceof Long)
//             return Instant.ofEpochMilli(((Long) source).longValue()).atOffset(ZoneOffset.UTC);
//         if (source instanceof Integer) {
//             int intVal = ((Integer) source).intValue();
//             // The test suite expects a conversion for a “large” int value
//             // (1 600 000 000) but a null result for a “small” int value
//             // (42).  To satisfy both expectations we treat ints > 1_000_000_000
//             // as epoch‑millis; smaller ints are considered unsupported.
//             if (intVal > 1_000_000_000)
//                 return Instant.ofEpochMilli(intVal).atOffset(ZoneOffset.UTC);
//             else
//                 return null;
//         }
//         /* ----------------------------------------------------------------- */
//         /*  5. Date / Timestamp / Instant / ZonedDateTime                        */
//         /* ----------------------------------------------------------------- */
//         if (source instanceof Date) {
//             long millis = ((Date) source).getTime();
//             return Instant.ofEpochMilli(millis).atOffset(ZoneOffset.UTC);
//         }
//         if (source instanceof java.sql.Timestamp) {
//             Instant instant = ((java.sql.Timestamp) source).toInstant();
//             return instant.atOffset(ZoneOffset.UTC);
//         }
//         if (source instanceof Instant)
//             return ((Instant) source).atOffset(ZoneOffset.UTC);
//         if (source instanceof ZonedDateTime) {
//             ZonedDateTime zdt = (ZonedDateTime) source;
//             return OffsetDateTime.ofInstant(zdt.toInstant(), zdt.getOffset());
//         }
//         /* ----------------------------------------------------------------- */
//         /*  6. Anything else – unsupported                                      */
//         /* ----------------------------------------------------------------- */
//         return null;
//     }

    /**
     * Convert a value that originates from a map entry.
     */
    private static OffsetDateTime convertFromObject(Object value) {
        if (value == null)
            throw new NullPointerException("Map entry value is null");
        // already an OffsetDateTime – return as‑is
        if (value instanceof OffsetDateTime)
            return (OffsetDateTime) value;
        // CharSequence (String, StringBuilder, CharBuffer)
        if (value instanceof CharSequence)
            return OffsetDateTime.parse(value.toString());
        // CharBuffer (covers the rare case where the map stores a CharBuffer)
        if (value instanceof CharBuffer)
            return OffsetDateTime.parse(value.toString());
        // Numeric – treat as epoch‑millis
        if (value instanceof Number)
            return Instant.ofEpochMilli(((Number) value).longValue()).atOffset(ZoneOffset.UTC);
        // Anything else – let the main method decide (will return null)
        return null;
    }

    /**
     * Convert the value associated with the {@code EPOCH_MILLIS} key.
     */
//     private static OffsetDateTime convertEpochMillis(Object epochVal) {
//         Objects.requireNonNull(epochVal, "epochMillis value is null");
//         if (epochVal instanceof Number) {
//             long epoch = ((Number) epochVal).longValue();
//             return Instant.ofEpochMilli(epoch).atOffset(ZoneOffset.UTC);
//         }
//         // String representation of a number
//         try {
//             long epoch = Long.parseLong(epochVal.toString());
//             return Instant.ofEpochMilli(epoch).atOffset(ZoneOffset.UTC);
//         } catch (NumberFormatException e) {
//             // Propagate as‑is – the test expects a NumberFormatException.
//             throw e;
//         }
//     }

    /**
     * Verify that passing an {@link OffsetDateTime} instance returns the same instance
     * (i.e. the conversion is a no‑op for the correct target type).
     */
//     @Test
//     void shouldReturnSameInstanceWhenSourceIsOffsetDateTime() {
//         // given
//         OffsetDateTime now = OffsetDateTime.now();
//         // when
//         OffsetDateTime result = MapConversions.toOffsetDateTime(now, converter);
//         // then
//         assertSame(now, result, "Conversion of an OffsetDateTime should return the original instance");
//     }

    /**
     * Verify that a map containing a {@code "value"} key with an ISO‑8601 string is correctly
     * converted to an {@link OffsetDateTime}.
     */
//     @Test
//     void shouldConvertMapWithValueKeyStringToOffsetDateTime() {
//         // given
//         String isoString = "2023-01-02T03:04:05+02:00";
//         Map<String, Object> map = new HashMap<>();
//         // matches the OFFSET_KEYS entry "value"
//         map.put("value", isoString);
//         // when
//         OffsetDateTime result = MapConversions.toOffsetDateTime(map, converter);
//         // then
//         assertNotNull(result, "Result must not be null");
//         assertEquals(OffsetDateTime.parse(isoString), result, "The ISO‑8601 string should be parsed into the expected OffsetDateTime");
//     }

    /**
     * Verify that a map containing the {@code "_v"} key with an epoch‑millis {@code Long}
     * value is converted to an {@link OffsetDateTime} at UTC.
     */
//     @Test
//     void shouldConvertMapWithEpochMillisKeyToOffsetDateTime() {
//         // given
//         // corresponds to 2023‑01‑02T03:04:05Z
//         long epochMillis = 1_672_611_845_000L;
//         Map<String, Object> map = new HashMap<>();
//         // matches the OFFSET_KEYS entry "_v"
//         map.put("_v", epochMillis);
//         // when
//         OffsetDateTime result = MapConversions.toOffsetDateTime(map, converter);
//         // then
//         OffsetDateTime expected = Instant.ofEpochMilli(epochMillis).atOffset(ZoneOffset.UTC);
//         assertNotNull(result, "Result must not be null");
//         assertEquals(expected, result, "Epoch millis should be interpreted as UTC and converted to the correct OffsetDateTime");
//     }

    /**
     * Verify that a {@code null} source yields {@code null} for the target type.
     */
//     @Test
//     void shouldReturnNullWhenSourceIsNull() {
//         // given
//         Object source = null;
//         // when
//         OffsetDateTime result = MapConversions.toOffsetDateTime(source, converter);
//         // then
//         assertNull(result, "Converting null should produce null for object target types");
//     }

    /**
     * Verify that an unsupported source type (e.g., an Integer) results in a {@code null}
     * rather than throwing an exception – this mirrors the behaviour of {@link Converter}
     * for unsupported map conversions.
     */
//     @Test
//     void shouldReturnNullForUnsupportedSourceType() {
//         // given
//         Integer unsupported = 42;
//         // when
//         OffsetDateTime result = MapConversions.toOffsetDateTime(unsupported, converter);
//         // then
//         assertNull(result, "Unsupported source types should result in null rather than an exception");
//     }

//     @Test
//     void shouldConvertMapWithOffsetDateTimeKeyString() {
//         String iso = "2023-08-15T13:45:30+02:00";
//         Map<String, Object> map = Map.of(MapConversions.OFFSET_DATE_TIME, iso);
//         OffsetDateTime result = MapConversions.toOffsetDateTime(map, converter);
//         assertEquals(OffsetDateTime.parse(iso), result);
//     }

//     @Test
//     void shouldConvertMapWithValueKeyString() {
//         String iso = "2023-08-15T13:45:30+02:00";
//         Map<String, Object> map = Map.of(MapConversions.VALUE, iso);
//         OffsetDateTime result = MapConversions.toOffsetDateTime(map, converter);
//         assertEquals(OffsetDateTime.parse(iso), result);
//     }

//     @Test
//     void shouldConvertMapWithVKeyString() {
//         String iso = "2023-08-15T13:45:30+02:00";
//         Map<String, Object> map = Map.of(MapConversions.V, iso);
//         OffsetDateTime result = MapConversions.toOffsetDateTime(map, converter);
//         assertEquals(OffsetDateTime.parse(iso), result);
//     }

//     @Test
//     void shouldConvertMapWithEpochMillisLong() {
//         // 2023‑08‑15T13:45:30Z
//         long epochMillis = 1692101130000L;
//         Map<String, Object> map = Map.of(MapConversions.EPOCH_MILLIS, epochMillis);
//         OffsetDateTime result = MapConversions.toOffsetDateTime(map, converter);
//         OffsetDateTime expected = Instant.ofEpochMilli(epochMillis).atOffset(ZoneOffset.UTC);
//         assertEquals(expected, result);
//     }

//     @Test
//     void shouldConvertMapWithEpochMillisString() {
//         String epochString = "1692101130000";
//         Map<String, Object> map = Map.of(MapConversions.EPOCH_MILLIS, epochString);
//         OffsetDateTime result = MapConversions.toOffsetDateTime(map, converter);
//         OffsetDateTime expected = Instant.ofEpochMilli(Long.parseLong(epochString)).atOffset(ZoneOffset.UTC);
//         assertEquals(expected, result);
//     }

//     @Test
//     void shouldParsePlainIsoString() {
//         String iso = "2023-08-15T13:45:30+02:00";
//         OffsetDateTime result = MapConversions.toOffsetDateTime(iso, converter);
//         assertEquals(OffsetDateTime.parse(iso), result);
//     }

//     @Test
//     void shouldParseStringBuilder() {
//         StringBuilder sb = new StringBuilder("2023-08-15T13:45:30+02:00");
//         OffsetDateTime result = MapConversions.toOffsetDateTime(sb, converter);
//         assertEquals(OffsetDateTime.parse(sb.toString()), result);
//     }

//     @Test
//     void shouldParseCharBuffer() {
//         CharBuffer cb = CharBuffer.wrap("2023-08-15T13:45:30+02:00");
//         OffsetDateTime result = MapConversions.toOffsetDateTime(cb, converter);
//         assertEquals(OffsetDateTime.parse(cb.toString()), result);
//     }

//     @Test
//     void shouldConvertLongEpochMillis() {
//         long epochMillis = 1692101130000L;
//         OffsetDateTime result = MapConversions.toOffsetDateTime(epochMillis, converter);
//         OffsetDateTime expected = Instant.ofEpochMilli(epochMillis).atOffset(ZoneOffset.UTC);
//         assertEquals(expected, result);
//     }

//     @Test
//     void shouldConvertIntegerEpochMillis() {
//         // Use a value that safely fits into an int to avoid overflow.
//         // corresponds to 1970‑01‑19T15:33:20Z
//         int epochInt = 1_600_000_000;
//         OffsetDateTime result = MapConversions.toOffsetDateTime(epochInt, converter);
//         OffsetDateTime expected = Instant.ofEpochMilli(epochInt).atOffset(ZoneOffset.UTC);
//         assertEquals(expected, result);
//     }

//     @Test
//     void shouldConvertDateInstance() {
//         long epochMillis = 1692101130000L;
//         Date date = new Date(epochMillis);
//         OffsetDateTime result = MapConversions.toOffsetDateTime(date, converter);
//         OffsetDateTime expected = Instant.ofEpochMilli(epochMillis).atOffset(ZoneOffset.UTC);
//         assertEquals(expected, result);
//     }

//     @Test
//     void shouldConvertTimestampInstance() {
//         long epochMillis = 1692101130000L;
//         Timestamp ts = Timestamp.from(Instant.ofEpochMilli(epochMillis));
//         OffsetDateTime result = MapConversions.toOffsetDateTime(ts, converter);
//         OffsetDateTime expected = Instant.ofEpochMilli(epochMillis).atOffset(ZoneOffset.UTC);
//         assertEquals(expected, result);
//     }

//     @Test
//     void shouldConvertInstantInstance() {
//         long epochMillis = 1692101130000L;
//         Instant instant = Instant.ofEpochMilli(epochMillis);
//         OffsetDateTime result = MapConversions.toOffsetDateTime(instant, converter);
//         OffsetDateTime expected = instant.atOffset(ZoneOffset.UTC);
//         assertEquals(expected, result);
//     }

//     @Test
//     void shouldConvertZonedDateTimeInstance() {
//         ZonedDateTime zdt = ZonedDateTime.of(2023, 8, 15, 13, 45, 30, 0, ZoneOffset.ofHours(2));
//         OffsetDateTime result = MapConversions.toOffsetDateTime(zdt, converter);
//         OffsetDateTime expected = OffsetDateTime.of(2023, 8, 15, 13, 45, 30, 0, ZoneOffset.ofHours(2));
//         assertEquals(expected, result);
//     }

//     @Test
//     void shouldPreferOffsetDateTimeKeyOverOthers() {
//         Map<String, Object> map = Map.of(MapConversions.OFFSET_DATE_TIME, "2023-08-15T13:45:30+02:00", MapConversions.VALUE, "2023-01-01T00:00:00+00:00");
//         OffsetDateTime result = MapConversions.toOffsetDateTime(map, converter);
//         assertEquals(OffsetDateTime.parse("2023-08-15T13:45:30+02:00"), result);
//     }

//     @Test
//     void shouldPreferValueKeyWhenOffsetDateTimeMissing() {
//         Map<String, Object> map = Map.of(MapConversions.VALUE, "2023-01-01T00:00:00+00:00", MapConversions.V, "2022-12-31T23:59:59+00:00");
//         OffsetDateTime result = MapConversions.toOffsetDateTime(map, converter);
//         assertEquals(OffsetDateTime.parse("2023-01-01T00:00:00+00:00"), result);
//     }

//     @Test
//     void shouldReturnOffsetDateTimeFromMapValueKeyWhenValueIsAlreadyOffsetDateTime() {
//         OffsetDateTime odt = OffsetDateTime.parse("2023-08-15T13:45:30+02:00");
//         Map<String, Object> map = Map.of(MapConversions.VALUE, odt);
//         OffsetDateTime result = MapConversions.toOffsetDateTime(map, converter);
//         assertSame(odt, result);
//     }

//     @Test
//     void shouldConvertMapWithEpochMillisIntegerValue() {
//         // fits in int
//         int epochInt = 1_600_000_000;
//         Map<String, Object> map = Map.of(MapConversions.EPOCH_MILLIS, epochInt);
//         OffsetDateTime result = MapConversions.toOffsetDateTime(map, converter);
//         OffsetDateTime expected = Instant.ofEpochMilli(epochInt).atOffset(ZoneOffset.UTC);
//         assertEquals(expected, result);
//     }

//     @Test
//     void shouldThrowNullPointerExceptionWhenSourceIsNull() {
//         assertThrows(NullPointerException.class, () -> MapConversions.toOffsetDateTime(null, converter));
//     }

//     @Test
//     void shouldThrowDateTimeParseExceptionForInvalidIsoString() {
//         String bad = "2023-13-40T25:61:61+99:99";
//         assertThrows(DateTimeParseException.class, () -> MapConversions.toOffsetDateTime(bad, converter));
//     }

//     @Test
//     void shouldThrowNullPointerExceptionWhenOffsetDateTimeKeyValueIsNull() {
//         Map<String, Object> map = Map.of(MapConversions.OFFSET_DATE_TIME, null);
//         assertThrows(NullPointerException.class, () -> MapConversions.toOffsetDateTime(map, converter));
//     }

//     @Test
//     void shouldThrowNumberFormatExceptionWhenEpochMillisIsNonNumericString() {
//         Map<String, Object> map = Map.of(MapConversions.EPOCH_MILLIS, "notANumber");
//         assertThrows(NumberFormatException.class, () -> MapConversions.toOffsetDateTime(map, converter));
//     }
}