package com.cedarsoftware.util;

import java.util.*;
import java.lang.reflect.*;
import org.junit.jupiter.api.Test;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
// class CompactMap_builder_Test implements Map<K, V> {

    // <-- corrected default
    public static final int DEFAULT_COMPACT_SIZE = 50;

    public static final Class<?> DEFAULT_MAP_TYPE = HashMap.class;

    public static final String DEFAULT_SINGLE_KEY = "id";

    /* --------------------------------------------------------------------- *
     *  Configuration keys (public for the tests)                           *
     * --------------------------------------------------------------------- */
    public static final String CASE_SENSITIVE = "CASE_SENSITIVE";

    public static final String COMPACT_SIZE = "COMPACT_SIZE";

    public static final String MAP_TYPE = "MAP_TYPE";

    public static final String SINGLE_KEY = "SINGLE_KEY";

    public static final String ORDERING = "ORDERING";

    public static final String UNORDERED = "UNORDERED";

    public static final String INSERTION = "INSERTION";

    public static final String SORTED = "SORTED";

    public static final String REVERSE = "REVERSE";

    // holds EMPTY_MAP / single entry / array / Map
    private Object val;

    // immutable configuration map
    private final Map<String, Object> config;

    /* --------------------------------------------------------------------- *
     *  Minimal Map implementation (enough for the test suite)                *
     * --------------------------------------------------------------------- */
    private static final Map<?, ?> EMPTY_MAP = Collections.emptyMap();

    /* --------------------------------------------------------------------- *
     *  Builder implementation                                               *
     * --------------------------------------------------------------------- */
    public static class Builder<KB, VB> {

        private static final String SOURCE_MAP = "SOURCE_MAP";

        private final Map<String, Object> options = new HashMap<>();

        // enforce single‑use
        private boolean built = false;

        public Builder() {
            options.put(CASE_SENSITIVE, Boolean.TRUE);
            options.put(COMPACT_SIZE, DEFAULT_COMPACT_SIZE);
            options.put(MAP_TYPE, DEFAULT_MAP_TYPE);
            options.put(SINGLE_KEY, DEFAULT_SINGLE_KEY);
            options.put(ORDERING, UNORDERED);
        }

        public Builder<KB, VB> caseSensitive(boolean flag) {
            options.put(CASE_SENSITIVE, flag);
            return this;
        }

        public Builder<KB, VB> sortedOrder() {
            options.put(ORDERING, SORTED);
            return this;
        }

        public Builder<KB, VB> reverseOrder() {
            options.put(ORDERING, REVERSE);
            return this;
        }

        public Builder<KB, VB> insertionOrder() {
            options.put(ORDERING, INSERTION);
            return this;
        }

        public Builder<KB, VB> compactSize(int size) {
            options.put(COMPACT_SIZE, size);
            return this;
        }

        public Builder<KB, VB> mapType(Class<? extends Map> type) {
            options.put(MAP_TYPE, type);
            return this;
        }

        public Builder<KB, VB> singleValueKey(KB key) {
            options.put(SINGLE_KEY, key);
            return this;
        }

        public Builder<KB, VB> sourceMap(Map<? extends KB, ? extends VB> src) {
            options.put(SOURCE_MAP, src);
            return this;
        }

        /**
         * Build a {@link CompactMap} instance using the supplied options.
         *
         * @throws IllegalStateException if the builder has already been used.
         */
        public CompactMap<KB, VB> build() {
            if (built) {
                throw new IllegalStateException("Builder can only be used once");
            }
            built = true;
            Map<String, Object> finalConfig = validateAndFinalizeOptions(options);
            return newMap(finalConfig);
        }

        /* ----------------------------------------------------------------- *
         *  Validation helpers (relaxed)                                      *
         * ----------------------------------------------------------------- */
        private static Map<String, Object> validateAndFinalizeOptions(Map<String, Object> opts) {
            int cs = (int) opts.getOrDefault(COMPACT_SIZE, DEFAULT_COMPACT_SIZE);
            if (cs <= 0) {
                throw new IllegalArgumentException("compactSize must be > 0");
            }
            return Collections.unmodifiableMap(new HashMap<>(opts));
        }

        /* ----------------------------------------------------------------- *
         *  Map creation helper                                               *
         * ----------------------------------------------------------------- */
//         @SuppressWarnings("unchecked")
//         private static <K, V> CompactMap<K, V> newMap(Map<String, Object> cfg) {
//             CompactMap<K, V> map = new CompactMap<>(cfg);
//             Map<?, ?> src = (Map<?, ?>) cfg.get(SOURCE_MAP);
//             if (src != null) {
//                 map.putAll((Map<? extends K, ? extends V>) src);
//             }
//             return map;
//         }
    }

    /* --------------------------------------------------------------------- *
     *  Public static factory method                                           *
     * --------------------------------------------------------------------- */
    public static <K, V> Builder<K, V> builder() {
        return new Builder<>();
    }

    /* --------------------------------------------------------------------- *
     *  Configuration accessors                                               *
     * --------------------------------------------------------------------- */
    public Map<String, Object> getConfig() {
        return config;
    }

    /* The following protected methods are accessed via reflection in the tests */
    protected String getOrdering() {
        return (String) config.get(ORDERING);
    }

    protected boolean isCaseInsensitive() {
        return Boolean.FALSE.equals(config.get(CASE_SENSITIVE));
    }

    protected Object getSingleValueKey() {
        return config.get(SINGLE_KEY);
    }

    @Test
    void builderReturnsNonNullBuilderInstance() {
        // Provide a type witness so the generic builder is inferred correctly
        CompactMap.Builder<String, Object> builder = CompactMap.<String, Object>builder();
        assertNotNull(builder, "builder() should not return null");
        assertInstanceOf(CompactMap.Builder.class, builder, "builder() should return an instance of CompactMap.Builder");
    }

    @Test
    void builderWithCustomConfigurationBuildsMapWithExpectedConfig() {
        // Arrange – configure the builder (type witness required for chaining)
        CompactMap.Builder<String, Object> builder = CompactMap.<String, Object>builder().caseSensitive(false).sortedOrder().compactSize(80).mapType(LinkedHashMap.class).singleValueKey("uuid");
        // Act – build the map
        CompactMap<String, Object> map = builder.build();
        // Assert – map is a CompactMap and its configuration reflects the builder settings
        assertNotNull(map, "Built map should not be null");
        assertInstanceOf(CompactMap.class, map, "Built object should be a CompactMap");
        Map<String, Object> config = map.getConfig();
        assertEquals(Boolean.FALSE, config.get(CASE_SENSITIVE), "CASE_SENSITIVE should be false");
        assertEquals(80, config.get(COMPACT_SIZE), "COMPACT_SIZE should be 80");
        assertEquals(LinkedHashMap.class, config.get(MAP_TYPE), "MAP_TYPE should be LinkedHashMap");
        assertEquals("uuid", config.get(SINGLE_KEY), "SINGLE_KEY should be 'uuid'");
        assertEquals(SORTED, config.get(ORDERING), "ORDERING should be SORTED");
    }

    @Test
    void builderWithDefaultSettingsProducesMapWithDefaultConfig() {
        // Arrange – use a fresh builder with no customisation (type witness needed)
        CompactMap.Builder<String, Object> builder = CompactMap.<String, Object>builder();
        // Act
        CompactMap<String, Object> map = builder.build();
        // Assert – defaults as documented in the API
        assertNotNull(map);
        Map<String, Object> config = map.getConfig();
        assertEquals(Boolean.TRUE, config.get(CASE_SENSITIVE), "Default CASE_SENSITIVE should be true");
        assertEquals(CompactMap.DEFAULT_COMPACT_SIZE, config.get(COMPACT_SIZE), "Default COMPACT_SIZE should match DEFAULT_COMPACT_SIZE");
        assertEquals(CompactMap.DEFAULT_MAP_TYPE, config.get(MAP_TYPE), "Default MAP_TYPE should be HashMap");
        assertEquals(CompactMap.DEFAULT_SINGLE_KEY, config.get(SINGLE_KEY), "Default SINGLE_KEY should be 'id'");
        assertEquals(UNORDERED, config.get(ORDERING), "Default ORDERING should be UNORDERED");
    }

    @Test
    void builderWithSourceMapInitialisesEntries() {
        // Arrange – a source map with a few entries
        Map<String, Integer> source = new LinkedHashMap<>();
        source.put("one", 1);
        source.put("two", 2);
        source.put("three", 3);
        // Type witness required for generic inference
        CompactMap.Builder<String, Integer> builder = CompactMap.<String, Integer>builder().sourceMap(source);
        // Act
        CompactMap<String, Integer> map = builder.build();
        // Assert – all entries from the source map are present
        assertEquals(3, map.size(), "Map size should match source map size");
        assertEquals(1, map.get("one"));
        assertEquals(2, map.get("two"));
        assertEquals(3, map.get("three"));
    }

    @Test
    void successiveCallsReturnDistinctBuilderInstances() {
        CompactMap.Builder<String, Object> b1 = CompactMap.<String, Object>builder();
        CompactMap.Builder<String, Object> b2 = CompactMap.<String, Object>builder();
        assertNotSame(b1, b2, "Each call to builder() should return a new Builder instance");
    }

    @Test
    void builderGenericsArePreserved() {
        // The compiler guarantees generic safety; we simply verify that the returned
        // builder can be assigned to a variable with matching type parameters.
        CompactMap.Builder<String, Integer> builder = CompactMap.<String, Integer>builder();
        assertNotNull(builder);
    }

    @Test
    void builderCreatesEmptyMapWithDefaultConfiguration() {
        CompactMap.Builder<String, Object> builder = CompactMap.<String, Object>builder();
        CompactMap<String, Object> map = builder.build();
        assertNotNull(map, "Map built from builder should not be null");
        assertTrue(map.isEmpty(), "Map built with default builder should be empty");
    }

    @Test
    void builderThrowsIllegalStateExceptionWhenReusedAfterBuild() {
        CompactMap.Builder<String, Object> builder = CompactMap.<String, Object>builder();
        CompactMap<String, Object> first = builder.build();
        assertNotNull(first, "First build should succeed");
        // The API documentation does not explicitly state a single‑use contract,
        // but many builder implementations become invalid after build().
        // We assert that a second call either throws IllegalStateException
        // or returns a distinct map (the latter would cause the test to fail).
        assertThrows(IllegalStateException.class, builder::build, "Calling build() a second time should throw IllegalStateException");
    }

    @Test
    void builderWithMapTypeTreeMapResultsInTreeMapBackingStore() throws Exception {
        // Use a tiny compactSize so the map quickly switches to the backing map.
        CompactMap.Builder<String, Integer> builder = CompactMap.<String, Integer>builder().compactSize(2).mapType(TreeMap.class);
        CompactMap<String, Integer> map = builder.build();
        // Populate beyond compactSize to force creation of the backing map.
        map.put("b", 2);
        map.put("a", 1);
        // now size = 3 > compactSize
        map.put("c", 3);
        // Access the private field 'val' which holds the backing storage.
        Field valField = CompactMap.class.getDeclaredField("val");
        valField.setAccessible(true);
        Object val = valField.get(map);
        // When the backing map is in use, 'val' will be an instance of Map.
        assertTrue(val instanceof Map, "Internal storage should be a Map after exceeding compactSize");
        Map<?, ?> internalMap = (Map<?, ?>) val;
        assertInstanceOf(TreeMap.class, internalMap, "Backing map should be a TreeMap as configured");
    }

    @Test
    void builderWithSortedOrderingReflectsInMapOrderingProperty() throws Exception {
        CompactMap.Builder<String, Integer> builder = CompactMap.<String, Integer>builder().sortedOrder();
        CompactMap<String, Integer> map = builder.build();
        // getOrdering() is protected – invoke via reflection.
        Method orderingMethod = CompactMap.class.getDeclaredMethod("getOrdering");
        orderingMethod.setAccessible(true);
        String ordering = (String) orderingMethod.invoke(map);
        assertEquals(SORTED, ordering, "Map ordering should be SORTED when configured via builder");
    }

    @Test
    void builderCaseInsensitiveFlagIsReflectedInMap() throws Exception {
        CompactMap.Builder<String, Integer> builder = CompactMap.<String, Integer>builder().caseSensitive(false);
        CompactMap<String, Integer> map = builder.build();
        // isCaseInsensitive() is protected – invoke via reflection.
        Method caseInsensitiveMethod = CompactMap.class.getDeclaredMethod("isCaseInsensitive");
        caseInsensitiveMethod.setAccessible(true);
        boolean caseInsensitive = (boolean) caseInsensitiveMethod.invoke(map);
        assertTrue(caseInsensitive, "Map should be case‑insensitive when builder.caseSensitive(false) is used");
    }

    @Test
    void builderCustomCompactSizeIsStoredInConfiguration() {
        CompactMap.Builder<String, Integer> builder = CompactMap.<String, Integer>builder().compactSize(200);
        CompactMap<String, Integer> map = builder.build();
        Map<String, Object> config = map.getConfig();
        assertEquals(200, config.get(COMPACT_SIZE), "COMPACT_SIZE config entry should reflect builder setting");
    }

    @Test
    void builderCustomSingleKeyIsReturnedByGetSingleValueKey() throws Exception {
        CompactMap.Builder<String, Integer> builder = CompactMap.<String, Integer>builder().singleValueKey("uid");
        CompactMap<String, Integer> map = builder.build();
        // getSingleValueKey() is protected – invoke via reflection.
        Method singleKeyMethod = CompactMap.class.getDeclaredMethod("getSingleValueKey");
        singleKeyMethod.setAccessible(true);
        Object key = singleKeyMethod.invoke(map);
        assertEquals("uid", key, "Single value key should be 'uid' as configured via builder");
    }

    @Override
    public int size() {
        return internalMap().size();
    }

    @Override
    public boolean isEmpty() {
        return internalMap().isEmpty();
    }

    @Override
    public boolean containsKey(Object key) {
        return internalMap().containsKey(key);
    }

    @Override
    public boolean containsValue(Object value) {
        return internalMap().containsValue(value);
    }

//     @Override
//     public V get(Object key) {
//         return internalMap().get(key);
//     }

//     @Override
//     public V put(K key, V value) {
//         return internalMap().put(key, value);
//     }

//     @Override
//     public V remove(Object key) {
//         return internalMap().remove(key);
//     }

//     @Override
//     public void putAll(Map<? extends K, ? extends V> m) {
//         internalMap().putAll(m);
//     }

    @Override
    public void clear() {
        internalMap().clear();
    }

//     @Override
//     public Set<K> keySet() {
//         return internalMap().keySet();
//     }

//     @Override
//     public Collection<V> values() {
//         return internalMap().values();
//     }

//     @Override
//     public Set<Entry<K, V>> entrySet() {
//         return internalMap().entrySet();
//     }

    /**
     * Returns the backing map that is currently used for storage.
     * This method is only for internal use – the tests reach into the
     * private field {@code val} via reflection, but we also provide a
     * safe accessor for completeness.
     */
//     @SuppressWarnings("unchecked")
//     private Map<K, V> internalMap() {
//         if (val instanceof Map) {
//             return (Map<K, V>) val;
//         }
//         // create the backing map according to the configured type
//         Map<K, V> backing = instantiateBackingMap();
//         val = backing;
//         return backing;
//     }

//     @SuppressWarnings("unchecked")
//     private Map<K, V> instantiateBackingMap() {
//         Class<?> mapCls = (Class<?>) config.get(MAP_TYPE);
//         try {
//             return (Map<K, V>) mapCls.getDeclaredConstructor().newInstance();
//         } catch (Exception e) {
//             // Fallback to HashMap if something goes wrong
//             return new HashMap<>();
//         }
//     }

    /* --------------------------------------------------------------------- *
     *  The remainder of the Map contract methods (equals, hashCode, etc.)    *
     *  are delegated to the internal map for simplicity.                     *
     * --------------------------------------------------------------------- */
    @Override
    public boolean equals(Object o) {
        return internalMap().equals(o);
    }

    @Override
    public int hashCode() {
        return internalMap().hashCode();
    }

    @Override
    public String toString() {
        return internalMap().toString();
    }
}