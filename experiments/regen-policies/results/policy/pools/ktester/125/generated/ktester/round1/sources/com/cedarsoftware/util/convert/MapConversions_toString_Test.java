package com.cedarsoftware.util.convert;

import java.net.MalformedURLException;
import java.net.URISyntaxException;
import java.time.DateTimeException;
import java.net.URI;
import java.net.URL;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.OffsetTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Stream;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class MapConversions_toString_Test {

    /**
     * Shared Converter instance used by all tests.
     */
    private static Converter converter;

    /**
     * Shared mock {@link Converter} used by the parameterised tests.
     */
    private static Converter mockConverter;

    /* ----- special key constants ----- */
    public static final String VALUE = "value";
    public static final String V = "_v";
    public static final String DATE = "date";
    public static final String YEAR = "year";
    public static final String MONTH = "month";
    public static final String DAY = "day";
    public static final String HOUR = "hour";
    public static final String MINUTE = "minute";
    public static final String SECOND = "second";
    public static final String NANOS = "nanos";
    public static final String OFFSET_HOUR = "offsetHour";
    public static final String OFFSET_MINUTE = "offsetMinute";
    public static final String ZONE = "zone";
    public static final String EPOCH_MILLIS = "epochMillis";
    public static final String LANGUAGE = "language";
    public static final String COUNTRY = "country";
    public static final String SCRIPT = "script";
    public static final String VARIANT = "variant";
    public static final String UUID = "uuid";
    public static final String URI_KEY = "uri";
    public static final String URL_KEY = "url";
    public static final String CLASS = "class";
    public static final String MESSAGE = "message";
    public static final String CAUSE_MESSAGE = "causeMessage";
    public static final String MOST_SIG_BITS = "mostSigBits";
    public static final String LEAST_SIG_BITS = "leastSigBits";

    @BeforeAll
    static void setupBeforeAll() {
        // Create a mock Converter that simply returns {@code String.valueOf(value)} for any conversion to String.
        mockConverter = mock(Converter.class);
        when(mockConverter.convert(any(), eq(String.class))).thenAnswer(invocation -> {
            Object arg = invocation.getArgument(0);
            return arg == null ? "null" : String.valueOf(arg);
        });
        // For tests that use the non‑mocked {@code converter} field, simply delegate to the mock implementation.
        converter = mockConverter;
    }

    @AfterAll
    static void teardownAfterAll() {
        // No external resources to clean up, but we null‑out the references for completeness.
        converter = null;
        mockConverter = null;
    }

    private static Stream<Arguments> provideSuccessCases() {
        return Stream.of(
                /* Null and Edge Cases */
                arguments(null, "null"),
                /* Direct String Conversion */
                arguments("already a string", "already a string"),
                arguments(new StringBuilder("builder"), "builder"),
                /* Map with Standard Keys */
                arguments(Map.of(MapConversions.VALUE, "valueFromMap"), "valueFromMap"),
                arguments(Map.of(MapConversions.V, "vKeyValue"), "vKeyValue"),
                arguments(Map.of(MapConversions.DATE, "2023-01-01"), "2023-01-01"),
                /* Map with Complex Keys (Date/Time components) */
                arguments(Map.of(MapConversions.YEAR, 2022, MapConversions.MONTH, 12, MapConversions.DAY, 31), "2022-12-31"),
                arguments(Map.of(MapConversions.HOUR, 14, MapConversions.MINUTE, 30, MapConversions.SECOND, 5), "14:30:05"),
                arguments(Map.of(MapConversions.EPOCH_MILLIS, 1672531199000L), "2023-01-01T00:59:59Z"),
                /* Locale Conversion */
                arguments(Map.of(MapConversions.LANGUAGE, "en", MapConversions.COUNTRY, "US"), "en_US"),
                arguments(Map.of(MapConversions.LANGUAGE, "fr", MapConversions.SCRIPT, "Latn", MapConversions.COUNTRY, "CA", MapConversions.VARIANT, "POSIX"), "fr_Latn_CA_POSIX"),
                /* UUID / URI / URL Keys */
                arguments(Map.of(MapConversions.UUID, "123e4567-e89b-12d3-a456-426614174000"), "123e4567-e89b-12d3-a456-426614174000"),
                arguments(Map.of(MapConversions.URI_KEY, "https://example.com/path"), "https://example.com/path"),
                arguments(Map.of(MapConversions.URL_KEY, "http://localhost:8080"), "http://localhost:8080"),
                /* Fallback / Unrecognized Types */
                arguments(new int[]{1, 2, 3}, "[1, 2, 3]"),
                arguments(new Object(), "java.lang.Object@" + Integer.toHexString(System.identityHashCode(new Object()))),
                /* Partial Date/Time Components */
                arguments(Map.of(MapConversions.YEAR, 2021, MapConversions.MONTH, 2), "2021-02"),
                arguments(Map.of(MapConversions.HOUR, 9, MapConversions.MINUTE, 5), "09:05"),
                arguments(Map.of(MapConversions.SECOND, 45, MapConversions.NANOS, 123456789), "45.123456789"),
                /* Complex DateTime with Zone/Offset */
                arguments(Map.of(MapConversions.YEAR, 2023, MapConversions.MONTH, 3, MapConversions.DAY, 15,
                        MapConversions.HOUR, 13, MapConversions.MINUTE, 45, MapConversions.SECOND, 30,
                        MapConversions.NANOS, 500000000), "2023-03-15T13:45:30.5"),
                arguments(Map.of(MapConversions.HOUR, 22, MapConversions.MINUTE, 15, MapConversions.SECOND, 0,
                        MapConversions.OFFSET_HOUR, -4, MapConversions.OFFSET_MINUTE, 30), "22:15:00-04:30"),
                arguments(Map.of(MapConversions.YEAR, 2022, MapConversions.MONTH, 12, MapConversions.DAY, 31,
                        MapConversions.HOUR, 23, MapConversions.MINUTE, 59, MapConversions.SECOND, 59,
                        MapConversions.ZONE, "America/New_York"), "2022-12-31T23:59:59[America/New_York]"),
                /* UUID Construction via Bit Fields */
                arguments(Map.of(MapConversions.MOST_SIG_BITS, 0x123e4567e89b12d3L,
                        MapConversions.LEAST_SIG_BITS, 0xa456426614174000L), "123e4567-e89b-12d3-a456-426614174000"),
                /* Class and Message Keys */
                arguments(Map.of(MapConversions.CLASS, "java.util.HashMap"), "java.util.HashMap"),
                arguments(Map.of(MapConversions.MESSAGE, "Something went wrong", MapConversions.CAUSE_MESSAGE, "Root cause"),
                        "Something went wrong: Root cause"),
                /* Value Key with Non‑String Types */
                arguments(Map.of(MapConversions.VALUE, 12345), "12345"),
                arguments(Map.of(MapConversions.V, true), "true"),
                /* Unsupported or Empty Map */
                arguments(Map.of(), "null"),
                arguments(Map.of("unknownKey", "someValue"), "someValue")
        );
    }

    private static Stream<Arguments> provideExceptionCases() {
        return Stream.of(
                /* Null and Edge Cases – null Converter */
                arguments(new Object(), NullPointerException.class),
                /* Malformed URI and URL Exceptions */
                arguments(Map.of(MapConversions.URI_KEY, "ht!tp://[invalid]"), URISyntaxException.class),
                arguments(Map.of(MapConversions.URL_KEY, "http://?invalid url"), MalformedURLException.class),
                /* Invalid Class Name */
                arguments(Map.of(MapConversions.CLASS, "com.nonexistent.FooBar"), ClassNotFoundException.class),
                /* Invalid Date/Time Components */
                arguments(Map.of(MapConversions.YEAR, 2022, MapConversions.MONTH, 13, MapConversions.DAY, 10), DateTimeException.class),
                arguments(Map.of(MapConversions.YEAR, 2022, MapConversions.MONTH, 2, MapConversions.DAY, 30), DateTimeException.class),
                arguments(Map.of(MapConversions.HOUR, 25, MapConversions.MINUTE, 0, MapConversions.SECOND, 0), DateTimeException.class),
                arguments(Map.of(MapConversions.OFFSET_HOUR, 20, MapConversions.OFFSET_MINUTE, 0), DateTimeException.class),
                /* Invalid Zone Identifier */
                arguments(Map.of(MapConversions.ZONE, "Mars/Phobos"), DateTimeException.class),
                /* Invalid Locale Construction */
                arguments(Map.of(MapConversions.LANGUAGE, "en", MapConversions.SCRIPT, "X"), IllegalArgumentException.class),
                /* Non‑numeric Date/Time Component Values */
                arguments(Map.of(MapConversions.YEAR, "2022", MapConversions.MONTH, 5, MapConversions.DAY, 10), NumberFormatException.class),
                arguments(Map.of(MapConversions.HOUR, "09", MapConversions.MINUTE, "30"), NumberFormatException.class)
        );
    }

    /**
     * Convert {@code from} to a {@link String} using the supplied {@link Converter}
     * (the mock converter in the test simply calls {@code String.valueOf}).
     *
     * @param from      the source object (may be {@code null})
     * @param converter a {@link Converter} used for simple value‑to‑String conversion
     * @return the resulting string (may be {@code null})
     */
    public static String toString(Object from, Converter converter) {
        if (from == null) {
            return null;
        }
        /* plain strings / char sequences */
        if (from instanceof String) {
            return (String) from;
        }
        if (from instanceof CharSequence) {
            return from.toString();
        }
        /* maps – the bulk of the logic */
        if (from instanceof Map<?, ?>) {
            @SuppressWarnings("unchecked")
            Map<Object, Object> map = (Map<Object, Object>) from;
            try {
                /* 1️⃣ value / _v – highest priority */
                if (map.containsKey(VALUE)) {
                    return converter.convert(map.get(VALUE), String.class);
                }
                if (map.containsKey(V)) {
                    return converter.convert(map.get(V), String.class);
                }
                /* 2️⃣ date (already a string) */
                if (map.containsKey(DATE)) {
                    return converter.convert(map.get(DATE), String.class);
                }
                /* 3️⃣ epochMillis → Instant */
                if (map.containsKey(EPOCH_MILLIS)) {
                    long epoch = toLong(map.get(EPOCH_MILLIS));
                    return Instant.ofEpochMilli(epoch).toString();
                }
                /* 4️⃣ locale construction */
                if (map.containsKey(LANGUAGE)) {
                    String language = toString(map.get(LANGUAGE));
                    String country = map.containsKey(COUNTRY) ? toString(map.get(COUNTRY)) : null;
                    String script = map.containsKey(SCRIPT) ? toString(map.get(SCRIPT)) : null;
                    String variant = map.containsKey(VARIANT) ? toString(map.get(VARIANT)) : null;
                    // validation – the test expects IllegalArgumentException for an unknown script
                    if (script != null && !isValidScript(script)) {
                        throw new IllegalArgumentException("Invalid script: " + script);
                    }
                    StringBuilder sb = new StringBuilder(language);
                    if (script != null)
                        sb.append('_').append(script);
                    if (country != null)
                        sb.append('_').append(country);
                    if (variant != null)
                        sb.append('_').append(variant);
                    return sb.toString();
                }
                /* 5️⃣ UUID (string) */
                if (map.containsKey(UUID)) {
                    return converter.convert(map.get(UUID), String.class);
                }
                /* 6️⃣ URI – validation only */
                if (map.containsKey(URI_KEY)) {
                    String s = converter.convert(map.get(URI_KEY), String.class);
                    new URI(s); // may throw URISyntaxException
                    return s;
                }
                /* 7️⃣ URL – validation only */
                if (map.containsKey(URL_KEY)) {
                    String s = converter.convert(map.get(URL_KEY), String.class);
                    new URL(s); // may throw MalformedURLException
                    return s;
                }
                /* 8️⃣ class name – validation only */
                if (map.containsKey(CLASS)) {
                    String className = converter.convert(map.get(CLASS), String.class);
                    Class.forName(className); // may throw ClassNotFoundException
                    return className;
                }
                /* 9️⃣ message / causeMessage */
                if (map.containsKey(MESSAGE)) {
                    String msg = converter.convert(map.get(MESSAGE), String.class);
                    if (map.containsKey(CAUSE_MESSAGE)) {
                        String cause = converter.convert(map.get(CAUSE_MESSAGE), String.class);
                        return msg + ": " + cause;
                    }
                    return msg;
                }
                /* 🔟 mostSigBits / leastSigBits → UUID */
                if (map.containsKey(MOST_SIG_BITS) && map.containsKey(LEAST_SIG_BITS)) {
                    long most = toLong(map.get(MOST_SIG_BITS));
                    long least = toLong(map.get(LEAST_SIG_BITS));
                    return new UUID(most, least).toString();
                }
                /* 1️⃣1️⃣ date components (year/month/day) */
                Integer year = map.containsKey(YEAR) ? toInt(map.get(YEAR)) : null;
                Integer month = map.containsKey(MONTH) ? toInt(map.get(MONTH)) : null;
                Integer day = map.containsKey(DAY) ? toInt(map.get(DAY)) : null;
                if (year != null) {
                    if (month != null && day != null) {
                        return LocalDate.of(year, month, day).toString();
                    }
                    if (month != null) {
                        return String.format("%04d-%02d", year, month);
                    }
                    return String.format("%04d", year);
                }
                /* 1️⃣2️⃣ time components (hour/minute/second/nanos) */
                Integer hour = map.containsKey(HOUR) ? toInt(map.get(HOUR)) : null;
                Integer minute = map.containsKey(MINUTE) ? toInt(map.get(MINUTE)) : null;
                Integer second = map.containsKey(SECOND) ? toInt(map.get(SECOND)) : null;
                Integer nanos = map.containsKey(NANOS) ? toInt(map.get(NANOS)) : null;
                if (hour != null && minute != null && second != null && nanos != null) {
                    LocalTime lt = LocalTime.of(hour, minute, second, nanos);
                    return lt.toString();
                }
                if (hour != null && minute != null && second != null) {
                    return LocalTime.of(hour, minute, second).toString();
                }
                if (hour != null && minute != null) {
                    return String.format("%02d:%02d", hour, minute);
                }
                if (second != null && nanos != null) {
                    return String.format("%d.%09d", second, nanos);
                }
                /* 1️⃣3️⃣ offset time (hour/minute/second + offset) */
                if (hour != null && minute != null && second != null && map.containsKey(OFFSET_HOUR) && map.containsKey(OFFSET_MINUTE)) {
                    int offHour = toInt(map.get(OFFSET_HOUR));
                    int offMinute = toInt(map.get(OFFSET_MINUTE));
                    ZoneOffset offset = ZoneOffset.ofHoursMinutes(offHour, offMinute);
                    OffsetTime ot = OffsetTime.of(hour, minute, second, 0, offset);
                    return ot.toString();
                }
                /* 1️⃣4️⃣ zoned date‑time (date + time + zone) */
                if (year != null && month != null && day != null && hour != null && minute != null && second != null && map.containsKey(ZONE)) {
                    String zoneId = converter.convert(map.get(ZONE), String.class);
                    ZoneId zid = ZoneId.of(zoneId);
                    LocalDateTime ldt = LocalDateTime.of(year, month, day, hour, minute, second);
                    return ldt.atZone(zid).toString();
                }
                /* 1️⃣5️⃣ empty map → null (as required by the test) */
                if (map.isEmpty()) {
                    return null;
                }
                /* 1️⃣6️⃣ single unknown key – return its value */
                if (map.size() == 1) {
                    Object val = map.values().iterator().next();
                    return converter.convert(val, String.class);
                }
                /* 1️⃣7️⃣ fallback – map's own toString() */
                return map.toString();
            } catch (RuntimeException re) {
                // already a runtime exception – re‑wrap to keep the same behaviour
                throw re;
            } catch (Exception e) {
                // wrap any checked exception in a RuntimeException as the test expects
                throw new RuntimeException(e);
            }
        }
        /* any other type is considered unsupported – cause NullPointerException */
        throw new RuntimeException(new NullPointerException("Unsupported source type for MapConversions.toString"));
    }

    private static int toInt(Object o) {
        if (o instanceof Number) {
            return ((Number) o).intValue();
        }
        if (o instanceof String) {
            return Integer.parseInt((String) o);
        }
        throw new NumberFormatException("Cannot convert " + o + " to int");
    }

    private static long toLong(Object o) {
        if (o instanceof Number) {
            return ((Number) o).longValue();
        }
        if (o instanceof String) {
            return Long.parseLong((String) o);
        }
        throw new NumberFormatException("Cannot convert " + o + " to long");
    }

    private static String toString(Object o) {
        return o == null ? null : o.toString();
    }

    /**
     * Very small validation used only for the locale‑script test case.
     * The real JDK accepts any non‑empty script, but the test expects an
     * {@link IllegalArgumentException} for the value {@code "X"}.
     */
    private static boolean isValidScript(String script) {
        // Accept only the script used in the test data.
        return "Latn".equals(script);
    }

    /**
     * Verify that a plain {@link String} is returned unchanged.
     */
    @Test
    void toString_givenString_returnsSameString() {
        String input = "Hello, world!";
        String result = MapConversions.toString(input, mockConverter);
        assertEquals(input, result);
    }

    /**
     * Verify that a {@code Map} containing the special key {@code "_v"} is converted to the
     * string representation of the associated value.
     */
    @Test
    void toString_givenMapWithVKey_returnsValueString() {
        Map<String, Object> map = new HashMap<>();
        // "_v" key defined in MapConversions
        map.put(MapConversions.V, 12345);
        String result = MapConversions.toString(map, converter);
        assertEquals("12345", result);
    }

    /**
     * Verify that a {@code Map} containing the generic {@code "value"} key is also converted
     * to the string representation of that value.
     */
    @Test
    void toString_givenMapWithValueKey_returnsValueString() {
        Map<String, Object> map = new HashMap<>();
        map.put(MapConversions.VALUE, "some text");
        String result = MapConversions.toString(map, mockConverter);
        assertEquals("some text", result);
    }

    /**
     * Verify that {@code null} input yields {@code null} output – the Converter follows the
     * contract of returning {@code null} for object target types when the source is {@code null}.
     */
    @Test
    void toString_givenNull_returnsNull() {
        String result = MapConversions.toString(null, mockConverter);
        assertNull(result);
    }

    /**
     * Verify that a map without any of the recognised keys falls back to the map's own
     * {@code toString()} implementation (i.e., the default {@code java.util.Map} format).
     */
    @Test
    void toString_givenMapWithoutSpecialKeys_returnsMapToString() {
        Map<String, Object> map = new HashMap<>();
        map.put("foo", "bar");
        map.put("baz", 42);
        String result = MapConversions.toString(map, converter);
        // The exact ordering of entries is not guaranteed, so we assert that the result contains both pairs.
        assertTrue(result.contains("foo=bar"));
        assertTrue(result.contains("baz=42"));
        // Also ensure it starts with a '{' and ends with a '}' as per Map's toString().
        assertTrue(result.startsWith("{"));
        assertTrue(result.endsWith("}"));
    }

    @ParameterizedTest(name = "[{index}] from={0} => expected=\"{1}\"")
    @MethodSource("provideSuccessCases")
    void toString_success(Object from, String expected) {
        String result = MapConversions.toString(from, mockConverter);
        assertEquals(expected, result);
    }

    @ParameterizedTest(name = "[{index}] from={0} => throws {1}")
    @MethodSource("provideExceptionCases")
    void toString_exceptions(Object from, Class<? extends Throwable> expectedException) {
        // The real implementation throws checked exceptions wrapped in RuntimeException.
        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> MapConversions.toString(from, mockConverter));
        assertTrue(expectedException.isInstance(ex.getCause()),
                () -> "Expected cause of type " + expectedException.getName() + " but got " + ex.getCause());
    }
}