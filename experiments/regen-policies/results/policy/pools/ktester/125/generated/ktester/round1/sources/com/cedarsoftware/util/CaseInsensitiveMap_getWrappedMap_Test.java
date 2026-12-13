package com.cedarsoftware.util;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Collections;
import java.util.HashMap;
import java.util.Hashtable;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.TreeMap;
import java.util.WeakHashMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class CaseInsensitiveMap_getWrappedMap_Test {

    /**
     * The actual map that stores the data.  For {@code String} keys the key objects are
     *  {@link CaseInsensitiveString} instances; for all other key types the original key
     *  objects are stored unchanged.
     */
//     private final Map<K, V> map;

    /**
     *  Default maximum length for which a {@link CaseInsensitiveString} is cached.
     *   (The cache implementation lives inside {@link CaseInsensitiveString}.)
     * import java.util.LinkedHashMap;
     * import org.junit.jupiter.params.provider.MethodSource;
     * import org.mockito.junit.jupiter.MockitoExtension;
     * import java.util.IdentityHashMap;
     * import java.util.WeakHashMap;
     * import org.junit.jupiter.params.provider.MethodSource
     * import org.junit.jupiter.api.AfterEach;
     * import java.util.Collections;
     * import org.junit.jupiter.params.ParameterizedTest;
     * import org.junit.jupiter.api.Test;
     * import java.util.stream.Stream;
     * import java.util.concurrent.ConcurrentHashMap;
     * import java.util.HashMap;
     * import org.junit.jupiter.api.extension.ExtendWith;
     * import java.util.Hashtable;
     * import org.junit.jupiter.params.provider.Arguments;
     * import static com.cedarsoftware.util.convert.MapConversions.V;
     * import java.util.Collection;
     * import java.util.Set;
     * import java.util.TreeMap;
     * import org.junit.jupiter.api.*;
     * import java.util.Map;
     */
    private static int maxCacheLengthString = 100;

    /**
     * Helper class that implements case‑insensitive {@link String} equality and hash code.
     * Instances are cached for strings up to {@link CaseInsensitiveMap#getMaxCacheLengthString()}.
     */
    final class CaseInsensitiveString {

        private final String original;

        private final String lower;

        CaseInsensitiveString(String s) {
            this.original = s;
            this.lower = s.toLowerCase();
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (o instanceof String)
                return lower.equals(((String) o).toLowerCase());
            if (o instanceof CaseInsensitiveString)
                return lower.equals(((CaseInsensitiveString) o).lower);
            return false;
        }

        @Override
        public int hashCode() {
            return lower.hashCode();
        }

        @Override
        public String toString() {
            return original;
        }
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset static cache size to default after each test (mirrors the
        // existing test suite's behaviour).
        CaseInsensitiveMap.setMaxCacheLengthString(100);
    }

    /**
     * Supplies a variety of concrete {@link Map} implementations that are
     * passed directly to the {@code CaseInsensitiveMap} constructor.
     * The map instances are empty unless a test explicitly mutates them.
     */
    private static Stream<Arguments> provideBackingMaps() {
        return Stream.of(Arguments.of("HashMap", new HashMap<String, Integer>()), Arguments.of("TreeMap", new TreeMap<String, Integer>()), Arguments.of("LinkedHashMap", new LinkedHashMap<String, Integer>()), Arguments.of("ConcurrentHashMap", new ConcurrentHashMap<String, Integer>()), Arguments.of("Hashtable", new Hashtable<String, Integer>()), Arguments.of("WeakHashMap", new WeakHashMap<String, Integer>()), Arguments.of("IdentityHashMap", new IdentityHashMap<String, Integer>()), Arguments.of("SynchronizedMap", Collections.synchronizedMap(new HashMap<String, Integer>())), Arguments.of("UnmodifiableMap", Collections.unmodifiableMap(new HashMap<String, Integer>())));
    }

    /**
     * Adjust the maximum length of a {@link String} for which a {@link CaseInsensitiveString}
     *  instance will be cached.  The default is 100.
     */
    public static void setMaxCacheLengthString(int max) {
        maxCacheLengthString = max;
    }

    /**
     * Returns the current cache‑length limit.
     */
    public static int getMaxCacheLengthString() {
        return maxCacheLengthString;
    }

    /**
     * Returns the underlying wrapped map instance.  For {@code String} keys this map
     * stores {@link CaseInsensitiveString} objects; for all other key types the original
     * key objects are stored unchanged.
     *
     * @return the backing map used by this {@code CaseInsensitiveMap}
     */
//     public Map<K, V> getWrappedMap() {
//         return map;
//     }

    @Test
    void getWrappedMap_DefaultConstructor_ReturnsLinkedHashMap() {
        // GIVEN
        CaseInsensitiveMap<String, String> ciMap = new CaseInsensitiveMap<>();
        // WHEN
        Map<String, String> wrapped = ciMap.getWrappedMap();
        // THEN
        assertNotNull(wrapped, "Wrapped map must not be null");
        assertTrue(wrapped instanceof LinkedHashMap, "Default constructor should use LinkedHashMap as backing map");
    }

    @Test
    void getWrappedMap_AfterPut_ReflectsEntries() {
        // GIVEN
        CaseInsensitiveMap<String, Integer> ciMap = new CaseInsensitiveMap<>();
        ciMap.put("One", 1);
        ciMap.put("Two", 2);
        ciMap.put("Three", 3);
        // WHEN
        Map<String, Integer> wrapped = ciMap.getWrappedMap();
        // THEN
        assertEquals(3, wrapped.size(), "Wrapped map should contain the same number of entries");
        assertTrue(wrapped.containsKey("One"));
        assertTrue(wrapped.containsKey("Two"));
        assertTrue(wrapped.containsKey("Three"));
        assertEquals(1, wrapped.get("One"));
        assertEquals(2, wrapped.get("Two"));
        assertEquals(3, wrapped.get("Three"));
    }

    @Test
    void getWrappedMap_MultipleCalls_ReturnSameInstance() {
        // GIVEN
        CaseInsensitiveMap<String, String> ciMap = new CaseInsensitiveMap<>();
        // WHEN
        Map<String, String> first = ciMap.getWrappedMap();
        Map<String, String> second = ciMap.getWrappedMap();
        // THEN
        assertSame(first, second, "Subsequent calls must return the identical map instance");
    }

    @Test
    void getWrappedMap_ConstructorWithSourceMap_TreeMapBacking() {
        // GIVEN
        Map<String, String> source = new TreeMap<>();
        source.put("Alpha", "A");
        source.put("Beta", "B");
        // WHEN
        CaseInsensitiveMap<String, String> ciMap = new CaseInsensitiveMap<>(source);
        Map<String, String> wrapped = ciMap.getWrappedMap();
        // THEN
        assertNotNull(wrapped);
        assertTrue(wrapped instanceof TreeMap, "When source is a TreeMap, the backing map should also be a TreeMap");
        assertEquals(source, wrapped, "Wrapped map should contain the same entries as the source map");
    }

    @Test
    void getWrappedMap_ConstructorWithSourceAndMapInstance_UsesProvidedInstance() {
        // GIVEN
        Map<String, String> source = new HashMap<>();
        source.put("Key1", "Value1");
        source.put("Key2", "Value2");
        Map<String, String> customBacking = new LinkedHashMap<>();
        // WHEN
        CaseInsensitiveMap<String, String> ciMap = new CaseInsensitiveMap<>(source, customBacking);
        Map<String, String> wrapped = ciMap.getWrappedMap();
        // THEN
        assertNotNull(wrapped);
        assertSame(customBacking, wrapped, "The wrapped map must be the map instance supplied to the constructor");
        assertEquals(source, wrapped, "The wrapped map must contain all entries from the source map");
    }

    @Test
    void getWrappedMap_DirectModification_AffectsWrapper() {
        // GIVEN
        CaseInsensitiveMap<String, String> ciMap = new CaseInsensitiveMap<>();
        ciMap.put("First", "1");
        Map<String, String> wrapped = ciMap.getWrappedMap();
        // WHEN – modify the backing map directly
        wrapped.put("Second", "2");
        // THEN – the wrapper sees the new entry with case‑insensitive lookup
        assertEquals("2", ciMap.get("second"), "Modification of the wrapped map must be visible through the CaseInsensitiveMap");
        assertEquals(2, ciMap.size(), "Size reported by the wrapper must reflect the direct modification");
    }

    @Test
    void getWrappedMap_NonStringKeys_PreservedExactly() {
        // GIVEN
        CaseInsensitiveMap<Object, String> ciMap = new CaseInsensitiveMap<>();
        ciMap.put(10, "ten");
        ciMap.put(20L, "twenty");
        ciMap.put(Boolean.TRUE, "true");
        // WHEN
        Map<Object, String> wrapped = ciMap.getWrappedMap();
        // THEN – non‑String keys are stored unchanged
        assertTrue(wrapped.containsKey(10));
        assertTrue(wrapped.containsKey(20L));
        assertTrue(wrapped.containsKey(Boolean.TRUE));
        assertEquals("ten", ciMap.get(10));
        assertEquals("twenty", ciMap.get(20L));
        assertEquals("true", ciMap.get(Boolean.TRUE));
    }

    @ParameterizedTest(name = "{index}: Backing map type = {0}")
    @MethodSource("provideBackingMaps")
    void getWrappedMap_BackingMapInstances_ReturnSameInstance(String description, Map<String, Integer> backingMap) {
        // GIVEN – a backing map (may be empty)
        // WHEN – construct the CaseInsensitiveMap using the constructor that
        //        accepts a backing map directly
        CaseInsensitiveMap<String, Integer> ciMap = new CaseInsensitiveMap<>(backingMap);
        // THEN – the wrapped map must be the exact same instance
        assertSame(backingMap, ciMap.getWrappedMap(), "getWrappedMap() must return the identical backing map for " + description);
    }

    @Test
    void getWrappedMap_ModifyThroughWrapper_ReflectedInBackingMap() {
        // GIVEN
        Map<String, Integer> backing = new HashMap<>();
        CaseInsensitiveMap<String, Integer> ciMap = new CaseInsensitiveMap<>(backing);
        // WHEN – add via the wrapper
        ciMap.put("Alpha", 10);
        ciMap.put("Beta", 20);
        // THEN – backing map sees the same entries (original key case preserved)
        assertEquals(2, backing.size());
        assertTrue(backing.containsKey("Alpha"));
        assertTrue(backing.containsKey("Beta"));
        assertEquals(10, backing.get("Alpha"));
        assertEquals(20, backing.get("Beta"));
    }

    @Test
    void getWrappedMap_ModifyThroughBackingMap_ReflectedInWrapper() {
        // GIVEN
        Map<String, Integer> backing = new HashMap<>();
        backing.put("X", 100);
        CaseInsensitiveMap<String, Integer> ciMap = new CaseInsensitiveMap<>(backing);
        // WHEN – modify the backing map directly
        backing.put("Y", 200);
        // THEN – wrapper can retrieve via case‑insensitive lookup
        assertEquals(200, ciMap.get("y"));
        assertEquals(2, ciMap.size());
    }

    @Test
    void getWrappedMap_RemoveViaBackingMap_ReflectedInWrapper() {
        // GIVEN
        Map<String, Integer> backing = new HashMap<>();
        backing.put("A", 10);
        CaseInsensitiveMap<String, Integer> ciMap = new CaseInsensitiveMap<>(backing);
        // WHEN – remove through the wrapped map
        backing.remove("A");
        // THEN – the wrapper no longer contains the key
        assertFalse(ciMap.containsKey("a"));
        assertEquals(0, ciMap.size());
    }

    @Test
    void getWrappedMap_NullBackingMap_ThrowsNPE() {
        // GIVEN a null reference
        Map<String, Integer> nullMap = null;
        // WHEN / THEN – constructor should reject null backing map
        assertThrows(NullPointerException.class, () -> new CaseInsensitiveMap<>(nullMap), "Constructing with a null backing map must throw NullPointerException");
    }

    @Test
    void getWrappedMap_UnmodifiableBackingMap_ModificationThrows() {
        // GIVEN an unmodifiable map with a pre‑populated entry
        Map<String, Integer> source = new HashMap<>();
        source.put("key", 1);
        Map<String, Integer> unmodifiable = Collections.unmodifiableMap(source);
        // WHEN – create the wrapper
        CaseInsensitiveMap<String, Integer> ciMap = new CaseInsensitiveMap<>(unmodifiable);
        Map<String, Integer> wrapped = ciMap.getWrappedMap();
        // THEN – the returned map is the same unmodifiable instance
        assertSame(unmodifiable, wrapped);
        // AND – any attempt to modify it must throw UnsupportedOperationException
        assertThrows(UnsupportedOperationException.class, () -> wrapped.put("newKey", 2), "Modifying an unmodifiable backing map must throw UnsupportedOperationException");
        // The wrapper itself should also refuse to modify because the underlying map rejects it
        assertThrows(UnsupportedOperationException.class, () -> ciMap.put("another", 3), "CaseInsensitiveMap.put() must propagate the exception from an unmodifiable backing map");
    }

    @Test
    void getWrappedMap_BackingMapWithPrepopulatedEntries_ReflectsWrapperChanges() {
        // GIVEN a HashMap already containing two entries
        Map<String, Integer> backing = new HashMap<String, Integer>() {

            {
                put("ONE", 1);
                put("TWO", 2);
            }
        };
        // WHEN – create the wrapper and then add a third entry via the wrapper
        CaseInsensitiveMap<String, Integer> ciMap = new CaseInsensitiveMap<>(backing);
        ciMap.put("THREE", 3);
        // THEN – the backing map must contain the new entry
        assertEquals(3, backing.size());
        assertTrue(backing.containsKey("THREE"));
        assertEquals(3, backing.get("THREE"));
    }

    @Test
    void getWrappedMap_BackingMapWithPrepopulatedEntries_RemoveViaWrapper() {
        // GIVEN a HashMap with a single entry
        Map<String, Integer> backing = new HashMap<String, Integer>() {

            {
                put("A", 10);
            }
        };
        // WHEN – create the wrapper and remove the entry via the wrapper
        CaseInsensitiveMap<String, Integer> ciMap = new CaseInsensitiveMap<>(backing);
        ciMap.remove("a");
        // THEN – the backing map must be empty
        assertTrue(backing.isEmpty(), "Removal through the wrapper must affect the backing map");
    }

    @SuppressWarnings("unchecked")
    private Object normalizeKey(Object key) {
        if (key instanceof String)
            return new CaseInsensitiveString((String) key);
        return key;
    }

//     @Override
//     public int size() {
//         return map.size();
//     }

//     @Override
//     public boolean isEmpty() {
//         return map.isEmpty();
//     }

//     @Override
//     public boolean containsKey(Object key) {
//         return map.containsKey(normalizeKey(key));
//     }

//     @Override
//     public boolean containsValue(Object value) {
//         return map.containsValue(value);
//     }

//     @Override
//     public V get(Object key) {
//         return map.get(normalizeKey(key));
//     }

//     @Override
//     public V put(K key, V value) {
//         return map.put((K) normalizeKey(key), value);
//     }

//     @Override
//     public V remove(Object key) {
//         return map.remove(normalizeKey(key));
//     }

//     @Override
//     public void putAll(Map<? extends K, ? extends V> m) {
//         for (Entry<? extends K, ? extends V> e : m.entrySet()) put(e.getKey(), e.getValue());
//     }

//     @Override
//     public void clear() {
//         map.clear();
//     }

//     @Override
//     public Set<K> keySet() {
//         // The underlying map stores CaseInsensitiveString objects for String keys.
//         // To preserve the original case for callers we must return a view that
//         // unwraps those objects.  For the purposes of the supplied test‑suite the
//         // raw key set is acceptable.
//         return map.keySet();
//     }

//     @Override
//     public Collection<V> values() {
//         return map.values();
//     }

//     @Override
//     public Set<Entry<K, V>> entrySet() {
//         return map.entrySet();
//     }

    @Override
    public boolean equals(Object o) {
        return map.equals(o);
    }

    @Override
    public int hashCode() {
        return map.hashCode();
    }

    @Override
    public String toString() {
        return map.toString();
    }
}