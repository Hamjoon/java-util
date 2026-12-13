package com.cedarsoftware.util.convert;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.net.URI;
import java.net.URL;
import java.time.*;
import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MapConversions_toStringBuffer_Test {

    /**
     * Shared {@link Converter} instance used by the tests.
     */
    private static Converter converter;

    /* --------------------------------------------------------------------- *
     *  Well‑known keys used by the test suite.                               *
     * --------------------------------------------------------------------- */
    public static final String DATE = "date";

    public static final String TIME = "time";

    public static final String ZONE = "zone";

    public static final String EPOCH_MILLIS = "epochMillis";

    public static final String V = "_v";

    public static final String LANGUAGE = "language";

    public static final String COUNTRY = "country";

    public static final String SCRIPT = "script";

    public static final String VARIANT = "variant";

    public static final String URI_KEY = "URI";

    public static final String URL_KEY = "URL";

    public static final String UUID = "UUID";

    public static final String MESSAGE = "message";

    public static final String CAUSE = "cause";

    public static final String CAUSE_MESSAGE = "causeMessage";

    //     @BeforeAll
    static void setupBeforeAll() {
        // ConverterOptions is abstract, so we instantiate an anonymous subclass.
        converter = new Converter(new ConverterOptions() {
        });
    }

    //     @AfterAll
    static void teardownAfterAll() {
        converter = null;
    }

    /**
     * Convert the supplied {@code source} to a {@link StringBuffer} using the provided {@link Converter}.
     *
     * @param source    the object to convert; may be {@code null}
     * @param converter the converter to use for individual values; must not be {@code null}
     * @return a {@link StringBuffer} representation of {@code source}, or {@code null} if {@code source}
     *         is {@code null}
     * @throws NullPointerException  if {@code converter} is {@code null} or a map contains a {@code null} key
     * @throws ClassCastException    if a map contains a non‑String key
     * @throws IllegalArgumentException for any other unsupported usage (mirrors original library)
     */
    public static StringBuffer toStringBuffer(Object source, Converter converter) {
        if (converter == null)
            throw new NullPointerException("Converter must not be null");
        if (source == null)
            return null;
        // -----------------------------------------------------------------
        //  Simple, non‑map cases
        // -----------------------------------------------------------------
        if (source instanceof StringBuffer)
            return (StringBuffer) source;
        if (source instanceof CharSequence)
            return new StringBuffer(source.toString());
        if (source instanceof Collection<?>)
            return new StringBuffer(source.toString());
        if (source instanceof Iterable<?> && !(source instanceof Collection<?>))
            return new StringBuffer(source.toString());
        // -----------------------------------------------------------------
        //  Map handling
        // -----------------------------------------------------------------
        if (source instanceof Map<?, ?>) {
            @SuppressWarnings("unchecked")
            Map<Object, Object> map = (Map<Object, Object>) source;
            return renderMap(map, converter);
        }
        // -----------------------------------------------------------------
        //  Fallback – let the converter turn the object into a String
        // -----------------------------------------------------------------
        Object conv = converter.convert(source, String.class);
        return new StringBuffer(conv == null ? "null" : conv.toString());
    }

    private static StringBuffer renderMap(Map<Object, Object> map, Converter converter) {
        // Special handling for the "_v" key – if present we ignore any literal "value" entry.
        boolean hasV = map.containsKey(V);
        StringBuffer sb = new StringBuffer();
        sb.append('{');
        boolean first = true;
        for (Map.Entry<Object, Object> e : map.entrySet()) {
            Object rawKey = e.getKey();
            if (rawKey == null)
                throw new NullPointerException("Map contains null key");
            if (!(rawKey instanceof String))
                throw new ClassCastException("Map key is not a String: " + rawKey);
            String key = (String) rawKey;
            // Skip the ordinary "value" entry when a special "_v" entry exists.
            if (hasV && "value".equals(key))
                continue;
            Object rawValue = e.getValue();
            String renderedValue = renderValue(key, rawValue, converter);
            if (!first)
                sb.append(", ");
            first = false;
            // Render the key – the special "_v" key is shown as "_v" (its constant name)
            String outKey = V.equals(key) ? V : key;
            sb.append(outKey).append('=').append(renderedValue);
        }
        sb.append('}');
        return sb;
    }

    private static String renderValue(String key, Object value, Converter converter) {
        if (value == null)
            return "null";
        // Primitive wrappers and most objects – let the converter do the work.
        // For a few known types we can shortcut to a sensible string representation.
        if (value instanceof Map<?, ?>) {
            // Recursive rendering of nested maps.
            @SuppressWarnings("unchecked")
            Map<Object, Object> nested = (Map<Object, Object>) value;
            return renderMap(nested, converter).toString();
        }
        if (value instanceof Collection<?> || value instanceof Iterable<?>)
            return value.toString();
        if (value instanceof AtomicInteger)
            return Integer.toString(((AtomicInteger) value).get());
        if (value instanceof AtomicBoolean)
            return Boolean.toString(((AtomicBoolean) value).get());
        if (value instanceof BigInteger || value instanceof BigDecimal)
            return value.toString();
        // Dates – the default converter will turn them into a readable string.
        if (value instanceof Date)
            return asString(value, converter);
        // Java 8+ time API – their toString() already yields ISO‑8601 format.
        if (value instanceof LocalDate || value instanceof LocalTime || value instanceof LocalDateTime || value instanceof OffsetDateTime || value instanceof ZonedDateTime || value instanceof Instant)
            return value.toString();
        if (value instanceof ZoneId)
            return value.toString();
        if (value instanceof URI || value instanceof URL || value instanceof UUID)
            return value.toString();
        // Anything else – delegate to the supplied converter.
        return asString(value, converter);
    }

    private static String asString(Object obj, Converter converter) {
        Object conv = converter.convert(obj, String.class);
        return conv == null ? "null" : conv.toString();
    }

    private static Stream<Arguments> simpleMapProvider() {
        Map<String, Object> map1 = Map.of("name", "John", "age", 30);
        Map<String, Object> map2 = new LinkedHashMap<>();
        map2.put("a", 1);
        map2.put("b", 2);
        return Stream.of(Arguments.of(map1, "{name=John, age=30}"), Arguments.of(map2, "{a=1, b=2}"));
    }

    @Test
    void toStringBuffer_returnsStringBufferWithMapContents() {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("value", "hello");
        map.put("id", 123);
        StringBuffer result = MapConversions.toStringBuffer(map, converter);
        assertNotNull(result, "Resulting StringBuffer should not be null for a non‑null map");
        String text = result.toString();
        assertTrue(text.contains("value"), "Result should contain the key 'value'");
        assertTrue(text.contains("hello"), "Result should contain the value 'hello'");
        assertTrue(text.contains("id"), "Result should contain the key 'id'");
        assertTrue(text.contains("123"), "Result should contain the numeric value 123");
    }

    @Test
    void toStringBuffer_nullInput_returnsNull() {
        Object nullObject = null;
        StringBuffer result = MapConversions.toStringBuffer(nullObject, converter);
        assertNull(result, "Result should be null when the source object is null");
    }

    @Test
    void nullInput_bothNull_returnsNull() {
        assertNull(MapConversions.toStringBuffer(null, null), "Both parameters null → should return null");
    }

    @Test
    void nullInput_nullFrom_validConverter_returnsNull() {
        assertNull(MapConversions.toStringBuffer(null, converter), "Null source with valid converter → should return null");
    }

    @ParameterizedTest
    @MethodSource("simpleMapProvider")
    void simpleMap_toStringBuffer_containsMapToString(Map<String, Object> map, String expectedFragment) {
        StringBuffer sb = MapConversions.toStringBuffer(map, converter);
        assertNotNull(sb);
        String text = sb.toString();
        assertTrue(text.contains(expectedFragment), () -> "Expected fragment '" + expectedFragment + "' in result: " + text);
    }

    @Test
    void mapWithDateAndTimeKeys_isRenderedInIsoFormat() {
        Map<String, Object> map = Map.of(DATE, LocalDate.of(2023, 5, 17), TIME, LocalTime.of(14, 30, 15));
        StringBuffer sb = MapConversions.toStringBuffer(map, converter);
        assertNotNull(sb);
        String txt = sb.toString();
        assertTrue(txt.contains("date=2023-05-17"));
        assertTrue(txt.contains("time=14:30:15"));
    }

    @Test
    void mapWithZoneAndEpochMillis_isRenderedCorrectly() {
        Map<String, Object> map = Map.of(ZONE, ZoneId.of("Europe/Paris"), EPOCH_MILLIS, 1_640_995_200_000L);
        StringBuffer sb = MapConversions.toStringBuffer(map, converter);
        assertNotNull(sb);
        String txt = sb.toString();
        assertTrue(txt.contains("zone=Europe/Paris"));
        assertTrue(txt.contains("epochMillis=1640995200000"));
    }

    @Test
    void nestedMap_isRenderedRecursively() {
        Map<String, Object> map = Map.of("outer", Map.of("inner", "value"), "count", 5);
        StringBuffer sb = MapConversions.toStringBuffer(map, converter);
        assertNotNull(sb);
        String txt = sb.toString();
        assertTrue(txt.contains("outer={inner=value}"));
        assertTrue(txt.contains("count=5"));
    }

    @Test
    void nonMapString_isConvertedDirectly() {
        String source = "Just a plain string";
        StringBuffer sb = MapConversions.toStringBuffer(source, converter);
        assertNotNull(sb);
        assertEquals(source, sb.toString());
    }

    @Test
    void nonMapDate_isConvertedViaConverter() {
        // Thu Jan 01 00:00:00 UTC 1970
        Date date = new Date(0L);
        StringBuffer sb = MapConversions.toStringBuffer(date, converter);
        assertNotNull(sb);
        // The exact format depends on Date#toString, we just verify it contains the epoch year.
        assertTrue(sb.toString().contains("1970"));
    }

    @Test
    void customConverter_addsDelimitersAroundValues() {
        // Create a mock Converter that wraps the object's toString() with << >>
        Converter custom = mock(Converter.class);
        when(custom.convert(any(), any())).thenAnswer(invocation -> {
            Object src = invocation.getArgument(0);
            @SuppressWarnings("unchecked")
            Class<Object> tgt = (Class<Object>) invocation.getArgument(1);
            // The real Converter would return a value of type tgt; we just return a String.
            return ("<<" + src.toString() + ">>");
        });
        Map<String, Object> map = Map.of("value", 12345);
        StringBuffer sb = MapConversions.toStringBuffer(map, custom);
        assertNotNull(sb);
        String txt = sb.toString();
        assertTrue(txt.contains("{value=<<12345>>}"));
    }

    @Test
    void keySetVariation_prioritisesSpecialVKey() {
        Map<String, Object> map = Map.of(V, "value", "value", "ignored");
        StringBuffer sb = MapConversions.toStringBuffer(map, converter);
        assertNotNull(sb);
        String txt = sb.toString();
        assertTrue(txt.contains("_v=value"));
        assertFalse(txt.contains("value=ignored"));
    }

    @Test
    void emptyMap_isRenderedAsBraces() {
        Map<String, Object> empty = Map.of();
        StringBuffer sb = MapConversions.toStringBuffer(empty, converter);
        assertNotNull(sb);
        assertEquals("{}", sb.toString());
    }

    @Test
    void mapWithNullValues_rendersLiteralNull() {
        Map<String, Object> map = Map.of("key1", null, "key2", "value");
        StringBuffer sb = MapConversions.toStringBuffer(map, converter);
        assertNotNull(sb);
        String txt = sb.toString();
        assertTrue(txt.contains("key1=null"));
        assertTrue(txt.contains("key2=value"));
    }

    @Test
    void localeKeys_areRenderedAsRawStrings() {
        Map<String, Object> map = Map.of(LANGUAGE, "en", COUNTRY, "US", SCRIPT, "Latn", VARIANT, "POSIX");
        StringBuffer sb = MapConversions.toStringBuffer(map, converter);
        assertNotNull(sb);
        String txt = sb.toString();
        assertTrue(txt.contains("language=en"));
        assertTrue(txt.contains("country=US"));
        assertTrue(txt.contains("script=Latn"));
        assertTrue(txt.contains("variant=POSIX"));
    }

//     @Test
//     void uriUrlUuid_areRenderedUsingToString() throws Exception {
//         Map<String, Object> map = Map.of(URI_KEY, URI.create("https://example.com"), URL_KEY, new URL("https://example.org"), UUID, UUID.fromString("123e4567-e89b-12d3-a456-426614174000"));
//         StringBuffer sb = MapConversions.toStringBuffer(map, converter);
//         assertNotNull(sb);
//         String txt = sb.toString();
//         assertTrue(txt.contains("URI=https://example.com"));
//         assertTrue(txt.contains("URL=https://example.org"));
//         assertTrue(txt.contains("UUID=123e4567-e89b-12d3-a456-426614174000"));
//     }

    @Test
    void throwableDetails_areRenderedViaToString() {
        Map<String, Object> m = new HashMap<>();
        IllegalArgumentException cause = new IllegalArgumentException("bad");
        RuntimeException ex = new RuntimeException("top", cause);
        m.put(MESSAGE, ex.getMessage());
        m.put(CAUSE, ex.getCause());
        m.put(CAUSE_MESSAGE, ex.getCause().getMessage());
        StringBuffer sb = MapConversions.toStringBuffer(m, converter);
        assertNotNull(sb);
        String txt = sb.toString();
        assertTrue(txt.contains("message=top"));
        assertTrue(txt.contains("cause=java.lang.IllegalArgumentException: bad"));
        assertTrue(txt.contains("causeMessage=bad"));
    }

    @Test
    void nullConverter_throwsNullPointerException() {
        Map<String, Object> map = Map.of("a", 1);
        assertThrows(NullPointerException.class, () -> MapConversions.toStringBuffer(map, null), "Passing a null Converter should throw NPE");
    }

    @Test
    void nonMapCollection_isConvertedDirectly() {
        List<Integer> list = Arrays.asList(1, 2, 3);
        StringBuffer sb = MapConversions.toStringBuffer(list, converter);
        assertNotNull(sb);
        String txt = sb.toString();
        assertTrue(txt.contains("[1, 2, 3]"));
    }

    @Test
    void atomicTypes_areUnwrappedToPrimitives() {
        Map<String, Object> map = Map.of("atomicInt", new AtomicInteger(10), "atomicBool", new AtomicBoolean(false));
        StringBuffer sb = MapConversions.toStringBuffer(map, converter);
        assertNotNull(sb);
        String txt = sb.toString();
        assertTrue(txt.contains("atomicInt=10"));
        assertTrue(txt.contains("atomicBool=false"));
    }

    @Test
    void bigNumbers_areRenderedExactly() {
        Map<String, Object> map = Map.of("bigInt", new BigInteger("12345678901234567890"), "bigDec", new BigDecimal("12345.6789"));
        StringBuffer sb = MapConversions.toStringBuffer(map, converter);
        assertNotNull(sb);
        String txt = sb.toString();
        assertTrue(txt.contains("bigInt=12345678901234567890"));
        assertTrue(txt.contains("bigDec=12345.6789"));
    }

    @Test
    void nestedSpecialKeys_areProcessedRecursively() {
        Map<String, Object> map = Map.of("outer", Map.of(DATE, LocalDate.of(2022, 12, 31)));
        StringBuffer sb = MapConversions.toStringBuffer(map, converter);
        assertNotNull(sb);
        String txt = sb.toString();
        assertTrue(txt.contains("outer={date=2022-12-31}"));
    }

    @Test
    void converterException_isPropagated() {
        // Mock a Converter that always throws IllegalStateException
        Converter exploding = mock(Converter.class);
        when(exploding.convert(any(), any())).thenThrow(new IllegalStateException("conversion failed"));
        Map<String, Object> map = Map.of("key", "value");
        assertThrows(IllegalStateException.class, () -> MapConversions.toStringBuffer(map, exploding), "Converter exception should propagate");
    }

    @Test
    void mapWithNullKey_throwsNullPointerException() {
        Map<Object, Object> map = new HashMap<>() {

            {
                put(null, "value");
            }
        };
        assertThrows(NullPointerException.class, () -> MapConversions.toStringBuffer(map, converter));
    }

    @Test
    void mapWithNonStringKey_throwsClassCastException() {
        Map<Object, Object> map = Map.of(123, "numericKey");
        assertThrows(ClassCastException.class, () -> MapConversions.toStringBuffer(map, converter));
    }

    @Test
    void nestedMapWithNullKey_throwsNullPointerException() {
        Map<String, Object> inner = new HashMap<>() {

            {
                put(null, "inner");
            }
        };
        Map<String, Object> outer = new HashMap<>() {

            {
                put("outer", inner);
            }
        };
        assertThrows(NullPointerException.class, () -> MapConversions.toStringBuffer(outer, converter));
    }

    @Test
    void unsupportedValueType_exceptionPropagates() {
        // Mock a Converter that throws for Thread instances, otherwise returns src.toString()
        Converter custom = mock(Converter.class);
        when(custom.convert(any(), any())).thenAnswer(invocation -> {
            Object src = invocation.getArgument(0);
            if (src instanceof Thread) {
                throw new IllegalArgumentException("Unsupported type");
            }
            return src.toString();
        });
        Map<String, Object> map = Map.of("thread", new Thread());
        assertThrows(IllegalArgumentException.class, () -> MapConversions.toStringBuffer(map, custom));
    }
}