package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@ExtendWith(MockitoExtension.class)
class MapUtilities_cloneMapOfMaps_Test {

    /* --------------------------------------------------------------------- */
    @Test
    void testCloneMapOfMapsMutable() {
        // arrange – build a map of maps with two keys
        Map<String, Map<Integer, String>> original = new LinkedHashMap<>();
        Map<Integer, String> inner1 = new LinkedHashMap<>();
        inner1.put(1, "one");
        inner1.put(2, "two");
        original.put("first", inner1);
        Map<Integer, String> inner2 = new LinkedHashMap<>();
        inner2.put(3, "three");
        original.put("second", inner2);
        // act
        Map<String, Map<Integer, String>> cloned = MapUtilities.cloneMapOfMaps(original, false);
        // assert – outer map is a different instance
        assertNotSame(original, cloned, "Outer map should be a new instance");
        assertEquals(original.size(), cloned.size());
        // each inner map must also be a new instance
        for (String key : original.keySet()) {
            Map<Integer, String> origInner = original.get(key);
            Map<Integer, String> clonedInner = cloned.get(key);
            assertNotSame(origInner, clonedInner, "Inner map for key '" + key + "' should be a new instance");
            assertEquals(origInner, clonedInner, "Inner map contents should be equal");
        }
        // modifications to the cloned structure must not affect the original
        cloned.get("first").put(99, "ninety‑nine");
        assertFalse(original.get("first").containsKey(99), "Original inner map must stay unchanged");
        cloned.put("third", new LinkedHashMap<>());
        assertFalse(original.containsKey("third"), "Original outer map must stay unchanged");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testCloneMapOfMapsImmutable() {
        // arrange
        Map<String, Map<Integer, String>> original = new LinkedHashMap<>();
        Map<Integer, String> inner = new LinkedHashMap<>();
        inner.put(10, "ten");
        original.put("key", inner);
        // act
        Map<String, Map<Integer, String>> cloned = MapUtilities.cloneMapOfMaps(original, true);
        // assert outer map is unmodifiable
        assertThrows(UnsupportedOperationException.class, () -> cloned.put("newKey", new LinkedHashMap<>()));
        // assert inner map is unmodifiable
        Map<Integer, String> clonedInner = cloned.get("key");
        assertThrows(UnsupportedOperationException.class, () -> clonedInner.put(20, "twenty"));
        // but contents must match the original
        assertEquals(original, cloned);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testCloneMapOfMapsEmpty() {
        Map<String, Map<Integer, String>> empty = Collections.emptyMap();
        Map<String, Map<Integer, String>> mutableClone = MapUtilities.cloneMapOfMaps(empty, false);
        assertTrue(mutableClone.isEmpty());
        // mutable – should allow put
        mutableClone.put("a", new LinkedHashMap<>());
        assertEquals(1, mutableClone.size());
        Map<String, Map<Integer, String>> immutableClone = MapUtilities.cloneMapOfMaps(empty, true);
        assertTrue(immutableClone.isEmpty());
        // immutable – put must fail
        assertThrows(UnsupportedOperationException.class, () -> immutableClone.put("b", new LinkedHashMap<>()));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testCloneMapOfMapsNullSource() {
        assertThrows(NullPointerException.class, () -> MapUtilities.cloneMapOfMaps(null, false));
        assertThrows(NullPointerException.class, () -> MapUtilities.cloneMapOfMaps(null, true));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testCloneMapOfMapsImmutableViewSemantics() {
        // arrange
        Map<String, Map<String, Integer>> original = new LinkedHashMap<>();
        Map<String, Integer> inner = new LinkedHashMap<>();
        inner.put("i1", 1);
        original.put("k", inner);
        // act
        Map<String, Map<String, Integer>> cloned = MapUtilities.cloneMapOfMaps(original, true);
        // modify the original inner map after cloning
        original.get("k").put("i2", 2);
        // assert the cloned inner map sees the new entry (view semantics)
        Map<String, Integer> clonedInner = cloned.get("k");
        assertEquals(2, clonedInner.size());
        assertEquals(Integer.valueOf(2), clonedInner.get("i2"));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testCloneMapOfMapsMutableDeepCopy() {
        // arrange
        Map<String, Map<String, Integer>> original = new LinkedHashMap<>();
        Map<String, Integer> inner = new LinkedHashMap<>();
        inner.put("a", 1);
        original.put("outer", inner);
        // act
        Map<String, Map<String, Integer>> cloned = MapUtilities.cloneMapOfMaps(original, false);
        // verify different instances
        assertNotSame(original.get("outer"), cloned.get("outer"));
        assertEquals(original, cloned);
        // modify cloned inner map – original must stay unchanged
        cloned.get("outer").put("b", 2);
        assertFalse(original.get("outer").containsKey("b"));
        // modify original inner map – cloned must stay unchanged
        original.get("outer").put("c", 3);
        assertFalse(cloned.get("outer").containsKey("c"));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testCloneMapOfMapsNullKey() {
        // arrange
        Map<String, Map<String, String>> original = new LinkedHashMap<>();
        Map<String, String> inner = new LinkedHashMap<>();
        inner.put("i", "v");
        // null key
        original.put(null, inner);
        // act
        Map<String, Map<String, String>> cloned = MapUtilities.cloneMapOfMaps(original, false);
        // assert the null key is present
        assertTrue(cloned.containsKey(null));
        assertNotSame(inner, cloned.get(null));
        assertEquals(inner, cloned.get(null));
        // modifications to cloned inner map must not affect original
        cloned.get(null).put("j", "w");
        assertFalse(original.get(null).containsKey("j"));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testCloneMapOfMapsNullInnerValue() {
        // arrange
        Map<String, Map<String, String>> original = new LinkedHashMap<>();
        Map<String, String> inner = new LinkedHashMap<>();
        // null value
        inner.put("i1", null);
        inner.put("i2", "v2");
        original.put("k", inner);
        // act
        Map<String, Map<String, String>> cloned = MapUtilities.cloneMapOfMaps(original, false);
        // assert null value is retained
        Map<String, String> clonedInner = cloned.get("k");
        assertTrue(clonedInner.containsKey("i1"));
        assertNull(clonedInner.get("i1"));
        assertEquals("v2", clonedInner.get("i2"));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testCloneMapOfMapsInnerMapTypeConversion() {
        // arrange: TreeMap with natural ordering "a" then "b"
        TreeMap<String, Integer> treeMap = new TreeMap<>();
        treeMap.put("b", 2);
        treeMap.put("a", 1);
        Map<String, Map<String, Integer>> original = new LinkedHashMap<>();
        original.put("sorted", treeMap);
        // act
        Map<String, Map<String, Integer>> cloned = MapUtilities.cloneMapOfMaps(original, false);
        // assert the inner map is a LinkedHashMap (not a TreeMap)
        Map<String, Integer> clonedInner = cloned.get("sorted");
        assertTrue(clonedInner instanceof LinkedHashMap);
        assertFalse(clonedInner instanceof TreeMap);
        // assert iteration order follows the original TreeMap's natural order
        Iterator<String> iterator = clonedInner.keySet().iterator();
        assertEquals("a", iterator.next());
        assertEquals("b", iterator.next());
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testCloneMapOfMapsOuterOrderingPreserved() {
        // arrange
        Map<String, Map<Integer, Integer>> original = new LinkedHashMap<>();
        original.put("first", Map.of(1, 1));
        original.put("second", Map.of(2, 2));
        original.put("third", Map.of(3, 3));
        // act
        Map<String, Map<Integer, Integer>> cloned = MapUtilities.cloneMapOfMaps(original, false);
        // assert iteration order is identical
        List<String> originalOrder = new ArrayList<>(original.keySet());
        List<String> clonedOrder = new ArrayList<>(cloned.keySet());
        assertEquals(originalOrder, clonedOrder);
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest(name = "Immutable={0} → expect NPE")
    @CsvSource({ "true", "false" })
    void testCloneMapOfMapsNullInnerMapThrowsNPE(boolean immutable) {
        // arrange
        Map<String, Map<String, String>> original = new LinkedHashMap<>();
        // inner map is null
        original.put("k", null);
        // act & assert
        assertThrows(NullPointerException.class, () -> MapUtilities.cloneMapOfMaps(original, immutable));
    }
}
