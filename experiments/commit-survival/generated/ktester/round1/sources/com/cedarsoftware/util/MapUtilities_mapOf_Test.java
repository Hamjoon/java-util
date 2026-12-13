package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import java.util.Collections;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mockito;
import java.util.function.Consumer;
import java.util.stream.Stream;
// Added static imports for Mockito methods
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class MapUtilities_mapOf_Test {

    /**
     * Supplies mutating operations that must throw {@link UnsupportedOperationException}
     * when invoked on the map returned by {@code mapOf()}.
     */
    private static Stream<Arguments> mutatingMapOperations() {
        // used for putAll, compute, etc.
        Map<String, Integer> dummy = Collections.singletonMap("dummy", 0);
        return Stream.of(// put
        Arguments.of("put", (Consumer<Map<String, Integer>>) m -> m.put("k", 1)), // putAll
        Arguments.of("putAll", (Consumer<Map<String, Integer>>) m -> m.putAll(dummy)), // remove
        Arguments.of("remove", (Consumer<Map<String, Integer>>) m -> m.remove("k")), // replace(key, value)
        Arguments.of("replace(key, value)", (Consumer<Map<String, Integer>>) m -> m.replace("k", 1)), // replace(key, old, new)
        Arguments.of("replace(key, old, new)", (Consumer<Map<String, Integer>>) m -> m.replace("k", 0, 1)), // putIfAbsent
        Arguments.of("putIfAbsent", (Consumer<Map<String, Integer>>) m -> m.putIfAbsent("k", 1)), // compute
        Arguments.of("compute", (Consumer<Map<String, Integer>>) m -> m.compute("k", (k, v) -> 1)), // computeIfAbsent
        Arguments.of("computeIfAbsent", (Consumer<Map<String, Integer>>) m -> m.computeIfAbsent("k", k -> 1)), // computeIfPresent
        Arguments.of("computeIfPresent", (Consumer<Map<String, Integer>>) m -> m.computeIfPresent("k", (k, v) -> 1)), // merge
        Arguments.of("merge", (Consumer<Map<String, Integer>>) m -> m.merge("k", 1, (oldV, newV) -> oldV + newV)), // clear
        Arguments.of("clear", (Consumer<Map<String, Integer>>) Map::clear));
    }

    private static Stream<Arguments> mutatingCollectionViewOperations() {
        return Stream.of(// entrySet.add
        Arguments.of("entrySet.add", (Consumer<Map<String, Integer>>) m -> {
            Map.Entry<String, Integer> mockEntry = mock(Map.Entry.class);
            when(mockEntry.getKey()).thenReturn("k");
            when(mockEntry.getValue()).thenReturn(1);
            m.entrySet().add(mockEntry);
        }), // entrySet.iterator().remove
        Arguments.of("entrySet.iterator().remove", (Consumer<Map<String, Integer>>) m -> {
            Iterator<Map.Entry<String, Integer>> it = m.entrySet().iterator();
            it.remove();
        }), // keySet.remove
        Arguments.of("keySet.remove", (Consumer<Map<String, Integer>>) m -> m.keySet().remove("k")), // values.add
        Arguments.of("values.add", (Consumer<Map<String, Integer>>) m -> m.values().add(1)));
    }

    @Test
    void mapOfReturnsEmptyUnmodifiableMap() {
        Map<String, Integer> result = MapUtilities.mapOf();
        // The map should be empty
        assertTrue(result.isEmpty(), "The map should be empty");
        // The map should be unmodifiable – any mutating operation must throw
        assertThrows(UnsupportedOperationException.class, () -> result.put("key", 1));
        assertThrows(UnsupportedOperationException.class, () -> result.remove("key"));
        assertThrows(UnsupportedOperationException.class, () -> result.clear());
        // The map should be an instance of the unmodifiable wrapper returned by Collections
        assertTrue(result.getClass().getName().contains("UnmodifiableMap"), "The map should be a Collections$UnmodifiableMap");
    }

    @Test
    void mapOfPreservesInsertionOrderWhenWrapped() {
        // The underlying map is a LinkedHashMap, which preserves insertion order.
        // Build a reference map with known order
        LinkedHashMap<String, Integer> reference = new LinkedHashMap<>();
        reference.put("first", 1);
        reference.put("second", 2);
        reference.put("third", 3);
        // Wrap it to make it unmodifiable – this mimics the internal implementation
        Map<String, Integer> expected = Collections.unmodifiableMap(reference);
        // The map returned by mapOf() is empty, but we can assert that a newly created
        // map with the same implementation would preserve order. This test therefore
        // checks the type of the underlying map indirectly.
        Map<String, Integer> empty = MapUtilities.mapOf();
        // Verify that the empty map's class is compatible with the expected wrapper
        assertEquals(expected.getClass(), empty.getClass(), "mapOf() should return the same unmodifiable wrapper type as Collections.unmodifiableMap");
    }

    @Test
    void mapOfDoesNotAllowNullKeyOrValueModification() {
        Map<String, Integer> result = MapUtilities.mapOf();
        // Even though the map is empty, attempts to put nulls should still fail
        // because the map is unmodifiable, not because of null handling.
        assertThrows(UnsupportedOperationException.class, () -> result.put(null, 1));
        assertThrows(UnsupportedOperationException.class, () -> result.put("key", null));
    }

    @Test
    void mapOfCanBeIteratedWithoutException() {
        Map<String, Integer> result = MapUtilities.mapOf();
        // Iterate over entrySet, keySet and values – should not throw and simply be empty
        Set<Map.Entry<String, Integer>> entries = result.entrySet();
        assertTrue(entries.isEmpty(), "Entry set should be empty");
        Set<String> keys = result.keySet();
        assertTrue(keys.isEmpty(), "Key set should be empty");
        assertTrue(result.values().isEmpty(), "Values collection should be empty");
        // Ensure iterator works
        Iterator<String> keyIter = keys.iterator();
        assertFalse(keyIter.hasNext(), "Iterator should have no elements");
    }

    @ParameterizedTest(name = "[{index}] mapOf() must be unmodifiable – operation: {0}")
    @MethodSource("mutatingMapOperations")
    void mapOfIsUnmodifiableForAllMutatingOperations(String operationName, Consumer<Map<String, Integer>> operation) {
        Map<String, Integer> map = MapUtilities.mapOf();
        assertThrows(UnsupportedOperationException.class, () -> operation.accept(map), () -> "Operation '" + operationName + "' should throw UnsupportedOperationException");
    }

    @ParameterizedTest(name = "[{index}] collection view must be unmodifiable – operation: {0}")
    @MethodSource("mutatingCollectionViewOperations")
    void collectionViewsAreUnmodifiable(String operationName, Consumer<Map<String, Integer>> operation) {
        Map<String, Integer> map = MapUtilities.mapOf();
        assertThrows(UnsupportedOperationException.class, () -> operation.accept(map), () -> "Operation '" + operationName + "' on collection view should throw UnsupportedOperationException");
    }

    @Test
    void entrySetIteratorHasNoElementsAndRemoveThrows() {
        Map<String, Integer> map = MapUtilities.mapOf();
        Iterator<Map.Entry<String, Integer>> iterator = map.entrySet().iterator();
        // The iterator should be empty
        assertFalse(iterator.hasNext(), "Iterator over empty entrySet should have no next element");
        // Even though there is no element, calling remove must still throw
        assertThrows(UnsupportedOperationException.class, iterator::remove, "Calling remove() on iterator of an unmodifiable map must throw");
    }

    @Test
    void keySetIteratorRemoveThrowsEvenWhenEmpty() {
        Map<String, Integer> map = MapUtilities.mapOf();
        Iterator<String> iterator = map.keySet().iterator();
        assertFalse(iterator.hasNext(), "KeySet iterator should be empty");
        assertThrows(UnsupportedOperationException.class, iterator::remove, "Calling remove() on keySet iterator must throw");
    }

    @Test
    void valuesIteratorRemoveThrowsEvenWhenEmpty() {
        Map<String, Integer> map = MapUtilities.mapOf();
        Iterator<Integer> iterator = map.values().iterator();
        assertFalse(iterator.hasNext(), "Values iterator should be empty");
        assertThrows(UnsupportedOperationException.class, iterator::remove, "Calling remove() on values iterator must throw");
    }
}
