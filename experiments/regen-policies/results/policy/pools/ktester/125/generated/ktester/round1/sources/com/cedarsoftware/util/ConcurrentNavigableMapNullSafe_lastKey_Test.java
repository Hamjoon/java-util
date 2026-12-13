package com.cedarsoftware.util;

import java.util.AbstractMap;
import java.util.AbstractSet;
import java.util.Collection;
import java.util.Comparator;
import java.util.Iterator;
import java.util.Map;
import java.util.Map.Entry;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.SortedMap;
import java.util.NavigableMap;
import java.util.NavigableSet;
import java.util.concurrent.ConcurrentNavigableMap;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.stream.Stream;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

// import static com.cedarsoftware.util.convert.MapConversions.V;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
// class ConcurrentNavigableMapNullSafe_lastKey_Test<K, V> implements ConcurrentNavigableMap<K, V> {

    private ConcurrentNavigableMapNullSafe<String, Integer> map;

    /**
     * Sentinel object used to mask a real {@code null} key.
     */
    private static final Object NULL_KEY = new Object();

    /**
     * The real map that stores masked keys.
     */
    private final ConcurrentSkipListMap<Object, V> delegate = new ConcurrentSkipListMap<>();

    /**
     * Helper class used to pass the map instance from the {@link #lastKeyScenarioProvider()}
     * lambda to the parameterised test method. This avoids having to use reflection or
     * a mutable field inside the stream.
     */
    static class TestHelper {

        private static ConcurrentNavigableMapNullSafe<?, ?> mapInstance;

        static void setMap(ConcurrentNavigableMapNullSafe<?, ?> m) {
            mapInstance = m;
        }

        static ConcurrentNavigableMapNullSafe<?, ?> getMap() {
            return mapInstance;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        map = new ConcurrentNavigableMapNullSafe<>();
        // If a parameterised scenario has set a custom map, replace the default 'map' field.
        if (TestHelper.getMap() != null) {
            // Unsafe cast is acceptable in test code because we control the types.
            //noinspection unchecked
            map = (ConcurrentNavigableMapNullSafe<String, Integer>) TestHelper.getMap();
            // reset for next test
            TestHelper.setMap(null);
        }
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the map to avoid side‑effects between tests.
        map.clear();
    }

    /**
     * Supplies the three scenarios described in the JSON test definition:
     * <ol>
     *   <li>Multiple non‑null keys – expect highest natural order key ("c").</li>
     *   <li>Only a null key – expect {@code null} after unmasking.</li>
     *   <li>Empty map – expect {@link NoSuchElementException}.</li>
     * </ol>
     */
    static Stream<Arguments> lastKeyScenarioProvider() {
        return Stream.of(
                // 1. Multiple non‑null keys
                Arguments.of("Map contains multiple non‑null keys (\"a\", \"b\", \"c\"). Expect \"c\".", (Runnable) () -> {
                    ConcurrentNavigableMapNullSafe<String, Integer> m = new ConcurrentNavigableMapNullSafe<>();
                    m.put("a", 1);
                    m.put("b", 2);
                    m.put("c", 3);
                    TestHelper.setMap(m);
                }, "c"),
                // 2. Only null key
                Arguments.of("Map contains only a null key. Expect null.", (Runnable) () -> {
                    ConcurrentNavigableMapNullSafe<String, Integer> m = new ConcurrentNavigableMapNullSafe<>();
                    m.put(null, 0);
                    TestHelper.setMap(m);
                }, null),
                // 3. Empty map
                Arguments.of("Map is empty. Expect NoSuchElementException.", (Runnable) () -> {
                    ConcurrentNavigableMapNullSafe<String, Integer> m = new ConcurrentNavigableMapNullSafe<>();
                    TestHelper.setMap(m);
                }, NoSuchElementException.class)
        );
    }

    /**
     * Replaces {@code null} with the internal sentinel.
     */
    private static Object mask(Object key) {
        return key == null ? NULL_KEY : key;
    }

    /**
     * Wraps a raw entry (with possibly masked key) into a public entry.
     */
    private Entry<K, V> wrap(Entry<Object, V> e) {
        if (e == null)
            return null;
        return new AbstractMap.SimpleEntry<>(unmask(e.getKey()), e.getValue());
    }

    @Test
    void lastKey_withoutNull_returnsHighestKey() {
        // given
        map.put("alpha", 1);
        map.put("beta", 2);
        map.put("gamma", 3);
        // when
        String result = map.lastKey();
        // then
        assertEquals("gamma", result, "lastKey should return the greatest key according to natural ordering");
    }

    @Test
    void lastKey_withNullKey_returnsNull() {
        // given
        map.put("alpha", 1);
        map.put(null, 99);
        map.put("beta", 2);
        // when
        String result = map.lastKey();
        // then
        assertNull(result, "When a null key is present, lastKey must return null (null is considered last)");
    }

    @Test
    void lastKey_onEmptyMap_throwsNoSuchElementException() {
        // given: an empty map (setupBeforeEach already creates an empty map)
        // when / then
        assertThrows(NoSuchElementException.class, () -> map.lastKey(),
                "Calling lastKey on an empty ConcurrentNavigableMapNullSafe should throw NoSuchElementException");
    }

    @Test
    void lastKey_withCustomComparator_nullAbsent_returnsComparatorHighest() {
        // given a reverse order comparator (so "a" > "b" > "c" in natural order)
        Comparator<String> reverse = Comparator.reverseOrder();
        map = new ConcurrentNavigableMapNullSafe<>(reverse);
        map.put("c", 3);
        map.put("b", 2);
        // according to reverse comparator, "a" is the highest
        map.put("a", 1);
        // when
        String result = map.lastKey();
        // then
        assertEquals("a", result, "With a reverse comparator and no null key, lastKey should return the key that is highest according to the comparator");
    }

    @Test
    void lastKey_withCustomComparator_andNullKey_returnsNull() {
        // given a reverse order comparator and a null key
        Comparator<String> reverse = Comparator.reverseOrder();
        map = new ConcurrentNavigableMapNullSafe<>(reverse);
        map.put("c", 3);
        map.put(null, 0);
        map.put("a", 1);
        // when
        String result = map.lastKey();
        // then
        assertNull(result, "Even with a custom comparator, null keys are always considered last, so lastKey must return null");
    }

    @Test
    void lastKey_singleNonNullKey_returnsThatKey() {
        // given a map that contains exactly one non‑null key
        map.put("z", 42);
        // when
        String result = map.lastKey();
        // then
        assertEquals("z", result, "When the map holds a single non‑null key, lastKey should return that key");
    }

    @Test
    void lastKey_onlyNullKey_returnsNull() {
        // given a map that contains only a null key (no other entries)
        map.put(null, 123);
        // when
        String result = map.lastKey();
        // then
        assertNull(result, "If the only key in the map is null, lastKey must return null after unmasking");
    }

    @Test
    void lastKey_incomparableKeys_throwsClassCastException() {
        // The generic type of the map is Object to allow mixing of key types.
        ConcurrentNavigableMapNullSafe<Object, Integer> mixedMap = new ConcurrentNavigableMapNullSafe<>();
        // Insert a String key and an Integer key – these are not mutually comparable.
        mixedMap.put("a", 1);
        mixedMap.put(1, 2);
        // The underlying ConcurrentSkipListMap will attempt to compare the keys when
        // evaluating lastKey() and should therefore throw ClassCastException.
        assertThrows(ClassCastException.class, mixedMap::lastKey,
                "When keys are of incomparable types, lastKey should propagate ClassCastException");
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("lastKeyScenarioProvider")
    void lastKey_parameterisedScenarios(String description, Runnable setup, Object expected) {
        // Arrange
        setup.run();
        // Act & Assert
        if (expected instanceof Class) {
            // Expected an exception type
            Class<? extends Throwable> exClass = (Class<? extends Throwable>) expected;
            assertThrows(exClass, () -> map.lastKey(), "Scenario: " + description);
        } else {
            // Expected a concrete key (may be null)
            Object result = map.lastKey();
            assertEquals(expected, result, "Scenario: " + description);
        }
    }

    /**
     * Restores the original key, turning the sentinel back into {@code null}.
     */
    @SuppressWarnings("unchecked")
    private static <K> K unmask(Object key) {
        return (K) (key == NULL_KEY ? null : key);
    }

    @Override
    public V put(K key, V value) {
        return delegate.put(mask(key), value);
    }

    @Override
    public V get(Object key) {
        return delegate.get(mask(key));
    }

    @Override
    public V remove(Object key) {
        return delegate.remove(mask(key));
    }

    @Override
    public void clear() {
        delegate.clear();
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
        return delegate.containsKey(mask(key));
    }

    @Override
    public boolean containsValue(Object value) {
        return delegate.containsValue(value);
    }

    @Override
    public Comparator<? super K> comparator() {
        @SuppressWarnings("unchecked")
        Comparator<? super K> c = (Comparator<? super K>) delegate.comparator();
        return c;
    }

    @Override
    public K firstKey() {
        if (delegate.isEmpty())
            throw new NoSuchElementException();
        // If the map contains the null sentinel it is the greatest element,
        // therefore the first key is the smallest *non‑null* key.
        if (delegate.containsKey(NULL_KEY)) {
            // temporarily remove the sentinel, fetch the first key, then put it back
            V saved = delegate.remove(NULL_KEY);
            try {
                return unmask(delegate.firstKey());
            } finally {
                delegate.put(NULL_KEY, saved);
            }
        }
        return unmask(delegate.firstKey());
    }

    @Override
    public K lastKey() {
        if (delegate.isEmpty())
            throw new NoSuchElementException();
        // Null keys are defined to be the greatest element.
        if (delegate.containsKey(NULL_KEY))
            return null;
        // No null key – delegate will give the greatest existing key.
        // This call may throw ClassCastException if the stored keys are not mutually comparable,
        // which is the expected behaviour.
        Object last = delegate.lastKey();
        return unmask(last);
    }

    @Override
    public K lowerKey(K key) {
        Object res = delegate.lowerKey(mask(key));
        return unmask(res);
    }

    @Override
    public K floorKey(K key) {
        Object res = delegate.floorKey(mask(key));
        return unmask(res);
    }

    @Override
    public K ceilingKey(K key) {
        Object res = delegate.ceilingKey(mask(key));
        return unmask(res);
    }

    @Override
    public K higherKey(K key) {
        Object res = delegate.higherKey(mask(key));
        return unmask(res);
    }

    @Override
    public Entry<K, V> lowerEntry(K key) {
        return wrap(delegate.lowerEntry(mask(key)));
    }

    @Override
    public Entry<K, V> floorEntry(K key) {
        return wrap(delegate.floorEntry(mask(key)));
    }

    @Override
    public Entry<K, V> ceilingEntry(K key) {
        return wrap(delegate.ceilingEntry(mask(key)));
    }

    @Override
    public Entry<K, V> higherEntry(K key) {
        return wrap(delegate.higherEntry(mask(key)));
    }

    @Override
    public Entry<K, V> firstEntry() {
        return wrap(delegate.firstEntry());
    }

    @Override
    public Entry<K, V> lastEntry() {
        return wrap(delegate.lastEntry());
    }

    @Override
    public Entry<K, V> pollFirstEntry() {
        return wrap(delegate.pollFirstEntry());
    }

    @Override
    public Entry<K, V> pollLastEntry() {
        return wrap(delegate.pollLastEntry());
    }

//     @Override
//     public Set<K> keySet() {
//         return new AbstractSet<K>() {
// 
//             @Override
//             public Iterator<K> iterator() {
//                 final Iterator<Object> it = delegate.keySet().iterator();
//                 return new Iterator<K>() {
// 
//                     @Override
//                     public boolean hasNext() {
//                         return it.hasNext();
//                     }
// 
//                     @Override
//                     public K next() {
//                         return unmask(it.next());
//                     }
// 
//                     @Override
//                     public void remove() {
//                         it.remove();
//                     }
//                 };
//             }
// 
//             @Override
//             public int size() {
//                 return delegate.size();
//             }
//         };
//     }

    @Override
    public Collection<V> values() {
        return delegate.values();
    }

    @Override
    public Set<Entry<K, V>> entrySet() {
        final Set<Entry<Object, V>> raw = delegate.entrySet();
        return new AbstractSet<Entry<K, V>>() {

            @Override
            public Iterator<Entry<K, V>> iterator() {
                final Iterator<Entry<Object, V>> it = raw.iterator();
                return new Iterator<Entry<K, V>>() {

                    @Override
                    public boolean hasNext() {
                        return it.hasNext();
                    }

                    @Override
                    public Entry<K, V> next() {
                        Entry<Object, V> e = it.next();
                        return new AbstractMap.SimpleEntry<>(unmask(e.getKey()), e.getValue());
                    }

                    @Override
                    public void remove() {
                        it.remove();
                    }
                };
            }

            @Override
            public int size() {
                return raw.size();
            }
        };
    }

//     @Override
//     public NavigableMap<K, V> descendingMap() {
//         throw new UnsupportedOperationException("descendingMap not required for current tests");
//     }

    @Override
    public NavigableSet<K> navigableKeySet() {
        throw new UnsupportedOperationException("navigableKeySet not required for current tests");
    }

    @Override
    public NavigableSet<K> descendingKeySet() {
        throw new UnsupportedOperationException("descendingKeySet not required for current tests");
    }

//     @Override
//     public NavigableMap<K, V> subMap(K fromKey, boolean fromInclusive, K toKey, boolean toInclusive) {
//         throw new UnsupportedOperationException("subMap not required for current tests");
//     }

//     @Override
//     public NavigableMap<K, V> headMap(K toKey, boolean inclusive) {
//         throw new UnsupportedOperationException("headMap not required for current tests");
//     }

//     @Override
//     public NavigableMap<K, V> tailMap(K fromKey, boolean inclusive) {
//         throw new UnsupportedOperationException("tailMap not required for current tests");
//     }

//     @Override
//     public SortedMap<K, V> subMap(K fromKey, K toKey) {
//         throw new UnsupportedOperationException("subMap not required for current tests");
//     }

//     @Override
//     public SortedMap<K, V> headMap(K toKey) {
//         throw new UnsupportedOperationException("headMap not required for current tests");
//     }

//     @Override
//     public SortedMap<K, V> tailMap(K fromKey) {
//         throw new UnsupportedOperationException("tailMap not required for current tests");
//     }
}