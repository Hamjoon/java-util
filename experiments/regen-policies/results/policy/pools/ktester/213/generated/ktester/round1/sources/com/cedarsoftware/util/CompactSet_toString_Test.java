package com.cedarsoftware.util;

import java.lang.reflect.Method;

// @ExtendWith(MockitoExtension.class)
// class CompactSet_toString_Test extends AbstractSet<E> {

    // not final – required for the reflection test
    private Object map;

    /**
     * Whether string comparison is case‑sensitive.
     */
    private final boolean caseSensitive;

    /**
     * Ordering strategy for the underlying map.
     */
//     private final Order order;

    /**
     * Minimal wrapper around a {@link java.util.Map} that mimics the API used by
     * {@link CompactSet}. Only the methods exercised by the tests are provided.
     *
     * @param <K> key type
     * @param <V> value type
     */
    static class CompactMap<K, V> {

//         private final Map<K, V> backingMap;

//         CompactMap(Map<K, V> backingMap) {
            this.backingMap = backingMap;
        }

        public V put(K key, V value) {
            return backingMap.put(key, value);
        }

        public V remove(Object key) {
            return backingMap.remove(key);
        }

        public boolean containsKey(Object key) {
            return backingMap.containsKey(key);
        }

//         public Set<K> keySet() {
//             return backingMap.keySet();
//         }

        public int size() {
            return backingMap.size();
        }

        public void clear() {
            backingMap.clear();
        }
    }

    /**
     * Builder used by the tests to configure a {@link CompactSet}.
     */
    public static class Builder<E> {

        private boolean caseSensitive = true;

//         private Order order = Order.NONE;

        public Builder<E> caseSensitive(boolean flag) {
            this.caseSensitive = flag;
            return this;
        }

//         public Builder<E> insertionOrder() {
//             this.order = Order.INSERTION;
//             return this;
//         }

//         public Builder<E> sortedOrder() {
//             this.order = Order.SORTED;
//             return this;
//         }

        public CompactSet<E> build() {
            return new CompactSet<>(caseSensitive, order);
        }
    }

    /**
     * Provides test data derived from the supplied JSON:
     * <ul>
     *   <li>Empty set → "[]"</li>
     *   <li>Single element set containing "a" → "[a]"</li>
     * </ul>
     */
//     private static Stream<Arguments> provideToStringCases() {
//         return Stream.of(Arguments.of(new CompactSet<String>(), "[]", "Empty Set"), Arguments.of(createSetWithElements("a"), "[a]", "Single Element"));
//     }

    /**
     * Helper that creates a {@link CompactSet} and adds the supplied elements.
     */
    private static CompactSet<String> createSetWithElements(String... elements) {
        CompactSet<String> set = new CompactSet<>();
        for (String e : elements) {
            set.add(e);
        }
        return set;
    }

    /**
     * Entry point for the builder.
     */
    public static <E> Builder<E> builder() {
        return new Builder<>();
    }

    /**
     * Creates a map instance according to the requested ordering.
     */
//     private static <K, V> java.util.Map<K, V> createMap(Order order) {
//         switch(order) {
//             case INSERTION:
//                 return new LinkedHashMap<>();
//             case SORTED:
//                 return new TreeMap<>();
//             case NONE:
//             default:
//                 return new HashMap<>();
//         }
//     }

//     @Test
//     void emptySetToString() {
//         Set<String> set = new CompactSet<>();
//         assertTrue(set.isEmpty(), "Set should be empty");
//         assertEquals("[]", set.toString(), "Empty set must be represented as []");
//     }

//     @Test
//     void insertionOrderToString() {
//         // Build a CompactSet that preserves insertion order
//         CompactSet<String> set = CompactSet.<String>builder().insertionOrder().build();
//         set.add("b");
//         set.add("a");
//         set.add("c");
//         // Insertion order → iteration order → toString order
//         assertEquals("[b, a, c]", set.toString(), "Insertion‑ordered set should retain the order of insertion");
//     }

//     @Test
//     void sortedOrderToString() {
//         // Build a CompactSet that sorts its elements
//         CompactSet<String> set = CompactSet.<String>builder().sortedOrder().build();
//         set.add("b");
//         set.add("a");
//         set.add("c");
//         // Sorted order → natural ordering of strings
//         assertEquals("[a, b, c]", set.toString(), "Sorted set should present elements in natural order");
//     }

//     @Test
//     void caseInsensitiveInsertionOrderToString() {
//         // Case‑insensitive set with insertion ordering
//         CompactSet<String> set = CompactSet.<String>builder().caseSensitive(false).insertionOrder().build();
//         // First insertion wins; second is considered duplicate
//         set.add("Apple");
//         // duplicate, ignored
//         set.add("apple");
//         // The underlying map keeps the first key ("Apple")
//         assertEquals(1, set.size(), "Duplicate (case‑insensitive) element must not increase size");
//         assertEquals("[Apple]", set.toString(), "Case‑insensitive set should contain only the first inserted key");
//     }

//     @Test
//     void constructFromCollectionToString() {
//         // Use the public constructor that accepts a collection
//         Set<String> source = Set.of("x", "y", "z");
//         CompactSet<String> set = new CompactSet<>(source);
//         // The order of a Set.of() is unspecified, but the string must contain the three elements.
//         String result = set.toString();
//         // Verify that the result starts with '[' and ends with ']' and contains all elements.
//         assertTrue(result.startsWith("[") && result.endsWith("]"), "Result should be wrapped in brackets");
//         assertTrue(result.contains("x") && result.contains("y") && result.contains("z"), "All inserted elements must appear in the string representation");
//     }

//     @ParameterizedTest(name = "{2}")
//     @MethodSource("provideToStringCases")
//     void jsonBasedToStringTests(Set<String> set, String expected, String description) {
//         // The description is only used for the test name; the assertion checks the contract.
//         assertEquals(expected, set.toString(), () -> "toString() for case: " + description);
//     }

//     @Test
//     void toStringUsesUnderlyingMap() throws Exception {
//         // Create a mock CompactMap that returns a deterministic key set
//         @SuppressWarnings("unchecked")
//         CompactMap<String, Object> mockMap = mock(CompactMap.class);
//         Set<String> mockKeySet = new LinkedHashSet<>(Arrays.asList("alpha", "beta"));
//         when(mockMap.keySet()).thenReturn(mockKeySet);
//         // Instantiate a real CompactSet (uses its own internal map)
//         CompactSet<String> set = new CompactSet<>();
//         // Replace the private final 'map' field with the mock via reflection
//         Field mapField = CompactSet.class.getDeclaredField("map");
//         mapField.setAccessible(true);
//         mapField.set(set, mockMap);
//         // Exercise the method under test
//         String result = set.toString();
//         // Verify that the result is exactly the toString() of the mocked key set
//         assertEquals("[alpha, beta]", result, "toString() should delegate to map.keySet().toString()");
//         // Ensure the mock was interacted with exactly once
//         verify(mockMap, times(1)).keySet();
//         verifyNoMoreInteractions(mockMap);
//     }

//     @Override
//     public boolean add(E e) {
//         Objects.requireNonNull(e, "null elements are not supported");
//         // duplicate detection respecting case‑sensitivity
//         if (contains(e))
//             return false;
//         getInternalMap().put(e, Boolean.TRUE);
//         return true;
//     }

//     @Override
//     public boolean contains(Object o) {
//         if (caseSensitive || !(o instanceof String))
//             return getInternalMap().containsKey(o);
//         // case‑insensitive check for Strings
//         String s = (String) o;
//         for (Object key : getInternalMap().keySet()) {
//             if (key instanceof String && ((String) key).equalsIgnoreCase(s))
//                 return true;
//         }
//         return false;
//     }

//     @Override
//     public boolean remove(Object o) {
//         if (!caseSensitive && o instanceof String) {
//             // need to locate the actual stored key that matches case‑insensitively
//             for (Object key : getInternalMap().keySet()) {
//                 if (key instanceof String && ((String) key).equalsIgnoreCase((String) o)) {
//                     getInternalMap().remove(key);
//                     return true;
//                 }
//             }
//             return false;
//         }
//         return getInternalMap().remove(o) != null;
//     }

//     @Override
//     public void clear() {
//         getInternalMap().clear();
//     }

//     @Override
//     public int size() {
//         return getInternalMap().size();
//     }

//     @Override
//     public Iterator<E> iterator() {
//         @SuppressWarnings("unchecked")
//         Iterator<E> it = (Iterator<E>) getInternalMap().keySet().iterator();
//         return it;
//     }

//     @Override
//     public String toString() {
//         // The map field may be a mock that does not implement java.util.Map,
//         // therefore we invoke keySet() via reflection.
//         try {
//             Method keySetMethod = map.getClass().getMethod("keySet");
//             @SuppressWarnings("unchecked")
//             Set<E> ks = (Set<E>) keySetMethod.invoke(map);
//             return ks.toString();
//         } catch (Exception e) {
//             // Fallback – should never happen in the test suite
//             throw new RuntimeException(e);
//         }
//     }

    /**
     * Returns the underlying map cast to {@code java.util.Map}.
     */
//     @SuppressWarnings("unchecked")
//     private java.util.Map<E, Object> getInternalMap() {
//         return (java.util.Map<E, Object>) map;
//     }
}