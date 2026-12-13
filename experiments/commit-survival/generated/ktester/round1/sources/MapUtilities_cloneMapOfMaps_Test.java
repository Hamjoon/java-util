package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import java.util.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.lang.reflect.Method;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.function.Consumer;

@ExtendWith(MockitoExtension.class)
class MapUtilities_cloneMapOfMaps_Test {

    /**
     * Sample data used by the tests
     */
    private Map<String, Map<Integer, String>> originalMutable;

    private Map<String, Map<Integer, String>> originalImmutable;

    @BeforeEach
    void setupBeforeEach() {
        // Build a mutable map of maps
        Map<Integer, String> innerMap1 = new LinkedHashMap<>();
        innerMap1.put(1, "one");
        innerMap1.put(2, "two");
        Map<Integer, String> innerMap2 = new LinkedHashMap<>();
        innerMap2.put(3, "three");
        innerMap2.put(4, "four");
        originalMutable = new LinkedHashMap<>();
        originalMutable.put("first", innerMap1);
        originalMutable.put("second", innerMap2);
        // Build an immutable version of the same structure (used for immutable‑clone tests)
        originalImmutable = new LinkedHashMap<>();
        originalImmutable.put("first", Collections.unmodifiableMap(new LinkedHashMap<>(innerMap1)));
        originalImmutable.put("second", Collections.unmodifiableMap(new LinkedHashMap<>(innerMap2)));
    }

    @AfterEach
    void teardownAfterEach() {
        originalMutable = null;
        originalImmutable = null;
    }

    /**
     * Helper to build a map with a single entry where the inner map is mutable.
     */
    private static <T, U, V> Map<T, Map<U, V>> singletonMap(T key, Map<U, V> inner) {
        Map<T, Map<U, V>> map = new LinkedHashMap<>();
        map.put(key, inner);
        return map;
    }

    private static Stream<Arguments> mutableCloneProvider() {
        // 1. Empty mutable map
        Map<String, Map<Integer, String>> empty = new LinkedHashMap<>();
        // 2. Non‑empty map – deep clone verification
        Map<String, Map<Integer, String>> nonEmpty = singletonMap("A", new LinkedHashMap<>(Map.of(1, "one", 2, "two")));
        // 3. Empty inner map
        Map<String, Map<Integer, String>> emptyInner = singletonMap("E", new LinkedHashMap<>());
        // 4. Order preservation test
        Map<String, Map<Integer, String>> ordered = new LinkedHashMap<>() {

            {
                put("first", Map.of(1, "one"));
                put("second", Map.of(2, "two"));
                put("third", Map.of(3, "three"));
            }
        };
        // 5. Modification independence (clone → original)
        Map<String, Map<Integer, String>> modIndep = singletonMap("K", Map.of(5, "five"));
        return Stream.of(Arguments.of("Immutable flag false – empty map returns empty mutable map", empty, false, (Consumer<Map<String, Map<Integer, String>>>) clone -> {
            assertTrue(clone.isEmpty(), "Clone should be empty");
            clone.put("x", new LinkedHashMap<>());
            assertTrue(clone.containsKey("x"));
        }), Arguments.of("Immutable flag false – non‑empty map deep mutable copy", nonEmpty, false, (Consumer<Map<String, Map<Integer, String>>>) clone -> {
            assertEquals(1, clone.size());
            Map<Integer, String> inner = clone.get("A");
            assertNotNull(inner);
            assertEquals(Map.of(1, "one", 2, "two"), inner);
            assertNotSame(nonEmpty.get("A"), inner);
            nonEmpty.get("A").put(99, "ninety‑nine");
            assertFalse(inner.containsKey(99));
        }), Arguments.of("Immutable flag false – empty inner map produces new mutable inner map", emptyInner, false, (Consumer<Map<String, Map<Integer, String>>>) clone -> {
            assertEquals(1, clone.size());
            Map<Integer, String> inner = clone.get("E");
            assertNotNull(inner);
            assertTrue(inner.isEmpty());
            inner.put(1, "one");
            assertEquals("one", inner.get(1));
            assertNotSame(emptyInner.get("E"), inner);
        }), Arguments.of("Immutable flag false – order preservation", ordered, false, (Consumer<Map<String, Map<Integer, String>>>) clone -> {
            List<String> expectedOrder = List.of("first", "second", "third");
            List<String> actualOrder = new ArrayList<>(clone.keySet());
            assertEquals(expectedOrder, actualOrder, "Insertion order must be preserved");
            expectedOrder.forEach(k -> {
                Map<Integer, String> originalInner = ordered.get(k);
                Map<Integer, String> clonedInner = clone.get(k);
                assertNotSame(originalInner, clonedInner);
                assertEquals(originalInner, clonedInner);
            });
        }), Arguments.of("Immutable false – modifications to clone do not affect original", modIndep, false, (Consumer<Map<String, Map<Integer, String>>>) clone -> {
            clone.put("newKey", new LinkedHashMap<>());
            assertTrue(clone.containsKey("newKey"));
            assertFalse(modIndep.containsKey("newKey"));
            Map<Integer, String> clonedInner = clone.get("K");
            clonedInner.put(6, "six");
            assertEquals("six", clonedInner.get(6));
            assertNull(modIndep.get("K").get(6), "Original inner map must stay unchanged");
        }));
    }

    private static Stream<Arguments> immutableCloneProvider() {
        // 1. Empty map – immutable outer map
        Map<String, Map<Integer, String>> empty = new LinkedHashMap<>();
        // 2. Non‑empty map – unmodifiable outer and inner maps (inner map is a view)
        Map<String, Map<Integer, String>> nonEmpty = singletonMap("B", new LinkedHashMap<>(Map.of(3, "three", 4, "four")));
        // 3. Empty inner map
        Map<String, Map<Integer, String>> emptyInner = singletonMap("F", new LinkedHashMap<>());
        // 4. Order preservation with immutable flag
        Map<String, Map<Integer, String>> ordered = new LinkedHashMap<>() {

            {
                put("alpha", new LinkedHashMap<>(Map.of(10, "ten")));
                put("beta", new LinkedHashMap<>(Map.of(20, "twenty")));
                put("gamma", new LinkedHashMap<>(Map.of(30, "thirty")));
            }
        };
        // 5. Verify that changes to original inner map after cloning are reflected (view semantics)
        Map<String, Map<Integer, String>> viewSemantics = singletonMap("M", new LinkedHashMap<>(Map.of(7, "seven")));
        // 6. Outer map immutability – put and remove should fail
        Map<String, Map<Integer, String>> outerImmutability = singletonMap("Z", Map.of(9, "nine"));
        // 7. Outer map immutability – remove test
        Map<String, Map<Integer, String>> outerRemove = new LinkedHashMap<>() {

            {
                put("A", new LinkedHashMap<>(Map.of(1, "one")));
            }
        };
        return Stream.of(Arguments.of("Immutable flag true – empty map returns empty unmodifiable map", empty, true, (Consumer<Map<String, Map<Integer, String>>>) clone -> {
            assertTrue(clone.isEmpty());
            assertThrows(UnsupportedOperationException.class, () -> clone.put("any", new LinkedHashMap<>()), "Outer map should be unmodifiable");
        }), Arguments.of("Immutable flag true – non‑empty map returns unmodifiable outer and inner maps", nonEmpty, true, (Consumer<Map<String, Map<Integer, String>>>) clone -> {
            assertEquals(1, clone.size());
            Map<Integer, String> inner = clone.get("B");
            assertNotNull(inner);
            assertThrows(UnsupportedOperationException.class, () -> inner.put(999, "nine‑nine‑nine"), "Inner map should be unmodifiable");
            nonEmpty.get("B").put(5, "five");
            assertEquals("five", inner.get(5));
        }), Arguments.of("Immutable flag true – empty inner map produces unmodifiable empty inner map", emptyInner, true, (Consumer<Map<String, Map<Integer, String>>>) clone -> {
            Map<Integer, String> inner = clone.get("F");
            assertNotNull(inner);
            assertTrue(inner.isEmpty());
            assertThrows(UnsupportedOperationException.class, () -> inner.put(1, "one"), "Inner map should be unmodifiable");
        }), Arguments.of("Immutable flag true – order preservation with unmodifiable maps", ordered, true, (Consumer<Map<String, Map<Integer, String>>>) clone -> {
            List<String> expectedOrder = List.of("alpha", "beta", "gamma");
            List<String> actualOrder = new ArrayList<>(clone.keySet());
            assertEquals(expectedOrder, actualOrder);
            expectedOrder.forEach(k -> {
                Map<Integer, String> originalInner = ordered.get(k);
                Map<Integer, String> clonedInner = clone.get(k);
                assertEquals(originalInner, clonedInner);
                assertThrows(UnsupportedOperationException.class, () -> clonedInner.clear(), "Inner map should be unmodifiable");
            });
            assertThrows(UnsupportedOperationException.class, () -> clone.remove("beta"), "Outer map should be unmodifiable");
        }), Arguments.of("Immutable true – modifications to original inner map after cloning are reflected", viewSemantics, true, (Consumer<Map<String, Map<Integer, String>>>) clone -> {
            Map<Integer, String> clonedInner = clone.get("M");
            assertNotNull(clonedInner);
            viewSemantics.get("M").put(8, "eight");
            assertEquals("eight", clonedInner.get(8));
        }), Arguments.of("Immutable true – outer map put throws UnsupportedOperationException", outerImmutability, true, (Consumer<Map<String, Map<Integer, String>>>) clone -> {
            assertThrows(UnsupportedOperationException.class, () -> clone.put("newKey", new LinkedHashMap<>()), "Outer map put must fail");
        }), Arguments.of("Immutable true – outer map remove throws UnsupportedOperationException", outerRemove, true, (Consumer<Map<String, Map<Integer, String>>>) clone -> {
            assertThrows(UnsupportedOperationException.class, () -> clone.remove("A"), "Outer map remove must fail");
        }));
    }

    @Test
    void cloneMapOfMapsMutable_returnsDeepMutableCopy() {
        // given
        Map<String, Map<Integer, String>> source = originalMutable;
        // when
        Map<String, Map<Integer, String>> clone = MapUtilities.cloneMapOfMaps(source, false);
        // then
        // The outer map must be a different instance
        assertNotSame(source, clone, "Outer map should be a new instance");
        // The inner maps must also be new instances
        for (String key : source.keySet()) {
            Map<Integer, String> originalInner = source.get(key);
            Map<Integer, String> clonedInner = clone.get(key);
            assertNotSame(originalInner, clonedInner, "Inner map for key '" + key + "' should be a new instance");
            assertEquals(originalInner, clonedInner, "Inner map contents should be equal");
        }
        // Mutating the original after cloning must not affect the clone
        source.get("first").put(99, "ninety‑nine");
        assertFalse(clone.get("first").containsKey(99), "Clone must not reflect changes made to the original after cloning");
    }

    @Test
    void cloneMapOfMapsImmutable_returnsDeepUnmodifiableCopy() {
        // given
        Map<String, Map<Integer, String>> source = originalMutable;
        // when
        Map<String, Map<Integer, String>> clone = MapUtilities.cloneMapOfMaps(source, true);
        // then
        // The outer map must be unmodifiable
        assertThrows(UnsupportedOperationException.class, () -> clone.put("newKey", new LinkedHashMap<>()), "Outer map should be unmodifiable");
        // Each inner map must be unmodifiable
        for (Map<Integer, String> inner : clone.values()) {
            assertThrows(UnsupportedOperationException.class, () -> inner.put(999, "nine‑nine‑nine"), "Inner map should be unmodifiable");
        }
        // Verify contents are identical to the source
        assertEquals(source.size(), clone.size(), "Clone should have same number of entries as source");
        for (String key : source.keySet()) {
            assertEquals(source.get(key), clone.get(key), "Contents for key '" + key + "' should match");
        }
    }

    @Test
    void cloneMapOfMapsEmptyMap_returnsEmptyMap() {
        // given
        Map<String, Map<Integer, String>> empty = Collections.emptyMap();
        // when mutable copy
        Map<String, Map<Integer, String>> mutableCopy = MapUtilities.cloneMapOfMaps(empty, false);
        // when immutable copy
        Map<String, Map<Integer, String>> immutableCopy = MapUtilities.cloneMapOfMaps(empty, true);
        // then
        assertTrue(mutableCopy.isEmpty(), "Mutable copy of an empty map should be empty");
        assertTrue(immutableCopy.isEmpty(), "Immutable copy of an empty map should be empty");
        // immutable outer map should reject modifications
        assertThrows(UnsupportedOperationException.class, () -> immutableCopy.put("any", new LinkedHashMap<>()), "Immutable outer map should be unmodifiable");
    }

    @Test
    void cloneMapOfMapsWhenSourceInnerMapsAlreadyUnmodifiable_behavesCorrectly() {
        // given a source where inner maps are already unmodifiable
        Map<String, Map<Integer, String>> source = originalImmutable;
        // when cloning with immutable = true
        Map<String, Map<Integer, String>> clone = MapUtilities.cloneMapOfMaps(source, true);
        // then the outer map must be unmodifiable
        assertThrows(UnsupportedOperationException.class, () -> clone.put("new", new LinkedHashMap<>()), "Outer map should be unmodifiable even when source inner maps are already unmodifiable");
        // inner maps should still be unmodifiable
        for (Map<Integer, String> inner : clone.values()) {
            assertThrows(UnsupportedOperationException.class, () -> inner.clear(), "Inner map should remain unmodifiable");
        }
    }

    @ParameterizedTest(name = "{index} => {0}")
    @MethodSource("mutableCloneProvider")
    void cloneMapOfMapsMutable_VariousScenarios(String description, Map<String, Map<Integer, String>> original, boolean immutableFlag, Consumer<Map<String, Map<Integer, String>>> assertions) {
        // when
        Map<String, Map<Integer, String>> clone = MapUtilities.cloneMapOfMaps(original, immutableFlag);
        // then
        assertions.accept(clone);
    }

    @ParameterizedTest(name = "{index} => {0}")
    @MethodSource("immutableCloneProvider")
    void cloneMapOfMapsImmutable_VariousScenarios(String description, Map<String, Map<Integer, String>> original, boolean immutableFlag, Consumer<Map<String, Map<Integer, String>>> assertions) {
        // when
        Map<String, Map<Integer, String>> clone = MapUtilities.cloneMapOfMaps(original, immutableFlag);
        // then
        assertions.accept(clone);
    }

    @Test
    void cloneMapOfMaps_nullOriginal_throwsNullPointerException() {
        assertAll(() -> assertThrows(NullPointerException.class, () -> MapUtilities.cloneMapOfMaps(null, false), "null original with immutable=false should throw NPE"), () -> assertThrows(NullPointerException.class, () -> MapUtilities.cloneMapOfMaps(null, true), "null original with immutable=true should throw NPE"));
    }

    @Test
    void cloneMapOfMaps_nullInnerMap_throwsNullPointerException() {
        // Build a map where the inner map is null
        Map<String, Map<Integer, String>> mapWithNullInner = new LinkedHashMap<>();
        mapWithNullInner.put("X", null);
        // immutable = false
        assertThrows(NullPointerException.class, () -> MapUtilities.cloneMapOfMaps(mapWithNullInner, false), "null inner map with immutable=false should throw NPE");
        // immutable = true
        assertThrows(NullPointerException.class, () -> MapUtilities.cloneMapOfMaps(mapWithNullInner, true), "null inner map with immutable=true should throw NPE");
    }

    @Test
    void cloneMapOfMaps_originalIsLinkedHashMap_preservesInsertionOrder() {
        // given a LinkedHashMap with a known insertion order
        Map<String, Map<Integer, String>> source = new LinkedHashMap<>();
        source.put("first", Map.of(1, "one"));
        source.put("second", Map.of(2, "two"));
        source.put("third", Map.of(3, "three"));
        // when cloned mutably
        Map<String, Map<Integer, String>> mutableClone = MapUtilities.cloneMapOfMaps(source, false);
        // when cloned immutably
        Map<String, Map<Integer, String>> immutableClone = MapUtilities.cloneMapOfMaps(source, true);
        // then order must be preserved in both clones
        List<String> expected = List.of("first", "second", "third");
        assertEquals(expected, new ArrayList<>(mutableClone.keySet()), "Mutable clone must preserve order");
        assertEquals(expected, new ArrayList<>(immutableClone.keySet()), "Immutable clone must preserve order");
    }
}
