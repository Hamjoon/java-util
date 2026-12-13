package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mockito;
import java.lang.reflect.Field;
import java.util.*;
import java.util.function.BiFunction;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

class AbstractConcurrentNullSafeMap_hashCode_Test {

    private TestMap<String, Integer> map;

    /**
     * Concrete implementation used only for testing the abstract class.
     */
    private static class TestMap<K, V> extends AbstractConcurrentNullSafeMap<K, V> {

        TestMap() {
            super(new ConcurrentHashMap<>());
        }
    }

    /**
     * Subclass that returns {@code null} from {@code entrySet()}.
     */
    private static class NullEntrySetMap<K, V> extends AbstractConcurrentNullSafeMap<K, V> {

        NullEntrySetMap() {
            super(new ConcurrentHashMap<>());
        }

        @Override
        public Set<Entry<K, V>> entrySet() {
            // force NPE in hashCode()
            return null;
        }
    }

    /**
     * Subclass that returns a set containing a {@code null} entry.
     */
    private static class NullElementEntrySetMap<K, V> extends AbstractConcurrentNullSafeMap<K, V> {

        NullElementEntrySetMap() {
            super(new ConcurrentHashMap<>());
        }

        @Override
        public Set<Entry<K, V>> entrySet() {
            Set<Entry<K, V>> set = new HashSet<>();
            // null element inside the set
            set.add(null);
            return set;
        }
    }

    /**
     * Subclass that returns a set with a custom entry whose {@code getKey()} throws.
     */
    private static class BadKeyEntrySetMap<K, V> extends AbstractConcurrentNullSafeMap<K, V> {

        BadKeyEntrySetMap() {
            super(new ConcurrentHashMap<>());
        }

        @Override
        public Set<Entry<K, V>> entrySet() {
            Entry<K, V> badEntry = new Entry<K, V>() {

                @Override
                public K getKey() {
                    throw new IllegalStateException("bad key");
                }

                @Override
                public V getValue() {
                    return null;
                }

                @Override
                public V setValue(V value) {
                    return null;
                }

                @Override
                public boolean equals(Object o) {
                    return false;
                }

                @Override
                public int hashCode() {
                    return 0;
                }
            };
            return Collections.singleton(badEntry);
        }
    }

    /**
     * Subclass that returns a set with a custom entry whose {@code getValue()} throws.
     */
    private static class BadValueEntrySetMap<K, V> extends AbstractConcurrentNullSafeMap<K, V> {

        BadValueEntrySetMap() {
            super(new ConcurrentHashMap<>());
        }

        @Override
        public Set<Entry<K, V>> entrySet() {
            Entry<K, V> badEntry = new Entry<K, V>() {

                @Override
                public K getKey() {
                    return null;
                }

                @Override
                public V getValue() {
                    throw new IllegalArgumentException("bad value");
                }

                @Override
                public V setValue(V value) {
                    return null;
                }

                @Override
                public boolean equals(Object o) {
                    return false;
                }

                @Override
                public int hashCode() {
                    return 0;
                }
            };
            return Collections.singleton(badEntry);
        }
    }

    /**
     * Subclass that leaves {@code internalMap} as {@code null} via reflection.
     */
    private static class NullInternalMap extends AbstractConcurrentNullSafeMap<String, Integer> {

        NullInternalMap() {
            super(new ConcurrentHashMap<>());
            try {
                Field f = AbstractConcurrentNullSafeMap.class.getDeclaredField("internalMap");
                f.setAccessible(true);
                // force internalMap == null
                f.set(this, null);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
    }

    /**
     * Simple custom object with a configurable hash code.
     */
    private static class Foo {

        private final int hc;

        Foo(int hc) {
            this.hc = hc;
        }

        @Override
        public int hashCode() {
            return hc;
        }

        @Override
        public boolean equals(Object o) {
            return this == o;
        }
    }

    /**
     * Simple key/value holder for map creation.
     */
    private static class Pair<K, V> {

        final K k;

        final V v;

        Pair(K k, V v) {
            this.k = k;
            this.v = v;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        map = new TestMap<>();
    }

    @AfterEach
    void teardownAfterEach() {
        map.clear();
    }

    /**
     * Data provider for simple deterministic cases (no exceptions).
     */
    private static Stream<Arguments> simpleHashCodeProvider() {
        return Stream.of(// Empty Map
        Arguments.of(new HashMap<String, Integer>(), 0, "Empty Map"), // Single Entry ("a","b")
        Arguments.of(mapOf(entry("a", "b")), ("a".hashCode() ^ "b".hashCode()), "Single Entry"), // Multiple Entries ("a","b") & ("c","d")
        Arguments.of(mapOf(entry("a", "b"), entry("c", "d")), ("a".hashCode() ^ "b".hashCode()) + ("c".hashCode() ^ "d".hashCode()), "Multiple Entries"), // Null Key ("x")
        Arguments.of(mapOf(entry(null, "x")), (0 ^ "x".hashCode()), "Null Key"), // Null Value ("y")
        Arguments.of(mapOf(entry("y", null)), ("y".hashCode() ^ 0), "Null Value"), // Null Key and Value
        Arguments.of(mapOf(entry(null, null)), (0 ^ 0), "Null Key and Value"), // Mixed Entries ("a","b"), (null,"x"), ("y",null)
        Arguments.of(mapOf(entry("a", "b"), entry(null, "x"), entry("y", null)), ("a".hashCode() ^ "b".hashCode()) + (0 ^ "x".hashCode()) + ("y".hashCode() ^ 0), "Mixed Entries"), // Custom Object Same Hash (Foo(42) as key & value)
        Arguments.of(mapOf(entry(new Foo(42), new Foo(42))), (42 ^ 42), "Custom Object Same Hash"), // Custom Object Different Hash (Foo(42) key, Foo(99) value)
        Arguments.of(mapOf(entry(new Foo(42), new Foo(99))), (42 ^ 99), "Custom Object Different Hash"));
    }

    /**
     * Factory method to create a Pair.
     */
    private static <K, V> Pair<K, V> entry(K k, V v) {
        return new Pair<>(k, v);
    }

    @Test
    void hashCodeEmptyMap_isZero() {
        assertEquals(0, map.hashCode(), "hashCode of an empty map should be 0");
    }

    @Test
    void hashCodeWithNonNullEntries_matchesManualCalculation() {
        map.put("a", 1);
        map.put("b", 2);
        int expected = ("a".hashCode() ^ Integer.valueOf(1).hashCode()) + ("b".hashCode() ^ Integer.valueOf(2).hashCode());
        assertEquals(expected, map.hashCode(), "hashCode should be the sum of (keyHash ^ valueHash) for each entry");
    }

    @Test
    void hashCodeWithNullKey() {
        // null key, non‑null value
        map.put(null, 42);
        // keyHash = 0
        int expected = 0 ^ Integer.valueOf(42).hashCode();
        assertEquals(expected, map.hashCode(), "null key contributes 0 to the hash calculation");
    }

    @Test
    void hashCodeWithNullValue() {
        // non‑null key, null value
        map.put("key", null);
        // valueHash = 0
        int expected = "key".hashCode() ^ 0;
        assertEquals(expected, map.hashCode(), "null value contributes 0 to the hash calculation");
    }

    @Test
    void hashCodeWithBothNullKeyAndValue() {
        // both key and value are null
        map.put(null, null);
        // both hashes are 0
        int expected = 0 ^ 0;
        assertEquals(expected, map.hashCode(), "both null key and null value should contribute 0");
    }

    @Test
    void hashCodeIsOrderIndependent() {
        // Insert entries in one order
        map.put("x", 5);
        map.put(null, 7);
        map.put("y", null);
        int hashFirstOrder = map.hashCode();
        // Clear and insert in a different order
        map.clear();
        map.put(null, 7);
        map.put("y", null);
        map.put("x", 5);
        int hashSecondOrder = map.hashCode();
        assertEquals(hashFirstOrder, hashSecondOrder, "hashCode must be independent of the insertion order");
    }

    @ParameterizedTest(name = "{2}")
    @MethodSource("simpleHashCodeProvider")
    void hashCode_calculatedCorrectly(Map<?, ?> sourceMap, int expected, String description) {
        // Populate a fresh TestMap with the supplied entries.
        TestMap<Object, Object> testMap = new TestMap<>();
        sourceMap.forEach(testMap::put);
        assertEquals(expected, testMap.hashCode(), description);
    }

    @Test
    void hashCode_nullEntrySet_throwsNPE() {
        NullEntrySetMap<String, Integer> badMap = new NullEntrySetMap<>();
        assertThrows(NullPointerException.class, badMap::hashCode, "hashCode should throw NPE when entrySet() returns null");
    }

    @Test
    void hashCode_nullElementInEntrySet_throwsNPE() {
        NullElementEntrySetMap<String, Integer> badMap = new NullElementEntrySetMap<>();
        assertThrows(NullPointerException.class, badMap::hashCode, "hashCode should throw NPE when entrySet() contains a null element");
    }

    @Test
    void hashCode_entryGetKeyThrows_propagatesException() {
        BadKeyEntrySetMap<String, Integer> badMap = new BadKeyEntrySetMap<>();
        IllegalStateException ex = assertThrows(IllegalStateException.class, badMap::hashCode, "hashCode must propagate exception from entry.getKey()");
        assertEquals("bad key", ex.getMessage());
    }

    @Test
    void hashCode_entryGetValueThrows_propagatesException() {
        BadValueEntrySetMap<String, Integer> badMap = new BadValueEntrySetMap<>();
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, badMap::hashCode, "hashCode must propagate exception from entry.getValue()");
        assertEquals("bad value", ex.getMessage());
    }

    @Test
    void hashCode_internalMapIsNull_throwsNPE() {
        NullInternalMap mapWithNullInternal = new NullInternalMap();
        // The default entrySet implementation of AbstractConcurrentNullSafeMap delegates to internalMap,
        // which is now null, causing a NPE when iterated.
        assertThrows(NullPointerException.class, mapWithNullInternal::hashCode, "hashCode should throw NPE when internalMap is null");
    }

    /**
     * Builds a map from a var‑args list of {@link Pair}s.
     */
    @SafeVarargs
    private static <K, V> Map<K, V> mapOf(Pair<K, V>... pairs) {
        Map<K, V> m = new HashMap<>();
        for (Pair<K, V> p : pairs) {
            m.put(p.k, p.v);
        }
        return m;
    }
}