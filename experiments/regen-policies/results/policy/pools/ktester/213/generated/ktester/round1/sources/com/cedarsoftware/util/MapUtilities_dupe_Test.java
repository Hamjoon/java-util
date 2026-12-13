package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

// kept to match the template, though not used
@ExtendWith(MockitoExtension.class)
class MapUtilities_dupe_Test {

    private static Stream<Arguments> unmodifiableTrueScenarios() {
        // Scenario 1 – normal map with two entries
        Map<Class<?>, Set<String>> map1 = Map.of(String.class, Set.of("a", "b"), Integer.class, Set.of("1", "2"));
        // Scenario 2 – map containing a key that maps to an empty set
        Map<Class<?>, Set<String>> map2 = Map.of(Double.class, Set.of());
        return Stream.of(Arguments.of("Normal map, unmodifiable true", map1, null), Arguments.of("Map with empty set, unmodifiable true", map2, Double.class));
    }

    @Test
    void dupeMutableCopyCreatesIndependentMapAndSets() {
        // GIVEN
        Map<Class<?>, Set<Object>> original = new LinkedHashMap<>();
        Set<Object> stringSet = new LinkedHashSet<>(Arrays.asList("a", "b"));
        Set<Object> intSet = new LinkedHashSet<>(Arrays.asList(1, 2, 3));
        original.put(String.class, stringSet);
        original.put(Integer.class, intSet);
        // WHEN
        Map<Class<?>, Set<Object>> copy = MapUtilities.dupe(original, false);
        // THEN
        assertNotNull(copy, "Resulting map should not be null");
        assertEquals(original.size(), copy.size(), "Map size should be preserved");
        assertTrue(copy.containsKey(String.class));
        assertTrue(copy.containsKey(Integer.class));
        // Verify that the sets are equal but not the same instance
        Set<Object> copiedStringSet = copy.get(String.class);
        Set<Object> copiedIntSet = copy.get(Integer.class);
        assertEquals(stringSet, copiedStringSet, "String set contents should be equal");
        assertEquals(intSet, copiedIntSet, "Integer set contents should be equal");
        assertNotSame(stringSet, copiedStringSet, "String set should be a new instance");
        assertNotSame(intSet, copiedIntSet, "Integer set should be a new instance");
        // Modifying the original sets must not affect the copy
        stringSet.add("c");
        intSet.remove(1);
        assertFalse(copiedStringSet.contains("c"), "Copy should not reflect additions to original");
        assertTrue(copiedIntSet.contains(1), "Copy should not reflect removals from original");
    }

    @Test
    void dupeUnmodifiableReturnsImmutableMapAndSets() {
        // GIVEN
        Map<Class<?>, Set<Object>> original = new LinkedHashMap<>();
        Set<Object> boolSet = new LinkedHashSet<>(Arrays.asList(Boolean.TRUE, Boolean.FALSE));
        original.put(Boolean.class, boolSet);
        // WHEN
        Map<Class<?>, Set<Object>> unmodifiableCopy = MapUtilities.dupe(original, true);
        // THEN
        assertNotNull(unmodifiableCopy);
        assertEquals(1, unmodifiableCopy.size());
        assertTrue(unmodifiableCopy.containsKey(Boolean.class));
        // The map itself must be unmodifiable
        assertThrows(UnsupportedOperationException.class, () -> unmodifiableCopy.put(String.class, new HashSet<>()));
        // The set inside must also be unmodifiable
        Set<Object> copiedBoolSet = unmodifiableCopy.get(Boolean.class);
        assertEquals(boolSet, copiedBoolSet);
        assertThrows(UnsupportedOperationException.class, () -> copiedBoolSet.add("new"));
    }

    @Test
    void dupeWithEmptyMapReturnsEmptyMap() {
        // GIVEN
        Map<Class<?>, Set<Object>> empty = Collections.emptyMap();
        // WHEN
        Map<Class<?>, Set<Object>> resultMutable = MapUtilities.dupe(empty, false);
        Map<Class<?>, Set<Object>> resultUnmodifiable = MapUtilities.dupe(empty, true);
        // THEN
        assertNotNull(resultMutable);
        assertTrue(resultMutable.isEmpty());
        assertNotNull(resultUnmodifiable);
        assertTrue(resultUnmodifiable.isEmpty());
        // Unmodifiable result must still throw on modification attempts
        assertThrows(UnsupportedOperationException.class, () -> resultUnmodifiable.put(String.class, new HashSet<>()));
    }

    /**
     * Verify that when {@code unmodifiable} is {@code false} the returned map is mutable.
     * The method should also return mutable, independent sets.
     */
    @Test
    void dupeWhenUnmodifiableFalse_ReturnsMutableMapAndSets() {
        // GIVEN – a small immutable source map created via Map.of
        Map<Class<?>, Set<String>> source = Map.of(String.class, Set.of("x"));
        // WHEN
        Map<Class<?>, Set<String>> result = MapUtilities.dupe(source, false);
        // THEN – map is mutable: we can put a new entry without exception
        assertDoesNotThrow(() -> result.put(Integer.class, new HashSet<>(List.of("1"))));
        assertTrue(result.containsKey(Integer.class));
        // The existing set is also mutable – adding a new element succeeds
        Set<String> stringSet = result.get(String.class);
        assertDoesNotThrow(() -> stringSet.add("y"));
        assertTrue(stringSet.contains("y"));
    }

    /**
     * Parameterized tests for the various unmodifiable‑true scenarios.
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("unmodifiableTrueScenarios")
    void dupeWhenUnmodifiableTrue_VariousScenarios(String description, Map<Class<?>, Set<String>> source, Class<?> keyWithEmptySet) {
        // WHEN
        Map<Class<?>, Set<String>> result = MapUtilities.dupe(source, true);
        // THEN – the returned map must be unmodifiable
        assertThrows(UnsupportedOperationException.class, () -> result.put(Double.class, new HashSet<>(List.of("d"))));
        // Each value set must be unmodifiable as well
        for (Map.Entry<Class<?>, Set<String>> entry : result.entrySet()) {
            Set<String> set = entry.getValue();
            assertThrows(UnsupportedOperationException.class, () -> set.add("new"));
        }
        // Edge‑case: verify that an empty set is also wrapped as unmodifiable
        if (keyWithEmptySet != null) {
            Set<String> emptySet = result.get(keyWithEmptySet);
            assertNotNull(emptySet);
            assertTrue(emptySet.isEmpty());
            assertThrows(UnsupportedOperationException.class, () -> emptySet.add("any"));
        }
    }

    /**
     * Verify handling of a {@code null} key in the source map when the result should be mutable.
     */
    @Test
    void dupeWithNullKey_MutableResult() {
        // GIVEN – a HashMap that permits a null key
        Map<Class<?>, Set<String>> source = new HashMap<>();
        source.put(null, Set.of("x"));
        // WHEN
        Map<Class<?>, Set<String>> result = MapUtilities.dupe(source, false);
        // THEN – the null key is present
        assertTrue(result.containsKey(null));
        Set<String> resultSet = result.get(null);
        assertEquals(Set.of("x"), resultSet);
        // The set must be mutable (add succeeds) and independent from the original
        assertDoesNotThrow(() -> resultSet.add("y"));
        assertTrue(resultSet.contains("y"));
        assertFalse(source.get(null).contains("y"));
    }

    /**
     * Verify handling of a {@code null} key in the source map when the result should be unmodifiable.
     */
    @Test
    void dupeWithNullKey_UnmodifiableResult() {
        // GIVEN – a HashMap with a null key
        Map<Class<?>, Set<String>> source = new HashMap<>();
        source.put(null, Set.of("y"));
        // WHEN
        Map<Class<?>, Set<String>> result = MapUtilities.dupe(source, true);
        // THEN – map is unmodifiable
        assertThrows(UnsupportedOperationException.class, () -> result.put(String.class, new HashSet<>()));
        // Null key is still present
        assertTrue(result.containsKey(null));
        Set<String> resultSet = result.get(null);
        assertEquals(Set.of("y"), resultSet);
        // The set is also unmodifiable
        assertThrows(UnsupportedOperationException.class, () -> resultSet.add("z"));
    }

    /**
     * When the original set is already unmodifiable, {@code dupe(..., false)} must still
     * produce a *new* mutable {@link LinkedHashSet} that is independent of the source.
     */
    @Test
    void dupeOriginalSetUnmodifiable_ReturnsMutableIndependentSet() {
        // GIVEN – source map with an unmodifiable set
        Set<String> originalUnmodifiable = Collections.unmodifiableSet(new HashSet<>(List.of("y")));
        Map<Class<?>, Set<String>> source = Map.of(String.class, originalUnmodifiable);
        // WHEN
        Map<Class<?>, Set<String>> result = MapUtilities.dupe(source, false);
        // THEN – the returned set is mutable
        Set<String> resultSet = result.get(String.class);
        assertNotSame(originalUnmodifiable, resultSet, "Returned set should be a new instance");
        assertDoesNotThrow(() -> resultSet.add("z"));
        assertTrue(resultSet.containsAll(List.of("y", "z")));
        // Original set remains unchanged (still unmodifiable and without "z")
        assertFalse(originalUnmodifiable.contains("z"));
        assertThrows(UnsupportedOperationException.class, () -> originalUnmodifiable.add("z"));
    }
}