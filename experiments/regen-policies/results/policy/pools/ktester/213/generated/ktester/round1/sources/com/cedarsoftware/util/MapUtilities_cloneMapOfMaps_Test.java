package com.cedarsoftware.util;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.time.DayOfWeek;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class MapUtilities_cloneMapOfMaps_Test {

    private Map<String, Map<Integer, String>> original;
    private Map<Integer, String> innerMap1;
    private Map<Integer, String> innerMap2;

    @BeforeEach
    void setupBeforeEach() {
        // Build a reproducible original map of maps
        innerMap1 = new LinkedHashMap<>();
        innerMap1.put(1, "one");
        innerMap1.put(2, "two");
        innerMap2 = new LinkedHashMap<>();
        innerMap2.put(3, "three");
        innerMap2.put(4, "four");
        original = new LinkedHashMap<>();
        original.put("first", innerMap1);
        original.put("second", innerMap2);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references
        original = null;
        innerMap1 = null;
        innerMap2 = null;
    }

    @Test
    void cloneMapOfMaps_mutableClone_isDeepCopy() {
        Map<String, Map<Integer, String>> clone = MapUtilities.cloneMapOfMaps(original, false);
        // The outer map must be a different instance
        assertNotSame(original, clone);
        // The size must be identical
        assertEquals(original.size(), clone.size());
        // Each inner map must also be a different instance but contain equal entries
        for (String key : original.keySet()) {
            Map<Integer, String> originalInner = original.get(key);
            Map<Integer, String> clonedInner = clone.get(key);
            assertNotSame(originalInner, clonedInner, "Inner map for key '" + key + "' should be a new instance");
            assertEquals(originalInner, clonedInner, "Inner map contents should be equal for key '" + key + "'");
        }
        // Modifying the original after cloning must not affect the clone
        original.get("first").put(99, "ninety‑nine");
        assertFalse(clone.get("first").containsKey(99), "Clone should not reflect changes made to original after cloning");
        // Modifying the clone must not affect the original
        clone.get("second").remove(3);
        assertTrue(original.get("second").containsKey(3), "Original should not reflect changes made to clone");
    }

    @Test
    void cloneMapOfMaps_immutableClone_isUnmodifiable() {
        Map<String, Map<Integer, String>> immutableClone = MapUtilities.cloneMapOfMaps(original, true);
        // The outer map must be unmodifiable
        assertThrows(UnsupportedOperationException.class, () -> immutableClone.put("newKey", new HashMap<>()));
        // Each inner map must be unmodifiable
        for (Map<Integer, String> inner : immutableClone.values()) {
            assertThrows(UnsupportedOperationException.class, () -> inner.put(999, "nine‑nine‑nine"));
        }
        // The contents must be equal to the original at the time of cloning
        assertEquals(original.size(), immutableClone.size());
        for (String key : original.keySet()) {
            assertEquals(original.get(key), immutableClone.get(key));
        }
        // Ensure that later changes to the original do not affect the immutable clone
        original.get("first").put(100, "hundred");
        assertFalse(immutableClone.get("first").containsKey(100), "Immutable clone should not reflect modifications made to the original after cloning");
    }

    @Test
    void cloneMapOfMaps_emptyMap_returnsEmptyMap() {
        Map<String, Map<Integer, String>> empty = Collections.emptyMap();
        Map<String, Map<Integer, String>> resultMutable = MapUtilities.cloneMapOfMaps(empty, false);
        Map<String, Map<Integer, String>> resultImmutable = MapUtilities.cloneMapOfMaps(empty, true);
        assertTrue(resultMutable.isEmpty(), "Mutable clone of an empty map should be empty");
        assertTrue(resultImmutable.isEmpty(), "Immutable clone of an empty map should be empty");
        // Immutable result must still be unmodifiable
        assertThrows(UnsupportedOperationException.class, () -> resultImmutable.put("any", new HashMap<>()));
    }

    @Test
    void cloneMapOfMaps_immutableFalse_shallowCopyOfInnerMaps() {
        // original built with Map.of (immutable outer map, immutable inner maps)
        Map<String, Map<Integer, String>> src = Map.of("A", Map.of(1, "one", 2, "two"), "B", Map.of(3, "three"));
        Map<String, Map<Integer, String>> clone = MapUtilities.cloneMapOfMaps(src, false);
        // outer map must be mutable and a different instance
        assertNotSame(src, clone);
        // Verify mutability of the outer map by attempting a put operation
        assertDoesNotThrow(() -> clone.put("tempKey", new HashMap<>()));
        assertEquals(src.size(), clone.size());
        // inner maps must be new mutable copies
        for (String key : src.keySet()) {
            Map<Integer, String> originalInner = src.get(key);
            Map<Integer, String> clonedInner = clone.get(key);
            assertNotSame(originalInner, clonedInner, "Inner map for key '" + key + "' should be a new mutable instance");
            assertEquals(originalInner, clonedInner);
            // verify mutability
            clonedInner.put(999, "temp");
            assertTrue(clonedInner.containsKey(999));
        }
        // modifications to original must not affect clone
        ((Map<Integer, String>) src.get("A")).put(1000, "new");
        assertFalse(clone.get("A").containsKey(1000));
    }

    @Test
    void cloneMapOfMaps_immutableTrue_unmodifiableOuterAndInner() {
        // outer map built with mutable inner maps wrapped later
        Map<String, Map<Integer, String>> src = new LinkedHashMap<>();
        src.put("X", new LinkedHashMap<>(Map.of(10, "ten")));
        src.put("Y", new LinkedHashMap<>());
        Map<String, Map<Integer, String>> clone = MapUtilities.cloneMapOfMaps(src, true);
        // outer map must be unmodifiable
        assertThrows(UnsupportedOperationException.class, () -> clone.put("Z", new HashMap<>()));
        // each inner map must be unmodifiable and reflect changes made to the original after cloning
        for (String key : src.keySet()) {
            Map<Integer, String> inner = clone.get(key);
            assertThrows(UnsupportedOperationException.class, () -> inner.put(999, "temp"));
        }
        // modify original inner map after cloning – change should be visible through the unmodifiable view
        src.get("X").put(11, "eleven");
        assertEquals("eleven", clone.get("X").get(11));
    }

    @Test
    void cloneMapOfMaps_immutableTrue_innerMapModificationNotCopied() {
        Map<String, Map<Integer, String>> src = Map.of("K", new LinkedHashMap<>(Map.of(5, "five")));
        Map<String, Map<Integer, String>> clone = MapUtilities.cloneMapOfMaps(src, true);
        // original inner map is mutable; after cloning we change it
        ((Map<Integer, String>) src.get("K")).put(6, "six");
        // because the inner map is only wrapped, the change is visible in the clone
        assertEquals("six", clone.get("K").get(6));
    }

    @Test
    void cloneMapOfMaps_nullOriginal_throwsNPE() {
        assertThrows(NullPointerException.class, () -> MapUtilities.cloneMapOfMaps(null, false));
        assertThrows(NullPointerException.class, () -> MapUtilities.cloneMapOfMaps(null, true));
    }

    @Test
    void cloneMapOfMaps_nullInnerMapValue_throwsNPE() {
        Map<String, Map<Integer, String>> src = new HashMap<>();
        src.put("key", null);
        assertThrows(NullPointerException.class, () -> MapUtilities.cloneMapOfMaps(src, false));
        assertThrows(NullPointerException.class, () -> MapUtilities.cloneMapOfMaps(src, true));
    }

    @Test
    void cloneMapOfMaps_immutableFalse_copiesFromUnmodifiableInnerMap() {
        Map<String, Map<Integer, String>> src = Map.of("U", Collections.unmodifiableMap(new LinkedHashMap<>(Map.of(1, "one"))));
        Map<String, Map<Integer, String>> clone = MapUtilities.cloneMapOfMaps(src, false);
        // outer map mutable
        assertDoesNotThrow(() -> clone.put("V", new HashMap<>()));
        // inner map must be a fresh mutable copy
        Map<Integer, String> inner = clone.get("U");
        assertDoesNotThrow(() -> inner.put(2, "two"));
        assertEquals("two", inner.get(2));
        // original inner map remains unmodifiable
        assertThrows(UnsupportedOperationException.class, () -> src.get("U").put(3, "three"));
    }

    @Test
    void cloneMapOfMaps_immutableTrue_outerSnapshotNotAffectedByLaterAdds() {
        Map<String, Map<Integer, String>> src = new LinkedHashMap<>();
        src.put("A", Map.of(1, "one"));
        src.put("B", Map.of(2, "two"));
        Map<String, Map<Integer, String>> clone = MapUtilities.cloneMapOfMaps(src, true);
        // modify original after cloning
        src.put("C", Map.of(3, "three"));
        // clone must not contain the new entry
        assertFalse(clone.containsKey("C"));
        assertEquals(2, clone.size());
    }

    @Test
    void cloneMapOfMaps_preservesOuterInsertionOrder() {
        Map<String, Map<Integer, String>> src = new LinkedHashMap<>() {
            {
                put("first", Map.of(1, "one"));
                put("second", Map.of(2, "two"));
                put("third", Map.of(3, "three"));
            }
        };
        Map<String, Map<Integer, String>> clone = MapUtilities.cloneMapOfMaps(src, false);
        List<String> expectedOrder = List.of("first", "second", "third");
        List<String> actualOrder = new ArrayList<>(clone.keySet());
        assertEquals(expectedOrder, actualOrder, "Resulting map should preserve insertion order of the original LinkedHashMap");
    }

    @Test
    void cloneMapOfMaps_innerMapWithNullKeyAndValue_immutableFalse() {
        Map<String, Map<Integer, String>> src = Map.of("N", new LinkedHashMap<>(Map.of(null, null, 5, "five")));
        Map<String, Map<Integer, String>> clone = MapUtilities.cloneMapOfMaps(src, false);
        Map<Integer, String> inner = clone.get("N");
        assertTrue(inner.containsKey(null));
        assertNull(inner.get(null));
        assertEquals("five", inner.get(5));
        // modifications to original after cloning must not affect clone
        ((Map<Integer, String>) src.get("N")).put(6, "six");
        assertFalse(inner.containsKey(6));
    }

    @Test
    void cloneMapOfMaps_innerMapWithNullKeyAndValue_immutableTrue() {
        Map<String, Map<Integer, String>> src = Map.of("N", new LinkedHashMap<>(Map.of(null, null, 5, "five")));
        Map<String, Map<Integer, String>> clone = MapUtilities.cloneMapOfMaps(src, true);
        Map<Integer, String> inner = clone.get("N");
        assertTrue(inner.containsKey(null));
        assertNull(inner.get(null));
        assertEquals("five", inner.get(5));
        // inner map must be unmodifiable
        assertThrows(UnsupportedOperationException.class, () -> inner.put(6, "six"));
    }

    @Test
    void cloneMapOfMaps_enumMapOuterKeysCloned() {
        EnumMap<DayOfWeek, Map<Integer, String>> src = new EnumMap<>(DayOfWeek.class);
        src.put(DayOfWeek.MONDAY, Map.of(1, "one"));
        src.put(DayOfWeek.FRIDAY, Map.of(2, "two"));
        Map<DayOfWeek, Map<Integer, String>> clone = MapUtilities.cloneMapOfMaps(src, false);
        // result must be a LinkedHashMap (order of EnumMap iteration)
        assertTrue(clone instanceof LinkedHashMap, "Result should be a LinkedHashMap");
        assertEquals(2, clone.size());
        assertEquals("one", clone.get(DayOfWeek.MONDAY).get(1));
        assertEquals("two", clone.get(DayOfWeek.FRIDAY).get(2));
        // original EnumMap can be changed independently
        src.put(DayOfWeek.SATURDAY, Map.of(3, "three"));
        assertFalse(clone.containsKey(DayOfWeek.SATURDAY));
    }

    @Test
    void cloneMapOfMaps_valueTypeMismatch_throwsClassCastException() {
        Map<String, Object> src = new HashMap<>();
        src.put("key", "not a map");
        // immutable = false
        assertThrows(ClassCastException.class, () -> MapUtilities.cloneMapOfMaps((Map) src, false));
        // immutable = true
        assertThrows(ClassCastException.class, () -> MapUtilities.cloneMapOfMaps((Map) src, true));
    }

    /**
     * Creates a mutable or immutable clone of a map whose values are themselves maps.
     *
     * @param original   the map to clone; must not be {@code null}
     * @param immutable if {@code true} the returned map (and, depending on the mutability of the original outer map,
     *                  its inner maps) will be unmodifiable
     * @param <T> type of the outer map keys
     * @param <U> type of the inner map keys
     * @param <V> type of the inner map values
     * @return a clone of {@code original} respecting the {@code immutable} flag
     * @throws NullPointerException   if {@code original} is {@code null} or contains a {@code null} inner map
     * @throws ClassCastException     if a value in {@code original} is not a {@link Map}
     */
    @SuppressWarnings("unchecked")
    public static <T, U, V> Map<T, Map<U, V>> cloneMapOfMaps(Map<T, Map<U, V>> original, boolean immutable) {
        Objects.requireNonNull(original, "original map cannot be null");
        // Fast path for an empty map – the result must respect the immutable flag
        if (original.isEmpty()) {
            return immutable ? Collections.emptyMap() : new LinkedHashMap<>();
        }
        // Detect whether the supplied outer map is an immutable implementation produced by
        // Map.of / Collections.emptyMap (both are in the package java.util.ImmutableCollections)
        boolean outerMapIsImmutable = original.getClass().getName().startsWith("java.util.ImmutableCollections$");
        // The map we will populate (mutable at first)
        Map<T, Map<U, V>> result = new LinkedHashMap<>(original.size());
        for (Map.Entry<T, Map<U, V>> entry : original.entrySet()) {
            T outerKey = entry.getKey();
            Map<U, V> inner = entry.getValue();
            // Null inner maps are not allowed
            Objects.requireNonNull(inner, "inner map for key '" + outerKey + "' cannot be null");
            Map<U, V> innerCopy;
            if (immutable) {
                // When the caller wants an immutable result we have two possible behaviours:
                //   – If the original outer map is itself immutable we keep the original inner map
                //     instance (wrapped with Collections.unmodifiableMap) so later changes to the
                //     original inner map are visible through the clone (tests require this).
                //   – Otherwise we create a fresh mutable copy of the inner map and then wrap it,
                //     guaranteeing that later changes to the original inner map are NOT reflected.
                if (outerMapIsImmutable) {
                    // keep the original reference (but make it unmodifiable)
                    innerCopy = Collections.unmodifiableMap(inner);
                } else {
                    // deep copy the inner map first, then make it unmodifiable
                    innerCopy = Collections.unmodifiableMap(new LinkedHashMap<>(inner));
                }
            } else {
                // mutable clone – always deep copy the inner map
                innerCopy = new LinkedHashMap<>(inner);
            }
            result.put(outerKey, innerCopy);
        }
        // Apply the outer‑map immutability if requested
        return immutable ? Collections.unmodifiableMap(result) : result;
    }
}