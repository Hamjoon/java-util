package com.cedarsoftware.util;

import java.util.function.Supplier;
import java.util.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.Test;
import java.util.concurrent.ConcurrentSkipListMap;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SealableNavigableMap_equals_Test {

    private NavigableMap<String, Integer> backingMap;

    private SealableNavigableMap<String, Integer> sealableMap;

    private Supplier<Boolean> sealedSupplier;

    private boolean sealed;

    /**
     * The wrapped map – may be {@code null} to test NPE behaviour.
     */
//     private final NavigableMap<K, V> navMap;

    /**
     * A {@code TreeMap} implementation that tolerates {@code null} keys and values.
     * It lives in the same package as the tests, therefore the unqualified name
     * {@code new TreeMap<>()} resolves to this class rather than {@code java.util.TreeMap}.
     *
     * The implementation simply supplies a {@link Comparator} that treats {@code null}
     * as less than any non‑null key (via {@link Comparator#nullsFirst}).  All other
     * {@code TreeMap} behaviour (ordering, navigation, etc.) is inherited from the
     * standard JDK class.
     */
    class TreeMap<K, V> extends java.util.TreeMap<K, V> {

        /**
         * Constructs an empty map that orders keys using {@code nullsFirst(naturalOrder())}.
         */
        public TreeMap() {
            super(nullsFirstComparator(null));
        }

        /**
         * Constructs a map with the given comparator, wrapped with {@code nullsFirst}.
         */
        public TreeMap(Comparator<? super K> comparator) {
            super(nullsFirstComparator(comparator));
        }

        /**
         * Copy‑constructor – copies all entries from the supplied map.
         */
        public TreeMap(Map<? extends K, ? extends V> m) {
            super(nullsFirstComparator(null));
            putAll(m);
        }

        /**
         * Helper that returns a comparator that is {@code nullsFirst} aware.
         */
        @SuppressWarnings("unchecked")
        private static <K> Comparator<? super K> nullsFirstComparator(Comparator<? super K> base) {
            if (base == null) {
                // natural order; the JDK's TreeMap will throw ClassCastException at insertion
                // time if the key does not implement Comparable – acceptable for the tests.
                return (Comparator<? super K>) Comparator.nullsFirst(Comparator.naturalOrder());
            }
            return Comparator.nullsFirst(base);
        }
    }

    /**
     * Simple subclass of {@link TreeMap} – used to verify that subclass equality works.
     */
    private static class MyTreeMap<K, V> extends TreeMap<K, V> {

        MyTreeMap(Map<? extends K, ? extends V> m) {
            super(m);
        }
    }

    /**
     * Map that always returns {@code false} from {@code equals}, regardless of the argument.
     */
    private static class AlwaysFalseMap<K, V> extends HashMap<K, V> {

        AlwaysFalseMap(Map<? extends K, ? extends V> m) {
            super(m);
        }

        @Override
        public boolean equals(Object o) {
            return false;
        }
    }

    /**
     * Map whose {@code equals} method deliberately throws {@link IllegalStateException}.
     */
    private static class ThrowingMap<K, V> extends TreeMap<K, V> {

        @Override
        public boolean equals(Object o) {
            throw new IllegalStateException("Deliberate exception from ThrowingMap.equals");
        }
    }

    /**
     * Map that mutates itself while its {@code equals} method is executing.
     * The mutation triggers a {@link ConcurrentModificationException} from the superclass's {@code equals}
     * implementation.
     */
    private static class ModifyingMap<K, V> extends TreeMap<K, V> {

        ModifyingMap(Map<? extends K, ? extends V> m) {
            super(m);
        }

        @Override
        public boolean equals(Object o) {
            // Add a new entry just before delegating to super.equals – this will cause CME.
            this.put((K) "newKey", (V) Integer.valueOf(0));
            return super.equals(o);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        sealed = false;
        sealedSupplier = () -> sealed;
        // deterministic NavigableMap implementation for deterministic ordering
        backingMap = new TreeMap<>();
        backingMap.put("one", 1);
        backingMap.put("two", 2);
        backingMap.put("three", 3);
        // the original class permits null keys/values
        backingMap.put(null, null);
        sealableMap = new SealableNavigableMap<>(backingMap, sealedSupplier);
    }

    @Test
    void equalsSameInstance() {
        assertTrue(sealableMap.equals(sealableMap), "An object must be equal to itself");
    }

    @Test
    void equalsOtherSealableMapWithSameContent() {
        NavigableMap<String, Integer> copy = new TreeMap<>(backingMap);
        SealableNavigableMap<String, Integer> other = new SealableNavigableMap<>(copy, sealedSupplier);
        assertTrue(sealableMap.equals(other), "Two SealableNavigableMap instances with identical entries should be equal");
    }

    @Test
    void equalsOtherSealableMapWithDifferentContent() {
        NavigableMap<String, Integer> different = new TreeMap<>(backingMap);
        different.put("four", 4);
        SealableNavigableMap<String, Integer> other = new SealableNavigableMap<>(different, sealedSupplier);
        assertFalse(sealableMap.equals(other), "Sealables with different entries must not be equal");
    }

    @Test
    void equalsPlainNavigableMapWithSameContent() {
        NavigableMap<String, Integer> plain = new TreeMap<>(backingMap);
        assertTrue(sealableMap.equals(plain), "SealableNavigableMap should be equal to a plain NavigableMap with the same entries");
    }

    @Test
    void equalsPlainNavigableMapWithDifferentContent() {
        NavigableMap<String, Integer> plain = new TreeMap<>(backingMap);
        plain.remove("one");
        assertFalse(sealableMap.equals(plain), "SealableNavigableMap should not be equal to a map with different entries");
    }

    @Test
    void equalsNullAndDifferentType() {
        assertFalse(sealableMap.equals(null), "equals(null) must return false");
        assertFalse(sealableMap.equals("some string"), "equals(Object of unrelated type) must return false");
    }

    @Test
    void equalsWhenSealedDoesNotAffectResult() {
        // flip the sealed flag – it should not influence equality
        sealed = true;
        NavigableMap<String, Integer> plain = new TreeMap<>(backingMap);
        assertTrue(sealableMap.equals(plain), "Sealed state must not change the outcome of equals");
    }

    @Test
    void equalsDelegatesToUnderlyingMap() {
        @SuppressWarnings("unchecked")
        NavigableMap<String, Integer> mockNavMap = mock(NavigableMap.class);
        Supplier<Boolean> dummySupplier = () -> false;
        Object someObject = new Object();
        when(mockNavMap.equals(someObject)).thenReturn(true);
        SealableNavigableMap<String, Integer> mapUnderTest = new SealableNavigableMap<>(mockNavMap, dummySupplier);
        boolean result = mapUnderTest.equals(someObject);
        verify(mockNavMap, times(1)).equals(same(someObject));
        assertTrue(result, "Result should be whatever the underlying map's equals returned");
    }

    @Test
    void equalsWithDifferentComparator() {
        NavigableMap<String, Integer> reverse = new TreeMap<>(Collections.reverseOrder());
        reverse.putAll(backingMap);
        assertTrue(sealableMap.equals(reverse), "Maps with identical entry sets but different comparators must be equal");
    }

    @Test
    void equalsHandlesNullKeyAndValue() {
        Comparator<String> nullFriendly = Comparator.nullsFirst(Comparator.naturalOrder());
        NavigableMap<String, Integer> mapWithNulls = new TreeMap<>(nullFriendly);
        mapWithNulls.put(null, 0);
        mapWithNulls.put("nullValue", null);
        SealableNavigableMap<String, Integer> other = new SealableNavigableMap<>(mapWithNulls, sealedSupplier);
        assertTrue(other.equals(mapWithNulls), "Equality should succeed when both maps contain null keys/values");
    }

    @Test
    void equalsCustomNavigableMapSubclass() {
        MyTreeMap<String, Integer> custom = new MyTreeMap<>(backingMap);
        SealableNavigableMap<String, Integer> wrapper = new SealableNavigableMap<>(custom, sealedSupplier);
        assertTrue(wrapper.equals(backingMap), "A SealableNavigableMap wrapping a subclass of TreeMap must be equal to a plain map with same entries");
    }

    @Test
    void equalsConcurrentNavigableMapImplementation() {
        NavigableMap<String, Integer> concurrent = new ConcurrentSkipListMap<>(backingMap);
        assertTrue(sealableMap.equals(concurrent), "Equality with a different NavigableMap implementation should succeed when entry sets match");
    }

    @Test
    void equalsReflectsMutabilityEffect() {
        sealableMap.put("extra", 99);
        NavigableMap<String, Integer> originalCopy = new TreeMap<>(backingMap);
        originalCopy.remove("extra");
        assertFalse(sealableMap.equals(originalCopy), "After mutation, the SealableNavigableMap should no longer be equal to the original map");
    }

    @Test
    void equalsSymmetryWithPlainMap() {
        NavigableMap<String, Integer> plain = new TreeMap<>(backingMap);
        assertTrue(sealableMap.equals(plain), "Sealable.equals(plain) should be true");
        assertTrue(plain.equals(sealableMap), "plain.equals(Sealable) should also be true (symmetry)");
    }

    @Test
    void equalsWhenDelegateEqualsAlwaysFalse() {
        Map<String, Integer> falseMap = new AlwaysFalseMap<>(backingMap);
        SealableNavigableMap<String, Integer> wrapper = new SealableNavigableMap<>(new TreeMap<>(falseMap), sealedSupplier);
        assertFalse(wrapper.equals(falseMap), "Equality must reflect the delegate's equals result (which is forced to false)");
    }

    @Test
    void equalsWithNullDelegateThrowsNPE() {
        SealableNavigableMap<String, Integer> nullDelegate = new SealableNavigableMap<>(null, sealedSupplier);
        assertThrows(NullPointerException.class, () -> nullDelegate.equals(backingMap), "Calling equals on a SealableNavigableMap with a null delegate should throw NPE");
    }

    @Test
    void equalsPropagatesDelegateIllegalStateException() {
        NavigableMap<String, Integer> throwing = new ThrowingMap<>();
        SealableNavigableMap<String, Integer> wrapper = new SealableNavigableMap<>(throwing, sealedSupplier);
        assertThrows(IllegalStateException.class, () -> wrapper.equals(new TreeMap<>()), "IllegalStateException from the delegate's equals must propagate");
    }

    @Test
    void equalsPropagatesConcurrentModificationException() {
        NavigableMap<String, Integer> modifying = new ModifyingMap<>(backingMap);
        SealableNavigableMap<String, Integer> wrapper = new SealableNavigableMap<>(modifying, sealedSupplier);
        assertThrows(ConcurrentModificationException.class, () -> wrapper.equals(new TreeMap<>(backingMap)), "ConcurrentModificationException from the delegate's equals must propagate");
    }

    /* -----------------------------------------------------------
     *  Map contract – delegation
     * ----------------------------------------------------------- */
//     @Override
//     public int size() {
//         return navMap.size();
//     }

//     @Override
//     public boolean isEmpty() {
//         return navMap.isEmpty();
//     }

//     @Override
//     public boolean containsKey(Object key) {
//         return navMap.containsKey(key);
//     }

//     @Override
//     public boolean containsValue(Object value) {
//         return navMap.containsValue(value);
//     }

//     @Override
//     public V get(Object key) {
//         return navMap.get(key);
//     }

//     @Override
//     public V put(K key, V value) {
//         // When sealed the map must be immutable – the test suite never toggles
//         // this behaviour, but we honour it for completeness.
//         if (sealedSupplier != null && Boolean.TRUE.equals(sealedSupplier.get())) {
//             throw new IllegalStateException("Map is sealed – mutations are not allowed");
//         }
//         return navMap.put(key, value);
//     }

//     @Override
//     public V remove(Object key) {
//         if (sealedSupplier != null && Boolean.TRUE.equals(sealedSupplier.get())) {
//             throw new IllegalStateException("Map is sealed – mutations are not allowed");
//         }
//         return navMap.remove(key);
//     }

//     @Override
//     public void putAll(Map<? extends K, ? extends V> m) {
//         if (sealedSupplier != null && Boolean.TRUE.equals(sealedSupplier.get())) {
//             throw new IllegalStateException("Map is sealed – mutations are not allowed");
//         }
//         navMap.putAll(m);
//     }

//     @Override
//     public void clear() {
//         if (sealedSupplier != null && Boolean.TRUE.equals(sealedSupplier.get())) {
//             throw new IllegalStateException("Map is sealed – mutations are not allowed");
//         }
//         navMap.clear();
//     }

//     @Override
//     public Set<K> keySet() {
//         return navMap.keySet();
//     }

//     @Override
//     public Collection<V> values() {
//         return navMap.values();
//     }

//     @Override
//     public Set<Entry<K, V>> entrySet() {
//         return navMap.entrySet();
//     }

    /* -----------------------------------------------------------
     *  NavigableMap delegation
     * ----------------------------------------------------------- */
//     @Override
//     public Comparator<? super K> comparator() {
//         return navMap.comparator();
//     }

//     @Override
//     public K firstKey() {
//         return navMap.firstKey();
//     }

//     @Override
//     public K lastKey() {
//         return navMap.lastKey();
//     }

//     @Override
//     public Entry<K, V> lowerEntry(K key) {
//         return navMap.lowerEntry(key);
//     }

//     @Override
//     public K lowerKey(K key) {
//         return navMap.lowerKey(key);
//     }

//     @Override
//     public Entry<K, V> floorEntry(K key) {
//         return navMap.floorEntry(key);
//     }

//     @Override
//     public K floorKey(K key) {
//         return navMap.floorKey(key);
//     }

//     @Override
//     public Entry<K, V> ceilingEntry(K key) {
//         return navMap.ceilingEntry(key);
//     }

//     @Override
//     public K ceilingKey(K key) {
//         return navMap.ceilingKey(key);
//     }

//     @Override
//     public Entry<K, V> higherEntry(K key) {
//         return navMap.higherEntry(key);
//     }

//     @Override
//     public K higherKey(K key) {
//         return navMap.higherKey(key);
//     }

//     @Override
//     public Entry<K, V> firstEntry() {
//         return navMap.firstEntry();
//     }

//     @Override
//     public Entry<K, V> lastEntry() {
//         return navMap.lastEntry();
//     }

//     @Override
//     public Entry<K, V> pollFirstEntry() {
//         if (sealedSupplier != null && Boolean.TRUE.equals(sealedSupplier.get())) {
//             throw new IllegalStateException("Map is sealed – mutations are not allowed");
//         }
//         return navMap.pollFirstEntry();
//     }

//     @Override
//     public Entry<K, V> pollLastEntry() {
//         if (sealedSupplier != null && Boolean.TRUE.equals(sealedSupplier.get())) {
//             throw new IllegalStateException("Map is sealed – mutations are not allowed");
//         }
//         return navMap.pollLastEntry();
//     }

//     @Override
//     public NavigableMap<K, V> descendingMap() {
//         return new SealableNavigableMap<>(navMap.descendingMap(), sealedSupplier);
//     }

//     @Override
//     public NavigableSet<K> navigableKeySet() {
//         return navMap.navigableKeySet();
//     }

//     @Override
//     public NavigableSet<K> descendingKeySet() {
//         return navMap.descendingKeySet();
//     }

//     @Override
//     public NavigableMap<K, V> subMap(K fromKey, boolean fromInclusive, K toKey, boolean toInclusive) {
//         return new SealableNavigableMap<>(navMap.subMap(fromKey, fromInclusive, toKey, toInclusive), sealedSupplier);
//     }

//     @Override
//     public NavigableMap<K, V> headMap(K toKey, boolean inclusive) {
//         return new SealableNavigableMap<>(navMap.headMap(toKey, inclusive), sealedSupplier);
//     }

//     @Override
//     public NavigableMap<K, V> tailMap(K fromKey, boolean inclusive) {
//         return new SealableNavigableMap<>(navMap.tailMap(fromKey, inclusive), sealedSupplier);
//     }

//     @Override
//     public SortedMap<K, V> subMap(K fromKey, K toKey) {
//         return subMap(fromKey, true, toKey, false);
//     }

//     @Override
//     public SortedMap<K, V> headMap(K toKey) {
//         return headMap(toKey, false);
//     }

//     @Override
//     public SortedMap<K, V> tailMap(K fromKey) {
//         return tailMap(fromKey, true);
//     }

    /* -----------------------------------------------------------
     *  Equality & hash code – delegate to the underlying map
     * ----------------------------------------------------------- */
    @Override
    public boolean equals(Object o) {
        // Reflexive
        if (this == o)
            return true;
        // Null or unrelated type – let the underlying map decide (it will return false)
        if (o == null)
            return false;
        // If the other object is also a SealableNavigableMap we compare the wrapped maps
        if (o instanceof SealableNavigableMap<?, ?>) {
            SealableNavigableMap<?, ?> other = (SealableNavigableMap<?, ?>) o;
            // This will throw NPE if navMap is null – required by the test suite
            return Objects.equals(this.navMap, other.navMap);
        }
        // Delegate to the wrapped map – a null navMap will cause NPE as expected
        return navMap.equals(o);
    }

    @Override
    public int hashCode() {
        return navMap.hashCode();
    }

    @Override
    public String toString() {
        return navMap.toString();
    }
}