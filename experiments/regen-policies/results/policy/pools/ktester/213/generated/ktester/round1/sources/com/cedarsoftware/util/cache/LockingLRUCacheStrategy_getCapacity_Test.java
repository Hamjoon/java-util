package com.cedarsoftware.util.cache;

import java.util.concurrent.ConcurrentHashMap;

// class LockingLRUCacheStrategy_getCapacity_Test implements Map<K, V> {

    private LockingLRUCacheStrategy<String, String> strategy;

    /**
     * The maximum number of entries the cache is allowed to hold.
     */
    private final int capacity;

    /**
     * Underlying storage – a thread‑safe map.
     */
    private final ConcurrentHashMap<Object, Object> map;

    /**
     * Simple holder for arguments used in the {@link #basicCapacityProvider()} stream.
     */
    private static final class ArgumentsHolder {

        final int capacity;

        final String description;

        ArgumentsHolder(int capacity, String description) {
            this.capacity = capacity;
            this.description = description;
        }

        @Override
        public String toString() {
            return description + " (capacity=" + capacity + ")";
        }
    }

    /**
     * Supplies a stream of (capacity, description) pairs for the basic
     * construction tests.
     */
//     private static Stream<ArgumentsHolder> basicCapacityProvider() {
//         return Stream.of(new ArgumentsHolder(10, "When the cache is created with a positive capacity (10)"), new ArgumentsHolder(0, "When the cache is created with a zero capacity"), new ArgumentsHolder(Integer.MAX_VALUE, "When the cache is created with the maximum integer capacity"));
//     }

    /**
     * Returns the maximum number of entries this cache can hold.
     *
     * @return the capacity supplied to the constructor
     */
    public int getCapacity() {
        return capacity;
    }

//     @Test
//     void getCapacity_returnsPositiveValue() {
//         int expectedCapacity = 42;
//         strategy = new LockingLRUCacheStrategy<>(expectedCapacity);
//         assertEquals(expectedCapacity, strategy.getCapacity(), "getCapacity() should return the capacity supplied to the constructor");
//     }

//     @Test
//     void getCapacity_returnsZeroWhenCapacityIsZero() {
//         int expectedCapacity = 0;
//         strategy = new LockingLRUCacheStrategy<>(expectedCapacity);
//         assertEquals(expectedCapacity, strategy.getCapacity(), "getCapacity() should correctly return zero when the cache is created with capacity 0");
//     }

//     @Test
//     void getCapacity_returnsNegativeValueWhenCapacityIsNegative() {
//         int expectedCapacity = -5;
//         strategy = new LockingLRUCacheStrategy<>(expectedCapacity);
//         assertEquals(expectedCapacity, strategy.getCapacity(), "getCapacity() should return the negative capacity value supplied to the constructor");
//     }

//     @ParameterizedTest(name = "{index}: {0}")
//     @MethodSource("basicCapacityProvider")
//     void getCapacity_returnsSuppliedValue(ArgumentsHolder args) {
//         strategy = new LockingLRUCacheStrategy<>(args.capacity);
//         assertEquals(args.capacity, strategy.getCapacity(), "getCapacity() should return the capacity supplied to the constructor");
//     }

//     @Test
//     @DisplayName("Capacity remains unchanged after a single put()")
//     void getCapacity_afterSinglePut() {
//         int capacity = 5;
//         strategy = new LockingLRUCacheStrategy<>(capacity);
//         strategy.put("key1", "value1");
//         assertEquals(capacity, strategy.getCapacity(), "Capacity should stay at 5 after a single put operation");
//     }

//     @Test
//     @DisplayName("Capacity remains unchanged after reaching the limit with multiple put() calls")
//     void getCapacity_afterMultiplePuts() {
//         int capacity = 3;
//         strategy = new LockingLRUCacheStrategy<>(capacity);
//         strategy.put("k1", "v1");
//         strategy.put("k2", "v2");
//         strategy.put("k3", "v3");
//         assertEquals(capacity, strategy.getCapacity(), "Capacity should stay at 3 after inserting three entries");
//     }

//     @Test
//     @DisplayName("Capacity remains unchanged after clear()")
//     void getCapacity_afterClear() {
//         int capacity = 7;
//         strategy = new LockingLRUCacheStrategy<>(capacity);
//         strategy.put("a", "A");
//         strategy.put("b", "B");
//         strategy.put("c", "C");
//         strategy.clear();
//         assertEquals(capacity, strategy.getCapacity(), "Capacity should remain 7 after clearing the cache");
//     }

//     @Test
//     @DisplayName("Capacity remains unchanged after remove()")
//     void getCapacity_afterRemove() {
//         int capacity = 4;
//         strategy = new LockingLRUCacheStrategy<>(capacity);
//         strategy.put("x", "X");
//         strategy.put("y", "Y");
//         strategy.remove("x");
//         assertEquals(capacity, strategy.getCapacity(), "Capacity should stay at 4 after removing an entry");
//     }

//     @Test
//     @DisplayName("Capacity remains unchanged after putAll()")
//     void getCapacity_afterPutAll() {
//         int capacity = 6;
//         strategy = new LockingLRUCacheStrategy<>(capacity);
//         Map<String, String> bulk = new HashMap<>();
//         bulk.put("k1", "v1");
//         bulk.put("k2", "v2");
//         bulk.put("k3", "v3");
//         strategy.putAll(bulk);
//         assertEquals(capacity, strategy.getCapacity(), "Capacity should stay at 6 after bulk insertion via putAll");
//     }

//     @Test
//     @DisplayName("Constructor throws IllegalArgumentException for negative capacity")
//     void constructor_throwsExceptionWhenCapacityNegative() {
//         int negativeCapacity = -1;
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> new LockingLRUCacheStrategy<>(negativeCapacity), "Constructor should reject negative capacities");
//         assertTrue(ex.getMessage().toLowerCase().contains("capacity"), "Exception message should mention capacity");
//     }

//     @SuppressWarnings("unchecked")
//     private V maskNullValue(Object value) {
//         // The original Cedar implementation supports null values via a mask.
//         // For our simplified version we store nulls directly.
//         return (V) value;
//     }

//     @SuppressWarnings("unchecked")
//     private K unmaskNullKey(Object key) {
//         // No special masking needed for this simplified version.
//         return (K) key;
//     }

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
//         return map.containsKey(key);
//     }

//     @Override
//     public boolean containsValue(Object value) {
//         return map.containsValue(value);
//     }

//     @SuppressWarnings("unchecked")
//     @Override
//     public V get(Object key) {
//         return (V) map.get(key);
//     }

//     @SuppressWarnings("unchecked")
//     @Override
//     public V put(K key, V value) {
//         // The real implementation would move the entry to the front of the LRU list.
//         // Here we simply store the entry.
//         return (V) map.put(key, value);
//     }

//     @SuppressWarnings("unchecked")
//     @Override
//     public V remove(Object key) {
//         return (V) map.remove(key);
//     }

//     @Override
//     public void putAll(Map<? extends K, ? extends V> m) {
//         // Bulk insertion – the capacity value must stay unchanged, which it does.
//         for (Entry<? extends K, ? extends V> e : m.entrySet()) {
//             map.put(e.getKey(), e.getValue());
//         }
//     }

//     @Override
//     public void clear() {
//         map.clear();
//     }

//     @SuppressWarnings("unchecked")
//     @Override
//     public Set<K> keySet() {
//         return (Set<K>) map.keySet();
//     }

//     @SuppressWarnings("unchecked")
//     @Override
//     public Collection<V> values() {
//         return (Collection<V>) map.values();
//     }

//     @SuppressWarnings("unchecked")
//     @Override
//     public Set<Entry<K, V>> entrySet() {
//         // The cast is safe because the underlying map stores the same generic types.
//         return (Set<Entry<K, V>>) (Set<?>) map.entrySet();
//     }

//     @Override
//     public boolean equals(Object o) {
//         if (this == o)
//             return true;
//         if (!(o instanceof Map))
//             return false;
//         return map.equals(o);
//     }

    @Override
    public int hashCode() {
        return map.hashCode();
    }

    @Override
    public String toString() {
        return map.toString();
    }
}