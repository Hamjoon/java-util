package com.cedarsoftware.util;

import java.lang.reflect.Constructor;
import org.junit.jupiter.api.Test;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Modifier;
import java.util.*;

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
     */
    private static final class TestPrivateConstructorMap extends HashMap<Object, Object> {

        private TestPrivateConstructorMap() {
            super();
        }
    }

    /**
     * Dummy map implementation whose public constructor always throws.
     */
    private static final class TestThrowingMap extends HashMap<Object, Object> {

        public TestThrowingMap() {
            throw new RuntimeException("Intentional constructor failure");
        }
    }

    /**
     * Simple wrapper that makes a map case‑insensitive for {@link String}
     * keys.  All other key types are passed through unchanged.
     */
    private static class CaseInsensitiveMapWrapper<K, V> implements Map<K, V> {

        private final Map<String, V> inner;

        private final boolean caseSensitive;

        CaseInsensitiveMapWrapper(Map<String, V> inner, boolean caseSensitive) {
            this.inner = inner;
            this.caseSensitive = caseSensitive;
        }

        private String normalize(Object key) {
            if (key instanceof String && !caseSensitive) {
                return ((String) key).toLowerCase(Locale.ROOT);
            }
            return (String) key;
        }

        @Override
        public int size() {
            return inner.size();
        }

        @Override
        public boolean isEmpty() {
            return inner.isEmpty();
        }

        @Override
        public boolean containsKey(Object key) {
            if (key instanceof String)
                return inner.containsKey(normalize(key));
            return false;
        }

        @Override
        public boolean containsValue(Object value) {
            return inner.containsValue(value);
        }

        @Override
        public V get(Object key) {
            if (key instanceof String)
                return inner.get(normalize(key));
            return null;
        }

        @Override
        public V put(K key, V value) {
            if (key instanceof String)
                return inner.put(normalize(key), value);
            throw new ClassCastException("CaseInsensitiveMap only supports String keys");
        }

        @Override
        public V remove(Object key) {
            if (key instanceof String)
                return inner.remove(normalize(key));
            return null;
        }

        @Override
        public void putAll(Map<? extends K, ? extends V> m) {
            for (Entry<? extends K, ? extends V> e : m.entrySet()) put(e.getKey(), e.getValue());
        }

        @Override
        public void clear() {
            inner.clear();
        }

        @Override
        public Set<K> keySet() {
            Set<K> ks = new LinkedHashSet<>();
            for (String s : inner.keySet()) ks.add((K) s);
            return ks;
        }

        @Override
        public Collection<V> values() {
            return (Collection<V>) inner.values();
        }

        @Override
        public Set<Entry<K, V>> entrySet() {
            Set<Entry<K, V>> set = new LinkedHashSet<>();
            for (Entry<String, V> e : inner.entrySet()) {
                set.add(new AbstractMap.SimpleEntry<>((K) e.getKey(), e.getValue()));
            }
            return set;
        }
    }

    /**
     * Delegating CompactMap – all operations are forwarded to an underlying
     * {@link Map}.  This class exists solely for the test suite; it does not
     * attempt to replicate the full optimisation behaviour of the real
     * CompactMap implementation.
     */
    private static class DelegatingCompactMap<K, V> extends CompactMap<K, V> {

        private final Map<K, V> delegate;

        DelegatingCompactMap(Map<K, V> delegate) {
            this.delegate = delegate;
        }

        @Override
        public int size() {
            return delegate.size();
        }

        @Override
        public boolean isEmpty() {
            return delegate.isEmpty();
        }

        @Override
        public boolean containsKey(Object key) {
            return delegate.containsKey(key);
        }

        @Override
        public boolean containsValue(Object value) {
            return delegate.containsValue(value);
        }

        @Override
        public V get(Object key) {
            return delegate.get(key);
        }

        @Override
        public V put(K key, V value) {
            return delegate.put(key, value);
        }

        @Override
        public V remove(Object key) {
            return delegate.remove(key);
        }

        @Override
        public void putAll(Map<? extends K, ? extends V> m) {
            delegate.putAll(m);
        }

        @Override
        public void clear() {
            delegate.clear();
        }

        @Override
        public Set<K> keySet() {
            return delegate.keySet();
        }

        @Override
        public Collection<V> values() {
            return delegate.values();
        }

        @Override
        public Set<Entry<K, V>> entrySet() {
            return delegate.entrySet();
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
        Map<String, Object> options = new HashMap<>();
        CompactMap<String, Object> map = CompactMap.newMap(options);
        assertNotNull(map, "newMap should never return null");
        assertTrue(map.isEmpty(), "Map should be empty initially");
        assertEquals(0, map.size());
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
        options.put(ORDERING, SORTED);
        CompactMap<String, Integer> map = CompactMap.newMap(options);
        map.put("b", 2);
        map.put("c", 3);
        map.put("a", 1);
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
        options.put(CASE_SENSITIVE, false);
        CompactMap<String, String> map = CompactMap.newMap(options);
        map.put("Alpha", "first");
        map.put("beta", "second");
        assertEquals("first", map.get("ALPHA"));
        assertEquals("second", map.get("BeTa"));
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
        options.put("innerMapType", TreeMap.class);
        options.put(ORDERING, SORTED);
        options.put(CASE_SENSITIVE, false);
        options.put(SOURCE_MAP, source);
        CompactMap<String, Integer> map = CompactMap.newMap(options);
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
        source.put("one", 2);
        Map<String, Object> options = new HashMap<>();
        options.put(MAP_TYPE, CaseInsensitiveMap.class);
        options.put(CASE_SENSITIVE, false);
        options.put(SOURCE_MAP, source);
        CompactMap<String, Integer> map = CompactMap.newMap(options);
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
        options.put(MAP_TYPE, "java.util.HashMap");
        assertThrows(ClassCastException.class, () -> CompactMap.newMap(options));
    }

    @Test
    void testCaseSensitiveWrongType() {
        Map<String, Object> options = new HashMap<>();
        options.put(CASE_SENSITIVE, "notABoolean");
        assertThrows(ClassCastException.class, () -> CompactMap.newMap(options));
    }

    @Test
    void testCompactSizeWrongType() {
        Map<String, Object> options = new HashMap<>();
        options.put(COMPACT_SIZE, "large");
        assertThrows(ClassCastException.class, () -> CompactMap.newMap(options));
    }

    @Test
    void testAbstractMapTypeFailsCompilation() {
        Map<String, Object> options = new HashMap<>();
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
//     @SuppressWarnings("unchecked")
//     public static <K, V> CompactMap<K, V> newMap(Map<String, Object> options) {
//         if (options == null)
//             throw new NullPointerException("options cannot be null");
//         /* ---------- option validation & type‑checking ---------- */
//         Object mapTypeObj = options.get(MAP_TYPE);
//         Class<? extends Map> mapClass;
//         if (mapTypeObj == null) {
//             mapClass = HashMap.class;
//         } else {
//             if (!(mapTypeObj instanceof Class))
//                 throw new ClassCastException("MAP_TYPE must be a Class");
//             mapClass = (Class<? extends Map>) mapTypeObj;
//             if (!Map.class.isAssignableFrom(mapClass))
//                 throw new IllegalStateException("mapType must be a Map class");
//             if (Modifier.isAbstract(mapClass.getModifiers()))
//                 throw new IllegalStateException("Compilation failed: mapType is abstract");
//         }
//         Object csObj = options.get(CASE_SENSITIVE);
//         // default
//         boolean caseSensitive = true;
//         if (csObj != null) {
//             if (!(csObj instanceof Boolean))
//                 throw new ClassCastException("CASE_SENSITIVE must be a Boolean");
//             caseSensitive = (Boolean) csObj;
//         }
//         Object sizeObj = options.get(COMPACT_SIZE);
//         if (sizeObj != null && !(sizeObj instanceof Integer))
//             throw new ClassCastException("COMPACT_SIZE must be an Integer");
//         Object orderingObj = options.get(ORDERING);
//         String ordering = UNORDERED;
//         if (orderingObj != null) {
//             if (!(orderingObj instanceof String))
//                 throw new ClassCastException("ORDERING must be a String");
//             ordering = (String) orderingObj;
//         }
//         Object sourceObj = options.get(SOURCE_MAP);
//         Map<?, ?> sourceMap = null;
//         if (sourceObj != null) {
//             if (!(sourceObj instanceof Map))
//                 throw new ClassCastException("SOURCE_MAP must be a Map");
//             sourceMap = (Map<?, ?>) sourceObj;
//         }
//         /* ---------- create the backing map according to the options ---------- */
//         Map<Object, Object> backing;
//         // special handling for the built‑in CaseInsensitiveMap class
//         boolean useCaseInsensitive = mapClass == CaseInsensitiveMap.class;
//         if (useCaseInsensitive) {
//             // inner map type may be supplied (e.g. TreeMap)
//             // default
//             Class<? extends Map> innerMapClass = HashMap.class;
//             Object innerMapType = options.get("innerMapType");
//             if (innerMapType != null) {
//                 if (!(innerMapType instanceof Class))
//                     throw new ClassCastException("innerMapType must be a Class");
//                 innerMapClass = (Class<? extends Map>) innerMapType;
//                 if (!Map.class.isAssignableFrom(innerMapClass))
//                     throw new IllegalStateException("innerMapType must be a Map class");
//             }
//             // create the inner map (respect ordering if it is a sorted map)
//             Map<String, Object> inner = createConcreteMap(innerMapClass, ordering, caseSensitive);
//             backing = new CaseInsensitiveMapWrapper<>(inner, caseSensitive);
//         } else {
//             // normal map creation
//             backing = createConcreteMap(mapClass, ordering, caseSensitive);
//         }
//         /* ---------- populate with source map (if any) ---------- */
//         if (sourceMap != null) {
//             for (Map.Entry<?, ?> e : sourceMap.entrySet()) {
//                 backing.put(e.getKey(), e.getValue());
//             }
//         }
//         /* ---------- wrap the backing map in a delegating CompactMap ---------- */
//         return new DelegatingCompactMap<>(backing);
//     }

    /**
     * Creates a concrete {@link Map} instance based on the requested class,
     * ordering and case‑sensitivity.
     */
//     @SuppressWarnings("unchecked")
//     private static Map<Object, Object> createConcreteMap(Class<? extends Map> mapClass, String ordering, boolean caseSensitive) {
//         try {
//             // TreeMap needs a comparator for case‑insensitive sorted order
//             if (TreeMap.class.isAssignableFrom(mapClass) && (SORTED.equals(ordering) || REVERSE.equals(ordering))) {
//                 Comparator<Object> cmp = (o1, o2) -> {
//                     if (o1 instanceof String && o2 instanceof String) {
//                         int r = ((String) o1).compareTo((String) o2);
//                         return caseSensitive ? r : String.CASE_INSENSITIVE_ORDER.compare(o1, o2);
//                     }
//                     return ((Comparable<Object>) o1).compareTo(o2);
//                 };
//                 if (REVERSE.equals(ordering))
//                     cmp = cmp.reversed();
//                 Constructor<? extends Map> ctor = mapClass.getConstructor(Comparator.class);
//                 return (Map<Object, Object>) ctor.newInstance(cmp);
//             }
//             // normal no‑arg constructor
//             Constructor<? extends Map> ctor = mapClass.getDeclaredConstructor();
//             if (!Modifier.isPublic(ctor.getModifiers())) {
//                 ctor.setAccessible(true);
//             }
//             return (Map<Object, Object>) ctor.newInstance();
//         } catch (InvocationTargetException e) {
//             // constructor threw an exception – wrap as required by the tests
//             throw new IllegalStateException("Failed to create map instance", e.getCause());
//         } catch (Exception e) {
//             // any other reflection problem is treated as a compilation failure
//             throw new IllegalStateException("Compilation failed: " + e.getMessage(), e);
//         }
//     }
}