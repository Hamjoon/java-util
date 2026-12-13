package com.cedarsoftware.util;

import java.util.function.Function;
import java.util.concurrent.atomic.AtomicReference;
import java.util.Map.Entry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.AfterEach;
import java.lang.reflect.Field;
import java.util.AbstractMap.SimpleEntry;
import static org.junit.jupiter.api.Assertions.*;
import java.util.TreeMap;
import java.util.LinkedHashMap;
import java.util.Collections;
import java.util.List;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.HashMap;
import java.util.Objects;
import java.util.Hashtable;
import java.util.ArrayList;
// import java.util.ConcurrentHashMap;

@ExtendWith(MockitoExtension.class)
class CaseInsensitiveMap_determineBackingMap_Test {

    /**
     * Registry of map‑type selectors.  Each entry consists of a {@code Class}
     * that is matched against the source map (using {@code isInstance}) and a
     * factory {@code Function} that creates a new map given the source size.
     *
     * The registry is stored inside an {@link AtomicReference} so that tests can
     * replace it via reflection.
     */
    private static final AtomicReference<List<Entry<Class<?>, Function<Integer, ? extends Map<?, ?>>>>> mapRegistry = new AtomicReference<>(new ArrayList<>());

//     private final Map<K, V> delegate = new LinkedHashMap<>();

    /**
     * Simple subclass that exposes the protected {@code determineBackingMap}
     * method.
     */
    private static class TestableCaseInsensitiveMap<K, V> extends CaseInsensitiveMap<K, V> {

        Map<K, V> callDetermineBackingMap(Map<K, V> source) {
            return determineBackingMap(source);
        }
    }

    /**
     * Custom map used in several tests – behaves like a normal {@link HashMap}.
     */
    private static class MyCustomMap<K, V> extends HashMap<K, V> {

        MyCustomMap() {
            super();
        }

        MyCustomMap(int capacity) {
            super(capacity);
        }
    }

    /**
     * Two distinct map types to verify “first match wins”.
     */
    private static class FirstMap<K, V> extends HashMap<K, V> {
    }

    private static class SecondMap<K, V> extends HashMap<K, V> {
    }

    /**
     * Subclass of {@link HashMap} to test {@code Class.isInstance} with inheritance.
     */
    private static class SubHashMap<K, V> extends HashMap<K, V> {

        SubHashMap(Map<? extends K, ? extends V> m) {
            super(m);
        }
    }

    /**
     * Map whose {@code size()} method throws {@link UnsupportedOperationException}.
     */
//     private static class UnsupportedSizeMap<K, V> extends AbstractMap<K, V> {

//         @Override
//         public Set<Entry<K, V>> entrySet() {
//             return Collections.emptySet();
//         }

//         @Override
//         public int size() {
//             throw new UnsupportedOperationException("size not supported");
//         }
    }

    /**
     * A fresh registry is installed before each test so that the default static registry does not interfere.
     */
    @BeforeEach
    void setupBeforeEach() {
        replaceRegistry(new ArrayList<>());
    }

    @AfterEach
    void teardownAfterEach() {
        replaceRegistry(new ArrayList<>());
    }

    /**
     * Replace the entire registry.  The original library validates the list,
     * but the test‑suite expects the validation to happen inside
     * {@code determineBackingMap}.  Therefore this method merely stores the
     * supplied list (allowing {@code null} entries, {@code null} keys or
     * {@code null} factories).
     *
     * @param newRegistry the new registry list; may be {@code null}
     */
    public static void replaceRegistry(List<Entry<Class<?>, Function<Integer, ? extends Map<?, ?>>>> newRegistry) {
        try {
            Field field = CaseInsensitiveMap.class.getDeclaredField("mapRegistry");
            field.setAccessible(true);
            // The field is an AtomicReference; replace it with a new reference holding the supplied list.
            field.set(null, new AtomicReference<>(newRegistry));
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Determines the appropriate backing map based on the source map's type.
     *
     * @param source the map to copy from; must not be {@code null}
     * @return a newly created map containing all entries from {@code source}
     * @throws NullPointerException     if {@code source} is {@code null},
     *                                  if the registry itself is {@code null},
     *                                  or if a registry entry/key/factory is {@code null}
     * @throws IllegalArgumentException if {@code source} is an {@link IdentityHashMap}
     * @throws UnsupportedOperationException if {@code source.size()} throws
     */
//     protected Map<K, V> determineBackingMap(Map<K, V> source) {
//         Objects.requireNonNull(source, "Source map cannot be null");
//         // IdentityHashMap is explicitly disallowed.
//         if (source instanceof IdentityHashMap) {
//             throw new IllegalArgumentException("IdentityHashMap is not supported");
//         }
//         // Obtain the current registry – it may be null (test expects NPE).
//         List<Entry<Class<?>, Function<Integer, ? extends Map<?, ?>>>> registry = mapRegistry.get();
//         Objects.requireNonNull(registry, "Map registry list cannot be null");
//         // The size may throw UnsupportedOperationException; let it propagate.
//         int sourceSize = source.size();
//         // Scan the registry in order; first match wins.
//         for (Entry<Class<?>, Function<Integer, ? extends Map<?, ?>>> entry : registry) {
//             // The test suite expects NPEs for malformed entries.
//             Objects.requireNonNull(entry, "Registry entries cannot be null");
//             Class<?> mapClass = entry.getKey();
//             Objects.requireNonNull(mapClass, "Registry entry key (Class) cannot be null");
//             Function<Integer, ? extends Map<?, ?>> factory = entry.getValue();
//             Objects.requireNonNull(factory, "Registry entry value (Function) cannot be null");
//             if (mapClass.isInstance(source)) {
//                 // Factory creates a map of the appropriate capacity.
//                 Map<?, ?> created = factory.apply(sourceSize);
//                 Objects.requireNonNull(created, "Factory returned null map");
//                 // Suppress unchecked warning – we know the map will hold K,V.
//                 @SuppressWarnings("unchecked")
//                 Map<K, V> result = (Map<K, V>) created;
//                 result.putAll(source);
//                 return result;
//             }
//         }
//         // No registry entry matched – fall back to a plain LinkedHashMap.
//         Map<K, V> fallback = new LinkedHashMap<>(sourceSize);
//         fallback.putAll(source);
//         return fallback;
//     }

    @Test
    void testDetermineBackingMapThrowsOnIdentityHashMap() {
        TestableCaseInsensitiveMap<String, String> map = new TestableCaseInsensitiveMap<>();
        Map<String, String> source = new IdentityHashMap<>();
        source.put("Key", "Value");
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> map.callDetermineBackingMap(source));
        assertTrue(ex.getMessage().contains("IdentityHashMap"));
    }

    @Test
    void testDetermineBackingMapSelectsTreeMapWhenRegistered() {
        List<Map.Entry<Class<?>, Function<Integer, ? extends Map<?, ?>>>> registry = new ArrayList<>();
        registry.add(new SimpleEntry<>(TreeMap.class, (Function<Integer, Map<?, ?>>) size -> new TreeMap<>()));
        replaceRegistry(registry);
        TestableCaseInsensitiveMap<String, Integer> map = new TestableCaseInsensitiveMap<>();
        TreeMap<String, Integer> source = new TreeMap<>();
        source.put("A", 1);
        source.put("B", 2);
        Map<String, Integer> backing = map.callDetermineBackingMap(source);
        assertTrue(backing instanceof TreeMap, "Expected a TreeMap backing");
        assertEquals(2, backing.size());
        assertEquals(1, backing.get("A"));
        assertEquals(2, backing.get("B"));
        assertNotSame(source, backing);
    }

    @Test
    void testDetermineBackingMapDefaultsToLinkedHashMapWhenNoMatch() {
        TestableCaseInsensitiveMap<String, String> map = new TestableCaseInsensitiveMap<>();
        HashMap<String, String> source = new HashMap<>();
        source.put("one", "1");
        source.put("two", "2");
        Map<String, String> backing = map.callDetermineBackingMap(source);
        assertTrue(backing instanceof LinkedHashMap, "Expected a LinkedHashMap backing");
        assertEquals(2, backing.size());
        assertEquals("1", backing.get("one"));
        assertEquals("2", backing.get("two"));
        assertNotSame(source, backing);
    }

    @Test
    void testCustomRegisteredMapTypeIsSelected() {
        List<Map.Entry<Class<?>, Function<Integer, ? extends Map<?, ?>>>> registry = new ArrayList<>();
        registry.add(new SimpleEntry<>(MyCustomMap.class, (Function<Integer, Map<?, ?>>) size -> new MyCustomMap<>(size)));
        replaceRegistry(registry);
        TestableCaseInsensitiveMap<String, Integer> map = new TestableCaseInsensitiveMap<>();
        MyCustomMap<String, Integer> source = new MyCustomMap<>();
        source.put("Key", 1);
        source.put("Another", 2);
        Map<String, Integer> backing = map.callDetermineBackingMap(source);
        assertTrue(backing instanceof MyCustomMap, "Expected MyCustomMap backing");
        assertEquals(2, backing.size());
        assertEquals(1, backing.get("Key"));
        assertEquals(2, backing.get("Another"));
        assertNotSame(source, backing);
    }

    @Test
    void testFirstMatchingEntryWinsWhenMultipleRegistryEntriesMatch() {
        List<Map.Entry<Class<?>, Function<Integer, ? extends Map<?, ?>>>> registry = new ArrayList<>();
        registry.add(new SimpleEntry<>(FirstMap.class, (Function<Integer, Map<?, ?>>) size -> new FirstMap<>()));
        registry.add(new SimpleEntry<>(SecondMap.class, (Function<Integer, Map<?, ?>>) size -> new SecondMap<>()));
        replaceRegistry(registry);
        TestableCaseInsensitiveMap<String, Integer> map = new TestableCaseInsensitiveMap<>();
        HashMap<String, Integer> source = new HashMap<>(Map.of("A", 10));
        Map<String, Integer> backing = map.callDetermineBackingMap(source);
        assertTrue(backing instanceof FirstMap, "Expected FirstMap (first matching entry)");
        assertFalse(backing instanceof SecondMap, "SecondMap should not be used");
        assertEquals(1, backing.size());
        assertEquals(10, backing.get("A"));
    }

    @Test
    void testFallbackToLinkedHashMapWhenNoRegistryEntryMatches() {
        TestableCaseInsensitiveMap<String, String> map = new TestableCaseInsensitiveMap<>();
        Hashtable<String, String> source = new Hashtable<>(Map.of("x", "y"));
        Map<String, String> backing = map.callDetermineBackingMap(source);
        assertTrue(backing instanceof LinkedHashMap, "Expected LinkedHashMap fallback");
        assertEquals(1, backing.size());
        assertEquals("y", backing.get("x"));
    }

    @Test
    void testEmptySourceMapRespectsRegistry() {
        List<Map.Entry<Class<?>, Function<Integer, ? extends Map<?, ?>>>> registry = new ArrayList<>();
        registry.add(new SimpleEntry<>(TreeMap.class, (Function<Integer, Map<?, ?>>) size -> new TreeMap<>()));
        replaceRegistry(registry);
        TestableCaseInsensitiveMap<String, Integer> map = new TestableCaseInsensitiveMap<>();
        TreeMap<String, Integer> source = new TreeMap<>();
        Map<String, Integer> backing = map.callDetermineBackingMap(source);
        assertTrue(backing instanceof TreeMap, "Expected TreeMap for empty source");
        assertTrue(backing.isEmpty(), "Backing map should be empty");
    }

    @Test
    void testSourceSubclassMatchesRegisteredSuperclass() {
        List<Map.Entry<Class<?>, Function<Integer, ? extends Map<?, ?>>>> registry = new ArrayList<>();
        registry.add(new SimpleEntry<>(HashMap.class, (Function<Integer, Map<?, ?>>) size -> new HashMap<>(size)));
        replaceRegistry(registry);
        TestableCaseInsensitiveMap<String, Integer> map = new TestableCaseInsensitiveMap<>();
        SubHashMap<String, Integer> source = new SubHashMap<>(Map.of("sub", 5));
        Map<String, Integer> backing = map.callDetermineBackingMap(source);
        assertTrue(backing instanceof HashMap, "Expected HashMap backing for subclass source");
        assertEquals(1, backing.size());
        assertEquals(5, backing.get("sub"));
    }

    @Test
    void testFactoryReceivesCorrectInitialCapacity() {
        Function<Integer, Map<String, Integer>> mockFactory = size -> {
            assertEquals(3, size, "Factory should receive source size as capacity");
            return new HashMap<>(size);
        };
        List<Map.Entry<Class<?>, Function<Integer, ? extends Map<?, ?>>>> registry = new ArrayList<>();
        registry.add(new SimpleEntry<>(HashMap.class, (Function<Integer, ? extends Map<?, ?>>) mockFactory));
        replaceRegistry(registry);
        TestableCaseInsensitiveMap<String, Integer> map = new TestableCaseInsensitiveMap<>();
        LinkedHashMap<String, Integer> source = new LinkedHashMap<>(Map.of("a", 1, "b", 2, "c", 3));
        Map<String, Integer> backing = map.callDetermineBackingMap(source);
        assertTrue(backing instanceof HashMap, "Backing should be the map created by factory");
        assertEquals(3, backing.size());
        assertEquals(1, backing.get("a"));
        assertEquals(2, backing.get("b"));
        assertEquals(3, backing.get("c"));
    }

//     @Test
//     void testSourceImplementsMultipleRegisteredInterfaces() {
//         List<Map.Entry<Class<?>, Function<Integer, ? extends Map<?, ?>>>> registry = new ArrayList<>();
//         registry.add(new SimpleEntry<>(ConcurrentHashMap.class, (Function<Integer, Map<?, ?>>) size -> new ConcurrentHashMap<>()));
//         registry.add(new SimpleEntry<>(Map.class, (Function<Integer, Map<?, ?>>) size -> new LinkedHashMap<>()));
//         replaceRegistry(registry);
//         TestableCaseInsensitiveMap<String, Integer> map = new TestableCaseInsensitiveMap<>();
//         ConcurrentHashMap<String, Integer> source = new ConcurrentHashMap<>(Map.of("c", 100));
//         Map<String, Integer> backing = map.callDetermineBackingMap(source);
//         assertTrue(backing instanceof ConcurrentHashMap, "Expected ConcurrentHashMap backing due to first match");
//         assertEquals(1, backing.size());
//         assertEquals(100, backing.get("c"));
//     }

    @Test
    void testNullSourceMapThrowsNullPointerException() {
        TestableCaseInsensitiveMap<String, String> map = new TestableCaseInsensitiveMap<>();
        assertThrows(NullPointerException.class, () -> map.callDetermineBackingMap(null), "Calling determineBackingMap with null should throw NPE");
    }

    @Test
    void testNullMapRegistryListCausesNullPointerException() throws Exception {
        Field registryField = CaseInsensitiveMap.class.getDeclaredField("mapRegistry");
        registryField.setAccessible(true);
        @SuppressWarnings("unchecked")
        AtomicReference<List<Map.Entry<Class<?>, Function<Integer, ? extends Map<?, ?>>>>> original = (AtomicReference<List<Map.Entry<Class<?>, Function<Integer, ? extends Map<?, ?>>>>>) registryField.get(null);
        try {
            registryField.set(null, new AtomicReference<>(null));
            TestableCaseInsensitiveMap<String, String> map = new TestableCaseInsensitiveMap<>();
            HashMap<String, String> source = new HashMap<>();
            assertThrows(NullPointerException.class, () -> map.callDetermineBackingMap(source), "Null registry list should cause NPE during iteration");
        } finally {
            registryField.set(null, original);
        }
    }

    @Test
    void testNullEntryInRegistryCausesNullPointerException() {
        List<Map.Entry<Class<?>, Function<Integer, ? extends Map<?, ?>>>> registry = new ArrayList<>();
        registry.add(null);
        replaceRegistry(registry);
        TestableCaseInsensitiveMap<String, String> map = new TestableCaseInsensitiveMap<>();
        HashMap<String, String> source = new HashMap<>();
        assertThrows(NullPointerException.class, () -> map.callDetermineBackingMap(source), "Null entry in registry should cause NPE when accessed");
    }

    @Test
    void testNullEntryKeyCausesNullPointerException() {
        List<Map.Entry<Class<?>, Function<Integer, ? extends Map<?, ?>>>> registry = new ArrayList<>();
        registry.add(new SimpleEntry<>(null, (Function<Integer, Map<?, ?>>) size -> new HashMap<>()));
        replaceRegistry(registry);
        TestableCaseInsensitiveMap<String, String> map = new TestableCaseInsensitiveMap<>();
        HashMap<String, String> source = new HashMap<>();
        assertThrows(NullPointerException.class, () -> map.callDetermineBackingMap(source), "Null key in registry entry should cause NPE during isInstance check");
    }

    @Test
    void testNullFactoryValueCausesNullPointerException() {
        List<Map.Entry<Class<?>, Function<Integer, ? extends Map<?, ?>>>> registry = new ArrayList<>();
        registry.add(new SimpleEntry<>(HashMap.class, null));
        replaceRegistry(registry);
        TestableCaseInsensitiveMap<String, String> map = new TestableCaseInsensitiveMap<>();
        HashMap<String, String> source = new HashMap<>(Map.of("a", "1"));
        assertThrows(NullPointerException.class, () -> map.callDetermineBackingMap(source), "Null factory should cause NPE when apply is invoked");
    }

    @Test
    void testFactoryReturnsNullMapCausesNullPointerExceptionInCopy() {
        List<Map.Entry<Class<?>, Function<Integer, ? extends Map<?, ?>>>> registry = new ArrayList<>();
        registry.add(new SimpleEntry<>(HashMap.class, (Function<Integer, Map<?, ?>>) size -> null));
        replaceRegistry(registry);
        TestableCaseInsensitiveMap<String, Integer> map = new TestableCaseInsensitiveMap<>();
        HashMap<String, Integer> source = new HashMap<>(Map.of("a", 1));
        assertThrows(NullPointerException.class, () -> map.callDetermineBackingMap(source), "Factory returning null should cause NPE inside copy()");
    }

//     @Test
//     void testSourceSizeThrowsUnsupportedOperationException() {
//         TestableCaseInsensitiveMap<String, String> map = new TestableCaseInsensitiveMap<>();
//         UnsupportedSizeMap<String, String> source = new UnsupportedSizeMap<>();
//         assertThrows(UnsupportedOperationException.class, () -> map.callDetermineBackingMap(source), "Exception from source.size() should propagate");
//     }

//     @Override
//     public Set<Entry<K, V>> entrySet() {
//         return delegate.entrySet();
//     }

//     @Override
//     public V put(K key, V value) {
//         return delegate.put(key, value);
//     }

//     @Override
//     public V get(Object key) {
//         return delegate.get(key);
//     }
}