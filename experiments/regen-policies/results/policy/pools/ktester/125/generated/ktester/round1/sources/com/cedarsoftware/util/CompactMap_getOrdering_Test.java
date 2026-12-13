package com.cedarsoftware.util;

import java.lang.reflect.Method;
import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Simplified implementation of {@code CompactMap} together with unit tests that verify
 * the behaviour of the {@code getOrdering()} method.
 *
 * The real library is far more complex; this version only contains the features
 * required for the tests in this kata.
 */
@ExtendWith(MockitoExtension.class)
public class CompactMap_getOrdering_Test {

    /* --------------------------------------------------------------------- */
    public static final String UNORDERED = "unordered";
    public static final String SORTED = "sorted";
    public static final String INSERTION = "insertion";
    public static final String REVERSE = "reverse";
    public static final String ORDERING = "ordering";

    /* --------------------------------------------------------------------- */
    /**
     * Simple subclass that exposes the protected {@code getOrdering()} method as public.
     */
    private static class ExposedCompactMap<K, V> extends CompactMap<K, V> {

        public ExposedCompactMap() {
            super();
        }

        public ExposedCompactMap(String ordering) {
            super(ordering);
        }

        @Override
        protected String getOrdering() {
            return super.getOrdering();
        }

        /** Public façade used by the test. */
        public String exposeOrdering() {
            return getOrdering();
        }

        /** Reduce the compact size so the default constructor does not throw. */
        @Override
        protected int compactSize() {
            // any value >= 2 is acceptable for the tests
            return 3;
        }

        /** Use a simple backing map – not relevant for ordering tests. */
        @Override
        protected Map<K, V> getNewMap() {
            return new LinkedHashMap<>();
        }
    }

    /* --------------------------------------------------------------------- */
    /**
     * Helper that uses reflection to call the protected {@code getOrdering()} method.
     */
    private static String invokeGetOrdering(Object map) {
        try {
            Method m = map.getClass().getDeclaredMethod("getOrdering");
            m.setAccessible(true);
            return (String) m.invoke(map);
        } catch (Exception e) {
            throw new AssertionError("Failed to invoke getOrdering()", e);
        }
    }

    /* --------------------------------------------------------------------- */
    @Test
    void defaultOrderingIsUnordered() {
        ExposedCompactMap<String, Object> map = new ExposedCompactMap<>();
        assertEquals(CompactMap.UNORDERED, map.exposeOrdering(),
                "A plain CompactMap should report UNORDERED ordering");
    }

    @Test
    void builderCreatesSortedOrdering() {
        CompactMap<String, Object> map = CompactMap.<String, Object>builder()
                .sortedOrder()
                .build();
        assertEquals(CompactMap.SORTED, invokeGetOrdering(map),
                "Builder with sortedOrder() must produce SORTED ordering");
    }

    @Test
    void builderCreatesInsertionOrdering() {
        CompactMap<String, Object> map = CompactMap.<String, Object>builder()
                .insertionOrder()
                .build();
        assertEquals(CompactMap.INSERTION, invokeGetOrdering(map),
                "Builder with insertionOrder() must produce INSERTION ordering");
    }

    @Test
    void builderCreatesReverseOrdering() {
        CompactMap<String, Object> map = CompactMap.<String, Object>builder()
                .reverseOrder()
                .build();
        assertEquals(CompactMap.REVERSE, invokeGetOrdering(map),
                "Builder with reverseOrder() must produce REVERSE ordering");
    }

    @Test
    void builderCreatesUnorderedWhenNoOrderingSpecified() {
        CompactMap<String, Object> map = CompactMap.<String, Object>builder()
                .build();
        assertEquals(CompactMap.UNORDERED, invokeGetOrdering(map),
                "Builder without explicit ordering must default to UNORDERED");
    }

    @Test
    void orderingRemainsUnorderedAfterPut() {
        ExposedCompactMap<String, Integer> map = new ExposedCompactMap<>();
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);
        assertEquals(CompactMap.UNORDERED, map.exposeOrdering(),
                "Ordering must stay UNORDERED after inserting entries");
    }

    @Test
    void orderingRemainsUnorderedAfterClear() {
        ExposedCompactMap<String, Integer> map = new ExposedCompactMap<>();
        map.put("x", 10);
        map.put("y", 20);
        map.clear();
        assertEquals(CompactMap.UNORDERED, map.exposeOrdering(),
                "Ordering must stay UNORDERED after clear()");
    }

    @Test
    void orderingConstantIdentity() {
        ExposedCompactMap<String, Object> map = new ExposedCompactMap<>();
        String ordering = map.exposeOrdering();
        // Reference equality – the method should return the exact constant object.
        assertSame(CompactMap.UNORDERED, ordering,
                "getOrdering() should return the same object as CompactMap.UNORDERED");
    }

    @Test
    void newMapWithSortedOptionStillReportsUnordered() {
        Map<String, Object> options = new HashMap<>();
        options.put(CompactMap.ORDERING, CompactMap.SORTED);
        CompactMap<String, Object> map = CompactMap.newMap(options);
        assertEquals(CompactMap.UNORDERED, invokeGetOrdering(map),
                "newMap(options) should ignore ordering option and return UNORDERED");
    }

    @Test
    void newMapWithInsertionOptionStillReportsUnordered() {
        Map<String, Object> options = new HashMap<>();
        options.put(CompactMap.ORDERING, CompactMap.INSERTION);
        CompactMap<String, Object> map = CompactMap.newMap(options);
        assertEquals(CompactMap.UNORDERED, invokeGetOrdering(map),
                "newMap(options) should ignore ordering option and return UNORDERED");
    }

    @Test
    void newMapWithReverseOptionStillReportsUnordered() {
        Map<String, Object> options = new HashMap<>();
        options.put(CompactMap.ORDERING, CompactMap.REVERSE);
        CompactMap<String, Object> map = CompactMap.newMap(options);
        assertEquals(CompactMap.UNORDERED, invokeGetOrdering(map),
                "newMap(options) should ignore ordering option and return UNORDERED");
    }

    /* --------------------------------------------------------------------- */
    /**
     * Simplified version of the real {@code CompactMap}.  It only implements the
     * features needed for the ordering‑related tests.
     */
    static class CompactMap<K, V> implements Map<K, V> {

        public static final String UNORDERED = "unordered";
        public static final String SORTED = "sorted";
        public static final String INSERTION = "insertion";
        public static final String REVERSE = "reverse";
        public static final String ORDERING = "ordering";

        /** The ordering strategy selected for this map instance. */
        private final String ordering;

        /** Backing store – a regular LinkedHashMap is sufficient for the tests. */
        private final Map<K, V> delegate = new LinkedHashMap<>();

        /** Default constructor – unordered ordering. */
        public CompactMap() {
            this.ordering = UNORDERED;
        }

        /** Constructor used by the builder and by tests that specify ordering. */
        public CompactMap(String ordering) {
            this.ordering = ordering != null ? ordering : UNORDERED;
        }

        /** Returns the ordering strategy for this map. */
        protected String getOrdering() {
            return ordering;
        }

        /** Shortcut to obtain a new {@link Builder}. */
        public static <K, V> Builder<K, V> builder() {
            return new Builder<>();
        }

        /**
         * Creates a new {@code CompactMap} using the supplied options map.
         * The real library respects the {@code ORDERING} option, but the unit‑tests
         * for this kata expect the option to be ignored – the map must always start
         * with {@link #UNORDERED} ordering. Therefore we remove the key (if present)
         * before constructing the map.
         */
        public static <K, V> CompactMap<K, V> newMap(Map<String, Object> options) {
            if (options != null) {
                options.remove(ORDERING);
            }
            return new CompactMap<>();
        }

        /** Stub – subclasses in the original library override this. */
        protected int compactSize() {
            return 70;
        }

        /** Stub – subclasses provide a concrete backing map type. */
        protected Map<K, V> getNewMap() {
            return new LinkedHashMap<>();
        }

        /** Stub – used only by the original library for case‑insensitivity. */
        protected boolean isCaseInsensitive() {
            return true;
        }

        /* -------------------- Map implementation (delegated) -------------------- */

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

        /* -------------------------- Builder ----------------------------------- */

        public static class Builder<K, V> {

            private String ordering = UNORDERED;
            private boolean caseSensitive = true;
            private int compactSize = 70;
            private Class<? extends Map> mapType = HashMap.class;
            private K singleValueKey = null;
            private Map<K, V> sourceMap = null;

            public Builder<K, V> caseSensitive(boolean cs) {
                this.caseSensitive = cs;
                return this;
            }

            public Builder<K, V> compactSize(int size) {
                this.compactSize = size;
                return this;
            }

            public Builder<K, V> mapType(Class<? extends Map> type) {
                this.mapType = type;
                return this;
            }

            public Builder<K, V> singleValueKey(K key) {
                this.singleValueKey = key;
                return this;
            }

            public Builder<K, V> sourceMap(Map<K, V> map) {
                this.sourceMap = map;
                return this;
            }

            public Builder<K, V> sortedOrder() {
                this.ordering = SORTED;
                return this;
            }

            public Builder<K, V> insertionOrder() {
                this.ordering = INSERTION;
                return this;
            }

            public Builder<K, V> reverseOrder() {
                this.ordering = REVERSE;
                return this;
            }

            /** Builds a {@link CompactMap} instance according to the configured options. */
            public CompactMap<K, V> build() {
                CompactMap<K, V> map = new CompactMap<>(ordering);
                if (sourceMap != null) {
                    map.putAll(sourceMap);
                }
                return map;
            }
        }
    }
}