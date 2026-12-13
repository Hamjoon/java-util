package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mockito;
import java.lang.reflect.Field;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class CaseInsensitiveSet_size_Test {

    /* ---------------------------------------------------------------------- */
    private CaseInsensitiveSet<Object> defaultSet;

    private CaseInsensitiveSet<String> customMapSet;

    @BeforeEach
    void setupBeforeEach() {
        defaultSet = new CaseInsensitiveSet<>();
        // Use a LinkedHashMap‑backed CaseInsensitiveMap to verify ordering does not affect size().
        customMapSet = new CaseInsensitiveSet<>(Collections.emptySet(), new CaseInsensitiveMap<>(Collections.emptyMap(), new LinkedHashMap<>()));
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references – helps GC in long test runs.
        defaultSet = null;
        customMapSet = null;
    }

    /* ---------------------------------------------------------------------- */
    private static Stream<Arguments> basicFunctionalityProvider() {
        return Stream.of(// 1) newly created set
        Arguments.of(// elementsToAdd
        Collections.emptyList(), // elementToRemove
        null, // clear
        false, // mockMapSize
        null, // injectNullMap
        false, // exceptionClass
        null, 0, "A newly created CaseInsensitiveSet should be empty"), // 2) add three distinct elements
        Arguments.of(Arrays.asList("Apple", "Banana", "Cherry"), null, false, null, false, null, 3, "After adding three distinct elements the set contains three items"), // 3) case‑insensitive duplicate
        Arguments.of(Arrays.asList("Apple", "Banana", "apple"), null, false, null, false, null, 2, "Adding \"Apple\" then \"apple\" does not increase the count"), // 4) remove an existing element
        Arguments.of(Arrays.asList("Apple", "Banana", "Cherry"), "Banana", false, null, false, null, 2, "After removing an existing element the size must decrease by one"), // 5) clear the set
        Arguments.of(Arrays.asList("Apple", "Banana"), null, true, null, false, null, 0, "Calling clear() empties the set"), // 6) mock map size = 5
        Arguments.of(Collections.emptyList(), null, false, 5, false, null, 5, "Inject a mock Map via reflection whose size() returns 5"), // 7) inject null map => NPE
        Arguments.of(Collections.emptyList(), null, false, null, true, NullPointerException.class, -1, "Inject a null Map; size() should throw NullPointerException"));
    }

    /* ---------------------------------------------------------------------- */
    private static Stream<Arguments> afterAddAllProvider() {
        return Stream.of(Arguments.of(Collections.emptyList(), Arrays.asList("dog", "cat", "Dog"), 2, "addAll should add elements case‑insensitively; \"dog\" and \"Dog\" are the same"), Arguments.of(Arrays.asList("Apple"), Collections.emptyList(), 1, "Calling addAll with an empty collection must not change the size"));
    }

    /* ---------------------------------------------------------------------- */
    private static Stream<Arguments> afterRemoveAllProvider() {
        return Stream.of(Arguments.of(Arrays.asList("One", "Two", "Three"), Arrays.asList("two", "FOUR"), 2, "removeAll removes matching elements case‑insensitively"), Arguments.of(Collections.emptyList(), Arrays.asList("any"), 0, "removeAll on an empty set must keep size at 0"));
    }

    /* ---------------------------------------------------------------------- */
    private static Stream<Arguments> afterRetainAllProvider() {
        return Stream.of(Arguments.of(Arrays.asList("Alpha", "Beta", "Gamma"), Arrays.asList("beta", "delta"), 1, "retainAll keeps only elements present in the supplied collection (case‑insensitive)"), Arguments.of(Arrays.asList("X", "Y"), Collections.emptyList(), 0, "retainAll with an empty collection clears the set"));
    }

    /* ---------------------------------------------------------------------- */
    private static Stream<Arguments> largeElementsProvider() {
        return Stream.of(// 1000 distinct strings
        Arguments.of(1000, 1, 1000, "Add 1000 distinct strings; size must reflect the large count"), // 1000 strings each inserted 5 times with varying cases -> 200 unique
        Arguments.of(1000, 5, 200, "Add 1000 strings each 5 times with different cases; only 200 unique remain"));
    }

    @Test
    void sizeWithDefaultConstructor() {
        assertEquals(0, defaultSet.size(), "Newly created set should be empty");
        defaultSet.add(42);
        defaultSet.add("Hello");
        assertEquals(2, defaultSet.size(), "Size should reflect two distinct elements");
        // Adding a duplicate string with different case must not increase size.
        defaultSet.add("hello");
        assertEquals(2, defaultSet.size(), "Case‑insensitive duplicate must not change size");
        // Remove an element and verify size decreases.
        defaultSet.remove(42);
        assertEquals(1, defaultSet.size(), "Size should decrease after removal");
        // Removing the remaining element by different case.
        defaultSet.remove("HELLO");
        assertEquals(0, defaultSet.size(), "Set should be empty after removing last element");
    }

    @Test
    void sizeWithInitialCapacityConstructor() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>(10);
        assertEquals(0, set.size(), "Set created with capacity should start empty");
        set.addAll(Arrays.asList("One", "Two", "Three"));
        assertEquals(3, set.size(), "Size must match number of distinct elements added");
    }

    @Test
    void sizeWithInitialCapacityAndLoadFactorConstructor() {
        CaseInsensitiveSet<Integer> set = new CaseInsensitiveSet<>(5, 0.75f);
        assertEquals(0, set.size(), "Empty set after construction with capacity & load factor");
        set.addAll(Arrays.asList(1, 2, 3, 4));
        assertEquals(4, set.size(), "Size reflects added integer elements");
    }

    @Test
    void sizeWithCollectionConstructor() {
        List<String> source = Arrays.asList("Apple", "Banana", "apple", "BANANA");
        // The collection constructor should deduplicate case‑insensitive strings.
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>(source);
        assertEquals(2, set.size(), "Case‑insensitive duplicates in collection must be collapsed");
        assertTrue(set.contains("Apple"));
        assertTrue(set.contains("Banana"));
    }

    @Test
    void sizeWithCustomBackingMapConstructor() {
        // Backing map is a LinkedHashMap (preserves insertion order) wrapped in CaseInsensitiveMap.
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>(Collections.emptySet(), new CaseInsensitiveMap<>(Collections.emptyMap(), new LinkedHashMap<>()));
        assertEquals(0, set.size(), "Custom‑backed set starts empty");
        set.addAll(Arrays.asList("X", "y", "Z"));
        assertEquals(3, set.size(), "Size should reflect three distinct elements");
        // Adding a duplicate with different case does not affect size.
        set.add("x");
        assertEquals(3, set.size(), "Duplicate (different case) must not increase size");
    }

    @Test
    void sizeRemainsConsistentAfterBulkOperations() {
        Set<Object> set = new CaseInsensitiveSet<>();
        set.addAll(Arrays.asList("One", "Two", "Three", 100, 200));
        assertEquals(5, set.size(), "Initial bulk add should give correct size");
        // removeAll should correctly update size
        set.removeAll(Arrays.asList("two", 100));
        assertEquals(3, set.size(), "Size after removeAll must reflect remaining elements");
        // retainAll should also keep size accurate
        set.retainAll(Arrays.asList("One", "three"));
        assertEquals(2, set.size(), "Size after retainAll must match retained elements");
    }

    @ParameterizedTest(name = "{index}: {7}")
    @MethodSource("basicFunctionalityProvider")
    void sizeBasicFunctionality(List<Object> elementsToAdd, Object elementToRemove, boolean clear, Integer mockMapSize, boolean injectNullMap, Class<? extends Throwable> expectedException, int expectedSize, String description) throws Exception {
        // Create a fresh set instance
        CaseInsensitiveSet<Object> set = new CaseInsensitiveSet<>();
        // ----- inject custom map or null map when required -----
        if (mockMapSize != null) {
            @SuppressWarnings("unchecked")
            Map<Object, Object> mockMap = Mockito.mock(Map.class);
            Mockito.when(mockMap.size()).thenReturn(mockMapSize);
            // use reflection to replace the private 'map' field
            Field mapField = CaseInsensitiveSet.class.getDeclaredField("map");
            mapField.setAccessible(true);
            mapField.set(set, mockMap);
        } else if (injectNullMap) {
            Field mapField = CaseInsensitiveSet.class.getDeclaredField("map");
            mapField.setAccessible(true);
            mapField.set(set, null);
        }
        // ----- perform normal operations if we are not testing injection failures -----
        if (expectedException == null) {
            // add elements
            for (Object e : elementsToAdd) {
                set.add(e);
            }
            // optional remove
            if (elementToRemove != null) {
                set.remove(elementToRemove);
            }
            // optional clear
            if (clear) {
                set.clear();
            }
            assertEquals(expectedSize, set.size(), "Size mismatch for scenario: " + description);
        } else {
            // Expect the exception when calling size()
            assertThrows(expectedException, set::size, "Expected exception not thrown for scenario: " + description);
        }
    }

    @ParameterizedTest(name = "{index}: {3}")
    @MethodSource("afterAddAllProvider")
    void sizeAfterAddAll(List<String> initialElements, List<String> addAllElements, int expectedSize, String description) {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        initialElements.forEach(set::add);
        set.addAll(addAllElements);
        assertEquals(expectedSize, set.size(), description);
    }

    @ParameterizedTest(name = "{index}: {3}")
    @MethodSource("afterRemoveAllProvider")
    void sizeAfterRemoveAll(List<String> initialElements, List<String> removeAllElements, int expectedSize, String description) {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        initialElements.forEach(set::add);
        set.removeAll(removeAllElements);
        assertEquals(expectedSize, set.size(), description);
    }

    @ParameterizedTest(name = "{index}: {3}")
    @MethodSource("afterRetainAllProvider")
    void sizeAfterRetainAll(List<String> initialElements, List<String> retainAllElements, int expectedSize, String description) {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        initialElements.forEach(set::add);
        set.retainAll(retainAllElements);
        assertEquals(expectedSize, set.size(), description);
    }

    /* ---------------------------------------------------------------------- */
    @Test
    void sizeAfterIteratorRemove() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.addAll(Arrays.asList("Red", "Green", "Blue"));
        Iterator<String> it = set.iterator();
        assertTrue(it.hasNext());
        // remove first element
        it.next();
        it.remove();
        assertEquals(2, set.size(), "Iterating and removing first element should decrease size");
    }

    @ParameterizedTest(name = "{index}: {3}")
    @MethodSource("largeElementsProvider")
    void sizeWithLargeNumberOfElements(int elementCount, int duplicateFactor, int expectedSize, String description) {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        for (int i = 0; i < elementCount; i++) {
            String base = "item" + i;
            // insert the base string 'duplicateFactor' times with different cases
            for (int d = 0; d < duplicateFactor; d++) {
                String variant = (d % 2 == 0) ? base.toUpperCase() : base.toLowerCase();
                set.add(variant);
            }
        }
        assertEquals(expectedSize, set.size(), description);
    }

    /* ---------------------------------------------------------------------- */
    @Test
    void sizeAfterMixedOperations() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        // start with A,B
        set.addAll(Arrays.asList("A", "B"));
        // addAll c,D
        set.addAll(Arrays.asList("c", "D"));
        // remove "b"
        set.remove("b");
        // retain only a,c
        set.retainAll(Arrays.asList("a", "c"));
        assertEquals(2, set.size(), "Sequence A,B → addAll c,D → remove \"b\" → retain a,c should end with size 2");
    }

    /* ---------------------------------------------------------------------- */
    @Test
    void sizeWithConcurrentSkipListMapBacking() throws Exception {
        // Create a real ConcurrentSkipListMap and inject it
        ConcurrentSkipListMap<String, Object> concurrentMap = new ConcurrentSkipListMap<>();
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>(Collections.emptySet(), new CaseInsensitiveMap<>(Collections.emptyMap(), concurrentMap));
        set.addAll(Arrays.asList("alpha", "beta"));
        assertEquals(2, set.size(), "Size must be correct when backing map is ConcurrentSkipListMap");
    }

    /* ---------------------------------------------------------------------- */
    @Test
    void sizePropagatesRuntimeExceptionFromMap() throws Exception {
        @SuppressWarnings("unchecked")
        Map<Object, Object> mockMap = Mockito.mock(Map.class);
        Mockito.when(mockMap.size()).thenThrow(new RuntimeException("boom"));
        CaseInsensitiveSet<Object> set = new CaseInsensitiveSet<>();
        // inject mock
        Field mapField = CaseInsensitiveSet.class.getDeclaredField("map");
        mapField.setAccessible(true);
        mapField.set(set, mockMap);
        RuntimeException ex = assertThrows(RuntimeException.class, set::size, "RuntimeException from backing map should propagate");
        assertEquals("boom", ex.getMessage());
    }

    /* ---------------------------------------------------------------------- */
    @Test
    void sizePropagatesUnsupportedOperationExceptionFromMap() throws Exception {
        @SuppressWarnings("unchecked")
        Map<Object, Object> mockMap = Mockito.mock(Map.class);
        Mockito.when(mockMap.size()).thenThrow(new UnsupportedOperationException("not supported"));
        CaseInsensitiveSet<Object> set = new CaseInsensitiveSet<>();
        // inject mock
        Field mapField = CaseInsensitiveSet.class.getDeclaredField("map");
        mapField.setAccessible(true);
        mapField.set(set, mockMap);
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, set::size, "UnsupportedOperationException from backing map should propagate");
        assertEquals("not supported", ex.getMessage());
    }

    /* ---------------------------------------------------------------------- */
    @Test
    void sizePropagatesConcurrentModificationExceptionFromMap() throws Exception {
        @SuppressWarnings("unchecked")
        Map<Object, Object> mockMap = Mockito.mock(Map.class);
        Mockito.when(mockMap.size()).thenThrow(new ConcurrentModificationException("concurrent change"));
        CaseInsensitiveSet<Object> set = new CaseInsensitiveSet<>();
        // inject mock
        Field mapField = CaseInsensitiveSet.class.getDeclaredField("map");
        mapField.setAccessible(true);
        mapField.set(set, mockMap);
        ConcurrentModificationException ex = assertThrows(ConcurrentModificationException.class, set::size, "ConcurrentModificationException from backing map should propagate");
        assertEquals("concurrent change", ex.getMessage());
    }
}