package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class MapUtilities_cloneMapOfSets_Test {

    /**
     * Provides arguments for the immutable‑true tests.
     */
    private static Stream<Arguments> immutableTrueProvider() {
        // 1. Simple map with mutable HashSet values – allows later modifications
        Map<String, Set<Object>> map1 = new HashMap<>();
        Set<Object> s1a = new HashSet<>();
        s1a.add(1);
        s1a.add(2);
        Set<Object> s1b = new HashSet<>();
        s1b.add(3);
        map1.put("a", s1a);
        map1.put("b", s1b);
        Set<String> modifyKeys1 = Set.of("a", "b");
        String clearKey1 = "b";
        // 2. Map with a single entry, value is a mutable HashSet
        Map<String, Set<Object>> map2 = new HashMap<>();
        Set<Object> s2x = new HashSet<>();
        s2x.add("alpha");
        map2.put("x", s2x);
        Set<String> modifyKeys2 = Set.of("x");
        String clearKey2 = null;
        // 3. Map with a single entry, value is a mutable HashSet of integers
        Map<String, Set<Object>> map3 = new HashMap<>();
        Set<Object> s3k = new HashSet<>();
        s3k.add(10);
        map3.put("k", s3k);
        Set<String> modifyKeys3 = Set.of("k");
        String clearKey3 = null;
        return Stream.of(Arguments.of(map1, modifyKeys1, clearKey1), Arguments.of(map2, modifyKeys2, clearKey2), Arguments.of(map3, modifyKeys3, clearKey3));
    }

    /**
     * Provides arguments for the immutable‑false tests.
     */
    private static Stream<Arguments> immutableFalseProvider() {
        // 1. Simple immutable source map (Map.of) – still results in mutable copy
        Map<String, Set<Object>> map1 = new HashMap<>();
        Set<Object> setA1 = new HashSet<>();
        setA1.add(1);
        setA1.add(2);
        Set<Object> setB1 = new HashSet<>();
        setB1.add(3);
        map1.put("a", setA1);
        map1.put("b", setB1);
        boolean refIneq1 = true;
        boolean indepOrig1 = true;
        boolean indepClone1 = true;
        // 2. Map with mutable HashSet values – test reference inequality
        Map<String, Set<Object>> map2 = new HashMap<>();
        map2.put("x", new HashSet<>(Set.of("alpha")));
        map2.put("y", new HashSet<>(Set.of("beta")));
        boolean refIneq2 = true;
        boolean indepOrig2 = true;
        boolean indepClone2 = true;
        // 3. Map with mutable sets, test that removing from original does not affect clone
        Map<String, Set<Object>> map3 = new HashMap<>();
        map3.put("k", new HashSet<>(List.of(10, 20)));
        boolean refIneq3 = true;
        boolean indepOrig3 = true;
        boolean indepClone3 = true;
        // 4. Empty map – verify mutable empty map
        Map<String, Set<Object>> map4 = Collections.emptyMap();
        boolean refIneq4 = false;
        boolean indepOrig4 = false;
        boolean indepClone4 = false;
        return Stream.of(Arguments.of(map1, refIneq1, indepOrig1, indepClone1), Arguments.of(map2, refIneq2, indepOrig2, indepClone2), Arguments.of(map3, refIneq3, indepOrig3, indepClone3), Arguments.of(map4, refIneq4, indepOrig4, indepClone4));
    }

    @Test
    void testCloneMapOfSetsMutableCopy() {
        // given
        Map<String, Set<Integer>> original = new HashMap<>();
        original.put("a", new HashSet<>(Set.of(1, 2, 3)));
        original.put("b", new HashSet<>(Set.of(4, 5)));
        // when
        Map<String, Set<Integer>> cloned = MapUtilities.cloneMapOfSets(original, false);
        // then
        assertNotSame(original, cloned, "Cloned map should be a different instance");
        assertEquals(original.size(), cloned.size(), "Cloned map should have same size");
        for (String key : original.keySet()) {
            Set<Integer> originalSet = original.get(key);
            Set<Integer> clonedSet = cloned.get(key);
            assertNotSame(originalSet, clonedSet, "Each set should be a new copy");
            assertEquals(originalSet, clonedSet, "Contents of the set should be equal");
        }
        // modifications to original should not affect cloned
        original.get("a").add(99);
        assertFalse(cloned.get("a").contains(99), "Cloned set must remain unchanged after original is mutated");
    }

    @Test
    void testCloneMapOfSetsImmutableView() {
        // given
        Map<String, Set<Integer>> original = new HashMap<>();
        Set<Integer> setA = new HashSet<>(Set.of(1, 2, 3));
        Set<Integer> setB = new HashSet<>(Set.of(4, 5));
        original.put("a", setA);
        original.put("b", setB);
        // when
        Map<String, Set<Integer>> cloned = MapUtilities.cloneMapOfSets(original, true);
        // then
        // map should be unmodifiable
        assertThrows(UnsupportedOperationException.class, () -> cloned.put("c", new HashSet<>()), "Cloned map must be unmodifiable");
        // each set should be an unmodifiable view of the original set
        for (String key : original.keySet()) {
            Set<Integer> originalSet = original.get(key);
            Set<Integer> clonedSet = cloned.get(key);
            assertEquals(originalSet, clonedSet, "Cloned set should reflect the original set's contents");
            assertThrows(UnsupportedOperationException.class, () -> ((Set<Integer>) clonedSet).add(99), "Cloned set must be unmodifiable");
        }
        // changes to original set should be visible through the unmodifiable view
        setA.add(42);
        assertTrue(cloned.get("a").contains(42), "Unmodifiable view should reflect changes made to the original set");
    }

    @Test
    void testCloneMapOfSetsEmptyMap() {
        // given
        Map<String, Set<Integer>> original = Collections.emptyMap();
        // when mutable
        Map<String, Set<Integer>> mutableClone = MapUtilities.cloneMapOfSets(original, false);
        // when immutable
        Map<String, Set<Integer>> immutableClone = MapUtilities.cloneMapOfSets(original, true);
        // then
        assertTrue(mutableClone.isEmpty(), "Mutable clone of empty map should be empty");
        assertTrue(immutableClone.isEmpty(), "Immutable clone of empty map should be empty");
        // immutable map must be unmodifiable
        assertThrows(UnsupportedOperationException.class, () -> immutableClone.put("x", new HashSet<>()), "Immutable clone of empty map must be unmodifiable");
    }

    @Test
    void testImmutableCloneReflectsOriginalChanges() {
        // given
        Map<String, Set<Integer>> original = new HashMap<>();
        Set<Integer> set = new HashSet<>(Set.of(1, 2));
        original.put("key", set);
        // when
        Map<String, Set<Integer>> cloned = MapUtilities.cloneMapOfSets(original, true);
        // then
        // verify view reflects original changes
        set.add(3);
        assertTrue(cloned.get("key").contains(3), "Immutable clone should reflect modifications to the original set");
        // verify that attempting to modify via the view fails
        assertThrows(UnsupportedOperationException.class, () -> cloned.get("key").add(4), "Attempting to modify the unmodifiable view should throw");
    }

//     @ParameterizedTest(name = "[{index}] immutable=true, original={0}")
//     @MethodSource("immutableTrueProvider")
//     void testImmutableTrue_UnmodifiableMapAndSetView(Map<String, Set<?>> original, Set<String> keysToModify, String keyToClear) {
//         // when
//         Map<String, Set<Object>> cloned = MapUtilities.cloneMapOfSets(original, true);
//         // then – map must be unmodifiable
//         assertThrows(UnsupportedOperationException.class, () -> cloned.put("newKey", new HashSet<>()), "Cloned map must be unmodifiable when immutable=true");
//         // each value set must be an unmodifiable view of the original set
//         for (String key : original.keySet()) {
//             Set<Object> originalSet = original.get(key);
//             Set<Object> clonedSet = cloned.get(key);
//             // the view should throw on modification attempts
//             assertThrows(UnsupportedOperationException.class, () -> ((Set<Object>) clonedSet).add(new Object()), "Cloned set must be unmodifiable");
//             // the view must reflect the current contents of the original set
//             assertEquals(originalSet, clonedSet, "Unmodifiable view should have same contents as original set");
//         }
//         // changes to the original sets must be visible through the view
//         for (String key : keysToModify) {
//             Set<Object> mutableSet = original.get(key);
//             mutableSet.add("newElement");
//             assertTrue(cloned.get(key).contains("newElement"), "Unmodifiable view should reflect modifications made to the original set");
//         }
//         // clearing a set in the original should be reflected as an empty set in the view
//         if (keyToClear != null) {
//             original.get(keyToClear).clear();
//             assertTrue(cloned.get(keyToClear).isEmpty(), "Unmodifiable view should reflect clearing of the original set");
//         }
//     }

//     @ParameterizedTest(name = "[{index}] immutable=false, original={0}")
//     @MethodSource("immutableFalseProvider")
//     void testImmutableFalse_MutableDeepCopy(Map<String, Set<?>> original, boolean expectReferenceInequality, boolean expectIndependenceAfterOriginalModification, boolean expectIndependenceAfterCloneModification) {
//         // when
//         Map<String, Set<Object>> cloned = MapUtilities.cloneMapOfSets(original, false);
//         // then – map must be mutable
//         assertDoesNotThrow(() -> cloned.put("newKey", new HashSet<>()), "Cloned map must be mutable when immutable=false");
//         // each set must be a new mutable HashSet (reference inequality)
//         for (String key : original.keySet()) {
//             Set<Object> originalSet = original.get(key);
//             Set<Object> clonedSet = cloned.get(key);
//             if (expectReferenceInequality) {
//                 assertNotSame(originalSet, clonedSet, "Cloned set should be a different instance from the original");
//             }
//             assertEquals(originalSet, clonedSet, "Cloned set should contain the same elements as the original");
//         }
//         // verify independence after mutating the original
//         if (expectIndependenceAfterOriginalModification) {
//             for (String key : original.keySet()) {
//                 Set<Object> mutableOriginal = original.get(key);
//                 int originalSize = mutableOriginal.size();
//                 // remove one element if possible
//                 Iterator<Object> it = mutableOriginal.iterator();
//                 if (it.hasNext()) {
//                     it.next();
//                     it.remove();
//                 }
//                 assertEquals(originalSize - 1, mutableOriginal.size(), "Original set should have been modified");
//                 assertEquals(originalSize, cloned.get(key).size(), "Cloned set must NOT reflect changes made to the original set");
//             }
//         }
//         // verify independence after mutating the cloned set
//         if (expectIndependenceAfterCloneModification) {
//             for (String key : cloned.keySet()) {
//                 Set<Object> mutableClone = cloned.get(key);
//                 mutableClone.add("extra");
//                 assertTrue(mutableClone.contains("extra"), "Cloned set should contain the newly added element");
//                 assertFalse(original.get(key).contains("extra"), "Original set must NOT reflect changes made to the cloned set");
//             }
//         }
//     }

    @Test
    void testNullOriginalMap_ImmutableTrue_NullPointerException() {
        assertThrows(NullPointerException.class, () -> MapUtilities.cloneMapOfSets(null, true), "Passing null map with immutable=true must throw NullPointerException");
    }

    @Test
    void testNullOriginalMap_ImmutableFalse_NullPointerException() {
        assertThrows(NullPointerException.class, () -> MapUtilities.cloneMapOfSets(null, false), "Passing null map with immutable=false must throw NullPointerException");
    }
}