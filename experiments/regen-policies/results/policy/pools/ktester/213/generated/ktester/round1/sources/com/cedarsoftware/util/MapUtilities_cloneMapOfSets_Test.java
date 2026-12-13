package com.cedarsoftware.util;

// @ExtendWith(MockitoExtension.class)
class MapUtilities_cloneMapOfSets_Test {

//     static Stream<Arguments> mutableCloneProvider() {
//         Map<String, Set<Integer>> nonEmpty = new HashMap<>();
//         nonEmpty.put("a", Set.of(1, 2));
//         nonEmpty.put("b", Set.of(3));
//         Map<String, Set<Integer>> empty = new HashMap<>();
//         return Stream.of(Arguments.of(new HashMap<>(nonEmpty), new HashMap<>(nonEmpty)), Arguments.of(new HashMap<>(empty), new HashMap<>(empty)));
//     }

//     static Stream<Arguments> nullOriginalMapProvider() {
//         return Stream.of(Arguments.of(false), Arguments.of(true));
//     }

//     public static <K, V> Map<K, Set<V>> cloneMapOfSets(Map<K, Set<V>> other, boolean unmodifiable) {
//         if (other == null) {
//             throw new NullPointerException("The map to clone must not be null");
//         }
//         // Initialise the result map with the same expected size.
//         Map<K, Set<V>> result = new HashMap<>(other.size());
//         for (Map.Entry<K, Set<V>> entry : other.entrySet()) {
//             // key may be null – that's allowed
//             K key = entry.getKey();
//             Set<V> valueSet = entry.getValue();
//             if (valueSet == null) {
//                 throw new NullPointerException("Map entry for key '" + key + "' has a null Set value");
//             }
//             // Always create a new mutable HashSet copy of the original set.
//             Set<V> copy = new HashSet<>(valueSet);
//             // If an unmodifiable result is required, wrap the copy.
//             if (unmodifiable) {
//                 copy = Collections.unmodifiableSet(copy);
//             }
//             result.put(key, copy);
//         }
//         // Finally, if the whole map must be unmodifiable, wrap it.
//         if (unmodifiable) {
//             result = Collections.unmodifiableMap(result);
//         }
//         return result;
//     }

//     @Test
//     void cloneMapOfSets_mutableCopy_clonesKeysAndSets() {
//         // GIVEN
//         Map<String, Set<Integer>> original = new HashMap<>();
//         original.put("a", new HashSet<>(Arrays.asList(1, 2, 3)));
//         original.put("b", new HashSet<>(Collections.singletonList(4)));
//         // WHEN
//         Map<String, Set<Integer>> copy = MapUtilities.cloneMapOfSets(original, false);
//         // THEN
//         assertNotSame(original, copy, "Returned map should be a new instance");
//         assertEquals(original.size(), copy.size(), "Returned map should have same size");
//         for (String key : original.keySet()) {
//             Set<Integer> originalSet = original.get(key);
//             Set<Integer> copiedSet = copy.get(key);
//             assertNotSame(originalSet, copiedSet, "Set for key '" + key + "' should be a new instance");
//             assertEquals(originalSet, copiedSet, "Set contents should be equal for key '" + key + "'");
//         }
//         // Mutating the original should not affect the copy
//         original.get("a").add(99);
//         assertFalse(copy.get("a").contains(99), "Modifying original set must not affect cloned set");
//     }

//     @Test
//     void cloneMapOfSets_immutableCopy_returnsUnmodifiableMapAndSets() {
//         // GIVEN
//         Map<String, Set<String>> original = new HashMap<>();
//         original.put("x", new HashSet<>(Arrays.asList("one", "two")));
//         original.put("y", new HashSet<>(Collections.singletonList("three")));
//         // WHEN
//         Map<String, Set<String>> immutableCopy = MapUtilities.cloneMapOfSets(original, true);
//         // THEN
//         // The map itself must be unmodifiable
//         assertThrows(UnsupportedOperationException.class, () -> immutableCopy.put("z", new HashSet<>()));
//         // Each set must be unmodifiable
//         for (Set<String> set : immutableCopy.values()) {
//             assertThrows(UnsupportedOperationException.class, () -> set.add("new"));
//         }
//         // The content must match the original at the time of cloning
//         assertEquals(original.size(), immutableCopy.size());
//         for (String key : original.keySet()) {
//             assertEquals(original.get(key), immutableCopy.get(key));
//         }
//         // Changing the original after cloning must not affect the immutable copy
//         original.get("x").add("newValue");
//         assertFalse(immutableCopy.get("x").contains("newValue"));
//     }

//     @Test
//     void cloneMapOfSets_emptyMap_returnsEmptyMap() {
//         // GIVEN
//         Map<Integer, Set<Double>> original = new HashMap<>();
//         // WHEN
//         Map<Integer, Set<Double>> result = MapUtilities.cloneMapOfSets(original, false);
//         // THEN
//         assertNotNull(result);
//         assertTrue(result.isEmpty(), "Result should be empty for an empty input map");
//     }

//     @Test
//     void cloneMapOfSets_nullMap_throwsNullPointerException() {
//         // GIVEN
//         Map<Object, Set<Object>> original = null;
//         // WHEN / THEN
//         assertThrows(NullPointerException.class, () -> MapUtilities.cloneMapOfSets(original, false));
//     }

//     @ParameterizedTest(name = "[{index}] mutable clone – original size={0}")
//     @MethodSource("mutableCloneProvider")
//     void cloneMapOfSets_mutableClone_various(Map<String, Set<Integer>> original, Map<String, Set<Integer>> expected) {
//         // WHEN
//         Map<String, Set<Integer>> copy = MapUtilities.cloneMapOfSets(original, false);
//         // THEN
//         assertNotSame(original, copy, "Returned map must be a new instance");
//         assertEquals(expected.size(), copy.size(), "Map size must match expected");
//         for (String key : expected.keySet()) {
//             Set<Integer> expectedSet = expected.get(key);
//             Set<Integer> actualSet = copy.get(key);
//             assertNotSame(expectedSet, actualSet, "Set instances must be distinct");
//             assertEquals(expectedSet, actualSet, "Set contents must be equal");
//         }
//         // Mutability checks
//         assertDoesNotThrow(() -> copy.put("newKey", new HashSet<>(Arrays.asList(9, 9))));
//         assertDoesNotThrow(() -> copy.remove("a"));
//     }

//     @Test
//     void cloneMapOfSets_immutableClone_deepCopy() {
//         // GIVEN
//         Map<String, Set<Integer>> original = new HashMap<>();
//         original.put("a", new HashSet<>(Arrays.asList(1, 2)));
//         original.put("b", new HashSet<>(Collections.singleton(3)));
//         // WHEN
//         Map<String, Set<Integer>> clone = MapUtilities.cloneMapOfSets(original, true);
//         // THEN – map unmodifiable
//         assertThrows(UnsupportedOperationException.class, () -> clone.put("c", Set.of(4)));
//         // THEN – each set unmodifiable and deep‑copied
//         for (Map.Entry<String, Set<Integer>> e : clone.entrySet()) {
//             Set<Integer> set = e.getValue();
//             assertThrows(UnsupportedOperationException.class, () -> set.add(99));
//             // Verify deep copy: original set instance is different
//             assertNotSame(original.get(e.getKey()), set);
//             assertEquals(original.get(e.getKey()), set);
//         }
//         // Modifying original after cloning must not affect the clone
//         original.get("a").add(99);
//         assertFalse(clone.get("a").contains(99));
//     }

//     @Test
//     void cloneMapOfSets_nullSetValue_throwsNullPointerException() {
//         // GIVEN
//         Map<String, Set<Integer>> original = new HashMap<>();
//         // deliberately insert null Set
//         original.put("x", null);
//         // WHEN / THEN
//         assertThrows(NullPointerException.class, () -> MapUtilities.cloneMapOfSets(original, false));
//     }

//     @Test
//     void cloneMapOfSets_nullKey_isClonedCorrectly() {
//         // GIVEN
//         Map<String, Set<Integer>> original = new HashMap<>();
//         original.put(null, new HashSet<>(Arrays.asList(1, 2)));
//         // WHEN
//         Map<String, Set<Integer>> clone = MapUtilities.cloneMapOfSets(original, false);
//         // THEN
//         assertTrue(clone.containsKey(null), "Clone must contain the null key");
//         Set<Integer> clonedSet = clone.get(null);
//         assertNotSame(original.get(null), clonedSet, "Set for null key must be a new instance");
//         assertEquals(Set.of(1, 2), clonedSet);
//     }

//     @Test
//     void cloneMapOfSets_emptySet_immutable() {
//         // GIVEN
//         Map<String, Set<Integer>> original = new HashMap<>();
//         original.put("empty", Set.of());
//         // WHEN
//         Map<String, Set<Integer>> clone = MapUtilities.cloneMapOfSets(original, true);
//         // THEN – map unmodifiable
//         assertThrows(UnsupportedOperationException.class, () -> clone.put("another", Set.of(1)));
//         // THEN – empty set unmodifiable
//         Set<Integer> emptySet = clone.get("empty");
//         assertTrue(emptySet.isEmpty(), "Set should be empty");
//         assertThrows(UnsupportedOperationException.class, () -> emptySet.add(1));
//     }

//     @Test
//     void cloneMapOfSets_fromUnmodifiableSource_mutableResult() {
//         // GIVEN
//         Map<String, Set<Integer>> source = new HashMap<>();
//         source.put("k", Set.of(42));
//         Map<String, Set<Integer>> unmodifiableSource = Collections.unmodifiableMap(source);
//         // WHEN
//         Map<String, Set<Integer>> clone = MapUtilities.cloneMapOfSets(unmodifiableSource, false);
//         // THEN – clone is mutable
//         assertDoesNotThrow(() -> clone.put("new", Set.of(1)));
//         assertDoesNotThrow(() -> clone.remove("k"));
//         // Verify deep copy of the inner set
//         assertNotSame(source.get("k"), clone.get("k"));
//         assertEquals(Set.of(42), clone.get("k"));
//     }

//     @Test
//     void cloneMapOfSets_largeMap_deepCopy() {
//         // GIVEN – generate a map with 1000 entries
//         Map<String, Set<Integer>> original = IntStream.range(0, 1000).boxed().collect(Collectors.toMap(i -> "key" + i, i -> new HashSet<>(Arrays.asList(i, i + 1))));
//         // WHEN
//         Map<String, Set<Integer>> clone = MapUtilities.cloneMapOfSets(original, false);
//         // THEN – size matches
//         assertEquals(1000, clone.size());
//         // Verify each entry is deep‑copied
//         for (int i = 0; i < 1000; i++) {
//             String key = "key" + i;
//             Set<Integer> originalSet = original.get(key);
//             Set<Integer> clonedSet = clone.get(key);
//             assertNotSame(originalSet, clonedSet, "Set instance for " + key + " must be distinct");
//             assertEquals(originalSet, clonedSet, "Set contents for " + key + " must be equal");
//         }
//         // Mutating original must not affect clone
//         original.get("key0").add(9999);
//         assertFalse(clone.get("key0").contains(9999));
//     }

//     @ParameterizedTest(name = "[{index}] null original map with immutable={0}")
//     @MethodSource("nullOriginalMapProvider")
//     void cloneMapOfSets_nullOriginalMap_throwsNPE(boolean immutable) {
//         // GIVEN
//         Map<Object, Set<Object>> original = null;
//         // WHEN / THEN
//         assertThrows(NullPointerException.class, () -> MapUtilities.cloneMapOfSets(original, immutable));
//     }
}