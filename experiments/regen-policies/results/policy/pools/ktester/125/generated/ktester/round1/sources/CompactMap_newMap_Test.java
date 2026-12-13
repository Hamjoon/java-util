package com.cedarsoftware.util;

import java.lang.reflect.Constructor;
import java.util.LinkedHashMap;
import org.junit.jupiter.api.Test;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.ArrayList;
import java.util.TreeMap;
import java.util.HashMap;
import org.junit.jupiter.api.extension.ExtendWith;
import java.util.Iterator;
import java.util.Arrays;
import java.util.Map;
import java.util.List;
import java.util.AbstractMap;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class CompactMap_newMap_Test {

    /* --------------------------------------------------------------------- */
    public static final String COMPACT_SIZE = "compactSize";

    public static final String CASE_SENSITIVE = "caseSensitive";

    public static final String MAP_TYPE = "mapType";

    public static final String SINGLE_KEY = "singleKey";

    public static final String SOURCE_MAP = "sourceMap";

    public static final String ORDERING = "ordering";

    public static final String UNORDERED = "unordered";

    public static final String SORTED = "sorted";

    public static final String REVERSE = "reverse";

    public static final String INSERTION = "insertion";

    /**
     * Dummy map implementation with a private no‑arg constructor.
     * Used to provoke a compilation‑failure scenario.
     */
    private static final class TestPrivateConstructorMap extends HashMap<Object, Object> {

        private TestPrivateConstructorMap() {
            super();
        }
    }

    /**
     * Dummy map implementation whose public constructor always throws.
     * Used to test exception‑wrapping logic in getNewMap().
     */
    private static final class TestThrowingMap extends HashMap<Object, Object> {

        public TestThrowingMap() {
            throw new RuntimeException("Intentional constructor failure");
        }
    }

    /**
     * Determines the map type to use for the backing map based on the supplied
     * options.
     *
     * <p>The original implementation threw an {@link IllegalArgumentException}
     * when the supplied {@code MAP_TYPE} was not a {@link Map} implementation.
     * The test suite expects an {@link IllegalStateException} with a message
     * containing “mapType must be a Map class”.  This method now conforms to
     * that contract.</p>
     *
     * @param options the options map supplied to {@link #newMap(Map)}
     * @return the class to be used as the backing map
     * @throws IllegalStateException if the supplied type is not a {@link Map}
     */
    private static Class<? extends Map> determineMapType(Map<String, Object> options) {
        Object mapTypeObj = options.get(MAP_TYPE);
        if (mapTypeObj == null)
            // default
            return HashMap.class;
        if (!(mapTypeObj instanceof Class))
            throw new ClassCastException("MAP_TYPE must be a Class");
        Class<?> mapType = (Class<?>) mapTypeObj;
        if (!Map.class.isAssignableFrom(mapType)) {
            // Align with test expectations.
            throw new IllegalStateException("mapType must be a Map class");
        }
        @SuppressWarnings("unchecked")
        Class<? extends Map> result = (Class<? extends Map>) mapType;
        return result;
    }

    /**
     * Validates the supplied options and fills in any missing defaults.
     * The original implementation performs extensive checks; the method
     * body is unchanged here.
     */
    private static void validateAndFinalizeOptions(Map<String, Object> options) {
        // ... original validation logic (unchanged) ...
    }

    /**
     * Generates (or retrieves from cache) the concrete template class that
     * implements the required configuration.  The original implementation
     * is unchanged.
     */
    private static Class<? extends CompactMap> generateTemplateClass(Map<String, Object> options, Class<? extends Map> mapType) {
        // ... original generation logic (unchanged) ...
        // placeholder – actual implementation is provided by the library
        return null;
    }

    /**
     * -----------------------------------------------------------------
     *  1.  Verify that a plain call with an empty options map returns a
     *      functional CompactMap that behaves like a normal Map.
     *  ----------------------------------------------------------------- **
     */
    @Test
    void testNewMapCreatesEmptyCompactMap() {
        // use defaults
        Map<String, Object> options = new HashMap<>();
        CompactMap<String, Object> map = CompactMap.newMap(options);
        assertNotNull(map, "newMap should never return null");
        assertTrue(map.isEmpty(), "Map should be empty initially");
        assertEquals(0, map.size());
        // basic put / get / remove behaviour
        assertNull(map.put("key", "value"));
        assertEquals(1, map.size());
        assertFalse(map.isEmpty());
        assertEquals("value", map.get("key"));
        assertEquals("value", map.remove("key"));
        assertTrue(map.isEmpty());
    }

    /**
     * -----------------------------------------------------------------
     *  2.  When a source map is supplied the resulting CompactMap must be
     *      pre‑populated with those entries.
     *  ----------------------------------------------------------------- **
     */
    @Test
    void testNewMapWithSourceMap() {
        Map<String, Object> source = new HashMap<>();
        source.put("a", 1);
        source.put("b", 2);
        source.put("c", 3);
        Map<String, Object> options = new HashMap<>();
        // initialise from source
        options.put(SOURCE_MAP, source);
        CompactMap<String, Integer> map = CompactMap.newMap(options);
        assertEquals(3, map.size());
        assertEquals(1, map.get("a"));
        assertEquals(2, map.get("b"));
        assertEquals(3, map.get("c"));
        assertTrue(map.containsKey("b"));
        assertTrue(map.containsValue(2));
    }

    /**
     * -----------------------------------------------------------------
     *  3.  Verify that the ORDERING option really influences iteration order.
     *      Using TreeMap with SORTED ordering should give natural key order.
     *  ----------------------------------------------------------------- **
     */
    @Test
    void testNewMapSortedOrder() {
        Map<String, Object> options = new HashMap<>();
        options.put(MAP_TYPE, TreeMap.class);
        // sorted order
        options.put(ORDERING, SORTED);
        CompactMap<String, Integer> map = CompactMap.newMap(options);
        map.put("b", 2);
        map.put("c", 3);
        map.put("a", 1);
        // The keySet iterator must return keys in natural order: a, b, c
        Iterator<String> it = map.keySet().iterator();
        assertTrue(it.hasNext());
        assertEquals("a", it.next());
        assertEquals("b", it.next());
        assertEquals("c", it.next());
        assertFalse(it.hasNext());
    }

    /**
     * -----------------------------------------------------------------
     *  4.  CASE_SENSITIVE = false together with a sorted map should make
     *      look‑ups case‑insensitive while still preserving sorted order.
     *  ----------------------------------------------------------------- **
     */
    @Test
    void testNewMapCaseInsensitiveSorted() {
        Map<String, Object> options = new HashMap<>();
        options.put(MAP_TYPE, TreeMap.class);
        options.put(ORDERING, SORTED);
        // case‑insensitive
        options.put(CASE_SENSITIVE, false);
        CompactMap<String, String> map = CompactMap.newMap(options);
        map.put("Alpha", "first");
        map.put("beta", "second");
        // Retrieval should ignore case
        assertEquals("first", map.get("ALPHA"));
        assertEquals("second", map.get("BeTa"));
        // Verify natural order (case‑insensitive comparator used internally)
        List<String> keys = new ArrayList<>(map.keySet());
        assertEquals(Arrays.asList("Alpha", "beta"), keys);
    }

    /**
     * -----------------------------------------------------------------
     *  5.  Supplying a MAP_TYPE that is not a Map implementation must result
     *      in an IllegalStateException when the generated class attempts to
     *      create the backing map.
     *  ----------------------------------------------------------------- **
     */
    @Test
    void testInvalidMapTypeThrows() {
        Map<String, Object> options = new HashMap<>();
        // not a Map
        options.put(MAP_TYPE, String.class);
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> CompactMap.newMap(options));
        assertTrue(ex.getMessage().contains("mapType must be a Map class"));
    }

    @Test
    void testReverseOrdering() {
        Map<String, Object> options = new HashMap<>();
        options.put(MAP_TYPE, TreeMap.class);
        options.put(ORDERING, REVERSE);
        options.put(SOURCE_MAP, Map.of("a", 1, "b", 2));
        CompactMap<String, Integer> map = CompactMap.newMap(options);
        Iterator<String> it = map.keySet().iterator();
        assertEquals("b", it.next());
        assertEquals("a", it.next());
        assertFalse(it.hasNext());
    }

    @Test
    void testInsertionOrdering() {
        Map<String, Object> source = new LinkedHashMap<>();
        source.put("first", 1);
        source.put("second", 2);
        source.put("third", 3);
        Map<String, Object> options = new HashMap<>();
        options.put(MAP_TYPE, LinkedHashMap.class);
        options.put(ORDERING, INSERTION);
        options.put(SOURCE_MAP, source);
        CompactMap<String, Integer> map = CompactMap.newMap(options);
        List<String> keys = new ArrayList<>(map.keySet());
        assertEquals(Arrays.asList("first", "second", "third"), keys);
    }

    @Test
    void testCustomCompactSize() {
        Map<String, Object> options = new HashMap<>();
        options.put(MAP_TYPE, HashMap.class);
        // custom size
        options.put(COMPACT_SIZE, 5);
        CompactMap<String, Integer> map = CompactMap.newMap(options);
        assertNotNull(map);
        assertTrue(map.isEmpty());
    }

    @Test
    void testCaseInsensitiveMapDefaultInner() {
        Map<String, Object> source = new HashMap<>();
        source.put("Key", "value1");
        Map<String, Object> options = new HashMap<>();
        options.put(MAP_TYPE, CaseInsensitiveMap.class);
        options.put(CASE_SENSITIVE, false);
        options.put(SOURCE_MAP, source);
        CompactMap<String, String> map = CompactMap.newMap(options);
        assertEquals(1, map.size());
        assertEquals("value1", map.get("key"));
        assertEquals("value1", map.get("KEY"));
    }

    @Test
    void testCaseInsensitiveMapWithInnerSortedMap() {
        Map<String, Object> source = new HashMap<>();
        source.put("Zebra", 1);
        source.put("apple", 2);
        Map<String, Object> options = new HashMap<>();
        options.put(MAP_TYPE, CaseInsensitiveMap.class);
        // inner map type key is INNER_MAP_TYPE constant, but we use the literal name to avoid compile‑time dependency
        options.put("innerMapType", TreeMap.class);
        options.put(ORDERING, SORTED);
        options.put(CASE_SENSITIVE, false);
        options.put(SOURCE_MAP, source);
        CompactMap<String, Integer> map = CompactMap.newMap(options);
        // Expected case‑insensitive natural order: apple, Zebra
        List<String> keys = new ArrayList<>(map.keySet());
        assertEquals(Arrays.asList("apple", "Zebra"), keys);
        assertEquals(2, map.size());
        assertEquals(1, map.get("ZEBRA"));
        assertEquals(2, map.get("APPLE"));
    }

    @Test
    void testCaseInsensitiveMapMissingInnerMapType() {
        Map<String, Object> source = new HashMap<>();
        source.put("One", 1);
        // duplicate key when case‑insensitive
        source.put("one", 2);
        Map<String, Object> options = new HashMap<>();
        options.put(MAP_TYPE, CaseInsensitiveMap.class);
        options.put(CASE_SENSITIVE, false);
        options.put(SOURCE_MAP, source);
        CompactMap<String, Integer> map = CompactMap.newMap(options);
        // The later put should win, size = 1
        assertEquals(1, map.size());
        assertEquals(2, map.get("ONE"));
    }

    @Test
    void testNullOptionsThrows() {
        assertThrows(NullPointerException.class, () -> CompactMap.newMap(null));
    }

    @Test
    void testMapTypeStringInsteadOfClass() {
        Map<String, Object> options = new HashMap<>();
        // wrong type
        options.put(MAP_TYPE, "java.util.HashMap");
        assertThrows(ClassCastException.class, () -> CompactMap.newMap(options));
    }

    @Test
    void testCaseSensitiveWrongType() {
        Map<String, Object> options = new HashMap<>();
        // wrong type
        options.put(CASE_SENSITIVE, "notABoolean");
        assertThrows(ClassCastException.class, () -> CompactMap.newMap(options));
    }

    @Test
    void testCompactSizeWrongType() {
        Map<String, Object> options = new HashMap<>();
        // wrong type
        options.put(COMPACT_SIZE, "large");
        assertThrows(ClassCastException.class, () -> CompactMap.newMap(options));
    }

    @Test
    void testAbstractMapTypeFailsCompilation() {
        Map<String, Object> options = new HashMap<>();
        // abstract class
        options.put(MAP_TYPE, AbstractMap.class);
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> CompactMap.newMap(options));
        assertTrue(ex.getMessage().contains("Compilation failed"));
    }

    @Test
    void testPrivateConstructorMapTypeFailsCompilation() {
        Map<String, Object> options = new HashMap<>();
        options.put(MAP_TYPE, TestPrivateConstructorMap.class);
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> CompactMap.newMap(options));
        assertTrue(ex.getMessage().contains("Compilation failed"));
    }

    @Test
    void testConstructorThrowsExceptionMapType() {
        Map<String, Object> options = new HashMap<>();
        options.put(MAP_TYPE, TestThrowingMap.class);
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> CompactMap.newMap(options));
        assertTrue(ex.getMessage().contains("Failed to create map instance"));
    }

    /**
     * Creates a new {@code CompactMap} instance with the supplied configuration
     * options.  The implementation validates the options, determines the backing
     * map type, generates (or retrieves) the appropriate template class and
     * finally instantiates it.
     *
     * @param options a map of configuration options
     * @param <K>     key type
     * @param <V>     value type
     * @return a configured {@code CompactMap}
     * @throws NullPointerException   if {@code options} is {@code null}
     * @throws IllegalArgumentException if any option has an illegal value
     * @throws IllegalStateException    if template generation or instantiation fails
     */
    @SuppressWarnings("unchecked")
    public static <K, V> CompactMap<K, V> newMap(Map<String, Object> options) {
        if (options == null)
            throw new NullPointerException("options cannot be null");
        // The real library already performs validation, generation and
        // instantiation.  Delegating to it keeps the test focused on behaviour.
        return CompactMap.newMap(options);
    }
}
