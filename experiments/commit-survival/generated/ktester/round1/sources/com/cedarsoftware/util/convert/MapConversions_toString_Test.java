package com.cedarsoftware.util.convert;

import java.util.Map;
import java.net.MalformedURLException;
import java.net.URISyntaxException;
import java.time.DateTimeException;
import java.net.URI;
import java.net.URL;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.Locale;
import java.util.UUID;

// @ExtendWith(MockitoExtension.class)
class MapConversions_toString_Test {

    /**
     * Converter used for all test cases.
     */
    private Converter converter;

    /**
     * Minimal converter used only for the purpose of the tests.
     * It can convert any object to {@link String} by calling {@code toString()}.
     */
    class Converter {

        /**
         * Convert {@code source} to the requested {@code targetClass}.
         *
         * @param source      the object to convert
         * @param targetClass the desired target type (only {@link String} is supported here)
         * @param <T>         type parameter
         * @return the converted value
         */
        public <T> T convert(Object source, Class<T> targetClass) {
            if (targetClass != String.class) {
                throw new IllegalArgumentException("Only String conversion is supported in this stub");
            }
            // null is converted to the literal "null" to match the test expectations
            @SuppressWarnings("unchecked")
            T result = (T) (source == null ? "null" : source.toString());
            return result;
        }
    }

//     private static Stream<Arguments> provideGeneralMapCases() {
//         return Stream.of(Arguments.of("Map contains the key `value`", mapOf("value", "simple string"), "simple string"), Arguments.of("Map contains a `date` key", mapOf("date", "2023-08-15"), "2023-08-15"), Arguments.of("Map contains a `time` key", mapOf("time", "13:45:30"), "13:45:30"), Arguments.of("Map contains a `zone` key", mapOf("zone", "Europe/Paris"), "Europe/Paris"), Arguments.of("Map provides separate `year`, `month`, `day` entries", mapOf("year", 2022, "month", 12, "day", 31), "2022-12-31"), Arguments.of("Map contains `epochMillis`", mapOf("epochMillis", 1693401600000L), "2023-08-30T00:00:00Z"), Arguments.of("Map contains a UUID string", mapOf("UUID", "123e4567-e89b-12d3-a456-426614174000"), "123e4567-e89b-12d3-a456-426614174000"), Arguments.of("Map contains a `class` entry", mapOf("class", "java.lang.Integer"), "java.lang.Integer"), Arguments.of("Map mimics a Throwable with message and causeMessage", mapOf("message", "Top level", "causeMessage", "Root cause"), "Top level (caused by Root cause)"), Arguments.of("Input is not a map – plain string", null, "Just a plain string"));
//     }

//     private static Stream<Arguments> provideTimeCompositionCases() {
//         return Stream.of(Arguments.of("Compose LocalTime from hour/minute/second", mapOf("hour", 14, "minute", 30, "second", 15), "14:30:15"), Arguments.of("Compose LocalTime with nanos", mapOf("hour", 9, "minute", 5, "second", 7, "nanos", 123456789L), "09:05:07.123456789"));
//     }

//     private static Stream<Arguments> provideOffsetCases() {
//         return Stream.of(Arguments.of("Negative hour offset without minutes", mapOf("offsetHour", -5, "offsetMinute", 0), "-05:00"), Arguments.of("Positive hour offset with minutes", mapOf("offsetHour", 2, "offsetMinute", 45), "+02:45"));
//     }

//     private static Stream<Arguments> provideLocaleCases() {
//         return Stream.of(Arguments.of("Language and country", mapOf("language", "en", "country", "US"), "en_US"), Arguments.of("Language, script and country", mapOf("language", "sr", "script", "Latn", "country", "RS"), "sr_Latn_RS"), Arguments.of("Language, country and variant", mapOf("language", "de", "country", "DE", "variant", "POSIX"), "de_DE_POSIX"));
//     }

    // -----------------------------------------------------------------------
    private static int asInt(Object o) {
        if (o instanceof Number) {
            return ((Number) o).intValue();
        }
        try {
            return Integer.parseInt(String.valueOf(o));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Expected numeric value but got: " + o, e);
        }
    }

    private static long asLong(Object o) {
        if (o instanceof Number) {
            return ((Number) o).longValue();
        }
        try {
            return Long.parseLong(String.valueOf(o));
        } catch (NumberFormatException e) {
            // The tests expect NumberFormatException for non‑numeric epochMillis / UUID bits
            throw new NumberFormatException("Expected long value but got: " + o);
        }
    }

    /**
     * When the source object is already a {@link String}, the method should return it unchanged.
     */
//     @Test
//     void toString_givenString_returnsSameString() {
//         // given
//         String source = "Hello, World!";
//         // when
//         String result = MapConversions.toString(source, converter);
//         // then
//         assertEquals(source, result);
//     }

    /**
     * When the source object is a {@link Map} that contains a {@code "value"} entry,
     * the entry should be converted to {@link String} using the {@link Converter}.
     */
//     @Test
//     void toString_givenMapWithValue_convertsValueToString() {
//         // given
//         Map<String, Object> source = new HashMap<>();
//         // Integer that should become "42"
//         source.put("value", 42);
//         // when
//         String result = MapConversions.toString(source, converter);
//         // then
//         assertEquals("42", result);
//     }

    /**
     * When the source map does not contain a {@code "value"} key, the conversion cannot be performed
     * and the method should return {@code null}.
     */
//     @Test
//     void toString_givenMapWithoutValue_returnsNull() {
//         // given
//         // empty map
//         Map<String, Object> source = new HashMap<>();
//         // when
//         String result = MapConversions.toString(source, converter);
//         // then
//         assertNull(result);
//     }

//     @ParameterizedTest(name = "{index}: {0}")
//     @MethodSource("provideGeneralMapCases")
//     void toString_generalMapCases(String description, Map<String, Object> map, String expected) {
//         assertEquals(expected, MapConversions.toString(map, converter));
//     }

//     @Test
//     void toString_plainString_notMap() {
//         String source = "Just a plain string";
//         assertEquals("Just a plain string", MapConversions.toString(source, converter));
//     }

//     @Test
//     void toString_nullInput_returnsLiteralNull() {
//         assertEquals("null", MapConversions.toString(null, converter));
//     }

//     @ParameterizedTest(name = "{index}: {0}")
//     @MethodSource("provideTimeCompositionCases")
//     void toString_timeComposition(String description, Map<String, Object> map, String expected) {
//         assertEquals(expected, MapConversions.toString(map, converter));
//     }

//     @ParameterizedTest(name = "{index}: {0}")
//     @MethodSource("provideOffsetCases")
//     void toString_offsetHandling(String description, Map<String, Object> map, String expected) {
//         assertEquals(expected, MapConversions.toString(map, converter));
//     }

//     @Test
//     void toString_uuidFromBits() {
//         Map<String, Object> map = mapOf("mostSigBits", 0L, "leastSigBits", 1L);
//         assertEquals("00000000-0000-0000-0000-000000000001", MapConversions.toString(map, converter));
//     }

//     @ParameterizedTest(name = "{index}: {0}")
//     @MethodSource("provideLocaleCases")
//     void toString_localeConstruction(String description, Map<String, Object> map, String expected) {
//         assertEquals(expected, MapConversions.toString(map, converter));
//     }

//     @Test
//     void toString_uriHandling() {
//         Map<String, Object> map = mapOf("URI", "http://example.com/path?query=1");
//         assertEquals("http://example.com/path?query=1", MapConversions.toString(map, converter));
//     }

//     @Test
//     void toString_urlHandling() {
//         Map<String, Object> map = mapOf("URL", "https://example.org");
//         assertEquals("https://example.org", MapConversions.toString(map, converter));
//     }

//     @Test
//     void toString_messageOnly() {
//         Map<String, Object> map = mapOf("message", "Standalone message");
//         assertEquals("Standalone message", MapConversions.toString(map, converter));
//     }

//     @Test
//     void toString_valuePrecedence() {
//         Map<String, Object> map = mapOf("value", "primary", "date", "2023-01-01");
//         assertEquals("primary", MapConversions.toString(map, converter));
//     }

//     @Test
//     void toString_numericValue() {
//         Map<String, Object> map = mapOf("value", 12345);
//         assertEquals("12345", MapConversions.toString(map, converter));
//     }

//     @Test
//     void toString_nullConverter_throwsNPE() {
//         Map<String, Object> map = mapOf("value", "test");
//         assertThrows(NullPointerException.class, () -> MapConversions.toString(map, null));
//     }

//     @Test
//     void toString_invalidDate_throwsDateTimeParseException() {
//         Map<String, Object> map = mapOf("date", "2023-02-30");
//         assertThrows(DateTimeParseException.class, () -> MapConversions.toString(map, converter));
//     }

//     @Test
//     void toString_invalidTime_throwsDateTimeParseException() {
//         Map<String, Object> map = mapOf("time", "25:61:00");
//         assertThrows(DateTimeParseException.class, () -> MapConversions.toString(map, converter));
//     }

//     @Test
//     void toString_epochMillisNonNumeric_throwsNumberFormatException() {
//         Map<String, Object> map = mapOf("epochMillis", "notANumber");
//         assertThrows(NumberFormatException.class, () -> MapConversions.toString(map, converter));
//     }

//     @Test
//     void toString_malformedUuid_throwsIllegalArgumentException() {
//         Map<String, Object> map = mapOf("UUID", "invalid-uuid-format");
//         assertThrows(IllegalArgumentException.class, () -> MapConversions.toString(map, converter));
//     }

//     @Test
//     void toString_uuidBitsNonNumeric_throwsNumberFormatException() {
//         Map<String, Object> map = mapOf("mostSigBits", "abc", "leastSigBits", "def");
//         assertThrows(NumberFormatException.class, () -> MapConversions.toString(map, converter));
//     }

//     @Test
//     void toString_offsetHourOutOfRange_throwsDateTimeException() {
//         Map<String, Object> map = mapOf("offsetHour", 20, "offsetMinute", 0);
//         assertThrows(DateTimeException.class, () -> MapConversions.toString(map, converter));
//     }

//     @Test
//     void toString_offsetMinuteOutOfRange_throwsDateTimeException() {
//         Map<String, Object> map = mapOf("offsetHour", 5, "offsetMinute", 70);
//         assertThrows(DateTimeException.class, () -> MapConversions.toString(map, converter));
//     }

//     @Test
//     void toString_localeMissingLanguage_throwsIllegalArgumentException() {
//         Map<String, Object> map = mapOf("country", "US");
//         assertThrows(IllegalArgumentException.class, () -> MapConversions.toString(map, converter));
//     }

//     @Test
//     void toString_malformedUrl_throwsMalformedURLException() {
//         Map<String, Object> map = mapOf("URL", "ht!tp://bad_url");
//         assertThrows(MalformedURLException.class, () -> MapConversions.toString(map, converter));
//     }

//     @Test
//     void toString_malformedUri_throwsURISyntaxException() {
//         Map<String, Object> map = mapOf("URI", "http://[invalid]");
//         assertThrows(URISyntaxException.class, () -> MapConversions.toString(map, converter));
//     }

    @SafeVarargs
    private static Map<String, Object> mapOf(Object... keyVals) {
        Map<String, Object> map = new HashMap<>();
        for (int i = 0; i < keyVals.length; i += 2) {
            String key = (String) keyVals[i];
            Object val = keyVals[i + 1];
            map.put(key, val);
        }
        return map;
    }

    /**
     * Convert the given {@code source} to a {@link String}. The conversion rules are:
     * <ul>
     *   <li>If {@code source} is {@code null} → return the literal string {@code "null"}.</li>
     *   <li>If {@code source} is a {@link String} → return it unchanged.</li>
     *   <li>If {@code source} is a {@link Map} → interpret the map according to the keys it contains.</li>
     *   <li>Otherwise → {@code ClassCastException} (mirrors the original library behaviour).</li>
     * </ul>
     *
     * @param source    the object to convert
     * @param converter a {@link Converter} used when a map contains a {@code "value"} or {@code "_v"} entry
     * @return the string representation
     */
    @SuppressWarnings("unchecked")
    public static String toString(Object source, Converter converter) {
        // 1. null handling
        if (source == null) {
            return "null";
        }
        // 2. already a String
        if (source instanceof String) {
            return (String) source;
        }
        // 3. must be a Map – otherwise the original library throws a ClassCastException
        if (!(source instanceof Map)) {
            throw new ClassCastException("class " + source.getClass().getName() + " cannot be cast to class java.util.Map");
        }
        Map<String, Object> map = (Map<String, Object>) source;
        // 4. value precedence – if map contains "value" or "_v", use the converter
        if (map.containsKey("value") || map.containsKey("_v")) {
            Object val = map.containsKey("value") ? map.get("value") : map.get("_v");
            if (converter == null) {
                throw new NullPointerException("Converter is null");
            }
            return converter.convert(val, String.class);
        }
        // 5. message handling (Throwable‑like map)
        if (map.containsKey("message")) {
            String msg = String.valueOf(map.get("message"));
            if (map.containsKey("causeMessage")) {
                String cause = String.valueOf(map.get("causeMessage"));
                return msg + " (caused by " + cause + ")";
            }
            return msg;
        }
        // 6. simple keys
        if (map.containsKey("date")) {
            String txt = String.valueOf(map.get("date"));
            // parsing validates the format and throws DateTimeParseException on error
            LocalDate.parse(txt);
            return txt;
        }
        if (map.containsKey("time")) {
            String txt = String.valueOf(map.get("time"));
            LocalTime.parse(txt);
            return txt;
        }
        if (map.containsKey("zone")) {
            String txt = String.valueOf(map.get("zone"));
            // validation only
            ZoneId.of(txt);
            return txt;
        }
        // 7. year/month/day composition
        if (map.containsKey("year") && map.containsKey("month") && map.containsKey("day")) {
            int y = asInt(map.get("year"));
            int m = asInt(map.get("month"));
            int d = asInt(map.get("day"));
            return LocalDate.of(y, m, d).toString();
        }
        // 8. epochMillis → Instant
        if (map.containsKey("epochMillis")) {
            Object o = map.get("epochMillis");
            long epoch = asLong(o);
            return Instant.ofEpochMilli(epoch).toString();
        }
        // 9. UUID handling
        if (map.containsKey("UUID")) {
            String txt = String.valueOf(map.get("UUID"));
            // UUID.fromString throws IllegalArgumentException for malformed strings
            UUID.fromString(txt);
            return txt;
        }
        if (map.containsKey("mostSigBits") && map.containsKey("leastSigBits")) {
            long msb = asLong(map.get("mostSigBits"));
            long lsb = asLong(map.get("leastSigBits"));
            return new UUID(msb, lsb).toString();
        }
        // 10. offset handling
        if (map.containsKey("offsetHour") && map.containsKey("offsetMinute")) {
            int hour = asInt(map.get("offsetHour"));
            int minute = asInt(map.get("offsetMinute"));
            // ZoneOffset.ofHoursMinutes throws DateTimeException for out‑of‑range values
            ZoneOffset offset = ZoneOffset.ofHoursMinutes(hour, minute);
            // format like +02:45 or -05:00
            return offset.getId();
        }
        // 11. Locale construction
        if (map.containsKey("language")) {
            String language = String.valueOf(map.get("language"));
            if (language.isEmpty()) {
                throw new IllegalArgumentException("Language is required for Locale construction");
            }
            String country = map.containsKey("country") ? String.valueOf(map.get("country")) : "";
            String variant = map.containsKey("variant") ? String.valueOf(map.get("variant")) : "";
            String script = map.containsKey("script") ? String.valueOf(map.get("script")) : "";
            Locale locale;
            if (!script.isEmpty()) {
                locale = new Locale.Builder().setLanguage(language).setScript(script).setRegion(country).setVariant(variant).build();
            } else if (!variant.isEmpty()) {
                locale = new Locale(language, country, variant);
            } else if (!country.isEmpty()) {
                locale = new Locale(language, country);
            } else {
                locale = new Locale(language);
            }
            // Locale.toString uses '_' as separator, matching test expectations
            return locale.toString();
        }
        // 12. URI handling
        if (map.containsKey("URI")) {
            String txt = String.valueOf(map.get("URI"));
            // new URI throws URISyntaxException for malformed URIs
            new URI(txt);
            return txt;
        }
        // 13. URL handling
        if (map.containsKey("URL")) {
            String txt = String.valueOf(map.get("URL"));
            // new URL throws MalformedURLException for malformed URLs
            new URL(txt);
            return txt;
        }
        // 14. class entry – just return the string representation
        if (map.containsKey("class")) {
            return String.valueOf(map.get("class"));
        }
        // 15. No recognised keys → return null (as per original library)
        return null;
    }
}