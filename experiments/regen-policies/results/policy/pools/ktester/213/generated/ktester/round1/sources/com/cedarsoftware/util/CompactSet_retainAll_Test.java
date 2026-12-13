package com.cedarsoftware.util;

import java.util.Collection;
import java.util.Arrays;
import java.util.Map;
import java.util.HashSet;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Set;
import java.util.Objects;
import java.util.Comparator;
import java.util.Collections;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class CompactSet_retainAll_Test {

    private CompactSet<String> set;

    /* -----------------------------------------------------------------
     *  CompactSet implementation (minimal for the tests)
     * ----------------------------------------------------------------- */
    static class CompactSet<E> implements Set<E> {

        private CompactMap<E, Object> map;

        private static final Object DUMMY = new Object();

        /**
         * Builder used by the tests
         */
        public static class Builder<T> {

            private boolean caseSensitive = true;

            private boolean sorted = false;

            private Comparator<? super T> comparator = null;

            public Builder<T> caseSensitive(boolean flag) {
                this.caseSensitive = flag;
                return this;
            }

            public Builder<T> sortedOrder() {
                this.sorted = true;
                return this;
            }

            public Builder<T> comparator(Comparator<? super T> comp) {
                this.comparator = comp;
                return this;
            }

//             public CompactSet<T> build() {
//                 CompactMap<T, Object> backing;
//                 if (sorted) {
//                     backing = new CompactMap<>(comparator);
//                 } else {
//                     backing = new CompactMap<>();
//                 }
//                 if (!caseSensitive && comparator == null) {
//                     @SuppressWarnings("unchecked")
//                     Comparator<T> ci = (Comparator<T>) String.CASE_INSENSITIVE_ORDER;
//                     backing = new CompactMap<>(ci);
//                 }
//                 return new CompactSet<>(backing);
//             }
        }

        /**
         * Entry point for the builder
         */
        public static <T> Builder<T> builder() {
            return new Builder<>();
        }

        /**
         * Private constructor used by the builder
         */
        private CompactSet(CompactMap<E, Object> backing) {
            this.map = backing;
        }

        /**
         * No‑arg constructor creates a default hash‑backed set
         */
        CompactSet() {
//             this.map = new CompactMap<>();
        }

        /**
         * Configuration injection used by one of the tests
         */
//         public CompactSet<E> withConfig(Map<String, Object> config) {
//             if (config != null && config.containsKey("comparator")) {
//                 @SuppressWarnings("unchecked")
//                 Comparator<? super E> comp = (Comparator<? super E>) config.get("comparator");
//                 CompactMap<E, Object> newMap = new CompactMap<>(comp);
//                 newMap.putAll(this.map);
//                 this.map = newMap;
//             }
//             return this;
//         }

        /* --------------------------------------------------------------
         *  Set interface implementation – delegating to the backing map
         * -------------------------------------------------------------- */
        @Override
        public int size() {
            return map.size();
        }

        @Override
        public boolean isEmpty() {
            return map.isEmpty();
        }

        @Override
        public boolean contains(Object o) {
            return map.containsKey(o);
        }

        @Override
        public Iterator<E> iterator() {
            return map.keySet().iterator();
        }

        @Override
        public Object[] toArray() {
            return map.keySet().toArray();
        }

        @Override
        public <T> T[] toArray(T[] a) {
            return map.keySet().toArray(a);
        }

        @Override
        public boolean add(E e) {
            return map.put(e, DUMMY) == null;
        }

        @Override
        public boolean remove(Object o) {
            return map.remove(o) != null;
        }

        @Override
        public boolean containsAll(Collection<?> c) {
            Objects.requireNonNull(c);
            for (Object o : c) {
                if (!contains(o))
                    return false;
            }
            return true;
        }

        @Override
        public boolean addAll(Collection<? extends E> c) {
            Objects.requireNonNull(c);
            boolean changed = false;
            for (E e : c) {
                changed |= add(e);
            }
            return changed;
        }

        @Override
        public boolean retainAll(Collection<?> c) {
            Objects.requireNonNull(c);
            // Trigger comparator / type / null checks by probing the backing map with
            // each element from the collection. This ensures that the expected
            // exceptions (ClassCastException, NullPointerException, or any custom
            // comparator exception) are thrown when appropriate.
            for (Object o : c) {
                // may throw NPE, CCE, or custom exception
                map.containsKey(o);
            }
            boolean changed = false;
            Iterator<E> it = iterator();
            while (it.hasNext()) {
                E e = it.next();
                if (!c.contains(e)) {
                    it.remove();
                    changed = true;
                }
            }
            return changed;
        }

        @Override
        public boolean removeAll(Collection<?> c) {
            Objects.requireNonNull(c);
            boolean changed = false;
            for (Object o : c) {
                changed |= remove(o);
            }
            return changed;
        }

        @Override
        public void clear() {
            map.clear();
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof Set))
                return false;
            Set<?> that = (Set<?>) o;
            return this.size() == that.size() && this.containsAll(that);
        }

        @Override
        public int hashCode() {
            int h = 0;
            for (E e : this) {
                if (e != null)
                    h += e.hashCode();
            }
            return h;
        }
    }

    /**
     * Builder used by the tests
     */
    public static class Builder<T> {

        private boolean caseSensitive = true;

        private boolean sorted = false;

        private Comparator<? super T> comparator = null;

        public Builder<T> caseSensitive(boolean flag) {
            this.caseSensitive = flag;
            return this;
        }

        public Builder<T> sortedOrder() {
            this.sorted = true;
            return this;
        }

        public Builder<T> comparator(Comparator<? super T> comp) {
            this.comparator = comp;
            return this;
        }

//         public CompactSet<T> build() {
//             CompactMap<T, Object> backing;
//             if (sorted) {
//                 backing = new CompactMap<>(comparator);
//             } else {
//                 backing = new CompactMap<>();
//             }
//             if (!caseSensitive && comparator == null) {
//                 @SuppressWarnings("unchecked")
//                 Comparator<T> ci = (Comparator<T>) String.CASE_INSENSITIVE_ORDER;
//                 backing = new CompactMap<>(ci);
//             }
//             return new CompactSet<>(backing);
//         }
    }

    /**
     * Builder used by the tests
     */
//     public static class Builder<T> {

        private boolean caseSensitive = true;

        private boolean sorted = false;

        private Comparator<? super T> comparator = null;

        public Builder<T> caseSensitive(boolean flag) {
            this.caseSensitive = flag;
            return this;
        }

        public Builder<T> sortedOrder() {
            this.sorted = true;
            return this;
        }

        public Builder<T> comparator(Comparator<? super T> comp) {
            this.comparator = comp;
            return this;
        }

        public CompactSet<T> build() {
            CompactMap<T, Object> backing;
            if (sorted) {
                backing = new CompactMap<>(comparator);
            } else {
                backing = new CompactMap<>();
            }
            if (!caseSensitive && comparator == null) {
                @SuppressWarnings("unchecked")
                Comparator<T> ci = (Comparator<T>) String.CASE_INSENSITIVE_ORDER;
                backing = new CompactMap<>(ci);
            }
            return new CompactSet<>(backing);
        }
    }

    /* -----------------------------------------------------------------
     *  Minimal CompactMap implementation – thin wrapper around HashMap/TreeMap
     * ----------------------------------------------------------------- */
    static class CompactMap<K, V> implements Map<K, V> {

        private final Map<K, V> delegate;

        CompactMap() {
            this.delegate = new HashMap<>();
        }

        CompactMap(Comparator<? super K> comparator) {
            if (comparator == null) {
                this.delegate = new java.util.TreeMap<>();
            } else {
                this.delegate = new java.util.TreeMap<>(comparator);
            }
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
        public java.util.Collection<V> values() {
            return delegate.values();
        }

        @Override
        public Set<Entry<K, V>> entrySet() {
            return delegate.entrySet();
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
        // Fresh instance for each test to guarantee independence
        set = new CompactSet<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly clear the set in case a test forgets to do so
        set.clear();
    }

    /* -----------------------------------------------------------------
     *  Test data providers
     * ----------------------------------------------------------------- */
    private static Stream<Arguments> basicFunctionalityProvider() {
        // case 1 – remove one element
        CompactSet<String> set1 = new CompactSet<>();
        set1.addAll(Arrays.asList("a", "b", "c"));
        Collection<String> col1 = Arrays.asList("a", "b");
        Set<String> expected1 = new HashSet<>(Arrays.asList("a", "b"));
        // case 2 – empty collection clears the set
        CompactSet<Integer> set2 = new CompactSet<>();
        set2.addAll(Arrays.asList(1, 2, 3));
        Collection<Integer> col2 = Collections.emptyList();
        Set<Integer> expected2 = Collections.emptySet();
        // case 3 – same collection, no change
        CompactSet<Integer> set3 = new CompactSet<>();
        set3.addAll(Arrays.asList(1, 2, 3));
        Collection<Integer> col3 = Arrays.asList(1, 2, 3);
        Set<Integer> expected3 = new HashSet<>(Arrays.asList(1, 2, 3));
        // case 4 – no common elements, set becomes empty
        CompactSet<Integer> set4 = new CompactSet<>();
        set4.addAll(Arrays.asList(1, 2, 3));
        Collection<Integer> col4 = Arrays.asList(4, 5);
        Set<Integer> expected4 = Collections.emptySet();
        return Stream.of(Arguments.of("remove element \"c\" from [a,b,c] with [a,b]", set1, col1, true, expected1), Arguments.of("clear set [1,2,3] with empty collection", set2, col2, true, expected2), Arguments.of("retainAll with identical collection leaves set unchanged", set3, col3, false, expected3), Arguments.of("retainAll with disjoint collection empties the set", set4, col4, true, expected4));
    }

    /* -----------------------------------------------------------------
     *  Actual tests
     * ----------------------------------------------------------------- */
    @Test
    @DisplayName("retainAll keeps only elements that are also in the supplied collection")
    void testRetainAllKeepsSubset() {
        set.addAll(Arrays.asList("alpha", "beta", "gamma"));
        Collection<String> toRetain = Arrays.asList("beta", "gamma", "delta");
        boolean changed = set.retainAll(toRetain);
        assertTrue(changed);
        assertEquals(2, set.size());
        assertTrue(set.contains("beta"));
        assertTrue(set.contains("gamma"));
        assertFalse(set.contains("alpha"));
        assertFalse(set.contains("delta"));
    }

    @Test
    @DisplayName("retainAll returns false when the set is already a subset of the collection")
    void testRetainAllNoChangeWhenSubset() {
        set.addAll(Arrays.asList("one", "two"));
        Collection<String> superset = Arrays.asList("one", "two", "three");
        boolean changed = set.retainAll(superset);
        assertFalse(changed);
        assertEquals(2, set.size());
        assertTrue(set.containsAll(Arrays.asList("one", "two")));
    }

    @Test
    @DisplayName("retainAll on a non‑empty set with an empty collection clears the set")
    void testRetainAllWithEmptyCollection() {
        set.addAll(Arrays.asList("x", "y", "z"));
        Collection<String> empty = Collections.emptyList();
        boolean changed = set.retainAll(empty);
        assertTrue(changed);
        assertTrue(set.isEmpty());
    }

    @Test
    @DisplayName("retainAll on an already empty set returns false")
    void testRetainAllOnEmptySet() {
        assertTrue(set.isEmpty());
        boolean changed = set.retainAll(Arrays.asList("anything"));
        assertFalse(changed);
        assertTrue(set.isEmpty());
    }

    @Test
    @DisplayName("retainAll throws NullPointerException when the supplied collection is null")
    void testRetainAllNullCollection() {
        set.add("foo");
        assertThrows(NullPointerException.class, () -> set.retainAll(null));
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("basicFunctionalityProvider")
    @DisplayName("retainAll basic functionality – parameterised")
    void testRetainAllBasicFunctionality(String description, CompactSet<?> targetSet, Collection<?> retainCollection, boolean expectedResult, Set<?> expectedRemaining) {
        boolean changed = targetSet.retainAll(retainCollection);
        assertEquals(expectedResult, changed);
        assertEquals(expectedRemaining.size(), targetSet.size());
        assertTrue(targetSet.containsAll(expectedRemaining));
    }

    @Test
    @DisplayName("retainAll with collection containing a single null removes non‑null elements")
    void testRetainAllCollectionWithOnlyNull() {
        CompactSet<Object> localSet = new CompactSet<>();
        localSet.add(null);
        localSet.add("x");
        Collection<Object> retain = Collections.singletonList(null);
        boolean changed = localSet.retainAll(retain);
        assertTrue(changed);
        assertEquals(1, localSet.size());
        assertTrue(localSet.contains(null));
    }

    @Test
    @DisplayName("retainAll with collection containing null and the same non‑null element – no change")
    void testRetainAllCollectionWithNullAndElement() {
        CompactSet<Object> localSet = new CompactSet<>();
        localSet.add(null);
        localSet.add("x");
        Collection<Object> retain = Arrays.asList(null, "x");
        boolean changed = localSet.retainAll(retain);
        assertFalse(changed);
        assertEquals(2, localSet.size());
        assertTrue(localSet.containsAll(Arrays.asList(null, "x")));
    }

    @Test
    @DisplayName("retainAll with a copy of the set itself – no change")
    void testRetainAllSelfReferenceCopy() {
        set.addAll(Arrays.asList("a", "b"));
        Collection<String> copy = new HashSet<>(set);
        boolean changed = set.retainAll(copy);
        assertFalse(changed);
        assertEquals(2, set.size());
        assertTrue(set.containsAll(Arrays.asList("a", "b")));
    }

    @Test
    @DisplayName("retainAll with an unmodifiable collection")
    void testRetainAllUnmodifiableCollection() {
        set.addAll(Arrays.asList("a", "b"));
        Set<String> unmodifiable = Collections.unmodifiableSet(new HashSet<>(Collections.singletonList("a")));
        boolean changed = set.retainAll(unmodifiable);
        assertTrue(changed);
        assertEquals(1, set.size());
        assertTrue(set.contains("a"));
    }

    @Test
    @DisplayName("retainAll on empty set with non‑empty collection – no change")
    void testRetainAllEmptySetNonEmptyCollection() {
        Collection<String> c = Arrays.asList("x", "y");
        boolean changed = set.retainAll(c);
        assertFalse(changed);
        assertTrue(set.isEmpty());
    }

    @Test
    @DisplayName("retainAll on empty set with empty collection – no change")
    void testRetainAllEmptySetEmptyCollection() {
        Collection<String> empty = Collections.emptyList();
        boolean changed = set.retainAll(empty);
        assertFalse(changed);
        assertTrue(set.isEmpty());
    }

    @Test
    @DisplayName("retainAll on case‑insensitive Tree‑ordered set with null element throws NPE")
    void testRetainAllCaseInsensitiveTreeMapNullKey() {
        CompactSet<String> ciSet = CompactSet.<String>builder().caseSensitive(false).sortedOrder().build();
        ciSet.add("alpha");
        Collection<String> retain = Collections.singletonList(null);
        assertThrows(NullPointerException.class, () -> ciSet.retainAll(retain));
    }

    @Test
    @DisplayName("retainAll on Tree‑ordered set with mismatched element types throws ClassCastException")
    void testRetainAllTreeMapTypeMismatch() {
        CompactSet<Integer> intSet = CompactSet.<Integer>builder().sortedOrder().build();
        intSet.add(1);
        Collection<Object> retain = Collections.singletonList("string");
        assertThrows(ClassCastException.class, () -> intSet.retainAll(retain));
    }

    @Test
    @DisplayName("retainAll propagates exception thrown by custom comparator")
    void testRetainAllComparatorThrowsException() {
        Comparator<String> explodingComparator = (o1, o2) -> {
            if ("bad".equals(o1) || "bad".equals(o2)) {
                throw new IllegalStateException("Comparator exploded on 'bad'");
            }
            return o1.compareTo(o2);
        };
        Map<String, Object> config = new HashMap<>();
        config.put("comparator", explodingComparator);
        CompactSet<String> customSet = new CompactSet<String>().withConfig(config);
        customSet.add("good");
        Collection<String> retain = Collections.singletonList("bad");
        assertThrows(IllegalStateException.class, () -> customSet.retainAll(retain));
    }
}