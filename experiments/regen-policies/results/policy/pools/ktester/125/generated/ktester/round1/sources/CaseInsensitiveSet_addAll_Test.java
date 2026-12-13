package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class CaseInsensitiveSet_addAll_Test {

    /**
     * The set used for the majority of the tests – default backing map.
     */
    private CaseInsensitiveSet<String> defaultSet;

    /**
     * A set that uses a {@link java.util.LinkedHashMap} as the backing map – preserves insertion order.
     */
    private CaseInsensitiveSet<String> orderedSet;

    @BeforeEach
    void setupBeforeEach() {
        defaultSet = new CaseInsensitiveSet<>();
        // orderedSet is created lazily in the test that needs it.
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references – helps the GC in long test suites.
        defaultSet = null;
        orderedSet = null;
    }

    // -----------------------------------------------------------------
    private static Stream<Arguments> basicFunctionalityProvider() {
        return Stream.of(Arguments.of("Adding three distinct elements to an initially empty CaseInsensitiveSet should increase the size and return true.", List.of("apple", "banana", "cherry"), true, Collections.emptySet()), Arguments.of("Adding elements that are already present in the set (no new elements) should leave the size unchanged and return false.", List.of("apple", "banana"), false, Set.of("apple", "banana")), Arguments.of("Adding a collection that contains both existing (\"banana\") and new elements (\"date\", \"elderberry\") should increase the size and return true.", List.of("banana", "date", "elderberry"), true, Set.of("apple", "banana")), Arguments.of("Adding an empty collection should not change the set and therefore return false.", Collections.emptyList(), false, Collections.emptySet()));
    }

    // -----------------------------------------------------------------
    private static Stream<Arguments> exceptionalProvider() {
        return Stream.of(Arguments.of("Passing a null collection should cause a NullPointerException.", null), Arguments.of("Collection containing a null element should cause a NullPointerException.", Arrays.asList((String) null, "fig")));
    }

    // -----------------------------------------------------------------
    private static Stream<Arguments> caseInsensitivityProvider() {
        return Stream.of(Arguments.of("Adding two distinct strings with different cases to an empty set should add both elements and return true.", List.of("Apple", "banana"), true, Collections.emptySet()), Arguments.of("When the set already contains \"Apple\" and \"banana\", adding \"apple\" (duplicate case‑insensitively), \"BANANA\" (duplicate) and a new element \"Cherry\" should increase the size by one and return true.", List.of("apple", "BANANA", "Cherry"), true, Set.of("Apple", "banana")), Arguments.of("Adding only case‑variant duplicates of existing elements should not change the set and therefore return false.", List.of("APPLE", "BANANA"), false, Set.of("Apple", "banana")));
    }

    // -----------------------------------------------------------------
    private static Stream<Arguments> duplicateWithinCollectionProvider() {
        return Stream.of(Arguments.of("A collection containing duplicate entries should still add each unique element once; the set grows and the method returns true.", List.of("fig", "fig", "grape"), true, Collections.emptySet()), Arguments.of("If the set already contains \"fig\", adding a collection that only repeats \"fig\" should not modify the set and should return false.", List.of("fig", "fig"), false, Set.of("fig")));
    }

    // -----------------------------------------------------------------
    private static List<String> generateLargeList() {
        List<String> list = new ArrayList<>(100);
        for (int i = 0; i < 100; i++) {
            list.add("item" + i);
        }
        return list;
    }

    private static Stream<Arguments> largeCollectionProvider() {
        List<String> large = generateLargeList();
        return Stream.of(Arguments.of("Adding a large collection (100 distinct strings) to an empty set should increase the size and return true.", large, true, Collections.emptySet()), Arguments.of("Adding the same large collection again should not change the set and therefore return false.", large, false, // pre‑populate with the same 100 items
        new HashSet<>(large)));
    }

    // -----------------------------------------------------------------
    private static Stream<Arguments> heterogeneousProvider() {
        return Stream.of(Arguments.of("When the set is declared as CaseInsensitiveSet<Object>, adding a collection with mixed types (Integer, String, Double, Boolean) should add all distinct elements and return true.", List.of(1, "two", 3.0, true), true, Collections.emptySet()), Arguments.of("Adding a collection that contains only elements already present (1 and \"two\") should leave the set unchanged and return false.", List.of(1, "two"), false, Set.of(1, "two")));
    }

    /**
     * Simple positive case – new elements are added and the method reports a change.
     */
    @Test
    void addAllAddsElementsAndReturnsTrue() {
        List<String> toAdd = Arrays.asList("One", "Two", "Three");
        boolean changed = defaultSet.addAll(toAdd);
        assertTrue(changed, "addAll should return true when the set is modified");
        assertEquals(3, defaultSet.size(), "Set should contain three elements");
        assertTrue(defaultSet.contains("one"));
        assertTrue(defaultSet.contains("TWO"));
        assertTrue(defaultSet.contains("three"));
    }

    /**
     * Adding a collection that does not introduce new elements must return {@code false}.
     */
    @Test
    void addAllWithNoNewElementsReturnsFalse() {
        defaultSet.addAll(Arrays.asList("Alpha", "Beta"));
        // Attempt to add the same elements using different case.
        boolean changed = defaultSet.addAll(Arrays.asList("ALPHA", "beta"));
        assertFalse(changed, "addAll should return false when nothing new is added");
        assertEquals(2, defaultSet.size(), "Set size must remain unchanged");
    }

    /**
     * Verify that heterogeneous collections (String + non‑String) are handled correctly.
     */
    @Test
    void addAllMixedTypes() {
        Collection<Object> mixed = new ArrayList<>();
        mixed.add("Apple");
        mixed.add(42);
        // duplicate, different case – should be ignored
        mixed.add("apple");
        mixed.add(99);
        // Use a raw set to allow heterogeneous elements.
        @SuppressWarnings("unchecked")
        CaseInsensitiveSet<Object> heterogeneousSet = new CaseInsensitiveSet<>();
        boolean changed = heterogeneousSet.addAll(mixed);
        assertTrue(changed, "addAll should report a change when new elements are added");
        // Expected size: "Apple" (once) + 42 + 99 = 3
        assertEquals(3, heterogeneousSet.size());
        assertTrue(heterogeneousSet.contains("APPLE"));
        assertTrue(heterogeneousSet.contains(42));
        assertTrue(heterogeneousSet.contains(99));
        assertFalse(heterogeneousSet.contains("banana"));
    }

    /**
     * When a custom backing map that preserves insertion order is supplied,
     * {@code addAll} must still add the elements correctly.
     * The test also demonstrates that the iteration order of a default‑backed set
     * can differ from that of an ordered backing map.
     */
    @Test
    void addAllWithOrderedBackingMap() {
        // Default (unordered) set – uses a CaseInsensitiveMap with a plain HashMap internally.
        Set<String> unordered = new CaseInsensitiveSet<>();
        // Ordered set – we explicitly give it a LinkedHashMap via the special constructor.
        orderedSet = new CaseInsensitiveSet<>(Collections.emptySet(), new CaseInsensitiveMap<>(Collections.emptyMap(), new LinkedHashMap<>()));
        String[] values = { "zebra", "Apple", "banana", "APPLE", "ZEBRA" };
        List<String> list = Arrays.asList(values);
        unordered.addAll(list);
        orderedSet.addAll(list);
        // Both sets should be equal in terms of content.
        assertEquals(unordered, orderedSet, "Sets with different backing maps must be equal in content");
        // Verify that iteration order differs (orderedSet preserves insertion order,
        // unordered set does not guarantee it).
        Iterator<String> itUnordered = unordered.iterator();
        Iterator<String> itOrdered = orderedSet.iterator();
        boolean orderDiffers = false;
        while (itUnordered.hasNext() && itOrdered.hasNext()) {
            String u = itUnordered.next();
            String o = itOrdered.next();
            if (!Objects.equals(u, o)) {
                orderDiffers = true;
                break;
            }
        }
        // If the underlying unordered map happened to preserve order, the test would still be valid
        // because the specification does not guarantee order – we only assert that a difference is
        // possible. In practice with the default HashMap this will be true.
        assertTrue(orderDiffers, "Iteration order should differ between unordered and ordered backing maps");
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("basicFunctionalityProvider")
    void testAddAllBasicFunctionality(String description, Collection<String> toAdd, boolean expectedResult, Set<String> initialElements) {
        // pre‑populate the set
        defaultSet.addAll(initialElements);
        int sizeBefore = defaultSet.size();
        boolean changed = defaultSet.addAll(toAdd);
        assertEquals(expectedResult, changed, description);
        // compute the expected size using a fresh CaseInsensitiveSet (acts as a reference implementation)
        CaseInsensitiveSet<String> reference = new CaseInsensitiveSet<>();
        reference.addAll(initialElements);
        reference.addAll(toAdd);
        assertEquals(reference.size(), defaultSet.size(), "Set size after addAll must match reference implementation");
        // Verify case‑insensitive containment for every element that should now be present
        for (String element : toAdd) {
            assertTrue(defaultSet.contains(element.toUpperCase()), "Set should contain upper‑case version of '" + element + "'");
        }
        // Ensure size did not change when no new elements were added
        if (!expectedResult) {
            assertEquals(sizeBefore, defaultSet.size(), "Size must remain unchanged when addAll reports false");
        }
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("exceptionalProvider")
    void testAddAllExceptional(String description, Collection<String> collection) {
        assertThrows(NullPointerException.class, () -> defaultSet.addAll(collection), description);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("caseInsensitivityProvider")
    void testAddAllCaseInsensitivity(String description, Collection<String> toAdd, boolean expectedResult, Set<String> initialElements) {
        defaultSet.addAll(initialElements);
        boolean changed = defaultSet.addAll(toAdd);
        assertEquals(expectedResult, changed, description);
        // Reference set for size verification
        CaseInsensitiveSet<String> reference = new CaseInsensitiveSet<>();
        reference.addAll(initialElements);
        reference.addAll(toAdd);
        assertEquals(reference.size(), defaultSet.size(), "Size after case‑insensitive addAll must match reference");
        // Every element (in any case) must be reported as present
        for (String element : toAdd) {
            assertTrue(defaultSet.contains(element.toUpperCase()), "Set should contain case‑insensitive version of '" + element + "'");
        }
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("duplicateWithinCollectionProvider")
    void testAddAllDuplicateWithinCollection(String description, Collection<String> toAdd, boolean expectedResult, Set<String> initialElements) {
        defaultSet.addAll(initialElements);
        boolean changed = defaultSet.addAll(toAdd);
        assertEquals(expectedResult, changed, description);
        // Reference size check
        CaseInsensitiveSet<String> reference = new CaseInsensitiveSet<>();
        reference.addAll(initialElements);
        reference.addAll(toAdd);
        assertEquals(reference.size(), defaultSet.size(), "Size must match reference after handling duplicates");
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("largeCollectionProvider")
    void testAddAllLargeCollection(String description, Collection<String> toAdd, boolean expectedResult, Set<String> initialElements) {
        defaultSet.addAll(initialElements);
        boolean changed = defaultSet.addAll(toAdd);
        assertEquals(expectedResult, changed, description);
        // Verify size via reference implementation
        CaseInsensitiveSet<String> reference = new CaseInsensitiveSet<>();
        reference.addAll(initialElements);
        reference.addAll(toAdd);
        assertEquals(reference.size(), defaultSet.size(), "Size after large collection addAll must match reference");
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("heterogeneousProvider")
    void testAddAllHeterogeneous(String description, Collection<Object> toAdd, boolean expectedResult, Set<Object> initialElements) {
        @SuppressWarnings("unchecked")
        CaseInsensitiveSet<Object> mixedSet = new CaseInsensitiveSet<>();
        mixedSet.addAll(initialElements);
        boolean changed = mixedSet.addAll(toAdd);
        assertEquals(expectedResult, changed, description);
        // Reference set for size verification
        CaseInsensitiveSet<Object> reference = new CaseInsensitiveSet<>();
        reference.addAll(initialElements);
        reference.addAll(toAdd);
        assertEquals(reference.size(), mixedSet.size(), "Size after heterogeneous addAll must match reference");
        // Verify that each element is present (case‑insensitivity only applies to Strings)
        for (Object element : toAdd) {
            if (element instanceof String) {
                assertTrue(mixedSet.contains(((String) element).toUpperCase()), "String element should be found case‑insensitively");
            } else {
                assertTrue(mixedSet.contains(element), "Non‑String element should be found as‑is");
            }
        }
    }
}
