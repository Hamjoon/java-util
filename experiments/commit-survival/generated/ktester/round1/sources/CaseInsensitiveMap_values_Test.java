package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Stream;

class CaseInsensitiveMap_values_Test {

    private CaseInsensitiveMap<String, Integer> ciMap;

    private Map<String, Integer> wrappedMap;

    /**
     * Simple holder for method name and lambda invocation.
     */
    private static class MethodInvocation {

        final String methodName;

        final ThrowingConsumer<Collection<?>> action;

        MethodInvocation(String methodName, ThrowingConsumer<Collection<?>> action) {
            this.methodName = methodName;
            this.action = action;
        }

        void invoke(Collection<?> collection) {
            action.accept(collection);
        }

        @Override
        public String toString() {
            return methodName;
        }
    }

    @FunctionalInterface
    private interface ThrowingConsumer<T> {

        void accept(T t);
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh map for each test and populate it with known data
        ciMap = new CaseInsensitiveMap<>();
        ciMap.put("One", 1);
        ciMap.put("Two", 2);
        ciMap.put("Three", 3);
        // Obtain the underlying map via the public API (no reflection)
        wrappedMap = ciMap.getWrappedMap();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and ensure no test leaks state
        ciMap = null;
        wrappedMap = null;
    }

    /* -------------------------------------------------------------
     * Helper method to inject a specific backing map via reflection.
     * ------------------------------------------------------------- */
    private static void setInternalMap(CaseInsensitiveMap<?, ?> target, Map<?, ?> newMap) throws Exception {
        Field mapField = CaseInsensitiveMap.class.getDeclaredField("map");
        mapField.setAccessible(true);
        mapField.set(target, newMap);
    }

    /* -------------------------------------------------------------
     * Parameterized test for null-argument collection methods (addAll, removeAll, retainAll)
     * ------------------------------------------------------------- */
    private static Stream<MethodInvocation> nullArgumentMethods() {
        return Stream.of(new MethodInvocation("addAll", (Collection<?> c) -> c.addAll(null)), new MethodInvocation("removeAll", (Collection<?> c) -> c.removeAll(null)), new MethodInvocation("retainAll", (Collection<?> c) -> c.retainAll(null)));
    }

    @Test
    @DisplayName("values() returns a non‑null collection reflecting the map's values")
    void testValuesCollectionReflectsMapContents() {
        // given
        Collection<Integer> values = ciMap.values();
        // then
        assertNotNull(values, "values() should not return null");
        assertEquals(3, values.size(), "Collection size should match number of entries");
        assertTrue(values.containsAll(Arrays.asList(1, 2, 3)), "Collection should contain all values inserted into the map");
    }

    @Test
    @DisplayName("Modifying the collection view updates the underlying map")
    void testValuesModificationAffectsUnderlyingMap() {
        // given
        Collection<Integer> values = ciMap.values();
        Iterator<Integer> iterator = values.iterator();
        // when – remove the first element via the iterator
        assertTrue(iterator.hasNext(), "Iterator should have at least one element");
        Integer removed = iterator.next();
        iterator.remove();
        // then – the underlying map should no longer contain the removed value
        assertEquals(2, ciMap.size(), "Map size should decrease after removal via values iterator");
        assertFalse(wrappedMap.containsValue(removed), "Underlying map should no longer contain the removed value");
        assertEquals(2, values.size(), "Values collection size should reflect removal");
    }

    @Test
    @DisplayName("Attempting to add to the values collection throws UnsupportedOperationException")
    void testValuesAddUnsupported() {
        // given
        Collection<Integer> values = ciMap.values();
        // when / then
        assertThrows(UnsupportedOperationException.class, () -> values.add(99), "Adding to the values collection should not be supported");
    }

    @Test
    @DisplayName("Clearing the values collection clears the map")
    void testValuesClearClearsMap() {
        // given
        Collection<Integer> values = ciMap.values();
        // when
        values.clear();
        // then
        assertTrue(ciMap.isEmpty(), "Map should be empty after clearing the values collection");
        assertTrue(wrappedMap.isEmpty(), "Underlying map should also be empty");
    }

    @Test
    @DisplayName("Empty map returns an empty values collection")
    void testEmptyMapValues() {
        CaseInsensitiveMap<String, String> emptyMap = new CaseInsensitiveMap<>();
        Collection<String> values = emptyMap.values();
        assertNotNull(values, "values() should never be null");
        assertTrue(values.isEmpty(), "Values collection of an empty map must be empty");
        assertEquals(0, values.size(), "Size must be 0 for empty map");
    }

    @Test
    @DisplayName("Single entry values collection contains exactly that value")
    void testSingleEntryValues() {
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.put("Key", "one");
        Collection<String> values = map.values();
        assertEquals(1, values.size(), "Should contain exactly one value");
        assertTrue(values.contains("one"), "Values must contain the inserted value");
    }

    @Test
    @DisplayName("Multiple entries values collection contains all values (order not asserted)")
    void testMultipleEntriesValues() {
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.put("A", "alpha");
        map.put("B", "beta");
        map.put("C", "gamma");
        Collection<String> values = map.values();
        assertEquals(3, values.size(), "Should contain three values");
        assertTrue(values.containsAll(Arrays.asList("alpha", "beta", "gamma")), "Values collection must contain all inserted values");
    }

    @Test
    @DisplayName("Null value is reflected in the values collection")
    void testNullValueInCollection() {
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.put("NullKey", null);
        Collection<String> values = map.values();
        assertEquals(1, values.size(), "Collection size should be 1");
        assertTrue(values.contains(null), "Values collection must contain the null entry");
    }

    @Test
    @DisplayName("Values collection reflects map modifications after collection is obtained")
    void testValuesReflectsMapAdditions() {
        // ciMap already has 3 entries
        Collection<Integer> values = ciMap.values();
        ciMap.put("Four", 4);
        assertEquals(4, values.size(), "Values collection should reflect newly added entry");
        assertTrue(values.contains(4), "Values collection must contain the newly added value");
    }

    @Test
    @DisplayName("Values collection is the same object as the wrapped map's values view")
    void testValuesSameAsWrappedMapValues() {
        Collection<Integer> valuesFromCiMap = ciMap.values();
        Collection<Integer> valuesFromWrapped = wrappedMap.values();
        assertSame(valuesFromWrapped, valuesFromCiMap, "values() should return the exact collection view of the wrapped map");
    }

    @Test
    @DisplayName("Values collection add operation throws UnsupportedOperationException")
    void testValuesAddUnsupportedOperation() {
        Collection<Integer> values = ciMap.values();
        assertThrows(UnsupportedOperationException.class, () -> values.add(999), "Adding to the values collection must throw UnsupportedOperationException");
    }

    @Test
    @DisplayName("Values collection clear operation empties the underlying map")
    void testValuesClearEmptiesMap() {
        Collection<Integer> values = ciMap.values();
        values.clear();
        assertTrue(ciMap.isEmpty(), "Map must be empty after clearing values collection");
        assertTrue(values.isEmpty(), "Values collection must be empty after clear");
    }

    @Test
    @DisplayName("Values collection correctly reports duplicate values")
    void testValuesWithDuplicateValues() {
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.put("K1", "dup");
        map.put("K2", "dup");
        Collection<String> values = map.values();
        assertEquals(2, values.size(), "Size must reflect both entries even if values duplicate");
        assertTrue(values.contains("dup"), "Collection must contain the duplicate value");
    }

    @Test
    @DisplayName("Values collection toArray returns correct array")
    void testValuesToArray() {
        Collection<Integer> values = ciMap.values();
        Object[] array = values.toArray();
        assertEquals(values.size(), array.length, "Array length must match collection size");
        // Ensure every array element is present in the map values
        for (Object o : array) {
            assertTrue(values.contains(o), "Array element must be present in values collection");
        }
    }

    @Test
    @DisplayName("Values collection remains live after map.clear()")
    void testValuesLiveAfterMapClear() {
        Collection<Integer> values = ciMap.values();
        ciMap.clear();
        assertTrue(values.isEmpty(), "Values collection must reflect cleared map (empty)");
        assertEquals(0, values.size(), "Size must be 0 after map.clear()");
    }

    @Test
    @DisplayName("Values collection respects insertion order when backed by LinkedHashMap")
    void testValuesOrderWithLinkedHashMapBacking() throws Exception {
        // Replace internal map with a LinkedHashMap via reflection
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        setInternalMap(map, new LinkedHashMap<>());
        map.put("first", "A");
        map.put("second", "B");
        map.put("third", "C");
        List<String> expectedOrder = Arrays.asList("A", "B", "C");
        Collection<String> values = map.values();
        assertEquals(expectedOrder, new ArrayList<>(values), "Values should iterate in insertion order for LinkedHashMap backing");
    }

    @Test
    @DisplayName("Values collection reflects case‑insensitive key removal")
    void testValuesReflectsCaseInsensitiveRemoval() {
        ciMap.put("Key", 10);
        Collection<Integer> values = ciMap.values();
        assertTrue(values.contains(10), "Values must contain the added value before removal");
        // different case
        ciMap.remove("kEy");
        assertFalse(values.contains(10), "Values must no longer contain the removed value");
        assertEquals(3, values.size(), "Size must reflect removal (original 4 entries -> 3)");
    }

    @Test
    @DisplayName("Iterator remove multiple times updates map accordingly")
    void testIteratorRemoveMultipleTimes() {
        Collection<Integer> values = ciMap.values();
        Iterator<Integer> it = values.iterator();
        // remove first element
        assertTrue(it.hasNext());
        it.next();
        it.remove();
        // remove second element (which is now the first in the iterator)
        assertTrue(it.hasNext());
        it.next();
        it.remove();
        assertEquals(1, ciMap.size(), "Map should have only one entry left after two removals");
        assertEquals(1, values.size(), "Values collection size must match map size");
    }

    @Test
    @DisplayName("Iterator.remove() without prior next() throws IllegalStateException")
    void testIteratorRemoveWithoutNext() {
        Iterator<Integer> it = ciMap.values().iterator();
        assertThrows(IllegalStateException.class, it::remove, "Calling remove() before next() must throw IllegalStateException");
    }

    @Test
    @DisplayName("Iterator double remove on same element throws IllegalStateException")
    void testIteratorDoubleRemoveSameElement() {
        Iterator<Integer> it = ciMap.values().iterator();
        assertTrue(it.hasNext());
        it.next();
        // first removal ok
        it.remove();
        assertThrows(IllegalStateException.class, it::remove, "Second remove without next() must throw IllegalStateException");
    }

    @Test
    @DisplayName("values().addAll(null) throws NullPointerException")
    void testValuesAddAllNull() {
        Collection<Integer> values = ciMap.values();
        assertThrows(NullPointerException.class, () -> values.addAll(null), "addAll(null) must throw NullPointerException");
    }

    @Test
    @DisplayName("values().removeAll(null) throws NullPointerException")
    void testValuesRemoveAllNull() {
        Collection<Integer> values = ciMap.values();
        assertThrows(NullPointerException.class, () -> values.removeAll(null), "removeAll(null) must throw NullPointerException");
    }

    @Test
    @DisplayName("values().retainAll(null) throws NullPointerException")
    void testValuesRetainAllNull() {
        Collection<Integer> values = ciMap.values();
        assertThrows(NullPointerException.class, () -> values.retainAll(null), "retainAll(null) must throw NullPointerException");
    }

    @Test
    @DisplayName("values().toArray(null) throws NullPointerException")
    void testValuesToArrayNullArgument() {
        Collection<Integer> values = ciMap.values();
        assertThrows(NullPointerException.class, () -> values.toArray((Integer[]) null), "toArray(null) must throw NullPointerException");
    }

    @Test
    @DisplayName("Concurrent map backing still provides live values view")
    void testConcurrentMapBacking() throws Exception {
        // Create a CaseInsensitiveMap and swap its internal map with a ConcurrentHashMap
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        ConcurrentHashMap<String, Integer> concurrentMap = new ConcurrentHashMap<>();
        setInternalMap(map, concurrentMap);
        // Populate concurrently
        map.put("A", 1);
        map.put("B", 2);
        map.put("C", 3);
        Collection<Integer> values = map.values();
        // Simulate concurrent modification
        concurrentMap.put("D", 4);
        concurrentMap.remove("A");
        // Verify live view reflects changes
        assertTrue(values.contains(4), "Values view should reflect newly added entry");
        assertFalse(values.contains(1), "Values view should reflect removed entry");
        assertEquals(3, values.size(), "Size should match current map size after concurrent ops");
    }

    @ParameterizedTest(name = "{index} => method={0}")
    @MethodSource("nullArgumentMethods")
    @DisplayName("Collection methods with null argument throw NullPointerException")
    void testCollectionNullArgumentThrows(MethodInvocation invocation) {
        Collection<Integer> values = ciMap.values();
        assertThrows(NullPointerException.class, () -> invocation.invoke(values), invocation.methodName + "(null) should throw NullPointerException");
    }
}
