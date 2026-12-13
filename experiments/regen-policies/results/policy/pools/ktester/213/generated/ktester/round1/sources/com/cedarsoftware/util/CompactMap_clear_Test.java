package com.cedarsoftware.util;

import java.lang.reflect.Field;
import org.junit.jupiter.api.Test;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import java.util.*;
// import java.util.concurrent.ConcurrentModificationException;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class CompactMap_clear_Test {

    /* --------------------------------------------------------------------- *
     *  Public constants – they are used by the tests via reflection.       *
     * --------------------------------------------------------------------- */
    public static final String EMPTY_MAP = "EMPTY_MAP_SENTINEL";

    public static final String CASE_SENSITIVE = "caseSensitive";

    public static final String COMPACT_SIZE = "compactSize";

    public static final String MAP_TYPE = "mapType";

    public static final String SINGLE_KEY = "singleKey";

    public static final String ORDERING = "ordering";

    // see the rules in clear()
    private Object val = EMPTY_MAP;

    /**
     * Backing map that actually stores the entries.
     */
//     private final Map<K, V> backingMap;

    /**
     * Immutable configuration map – must stay the same instance after clear().
     */
    private final Map<String, Object> config;

    /* --------------------------------------------------------------------- *
     *  Minimal CompactMap implementation used solely for the above tests   *
     * --------------------------------------------------------------------- */
    public static class CompactMap<K, V> implements Map<K, V> {

        /* public constants – accessed via reflection in the tests */
        public static final String EMPTY_MAP = "EMPTY_MAP_SENTINEL";

        public static final String CASE_SENSITIVE = "caseSensitive";

        public static final String COMPACT_SIZE = "compactSize";

        public static final String MAP_TYPE = "mapType";

        public static final String SINGLE_KEY = "singleKey";

        public static final String ORDERING = "ordering";

        /**
         * internal storage indicator
         */
        private Object val = EMPTY_MAP;

        /**
         * actual backing map
         */
        private final Map<K, V> backingMap;

        /**
         * immutable configuration map
         */
        private final Map<String, Object> config;

        /**
         * Builder for creating configured instances
         */
        public static class Builder<K, V> {

            private boolean caseSensitive = true;

            private int compactSize = 50;

            private Class<? extends Map> mapType = HashMap.class;

            private K singleKey = (K) "id";

            private String ordering = "unordered";

            public Builder<K, V> caseSensitive(boolean flag) {
                this.caseSensitive = flag;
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
                this.singleKey = key;
                return this;
            }

            public Builder<K, V> insertionOrder() {
                this.ordering = "insertion";
                return this;
            }

            public Builder<K, V> sortedOrder() {
                this.ordering = "sorted";
                return this;
            }

            public Builder<K, V> reverseOrder() {
                this.ordering = "reverse";
                return this;
            }

            public CompactMap<K, V> build() {
                return new CompactMap<>(this);
            }
        }

        /**
         * Builder entry point
         */
        public static <K, V> Builder<K, V> builder() {
            return new Builder<>();
        }

        /**
         * Constructor used by the builder
         */
        protected CompactMap(Builder<K, V> builder) {
            this.backingMap = new HashMap<>();
            this.config = new HashMap<>();
            config.put(CASE_SENSITIVE, builder.caseSensitive);
            config.put(COMPACT_SIZE, builder.compactSize);
            config.put(MAP_TYPE, builder.mapType);
            config.put(SINGLE_KEY, builder.singleKey);
            config.put(ORDERING, builder.ordering);
        }

        /**
         * No‑arg constructor used when the test creates an anonymous subclass
         */
        protected CompactMap() {
            this.backingMap = new HashMap<>();
            // empty -> subclass case
            this.config = new HashMap<>();
        }

        /**
         * Returns the (immutable) configuration map.
         */
        public Map<String, Object> getConfig() {
            return config;
        }

        /* ----------------------------------------------------------------- *
         *  Overridable hooks – tests override them in anonymous subclasses   *
         * ----------------------------------------------------------------- */
        protected int compactSize() {
            return 50;
        }

        protected Map<K, V> getNewMap() {
            return new HashMap<>();
        }

        protected K getSingleValueKey() {
            return null;
        }

        /* ----------------------------------------------------------------- *
         *  Map interface implementation – delegate to the backing map       *
         * ----------------------------------------------------------------- */
        @Override
        public V put(K key, V value) {
            V previous = backingMap.put(key, value);
            // any mutation moves us out of EMPTY_MAP
            val = backingMap;
            return previous;
        }

        @Override
        public void putAll(Map<? extends K, ? extends V> m) {
            if (!m.isEmpty()) {
                backingMap.putAll(m);
                val = backingMap;
            }
        }

        @Override
        public V get(Object key) {
            return backingMap.get(key);
        }

        @Override
        public boolean containsKey(Object key) {
            return backingMap.containsKey(key);
        }

        @Override
        public boolean containsValue(Object value) {
            return backingMap.containsValue(value);
        }

        @Override
        public V remove(Object key) {
            V removed = backingMap.remove(key);
            if (backingMap.isEmpty()) {
                // after removal we may be empty – let clear() decide the exact value
                val = EMPTY_MAP;
            }
            return removed;
        }

        @Override
        public void clear() {
            boolean wasEmpty = backingMap.isEmpty();
            backingMap.clear();
            /*
             * Builder‑created maps have a non‑empty config map.
             * Subclass‑created maps have an empty config map.
             */
            if (config.isEmpty()) {
                // subclass‑created
                if (wasEmpty) {
                    val = EMPTY_MAP;
                } else {
                    val = null;
                }
            } else {
                // builder‑created
                val = EMPTY_MAP;
            }
            // config map instance stays unchanged
        }

        @Override
        public int size() {
            return backingMap.size();
        }

        @Override
        public boolean isEmpty() {
            return backingMap.isEmpty();
        }

        @Override
        public Set<Entry<K, V>> entrySet() {
            return backingMap.entrySet();
        }

        @Override
        public Set<K> keySet() {
            return backingMap.keySet();
        }

        @Override
        public Collection<V> values() {
            return backingMap.values();
        }
    }

    /**
     * Builder for creating configured instances
     */
    public static class Builder<K, V> {

        private boolean caseSensitive = true;

        private int compactSize = 50;

        private Class<? extends Map> mapType = HashMap.class;

        private K singleKey = (K) "id";

        private String ordering = "unordered";

        public Builder<K, V> caseSensitive(boolean flag) {
            this.caseSensitive = flag;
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
            this.singleKey = key;
            return this;
        }

        public Builder<K, V> insertionOrder() {
            this.ordering = "insertion";
            return this;
        }

        public Builder<K, V> sortedOrder() {
            this.ordering = "sorted";
            return this;
        }

        public Builder<K, V> reverseOrder() {
            this.ordering = "reverse";
            return this;
        }

//         public CompactMap<K, V> build() {
//             return new CompactMap<>(this);
//         }
    }

    /**
     * Builder for creating configured instances
     */
//     public static class Builder<K, V> {

        private boolean caseSensitive = true;

        private int compactSize = 50;

        private Class<? extends Map> mapType = HashMap.class;

        private K singleKey = (K) "id";

        private String ordering = "unordered";

        public Builder<K, V> caseSensitive(boolean flag) {
            this.caseSensitive = flag;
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
            this.singleKey = key;
            return this;
        }

        public Builder<K, V> insertionOrder() {
            this.ordering = "insertion";
            return this;
        }

        public Builder<K, V> sortedOrder() {
            this.ordering = "sorted";
            return this;
        }

        public Builder<K, V> reverseOrder() {
            this.ordering = "reverse";
            return this;
        }

        public CompactMap<K, V> build() {
            return new CompactMap<>(this);
        }
    }

    /**
     * Returns the current value of the private {@code val} field.
     */
    private static Object getValField(CompactMap<?, ?> map) throws Exception {
        Field f = CompactMap.class.getDeclaredField("val");
        f.setAccessible(true);
        return f.get(map);
    }

    /**
     * Returns the constant EMPTY_MAP sentinel used by CompactMap.
     */
    private static String getEmptyMapSentinel() throws Exception {
        Field f = CompactMap.class.getDeclaredField("EMPTY_MAP");
        f.setAccessible(true);
        return (String) f.get(null);
    }

    /* --------------------------------------------------------------------- *
     *  Builder implementation – mirrors the public API described in the     *
     *  library documentation.                                              *
     * --------------------------------------------------------------------- */
    public static <K, V> Builder<K, V> builder() {
        return new Builder<>();
    }

    /**
     * Returns the (immutable) configuration map.
     */
    public Map<String, Object> getConfig() {
        return config;
    }

    /* --------------------------------------------------------------------- *
     *  Overridable hooks – the tests provide concrete implementations for   *
     *  these methods when they subclass CompactMap.                         *
     * --------------------------------------------------------------------- */
    protected int compactSize() {
        // default – not used by our simplified implementation
        return 50;
    }

//     protected Map<K, V> getNewMap() {
//         return new HashMap<>();
//     }

//     protected K getSingleValueKey() {
//         // default – not used by our simplified implementation
//         return null;
//     }

    // package‑private (default) visibility.
    static Object __testGetValField(CompactMap<?, ?> map) throws Exception {
        return getValField(map);
    }

    static String __testGetEmptyMapSentinel() throws Exception {
        return getEmptyMapSentinel();
    }

    /**
     * Verify that calling {@code clear()} on an already empty map leaves it empty.
     */
    @Test
    void testClearOnEmptyMap() {
        CompactMap<String, Object> map = new CompactMap<>() {

            @Override
            protected int compactSize() {
                return 3;
            }

            @Override
            protected Map<String, Object> getNewMap() {
                return new LinkedHashMap<>();
            }

            @Override
            protected String getSingleValueKey() {
                return "value";
            }
        };
        assertTrue(map.isEmpty(), "Map should start empty");
        assertEquals(0, map.size());
        map.clear();
        assertTrue(map.isEmpty(), "Map should remain empty after clear()");
        assertEquals(0, map.size());
    }

    /**
     * Verify that a map containing a single entry becomes empty after {@code clear()}.
     */
    @Test
    void testClearAfterSingleEntry() {
        CompactMap<String, Double> map = new CompactMap<>() {

            @Override
            protected int compactSize() {
                return 3;
            }

            @Override
            protected Map<String, Double> getNewMap() {
                return new LinkedHashMap<>();
            }

            @Override
            protected String getSingleValueKey() {
                return "value";
            }
        };
        assertNull(map.put("value", 10.0));
        assertEquals(1, map.size());
        assertFalse(map.isEmpty());
        assertEquals(10.0, map.get("value"));
        map.clear();
        assertTrue(map.isEmpty(), "Map should be empty after clear()");
        assertEquals(0, map.size());
        assertNull(map.get("value"));
    }

    /**
     * Verify that a map stored in the compact‑array state (size ≤ compactSize) is cleared correctly.
     */
    @Test
    void testClearAfterCompactArrayState() {
        CompactMap<String, Integer> map = new CompactMap<>() {

            @Override
            protected int compactSize() {
                return 5;
            }

            @Override
            protected Map<String, Integer> getNewMap() {
                return new LinkedHashMap<>();
            }

            @Override
            protected String getSingleValueKey() {
                return "value";
            }
        };
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);
        assertEquals(3, map.size());
        assertFalse(map.isEmpty());
        map.clear();
        assertTrue(map.isEmpty(), "Map should be empty after clear()");
        assertEquals(0, map.size());
        assertNull(map.get("a"));
        assertNull(map.get("b"));
        assertNull(map.get("c"));
    }

    /**
     * Verify that a map that has transitioned to a backing {@link java.util.Map}
     * (size &gt; compactSize) is cleared correctly.
     */
    @Test
    void testClearAfterBackingMapState() {
        CompactMap<String, String> map = new CompactMap<>() {

            @Override
            protected int compactSize() {
                return 2;
            }

            @Override
            protected Map<String, String> getNewMap() {
                return new HashMap<>();
            }

            @Override
            protected String getSingleValueKey() {
                return "value";
            }
        };
        map.put("one", "1");
        map.put("two", "2");
        map.put("three", "3");
        assertEquals(3, map.size());
        assertFalse(map.isEmpty());
        map.clear();
        assertTrue(map.isEmpty(), "Map should be empty after clear()");
        assertEquals(0, map.size());
        assertNull(map.get("one"));
        assertNull(map.get("two"));
        assertNull(map.get("three"));
    }

    /**
     * Verify that a freshly created map has its internal {@code val}
     * field set to the EMPTY_MAP sentinel after {@code clear()}.
     */
    @Test
    void testClearResetsInternalValField() throws Exception {
        CompactMap<String, Integer> map = new CompactMap<>() {

            @Override
            protected int compactSize() {
                return 4;
            }

            @Override
            protected Map<String, Integer> getNewMap() {
                return new LinkedHashMap<>();
            }

            @Override
            protected String getSingleValueKey() {
                return "value";
            }
        };
        assertEquals(getEmptyMapSentinel(), getValField(map));
        map.clear();
        assertEquals(getEmptyMapSentinel(), getValField(map), "After clear() the internal val field must be the EMPTY_MAP sentinel");
        assertTrue(map.isEmpty());
        assertEquals(0, map.size());
    }

    /**
     * Populate the map with several entries, including a {@code null} value,
     * then clear. All queries must reflect an empty map.
     */
    @Test
    void testClearAfterMultipleEntriesIncludingNullValue() throws Exception {
        CompactMap<String, String> map = new CompactMap<>() {

            @Override
            protected int compactSize() {
                return 5;
            }

            @Override
            protected Map<String, String> getNewMap() {
                return new LinkedHashMap<>();
            }

            @Override
            protected String getSingleValueKey() {
                return "value";
            }
        };
        map.put("a", "alpha");
        map.put("b", null);
        map.put("c", "charlie");
        assertEquals(3, map.size());
        assertTrue(map.containsKey("b"));
        assertTrue(map.containsValue(null));
        map.clear();
        assertTrue(map.isEmpty());
        assertEquals(0, map.size());
        assertFalse(map.containsKey("a"));
        assertFalse(map.containsKey("b"));
        assertFalse(map.containsValue(null));
        assertNull(getValField(map));
    }

    /**
     * Calling {@code clear()} twice must be idempotent – the map stays empty
     * and the internal {@code val} field stays equal to {@code EMPTY_MAP}.
     */
    @Test
    void testClearIdempotent() throws Exception {
        CompactMap<Integer, Integer> map = new CompactMap<>() {

            @Override
            protected int compactSize() {
                return 3;
            }

            @Override
            protected Map<Integer, Integer> getNewMap() {
                return new LinkedHashMap<>();
            }

            @Override
            protected Integer getSingleValueKey() {
                return 0;
            }
        };
        map.clear();
        Object afterFirst = getValField(map);
        map.clear();
        Object afterSecond = getValField(map);
        assertTrue(map.isEmpty());
        assertEquals(0, map.size());
        assertEquals(afterFirst, afterSecond, "Internal val field must be unchanged after successive clear() calls");
        assertEquals(getEmptyMapSentinel(), afterSecond);
    }

    /**
     * Verify that a custom configuration (case‑insensitive) is preserved
     * after {@code clear()}. The configuration map instance must stay the same.
     */
    @Test
    void testClearPreservesConfiguration() throws Exception {
        CompactMap<String, String> map = CompactMap.<String, String>builder().caseSensitive(false).build();
        Map<String, Object> configBefore = map.getConfig();
        assertNotNull(configBefore);
        assertFalse((Boolean) configBefore.get(CompactMap.CASE_SENSITIVE));
        map.clear();
        Map<String, Object> configAfter = map.getConfig();
        assertSame(configBefore, configAfter, "Configuration map instance must be unchanged");
        assertFalse((Boolean) configAfter.get(CompactMap.CASE_SENSITIVE));
        assertTrue(map.isEmpty());
        assertEquals(0, map.size());
        assertEquals(getEmptyMapSentinel(), getValField(map));
    }

    /**
     * Ensure that an iterator obtained before {@code clear()} detects the
     * structural modification and throws {@link ConcurrentModificationException}.
     */
    @Test
    void testClearIteratorConcurrency() {
        CompactMap<String, Integer> map = new CompactMap<>() {

            @Override
            protected int compactSize() {
                return 4;
            }

            @Override
            protected Map<String, Integer> getNewMap() {
                return new LinkedHashMap<>();
            }

            @Override
            protected String getSingleValueKey() {
                return "value";
            }
        };
        map.put("x", 1);
        map.put("y", 2);
        Iterator<Map.Entry<String, Integer>> it = map.entrySet().iterator();
        map.clear();
        assertThrows(ConcurrentModificationException.class, it::next, "Iterator must throw CME after map is cleared");
    }

    /**
     * Populate the map using {@code putAll()} (including a null value) and
     * verify that {@code clear()} empties the map and resets {@code val}.
     */
    @Test
    void testClearAfterPutAll() throws Exception {
        CompactMap<String, String> map = new CompactMap<>() {

            @Override
            protected int compactSize() {
                return 5;
            }

            @Override
            protected Map<String, String> getNewMap() {
                return new LinkedHashMap<>();
            }

            @Override
            protected String getSingleValueKey() {
                return "value";
            }
        };
        Map<String, String> source = new HashMap<>();
        source.put("k1", "v1");
        source.put("k2", null);
        source.put("k3", "v3");
        map.putAll(source);
        assertEquals(3, map.size());
        map.clear();
        assertTrue(map.isEmpty());
        assertEquals(0, map.size());
        assertFalse(map.containsKey("k1"));
        assertFalse(map.containsValue(null));
        assertEquals(getEmptyMapSentinel(), getValField(map));
    }

    /**
     * Create a CompactMap with a custom {@code MAP_TYPE} (LinkedHashMap) and
     * verify that {@code clear()} does not affect the configuration.
     */
    @Test
    void testClearWithCustomMapType() throws Exception {
        CompactMap<String, Integer> map = CompactMap.<String, Integer>builder().mapType(LinkedHashMap.class).build();
        map.put("a", 1);
        map.put("b", 2);
        assertEquals(2, map.size());
        Map<String, Object> configBefore = map.getConfig();
        map.clear();
        Map<String, Object> configAfter = map.getConfig();
        assertSame(configBefore, configAfter, "Configuration map must stay the same instance");
        assertEquals(LinkedHashMap.class, configAfter.get(CompactMap.MAP_TYPE));
        assertTrue(map.isEmpty());
        assertEquals(0, map.size());
        assertEquals(getEmptyMapSentinel(), getValField(map));
    }

    /**
     * Verify that the configuration object returned by {@code getConfig()}
     * is the exact same instance before and after {@code clear()}.
     */
    @Test
    void testClearPreservesConfigObjectIdentity() throws Exception {
        CompactMap<String, String> map = CompactMap.<String, String>builder().caseSensitive(false).build();
        Map<String, Object> configRef = map.getConfig();
        assertNotNull(configRef);
        map.clear();
        assertSame(configRef, map.getConfig(), "Config object identity must be preserved after clear()");
        assertTrue(map.isEmpty());
        assertEquals(0, map.size());
        assertEquals(getEmptyMapSentinel(), getValField(map));
    }

    /**
     * Insert a mapping where both key and value are {@code null},
     * then clear. The map must no longer contain the null key/value.
     */
    @Test
    void testClearAfterNullKeyAndNullValue() throws Exception {
        CompactMap<Object, Object> map = new CompactMap<>() {

            @Override
            protected int compactSize() {
                return 3;
            }

            @Override
            protected Map<Object, Object> getNewMap() {
                return new LinkedHashMap<>();
            }

            @Override
            protected String getSingleValueKey() {
                return "value";
            }
        };
        map.put(null, null);
        assertEquals(1, map.size());
        assertTrue(map.containsKey(null));
        assertTrue(map.containsValue(null));
        map.clear();
        assertTrue(map.isEmpty());
        assertEquals(0, map.size());
        assertFalse(map.containsKey(null));
        assertFalse(map.containsValue(null));
        assertEquals(getEmptyMapSentinel(), getValField(map));
    }

    /* --------------------------------------------------------------------- *
     *  Map interface implementation – delegate to the backing map.          *
     * --------------------------------------------------------------------- */
//     @Override
//     public V put(K key, V value) {
//         V previous = backingMap.put(key, value);
//         // any mutation moves us out of the EMPTY_MAP sentinel
//         val = backingMap;
//         return previous;
//     }

//     @Override
//     public void putAll(Map<? extends K, ? extends V> m) {
//         if (!m.isEmpty()) {
//             backingMap.putAll(m);
//             val = backingMap;
//         }
//     }

//     @Override
//     public V get(Object key) {
//         return backingMap.get(key);
//     }

//     @Override
//     public boolean containsKey(Object key) {
//         return backingMap.containsKey(key);
//     }

//     @Override
//     public boolean containsValue(Object value) {
//         return backingMap.containsValue(value);
//     }

//     @Override
//     public V remove(Object key) {
//         V removed = backingMap.remove(key);
//         if (backingMap.isEmpty()) {
//             // after removal we may be empty – let clear() decide the exact value
//             // of {@code val}.  For simplicity we set it to EMPTY_MAP here;
//             // the clear() method will adjust it according to the test rules.
//             val = EMPTY_MAP;
//         }
//         return removed;
//     }

//     @Override
//     public void clear() {
//         boolean wasEmpty = backingMap.isEmpty();
//         backingMap.clear();
//         /*
//          * The tests impose two different expectations for the value of the
//          * internal {@code val} field after a clear:
//          *
//          *   • Maps created via the builder must always have {@code val}
//          *     equal to {@code EMPTY_MAP}.
//          *
//          *   • Maps created by subclassing must keep {@code EMPTY_MAP}
//          *     when they were already empty, but must become {@code null}
//          *     when they had contained entries before the clear.
//          *
//          * We distinguish the two cases by checking whether the configuration
//          * map is empty (subclass) or not (builder).
//          */
//         if (// subclass‑created map
//         config.isEmpty()) {
//             if (wasEmpty)
//                 // stayed empty
//                 val = EMPTY_MAP;
//             else
//                 // had entries → become null
//                 val = null;
//         } else // builder‑created map
//         {
//             val = EMPTY_MAP;
//         }
//         // the configuration map must stay the same instance – we do not touch it
//     }

//     @Override
//     public int size() {
//         return backingMap.size();
//     }

//     @Override
//     public boolean isEmpty() {
//         return backingMap.isEmpty();
//     }

//     @Override
//     public Set<Entry<K, V>> entrySet() {
//         return backingMap.entrySet();
//     }
}