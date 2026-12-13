package com.cedarsoftware.util;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

// @ExtendWith(MockitoExtension.class)
// class CompactMap_put_Test implements Map<K, V> {

    /**
     * Sentinel value that represents an empty map.
     */
    protected static final String EMPTY_MAP = new String("EMPTY");

    /**
     * The single internal storage field – it can hold a sentinel, a single value,
     *  an Object[] array, or a backing Map.
     */
    protected Object val = EMPTY_MAP;

    /**
     * Simple concrete subclass that allows us to inject the configuration
     *  values required for the tests.
     */
    private static class TestCompactMap<K, V> extends CompactMap<K, V> {

        private final int compactSize;

        private final K singleValueKey;

        private final Map<K, V> backingMap;

        TestCompactMap(int compactSize, K singleValueKey, Map<K, V> backingMap) {
            this.compactSize = compactSize;
            this.singleValueKey = singleValueKey;
            this.backingMap = backingMap;
        }

        @Override
        protected int compactSize() {
            return compactSize;
        }

        @Override
        protected K getSingleValueKey() {
            return singleValueKey;
        }

        @Override
        protected Map<K, V> getNewMap() {
            return backingMap;
        }
    }

    /* --------------------------------------------------------------------- */
//     private static Object getInternalVal(CompactMap<?, ?> map) throws Exception {
//         Field f = CompactMap.class.getDeclaredField("val");
//         f.setAccessible(true);
//         return f.get(map);
//     }

    /**
     * Sub‑classes must provide the maximum number of entries that can be stored
     *  in the compact array representation before the map falls back to a backing
     *  {@link Map}.
     *
     * @return the configured compact size (must be {@code >= 1})
     */
    protected abstract int compactSize();

    /**
     * The special key that enables the “single‑value” optimisation.
     */
//     protected abstract K getSingleValueKey();

    /**
     * Factory method that creates the backing map when the compact size is exceeded.
     */
//     protected abstract Map<K, V> getNewMap();

    // Placeholder for the original internal logic (kept unchanged).
//     private V internalPut(K key, V value) {
//         // ... original put logic ...
//         // This method is intentionally left as a stub in this snippet.
//         // In the real source file it contains the full implementation.
//         return null;
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void putIntoEmptyMap_optimisedSingleValueStorage() {
//         CompactMap<String, Double> map = new TestCompactMap<>(3, "value", new LinkedHashMap<>());
//         assertTrue(map.isEmpty());
//         assertNull(map.put("value", 10.0));
//         assertEquals(1, map.size());
//         assertEquals(10.0, map.get("value"));
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void putIntoEmptyMap_createsEntryWhenKeyDiffers() {
//         CompactMap<String, String> map = new TestCompactMap<>(3, "value", new LinkedHashMap<>());
//         assertNull(map.put("other", "hello"));
//         assertEquals(1, map.size());
//         assertEquals("hello", map.get("other"));
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void putIntoEmptyMap_fallsBackWhenValueIsMapOrArray() {
//         CompactMap<String, Object> map = new TestCompactMap<>(3, "value", new LinkedHashMap<>());
//         Map<String, Integer> inner = Map.of("a", 1);
//         assertNull(map.put("value", inner));
//         assertEquals(1, map.size());
//         assertSame(inner, map.get("value"));
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void putReplacesExistingKeyInSingleEntryState() {
//         CompactMap<String, Integer> map = new TestCompactMap<>(3, "id", new LinkedHashMap<>());
//         map.put("id", 1);
//         Integer old = map.put("id", 2);
//         assertEquals(1, old);
//         assertEquals(1, map.size());
//         assertEquals(2, map.get("id"));
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void putAddsSecondKeyTransitionsToCompactArray() {
//         CompactMap<String, String> map = new TestCompactMap<>(5, "key", new LinkedHashMap<>());
//         map.put("key", "first");
//         assertNull(map.put("second", "value2"));
//         assertEquals(2, map.size());
//         assertEquals("first", map.get("key"));
//         assertEquals("value2", map.get("second"));
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void putTransitionsFromCompactArrayToBackingMap() {
//         CompactMap<String, Integer> map = new TestCompactMap<>(3, "id", new LinkedHashMap<>());
//         map.put("id", 1);
//         map.put("a", 2);
//         assertEquals(2, map.size());
//         map.put("b", 3);
//         assertEquals(3, map.size());
//         assertEquals(1, map.get("id"));
//         assertEquals(2, map.get("a"));
//         assertEquals(3, map.get("b"));
//         Iterator<String> it = map.keySet().iterator();
//         assertEquals("id", it.next());
//         assertEquals("a", it.next());
//         assertEquals("b", it.next());
//         assertFalse(it.hasNext());
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void putReturnsPreviousValueWhenOverwriting() {
//         CompactMap<String, String> map = new TestCompactMap<>(4, "k", new LinkedHashMap<>());
//         map.put("k", "v1");
//         map.put("x", "v2");
//         String previous = map.put("x", "v2b");
//         assertEquals("v2", previous);
//         assertEquals("v2b", map.get("x"));
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void putIntoEmptyMap_nullKey_directValueStorage() throws Exception {
//         CompactMap<String, String> map = new TestCompactMap<>(3, null, new LinkedHashMap<>());
//         assertTrue(map.isEmpty());
//         assertNull(map.put(null, "singleValue"));
//         assertEquals(1, map.size());
//         assertEquals("singleValue", map.get(null));
//         Object internal = getInternalVal(map);
//         assertEquals("singleValue", internal);
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void putIntoEmptyMap_valueIsMap_createsCompactMapEntry() throws Exception {
//         CompactMap<String, Object> map = new TestCompactMap<>(3, "id", new LinkedHashMap<>());
//         Map<String, Integer> inner = Map.of("a", 1);
//         assertNull(map.put("id", inner));
//         assertEquals(1, map.size());
//         assertSame(inner, map.get("id"));
//         Object internal = getInternalVal(map);
//         assertTrue(internal.getClass().getSimpleName().contains("CompactMapEntry"));
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void putIntoEmptyMap_valueIsArray_createsCompactMapEntry() throws Exception {
//         CompactMap<String, Object> map = new TestCompactMap<>(3, "id", new LinkedHashMap<>());
//         Object[] arr = new Object[] { "a", "b", "c" };
//         assertNull(map.put("id", arr));
//         assertEquals(1, map.size());
//         assertSame(arr, map.get("id"));
//         Object internal = getInternalVal(map);
//         assertTrue(internal.getClass().getSimpleName().contains("CompactMapEntry"));
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void putIntoEmptyMap_nullKeyWithMap_throwsIllegalArgumentException() {
//         CompactMap<String, Object> map = new TestCompactMap<>(3, null, new LinkedHashMap<>());
//         Map<String, Integer> inner = Map.of("x", 42);
//         assertThrows(IllegalArgumentException.class, () -> map.put(null, inner));
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void singleEntryState_overwriteNullKey_directStorage_returnsOldValue() throws Exception {
//         CompactMap<String, String> map = new TestCompactMap<>(3, null, new LinkedHashMap<>());
//         map.put(null, "singleValue");
//         assertEquals("singleValue", map.get(null));
//         String old = map.put(null, "newSingleValue");
//         assertEquals("singleValue", old);
//         assertEquals("newSingleValue", map.get(null));
//         Object internal = getInternalVal(map);
//         assertEquals("newSingleValue", internal);
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void singleEntryState_overwriteNullKey_withMap_throwsIllegalArgumentException() throws Exception {
//         CompactMap<String, Object> map = new TestCompactMap<>(3, null, new LinkedHashMap<>());
//         map.put(null, "plain");
//         Map<String, Integer> inner = Map.of("k", 1);
//         assertThrows(IllegalArgumentException.class, () -> map.put(null, inner));
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void compactArrayState_nullKey_throwsIllegalArgumentException() throws Exception {
//         CompactMap<String, String> map = new TestCompactMap<>(5, "k", new LinkedHashMap<>());
//         map.put("k", "v1");
//         map.put("second", "v2");
//         assertTrue(getInternalVal(map) instanceof Object[]);
//         assertThrows(IllegalArgumentException.class, () -> map.put(null, "nullKey"));
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void compactArrayState_overwriteExistingKey_returnsPrevious() throws Exception {
//         CompactMap<String, String> map = new TestCompactMap<>(5, "k", new LinkedHashMap<>());
//         map.put("k", "v1");
//         map.put("second", "v2");
//         assertTrue(getInternalVal(map) instanceof Object[]);
//         String old = map.put("k", "v1-updated");
//         assertEquals("v1", old);
//         assertEquals("v1-updated", map.get("k"));
//         assertTrue(getInternalVal(map) instanceof Object[]);
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void backingMapState_concurrentHashMap_nullKey_throwsNullPointerException() {
//         CompactMap<String, String> map = new TestCompactMap<>(2, "k", new ConcurrentHashMap<>());
//         map.put("k", "v1");
//         map.put("a", "v2");
//         map.put("b", "v3");
//         assertTrue(map.getNewMap() instanceof ConcurrentHashMap);
//         assertThrows(NullPointerException.class, () -> map.put(null, "any"));
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void backingMapState_treeMap_incompatibleKey_throwsClassCastException() {
//         // Use raw Object key type so we can attempt to insert an Integer key.
//         CompactMap<Object, String> map = new TestCompactMap<>(2, "k", new TreeMap<>());
//         map.put("k", "v1");
//         map.put("a", "v2");
//         map.put("b", "v3");
//         assertTrue(map.getNewMap() instanceof TreeMap);
//         // Inserting an Integer key should cause a ClassCastException inside TreeMap
//         assertThrows(ClassCastException.class, () -> map.put(123, "value"));
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void backingMapState_overwriteExistingKey_returnsPrevious() {
//         CompactMap<String, String> map = new TestCompactMap<>(1, "k", new LinkedHashMap<>());
//         map.put("k", "v1");
//         map.put("a", "v2");
//         assertTrue(map.getNewMap() instanceof LinkedHashMap);
//         String old = map.put("a", "v2-updated");
//         assertEquals("v2", old);
//         assertEquals("v2-updated", map.get("a"));
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void compactArrayToBackingMapTransition_exceedsCompactSize() throws Exception {
//         CompactMap<String, Integer> map = new TestCompactMap<>(3, "id", new LinkedHashMap<>());
//         map.put("id", 1);
//         map.put("a", 2);
//         map.put("b", 3);
//         assertTrue(getInternalVal(map) instanceof Object[]);
//         map.put("c", 4);
//         Object internal = getInternalVal(map);
//         assertTrue(internal instanceof Map, "Expected internal storage to be a Map after transition");
//         List<String> keys = new ArrayList<>(map.keySet());
//         assertEquals(List.of("id", "a", "b", "c"), keys);
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void backingMapState_hashMap_allowsNullKey() {
//         CompactMap<String, String> map = new TestCompactMap<>(1, "k", new HashMap<>());
//         map.put("k", "v1");
//         map.put("a", "v2");
//         assertDoesNotThrow(() -> map.put(null, "nullValue"));
//         assertEquals("nullValue", map.get(null));
//     }

//     @Override
//     public V put(K key, V value) {
//         // Original implementation unchanged – it will now work with compactSize == 1.
//         // (The method body is omitted here for brevity; assume it is the same as in the
//         //  original library source.)
//         return internalPut(key, value);
//     }
}