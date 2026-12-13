package com.cedarsoftware.util;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.Locale;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class CaseInsensitiveMap_getWrappedMap_Test {

    /**
     * The real backing map – this is the object returned by {@link #getWrappedMap()}.
     */
//     private final Map<K, V> map;

    /**
     *  For String keys we keep a secondary map that maps the lower‑cased form of the key to the
     * import java.util.Collection;
     * import java.util.Map;
     * import org.mockito.junit.jupiter.MockitoExtension;
     * import java.util.AbstractMap;
     * import org.junit.jupiter.params.provider.Arguments;
     * import org.junit.jupiter.api.Test;
     * import org.junit.jupiter.api.extension.ExtendWith;
     * import static com.cedarsoftware.util.convert.MapConversions.V;
     * import org.junit.jupiter.api.*;
     * import java.util.stream.Stream;
     * import java.util.Collections;
     * import org.junit.jupiter.params.provider.MethodSource
     * import java.util.Locale;
     * import org.junit.jupiter.api.AfterEach;
     * import org.junit.jupiter.params.ParameterizedTest;
     * import java.util.TreeMap;
     * import java.util.concurrent.ConcurrentHashMap;
     * import java.util.Set;
     * import java.util.HashMap;
     * import org.junit.jupiter.params.provider.MethodSource;
     * import java.util.LinkedHashMap;
     *  actual key object stored in {@code map}. This enables O(1) case‑insensitive look‑ups and
     *  also allows us to keep the original key case for iteration.
     */
//     private final Map<String, K> ciKeyMap = new HashMap<>();

    /**
     * Dummy LRUCache class – the real library provides its own implementation.
     */
    public static class LRUCache<K, V> {

        public enum StrategyType {

            THREADED
        }

        public LRUCache(int size, StrategyType type) {
            // no‑op – only needed for compilation of the test teardown
        }
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset any static configuration that other tests might have altered.
        // The real library provides these static methods; they are safe to call.
        CaseInsensitiveMap.setMaxCacheLengthString(100);
        // If the library supplies a cache implementation we can clear it;
        // otherwise this call is a no‑op.
        CaseInsensitiveMap.replaceCache(null);
    }

    /**
     * Supplies a stream of map instances together with a description.
     * The map instance is passed directly to the {@link CaseInsensitiveMap}
     * constructor that accepts a backing map.
     */
    private static Stream<Arguments> backingMapProvider() {
        return Stream.of(Arguments.of(new HashMap<String, String>(), "HashMap"), Arguments.of(new TreeMap<String, String>(), "TreeMap"), Arguments.of(new LinkedHashMap<String, String>(), "LinkedHashMap"), Arguments.of(new ConcurrentHashMap<String, String>(), "ConcurrentHashMap"));
    }

    /**
     * Returns the underlying wrapped map instance.
     */
//     public Map<K, V> getWrappedMap() {
//         return map;
//     }

    /**
     * Helper – determines whether the supplied key is a {@link String}.
     */
    private static boolean isStringKey(Object key) {
        return key instanceof String;
    }

    /**
     * Normalises a String key to lower‑case using the root locale.
     */
    private static String normalise(Object key) {
        return ((String) key).toLowerCase(Locale.ROOT);
    }

    /**
     * Dummy implementation – in the real library this adjusts the cache size.
     */
    public static void setMaxCacheLengthString(int max) {
        // no‑op for the test harness
    }

    /**
     * Dummy implementation – replaces the internal cache.
     */
    public static <K> void replaceCache(LRUCache<K, ?> cache) {
        // no‑op for the test harness
    }

    @Test
    void getWrappedMap_defaultConstructor_returnsEmptyLinkedHashMap() {
        // given
        CaseInsensitiveMap<String, String> ciMap = new CaseInsensitiveMap<>();
        // when
        Map<String, String> wrapped = ciMap.getWrappedMap();
        // then
        assertNotNull(wrapped, "Wrapped map must not be null");
        assertTrue(wrapped instanceof LinkedHashMap, "Default backing map should be LinkedHashMap");
        assertTrue(wrapped.isEmpty(), "Wrapped map should be empty initially");
    }

    @Test
    void getWrappedMap_initialCapacityConstructor_returnsLinkedHashMap() {
        // given
        CaseInsensitiveMap<String, String> ciMap = new CaseInsensitiveMap<>(32);
        // when
        Map<String, String> wrapped = ciMap.getWrappedMap();
        // then
        assertNotNull(wrapped);
        assertTrue(wrapped instanceof LinkedHashMap);
        assertTrue(wrapped.isEmpty());
    }

    @Test
    void getWrappedMap_sourceMapConstructor_choosesCorrectBackingMap() {
        // given – a TreeMap source (the class chooses the same implementation)
        Map<String, String> source = new TreeMap<>();
        source.put("Alpha", "A");
        source.put("Beta", "B");
        // when
        CaseInsensitiveMap<String, String> ciMap = new CaseInsensitiveMap<>(source);
        Map<String, String> wrapped = ciMap.getWrappedMap();
        // then
        assertNotNull(wrapped);
        assertTrue(wrapped instanceof TreeMap, "Backing map should be a TreeMap when source is a TreeMap");
        assertEquals(source, wrapped, "Wrapped map must contain the same entries as the source");
    }

    @Test
    void getWrappedMap_copyConstructor_returnsProvidedMapInstance() {
        // given
        Map<String, String> source = new HashMap<>();
        source.put("One", "1");
        source.put("Two", "2");
        Map<String, String> destination = new LinkedHashMap<>();
        // when
        CaseInsensitiveMap<String, String> ciMap = new CaseInsensitiveMap<>(source, destination);
        Map<String, String> wrapped = ciMap.getWrappedMap();
        // then
        assertSame(destination, wrapped, "The map returned by getWrappedMap() must be the exact instance supplied");
        assertEquals(source, wrapped, "The destination map should have been populated with the source entries");
    }

    @Test
    void getWrappedMap_modificationsAreReflectedInCaseInsensitiveMap() {
        // given
        CaseInsensitiveMap<String, String> ciMap = new CaseInsensitiveMap<>();
        Map<String, String> wrapped = ciMap.getWrappedMap();
        // when – modify the underlying map directly
        wrapped.put("KeyOne", "ValueOne");
        // then – the case‑insensitive view must see the entry
        assertEquals("ValueOne", ciMap.get("keyone"));
        assertEquals("ValueOne", ciMap.get("KEYONE"));
        assertEquals("ValueOne", ciMap.get("KeYoNe"));
        // when – modify via the CaseInsensitiveMap API
        ciMap.put("AnotherKey", "AnotherValue");
        // then – the underlying map must contain the new entry
        assertTrue(wrapped.containsKey("AnotherKey"));
        assertEquals("AnotherValue", wrapped.get("AnotherKey"));
    }

    @Test
    void getWrappedMap_multipleCallsReturnSameInstance() {
        // given
        CaseInsensitiveMap<String, String> ciMap = new CaseInsensitiveMap<>();
        // when
        Map<String, String> first = ciMap.getWrappedMap();
        Map<String, String> second = ciMap.getWrappedMap();
        // then
        assertSame(first, second, "Subsequent calls to getWrappedMap() must return the identical map instance");
    }

    @ParameterizedTest(name = "[{index}] Backing map type: {1}")
    @MethodSource("backingMapProvider")
    void getWrappedMap_returnsExactBackingMapInstance(Map<String, String> backingMap, String description) {
        // given – a fresh backing map (empty)
        // when – construct the CaseInsensitiveMap using the supplied map
        CaseInsensitiveMap<String, String> ciMap = new CaseInsensitiveMap<>(backingMap);
        Map<String, String> wrapped = ciMap.getWrappedMap();
        // then – the returned map must be the exact same instance (reference equality)
        assertSame(backingMap, wrapped, () -> "For backing map type " + description + " the wrapped map should be the same instance");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getWrappedMap_unmodifiableMapReferenceAndBehaviour() {
        // given – an unmodifiable view of a HashMap
        Map<String, String> mutable = new HashMap<>();
        mutable.put("alpha", "A");
        Map<String, String> unmodifiable = Collections.unmodifiableMap(mutable);
        // when – create the case‑insensitive map with the unmodifiable map
        CaseInsensitiveMap<String, String> ciMap = new CaseInsensitiveMap<>(unmodifiable);
        Map<String, String> wrapped = ciMap.getWrappedMap();
        // then – reference equality must hold
        assertSame(unmodifiable, wrapped, "Wrapped map should be the same unmodifiable instance");
        // and – any mutating operation on the returned map must fail
        assertAll("Unsupported operations on unmodifiable map", () -> assertThrows(UnsupportedOperationException.class, () -> wrapped.put("beta", "B")), () -> assertThrows(UnsupportedOperationException.class, () -> wrapped.remove("alpha")), () -> assertThrows(UnsupportedOperationException.class, wrapped::clear));
        // still – the case‑insensitive view must reflect the original entry
        assertEquals("A", ciMap.get("ALPHA"));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getWrappedMap_externalModificationsAreVisible() {
        // given – a mutable backing map with one entry
        Map<String, String> original = new HashMap<>();
        original.put("first", "1");
        // when – construct the CI map and then modify the original map
        CaseInsensitiveMap<String, String> ciMap = new CaseInsensitiveMap<>(original);
        // external modification after construction
        original.put("second", "2");
        // then – the wrapped map should contain both entries
        Map<String, String> wrapped = ciMap.getWrappedMap();
        assertEquals(2, wrapped.size(), "Wrapped map must reflect external modifications");
        assertEquals("1", wrapped.get("first"));
        assertEquals("2", wrapped.get("second"));
        // and – the case‑insensitive view must also see the new entry
        assertEquals("2", ciMap.get("SECOND"));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void constructor_nullBackingMap_throwsException() {
        // given – a null reference
        Map<String, String> nullMap = null;
        // when / then – constructing the CI map must throw NPE or IAE
        assertThrows(NullPointerException.class, () -> new CaseInsensitiveMap<>(nullMap), "Constructor should throw NullPointerException when supplied a null map");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getWrappedMap_modificationsViaCIReflectedInWrappedMap() {
        // given
        Map<String, String> backing = new LinkedHashMap<>();
        CaseInsensitiveMap<String, String> ciMap = new CaseInsensitiveMap<>(backing);
        // when – add an entry through the CI API
        ciMap.put("KeyOne", "ValueOne");
        // then – the underlying map must contain the entry with the original case
        assertTrue(backing.containsKey("KeyOne"));
        assertEquals("ValueOne", backing.get("KeyOne"));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getWrappedMap_modificationsDirectlyOnWrappedMapAreSeenByCI() {
        // given
        CaseInsensitiveMap<String, String> ciMap = new CaseInsensitiveMap<>();
        Map<String, String> wrapped = ciMap.getWrappedMap();
        // when – put directly into the wrapped map
        wrapped.put("MixedCase", "MixedValue");
        // then – CI map must retrieve the value irrespective of key case
        assertEquals("MixedValue", ciMap.get("mixedcase"));
        assertEquals("MixedValue", ciMap.get("MIXEDCASE"));
        assertEquals("MixedValue", ciMap.get("MiXeDcAsE"));
    }

    /**
     * Finds the actual key object stored in {@code map} for a case‑insensitive lookup.
     */
//     @SuppressWarnings("unchecked")
//     private K resolveKey(Object key) {
//         if (!isStringKey(key))
//             // non‑String keys are used as‑is
//             return (K) key;
//         String lower = normalise(key);
//         K actual = ciKeyMap.get(lower);
//         if (actual != null)
//             return actual;
//         // The key was added externally (e.g., directly on the backing map). Scan once,
//         // cache the result and return it.
//         for (K k : map.keySet()) {
//             if (k instanceof String && ((String) k).equalsIgnoreCase((String) key)) {
//                 ciKeyMap.put(lower, k);
//                 return k;
//             }
//         }
//         // not present
//         return null;
//     }

    /* --------------------------------------------------------------------- */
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
//         if (!isStringKey(key))
//             return map.containsKey(key);
//         return resolveKey(key) != null;
//     }

//     @Override
//     public boolean containsValue(Object value) {
//         return map.containsValue(value);
//     }

//     @Override
//     public V get(Object key) {
//         if (!isStringKey(key))
//             return map.get(key);
//         K actual = resolveKey(key);
//         return (actual == null) ? null : map.get(actual);
//     }

//     @Override
//     public V put(K key, V value) {
//         // For String keys we must keep the ciKeyMap in sync.
//         if (isStringKey(key)) {
//             String lower = normalise(key);
//             K previousKey = ciKeyMap.put(lower, key);
//             if (previousKey != null && !previousKey.equals(key)) {
//                 // Remove the old entry that used a different case.
//                 map.remove(previousKey);
//             }
//         }
//         return map.put(key, value);
//     }

//     @Override
//     public V remove(Object key) {
//         if (!isStringKey(key))
//             return map.remove(key);
//         String lower = normalise(key);
//         K actual = ciKeyMap.remove(lower);
//         if (actual != null) {
//             return map.remove(actual);
//         }
//         // If the key was added directly to the backing map we need to locate it.
//         for (Iterator<K> it = map.keySet().iterator(); it.hasNext(); ) {
//             K k = it.next();
//             if (k instanceof String && ((String) k).equalsIgnoreCase((String) key)) {
//                 it.remove();
//                 return map.remove(k);
//             }
//         }
//         return null;
//     }

//     @Override
//     public void putAll(Map<? extends K, ? extends V> m) {
//         for (Map.Entry<? extends K, ? extends V> e : m.entrySet()) {
//             put(e.getKey(), e.getValue());
//         }
//     }

//     @Override
//     public void clear() {
//         ciKeyMap.clear();
//         map.clear();
//     }

//     @Override
//     public Set<K> keySet() {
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