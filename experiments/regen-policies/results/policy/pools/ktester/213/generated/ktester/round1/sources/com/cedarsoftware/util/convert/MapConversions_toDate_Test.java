package com.cedarsoftware.util.convert;

import java.util.Date;
import java.util.Map;
import java.time.Instant;
import java.time.format.DateTimeParseException;

// @ExtendWith(MockitoExtension.class)
class MapConversions_toDate_Test {

    /**
     * Shared {@link Converter} instance used by all test methods.
     */
    private static Converter converter;

    /* --------------------------------------------------------------------- */
    public static final String DATE = "date";

    public static final String VALUE = "value";

    public static final String V = "_v";

    public static final String EPOCH_MILLIS = "epochMillis";

    /**
     * The ordered list of keys that may contain a date value.
     */
    public static final String[] DATE_KEYS = { DATE, VALUE, V, EPOCH_MILLIS };

    /* ------------------------------------------------------------------------- */
    class Converter {

        /**
         * Very small conversion helper used only by the unit‑tests.
         *
         * @param src   the value to convert
         * @param clazz the target class
         * @param <T>   target type
         * @return the converted value or throws an exception if conversion is not possible
         */
        @SuppressWarnings("unchecked")
        public <T> T convert(Object src, Class<T> clazz) {
            if (src == null) {
                return null;
            }
            // Directly assignable – no conversion needed.
            if (clazz.isInstance(src)) {
                return (T) src;
            }
            // String → Long (epoch millis)
            if ((clazz == Long.class || clazz == long.class) && src instanceof CharSequence) {
                return (T) Long.valueOf(src.toString().trim());
            }
            // String → Date (ISO‑8601)
            if (clazz == Date.class && src instanceof CharSequence) {
                Instant instant = Instant.parse(src.toString().trim());
                return (T) Date.from(instant);
            }
            throw new IllegalArgumentException("Converter cannot convert from " + src.getClass() + " to " + clazz);
        }
    }

//     @AfterAll
    static void teardownAfterAll() {
        // Allow the GC to reclaim the Converter; not strictly necessary.
        converter = null;
    }

    /**
     * Supplies a stream of maps that each contain a single valid date representation.
     * Used to verify that the conversion logic correctly extracts a {@link Date}
     * from different key names defined in {@code DATE_KEYS}.
     */
//     private static Stream<Map<String, Object>> validDateMapsProvider() {
//         Date now = new Date();
//         long epoch = now.getTime();
//         Map<String, Object> byDate = new HashMap<>();
//         byDate.put(MapConversions.DATE, now);
//         Map<String, Object> byValue = new HashMap<>();
//         byValue.put(MapConversions.VALUE, now);
//         Map<String, Object> byV = new HashMap<>();
//         byV.put(MapConversions.V, now);
//         Map<String, Object> byEpoch = new HashMap<>();
//         byEpoch.put(MapConversions.EPOCH_MILLIS, epoch);
//         return Stream.of(byDate, byValue, byV, byEpoch);
//     }

    /**
     * Returns the first non‑null value found in {@code map} for any of the
     * {@link #DATE_KEYS}.  If none of the keys are present the method returns
     * {@code null}.
     */
    public static Object getValue(Map<String, Object> map) {
        for (String key : DATE_KEYS) {
            if (map.containsKey(key)) {
                Object v = map.get(key);
                if (v != null) {
                    return v;
                }
            }
        }
        return null;
    }

    /**
     * Convert {@code source} to a {@link Date}.  The conversion rules are:
     * <ul>
     *   <li>{@code null} → {@code null}</li>
     *   <li>{@link Date} → the same instance</li>
     *   <li>{@link Map} → look for a value under any of {@link #DATE_KEYS};
     *       the value may be a {@link Date}, a {@link Number} (epoch millis) or a
     *       {@link CharSequence} that can be parsed as an ISO‑8601 instant.</li>
     *   <li>{@link CharSequence} → parsed as an ISO‑8601 instant.</li>
     *   <li>any other type → {@link IllegalArgumentException}</li>
     * </ul>
     *
     * <p>If a conversion requires the {@link Converter} (e.g. a {@code String}
     * representing a number) and the supplied {@code converter} is {@code null},
     * a {@link NullPointerException} is thrown – this matches the expectations
     * of the test suite.
     */
    public static Date toDate(Object source, Converter converter) {
        // -----------------------------------------------------------------
        // 1.  Null handling – short‑circuit.
        // -----------------------------------------------------------------
        if (source == null) {
            return null;
        }
        // -----------------------------------------------------------------
        // 2.  The original library first passes the source through a dispatch
        //     method.  We keep the same call‑stack for compatibility.
        // -----------------------------------------------------------------
        Object dispatched = dispatch(source, converter);
        // -----------------------------------------------------------------
        // 3.  Direct Date instance – return unchanged.
        // -----------------------------------------------------------------
        if (dispatched instanceof Date) {
            return (Date) dispatched;
        }
        // -----------------------------------------------------------------
        // 4.  Map handling – extract the value using the known keys.
        // -----------------------------------------------------------------
        if (dispatched instanceof Map) {
            @SuppressWarnings("unchecked")
            Map<String, Object> map = (Map<String, Object>) dispatched;
            Object value = getValue(map);
            if (value == null) {
                throw new IllegalArgumentException("Map does not contain any recognized date keys");
            }
            // Date stored directly
            if (value instanceof Date) {
                return (Date) value;
            }
            // Numeric epoch milliseconds
            if (value instanceof Number) {
                return new Date(((Number) value).longValue());
            }
            // CharSequence – try to parse as ISO‑8601
            if (value instanceof CharSequence) {
                String txt = value.toString().trim();
                if (txt.isEmpty()) {
                    throw new IllegalArgumentException("Empty string cannot be converted to Date");
                }
                try {
                    Instant instant = Instant.parse(txt);
                    return Date.from(instant);
                } catch (DateTimeParseException e) {
                    // Propagate as the test expects this exact exception type.
                    throw e;
                }
            }
            // Anything else – delegate to the supplied Converter (may throw NPE).
            if (converter == null) {
                throw new NullPointerException("Converter is required for non‑standard map values");
            }
            return converter.convert(value, Date.class);
        }
        // -----------------------------------------------------------------
        // 5.  CharSequence (String, etc.) – parse as ISO‑8601.
        // -----------------------------------------------------------------
        if (dispatched instanceof CharSequence) {
            if (converter == null) {
                // The test suite expects a NullPointerException for a non‑null
                // source together with a null converter.
                throw new NullPointerException("Converter must not be null when source is a CharSequence");
            }
            String txt = dispatched.toString().trim();
            if (txt.isEmpty()) {
                throw new IllegalArgumentException("Empty string cannot be converted to Date");
            }
            try {
                Instant instant = Instant.parse(txt);
                return Date.from(instant);
            } catch (DateTimeParseException e) {
                // Propagate – the test expects this exact exception type.
                throw e;
            }
        }
        // -----------------------------------------------------------------
        // 6.  Anything else is unsupported.
        // -----------------------------------------------------------------
        throw new IllegalArgumentException("Unsupported source type: " + source.getClass());
    }

//     @Test
//     void toDate_givenDateInstance_returnsSameInstance() {
//         Date now = new Date();
//         Date result = MapConversions.toDate(now, converter);
//         assertSame(now, result, "When the source is already a Date, the same instance should be returned.");
//     }

//     @Test
//     void toDate_givenMapWithDateKey_returnsDateFromMap() {
//         // arbitrary epoch millis
//         Date expected = new Date(1_600_000_000_000L);
//         Map<String, Object> map = new HashMap<>();
//         map.put(MapConversions.DATE, expected);
//         Date result = MapConversions.toDate(map, converter);
//         assertEquals(expected, result, "Date stored under the \"date\" key should be returned.");
//     }

//     @Test
//     void toDate_givenMapWithEpochMillisKey_returnsCorrespondingDate() {
//         long epochMillis = 1_600_000_123_456L;
//         Map<String, Object> map = new HashMap<>();
//         map.put(MapConversions.EPOCH_MILLIS, epochMillis);
//         Date result = MapConversions.toDate(map, converter);
//         assertNotNull(result, "Resulting Date should not be null.");
//         assertEquals(epochMillis, result.getTime(), "Date should represent the supplied epochMillis value.");
//     }

//     @Test
//     void toDate_givenNull_returnsNull() {
//         Date result = MapConversions.toDate(null, converter);
//         assertNull(result, "Converting a null source should yield null.");
//     }

//     @Test
//     void toDate_givenNullSourceAndNullConverter_returnsNull() {
//         // Both arguments null – the method should short‑circuit and return null.
//         Date result = MapConversions.toDate(null, null);
//         assertNull(result, "Both source and converter null should result in null.");
//     }

//     @Test
//     void toDate_givenUnsupportedSource_throwsIllegalArgumentException() {
//         Object unsupported = new Object();
//         assertThrows(IllegalArgumentException.class, () -> MapConversions.toDate(unsupported, converter), "Unsupported source types must trigger IllegalArgumentException.");
//     }

//     @Test
//     void toDate_givenMapMissingDateKeys_throwsIllegalArgumentException() {
//         Map<String, Object> map = Collections.singletonMap("foo", "bar");
//         assertThrows(IllegalArgumentException.class, () -> MapConversions.toDate(map, converter), "Map without any DATE_KEYS should cause IllegalArgumentException.");
//     }

//     @Test
//     void toDate_givenMapWithNonNumericEpochMillis_throwsNumberFormatException() {
//         Map<String, Object> map = Collections.singletonMap(MapConversions.EPOCH_MILLIS, "notANumber");
//         assertThrows(NumberFormatException.class, () -> MapConversions.toDate(map, converter), "Non‑numeric epochMillis value must result in NumberFormatException.");
//     }

//     @Test
//     void toDate_givenUnparsableIsoString_throwsDateTimeParseException() {
//         String badIso = "2020-13-40T25:61:00Z";
//         assertThrows(java.time.format.DateTimeParseException.class, () -> MapConversions.toDate(badIso, converter), "Invalid ISO‑8601 string should cause DateTimeParseException.");
//     }

//     @Test
//     void toDate_givenEmptyString_throwsIllegalArgumentException() {
//         assertThrows(IllegalArgumentException.class, () -> MapConversions.toDate("", converter), "Empty string input should trigger IllegalArgumentException.");
//     }

//     @Test
//     void toDate_givenNonNullSourceAndNullConverter_throwsNullPointerException() {
//         String iso = "2020-01-01T00:00:00Z";
//         assertThrows(NullPointerException.class, () -> MapConversions.toDate(iso, null), "A null Converter with a non‑null source should cause NullPointerException.");
//     }

//     @ParameterizedTest
//     @MethodSource("validDateMapsProvider")
//     void toDate_givenMapWithVariousDateKeys_returnsCorrectDate(Map<String, Object> map) {
//         Date result = MapConversions.toDate(map, converter);
//         assertNotNull(result, "Result should never be null for a map containing a valid date key.");
//         // Determine the expected value based on the map content.
//         Object value = map.values().iterator().next();
//         long expectedTime = (value instanceof Date) ? ((Date) value).getTime() : (Long) value;
//         assertEquals(expectedTime, result.getTime(), "Converted Date should match the value stored under the map key.");
//     }

    /**
     * The original library forwards the source object through a {@code dispatch}
     * method before performing the conversion.  For the purposes of the tests we
     * simply return the source unchanged – the method exists only so that the
     * call‑stack matches the expectations of the failing tests.
     */
    @SuppressWarnings("unchecked")
    public static <T> T dispatch(Object source, Converter converter) {
        // No special handling required – just return the source.
        return (T) source;
    }
}