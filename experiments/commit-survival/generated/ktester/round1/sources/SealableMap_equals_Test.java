package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.function.Supplier;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class SealableMap_equals_Test {

    private SealableMap<String, Integer> map;

    private volatile boolean sealedState = false;

    private Supplier<Boolean> sealedSupplier = () -> sealedState;

    /**
     * Key whose {@code equals} always throws.
     */
    private static final class FaultyEqualsKey {

        @Override
        public boolean equals(Object o) {
            throw new RuntimeException("Faulty key equals invoked");
        }

        @Override
        public int hashCode() {
            return 0;
        }
    }

    /**
     * Value whose {@code equals} always throws.
     */
    private static final class FaultyEqualsValue {

        @Override
        public boolean equals(Object o) {
            throw new RuntimeException("Faulty value equals invoked");
        }

        @Override
        public int hashCode() {
            return 0;
        }
    }

    /**
     * Map implementation whose {@code equals} always throws IllegalStateException.
     */
    private static final class FaultyEqualsMap<K, V> implements Map<K, V> {

        private final Map<K, V> delegate = new HashMap<>();

        @Override
        public boolean equals(Object o) {
            throw new IllegalStateException("Underlying map equals is faulty");
        }

        // ----- delegate all other methods -----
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

        @Override
        public int hashCode() {
            return delegate.hashCode();
        }
    }

    /**
     * Map whose {@code entrySet().iterator()} throws RuntimeException.
     */
    private static final class CustomMapThrowingOnIteration<K, V> implements Map<K, V> {

        private final Map<K, V> delegate = new HashMap<>();

        @Override
        public Set<Entry<K, V>> entrySet() {
            return new AbstractSet<>() {

                @Override
                public Iterator<Entry<K, V>> iterator() {
                    throw new RuntimeException("Iterator failure");
                }

                @Override
                public int size() {
                    return delegate.size();
                }
            };
        }

        // ----- delegate remaining methods -----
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
        public boolean equals(Object o) {
            return delegate.equals(o);
        }

        @Override
        public int hashCode() {
            return delegate.hashCode();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Default map used by the original test suite – not reused for the
        // parameterised tests that need a different content.
        map = new SealableMap<>(sealedSupplier);
        map.put("one", 1);
        map.put("two", 2);
        map.put("three", 3);
        map.put(null, null);
    }

    /**
     * Replaces the private {@code map} field of a {@link SealableMap} with {@code newMap}.
     */
    private static <K, V> void setUnderlyingMap(SealableMap<K, V> sealable, Map<K, V> newMap) {
        try {
            Field f = SealableMap.class.getDeclaredField("map");
            f.setAccessible(true);
            f.set(sealable, newMap);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private static Stream<Arguments> emptyMapProvider() {
        return Stream.of(Arguments.of(new HashMap<>()), Arguments.of(new LinkedHashMap<>()), Arguments.of(new TreeMap<>()));
    }

    private static Stream<Arguments> sameEntriesDifferentImplProvider() {
        Map<String, Integer> linked = new LinkedHashMap<>() {

            {
                put("x", 10);
                put("y", 20);
            }
        };
        Map<String, Integer> concurrent = new ConcurrentHashMap<>() {

            {
                put("x", 10);
                put("y", 20);
            }
        };
        Map<String, Integer> tree = new TreeMap<>() {

            {
                put("x", 10);
                put("y", 20);
            }
        };
        return Stream.of(Arguments.of(linked), Arguments.of(concurrent), Arguments.of(tree));
    }

    @Test
    void equalsWithAnotherSealableMapHavingSameEntries() {
        SealableMap<String, Integer> other = new SealableMap<>(sealedSupplier);
        other.put("a", 1);
        other.put("b", 2);
        SealableMap<String, Integer> sm = new SealableMap<>(sealedSupplier);
        sm.put("a", 1);
        sm.put("b", 2);
        assertEquals(sm, other, "Two SealableMap instances with identical content should be equal");
        assertEquals(other, sm, "Equality must be symmetric");
    }

    @Test
    void equalsWithAnotherSealableMapHavingDifferentEntries() {
        SealableMap<String, Integer> other = new SealableMap<>(sealedSupplier);
        other.put("one", 1);
        other.put("two", 2);
        // different entry
        other.put("four", 4);
        assertNotEquals(map, other, "Maps with different content must not be equal");
    }

    @Test
    void equalsWithUnderlyingStandardMapHavingSameEntries() {
        Map<String, Integer> stdMap = new HashMap<>();
        stdMap.put("one", 1);
        stdMap.put("two", 2);
        stdMap.put("three", 3);
        stdMap.put(null, null);
        assertEquals(map, stdMap, "SealableMap should be equal to a standard Map with the same entries");
        assertEquals(stdMap, map, "Equality should be symmetric with a standard Map");
    }

    @Test
    void equalsWithDifferentObjectType() {
        Object notAMap = "I am not a map";
        assertNotEquals(map, notAMap, "SealableMap must not be equal to an object of a different type");
    }

    @Test
    void equalsWithNull() {
        assertNotEquals(map, null, "SealableMap must not be equal to null");
    }

    @Test
    void equalsIsReflexive() {
        SealableMap<String, Integer> sm = new SealableMap<>(sealedSupplier);
        sm.put("a", 1);
        assertEquals(sm, sm, "Equality must be reflexive");
    }

    @Test
    void equalsConsidersSealedStateIrrelevant() {
        // Change sealed state after creation; equality should still rely on underlying map content
        sealedState = true;
        SealableMap<String, Integer> other = new SealableMap<>(sealedSupplier);
        other.put("one", 1);
        other.put("two", 2);
        other.put("three", 3);
        other.put(null, null);
        // restore for further tests
        sealedState = false;
        assertEquals(map, other, "Sealed state should not affect equality");
    }

    /**
     * Retrieves the private {@code map} field from a {@link SealableMap}.
     */
    @SuppressWarnings("unchecked")
    private static <K, V> Map<K, V> getUnderlyingMap(SealableMap<K, V> sealable) {
        try {
            Field f = SealableMap.class.getDeclaredField("map");
            f.setAccessible(true);
            return (Map<K, V>) f.get(sealable);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    void equalsWithExactUnderlyingMapInstance() {
        // Build a SealableMap with known entries
        SealableMap<String, Integer> sm = new SealableMap<>(sealedSupplier);
        sm.put("a", 1);
        sm.put("b", 2);
        // Obtain the underlying map via reflection and compare directly
        Map<String, Integer> underlying = getUnderlyingMap(sm);
        assertTrue(sm.equals(underlying), "SealableMap should be equal to its exact underlying map instance");
    }

    @Test
    void equalsWithDifferentValues() {
        SealableMap<String, Integer> sm = new SealableMap<>(sealedSupplier);
        sm.put("a", 1);
        sm.put("b", 2);
        Map<String, Integer> other = new HashMap<>();
        other.put("a", 1);
        // different value
        other.put("b", 3);
        assertNotEquals(sm, other, "Mismatching value should make equals return false");
    }

    @Test
    void equalsWithNullArgument() {
        SealableMap<String, Integer> sm = new SealableMap<>(sealedSupplier);
        sm.put("a", 1);
        assertNotEquals(sm, null, "equals must return false when argument is null");
    }

    @Test
    void equalsWithIncompatibleType() {
        SealableMap<String, Integer> sm = new SealableMap<>(sealedSupplier);
        sm.put("a", 1);
        assertNotEquals(sm, "some unrelated String", "Incompatible type must yield false");
    }

    @Test
    void equalsWithUnmodifiableMapArgument() {
        SealableMap<String, Integer> sm = new SealableMap<>(sealedSupplier);
        sm.put("a", 1);
        sm.put("b", 2);
        Map<String, Integer> unmodifiable = Collections.unmodifiableMap(new HashMap<>() {

            {
                put("a", 1);
                put("b", 2);
            }
        });
        assertEquals(sm, unmodifiable, "SealableMap should be equal to an unmodifiable map with same entries");
    }

    @ParameterizedTest
    @MethodSource("emptyMapProvider")
    void equalsEmptySealableMapWithEmptyStandardMap(Map<String, Integer> other) {
        SealableMap<String, Integer> emptySealable = new SealableMap<>(sealedSupplier);
        assertEquals(emptySealable, other, "Two empty maps must be equal");
        assertEquals(other, emptySealable, "Symmetry for empty maps");
    }

    @Test
    void emptySealableMapNotEqualToNonEmptyMap() {
        SealableMap<String, Integer> emptySealable = new SealableMap<>(sealedSupplier);
        Map<String, Integer> nonEmpty = new HashMap<>();
        nonEmpty.put("only", 1);
        assertNotEquals(emptySealable, nonEmpty, "Empty SealableMap must not equal a non‑empty map");
    }

    @Test
    void equalsWithBothContainingNullKeyAndNullValue() {
        SealableMap<String, Integer> sm = new SealableMap<>(sealedSupplier);
        sm.put(null, null);
        Map<String, Integer> other = new HashMap<>();
        other.put(null, null);
        assertEquals(sm, other, "Both maps contain a single null→null entry – should be equal");
    }

    @Test
    void nullKeyMissingInArgument() {
        SealableMap<String, Integer> sm = new SealableMap<>(sealedSupplier);
        sm.put(null, null);
        Map<String, Integer> other = new HashMap<>();
        other.put("someKey", null);
        assertNotEquals(sm, other, "Argument map missing null key – equality must be false");
    }

    @Test
    void nullKeyWithDifferentValue() {
        SealableMap<String, Integer> sm = new SealableMap<>(sealedSupplier);
        sm.put(null, null);
        Map<String, Integer> other = new HashMap<>();
        // same null key, different value
        other.put(null, 42);
        assertNotEquals(sm, other, "Null key with differing value must cause inequality");
    }

    @ParameterizedTest
    @MethodSource("sameEntriesDifferentImplProvider")
    void equalsWithDifferentMapImplementations(Map<String, Integer> other) {
        SealableMap<String, Integer> sm = new SealableMap<>(sealedSupplier);
        sm.put("x", 10);
        sm.put("y", 20);
        assertEquals(sm, other, "Different Map implementations with same entries should be equal");
        assertEquals(other, sm, "Symmetry for different implementations");
    }

    @Test
    void equalsSupersetShouldBeFalse() {
        SealableMap<String, Integer> sm = new SealableMap<>(sealedSupplier);
        sm.put("a", 1);
        sm.put("b", 2);
        Map<String, Integer> superset = new HashMap<>() {

            {
                put("a", 1);
                put("b", 2);
                put("c", 3);
            }
        };
        assertNotEquals(sm, superset, "Superset map must not be equal to subset");
    }

    @Test
    void equalsSubsetShouldBeFalse() {
        SealableMap<String, Integer> sm = new SealableMap<>(sealedSupplier);
        sm.put("a", 1);
        sm.put("b", 2);
        sm.put("c", 3);
        Map<String, Integer> subset = new HashMap<>() {

            {
                put("a", 1);
            }
        };
        assertNotEquals(sm, subset, "Subset map must not be equal to superset");
    }

    @Test
    void equalsPropagatesExceptionFromFaultyKeyEquals() {
        // SealableMap containing a faulty key
        SealableMap<Object, Integer> sm = new SealableMap<>(sealedSupplier);
        sm.put(new FaultyEqualsKey(), 1);
        sm.put("normal", 2);
        // Argument map with a different key – triggers faulty key equals during comparison
        Map<Object, Integer> other = new HashMap<>();
        other.put("different", 1);
        other.put("normal", 2);
        RuntimeException ex = assertThrows(RuntimeException.class, () -> sm.equals(other), "RuntimeException from faulty key.equals should propagate");
        assertTrue(ex.getMessage().contains("Faulty key equals invoked"));
    }

    @Test
    void equalsPropagatesExceptionFromFaultyValueEquals() {
        SealableMap<String, Object> sm = new SealableMap<>(sealedSupplier);
        sm.put("key", new FaultyEqualsValue());
        Map<String, Object> other = new HashMap<>();
        // different value forces value.equals call
        other.put("key", "someOtherValue");
        RuntimeException ex = assertThrows(RuntimeException.class, () -> sm.equals(other), "RuntimeException from faulty value.equals should propagate");
        assertTrue(ex.getMessage().contains("Faulty value equals invoked"));
    }

    @Test
    void equalsPropagatesExceptionFromUnderlyingMapEquals() {
        SealableMap<String, Integer> sm = new SealableMap<>(sealedSupplier);
        // Replace internal map with a faulty one via reflection
        setUnderlyingMap(sm, new FaultyEqualsMap<>());
        Map<String, Integer> other = new HashMap<>();
        other.put("a", 1);
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> sm.equals(other), "IllegalStateException from underlying map.equals should propagate");
        assertTrue(ex.getMessage().contains("Underlying map equals is faulty"));
    }

    @Test
    void equalsPropagatesExceptionFromArgumentMapIteration() {
        SealableMap<String, Integer> sm = new SealableMap<>(sealedSupplier);
        sm.put("a", 1);
        Map<String, Integer> badMap = new CustomMapThrowingOnIteration<>();
        // populate so size() > 0, iterator will still throw
        badMap.put("a", 1);
        RuntimeException ex = assertThrows(RuntimeException.class, () -> sm.equals(badMap), "RuntimeException from argument map iterator should propagate");
        assertTrue(ex.getMessage().contains("Iterator failure"));
    }
}
