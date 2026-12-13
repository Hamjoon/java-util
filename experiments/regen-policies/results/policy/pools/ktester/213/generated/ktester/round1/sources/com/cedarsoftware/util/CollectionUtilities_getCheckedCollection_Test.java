package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

class CollectionUtilities_getCheckedCollection_Test {

    private List<Integer> integerList;

    private Set<String> stringSet;

    private NavigableSet<Double> doubleNavigableSet;

    // generic collection (ArrayDeque)
    private Collection<Long> longCollection;

    @BeforeEach
    void setupBeforeEach() {
        integerList = new ArrayList<>(Arrays.asList(1, 2, 3));
        stringSet = new HashSet<>(Arrays.asList("a", "b"));
        doubleNavigableSet = new TreeSet<>(Arrays.asList(1.1, 2.2, 3.3));
        longCollection = new ArrayDeque<>(Arrays.asList(10L, 20L));
    }

    /**
     * Parameter source that supplies a collection instance, the element type class,
     * and the expected most‑specific interface that the returned checked view should implement.
     */
    private static Stream<Arguments> collectionProvider() {
        return Stream.of(// NavigableSet handling
        Arguments.of(new TreeSet<String>(Arrays.asList("x", "y")), String.class, NavigableSet.class, "NavigableSet should be wrapped with checkedNavigableSet"), // SortedSet handling (unmodifiableSortedSet does NOT implement NavigableSet)
        Arguments.of(Collections.unmodifiableSortedSet(new TreeSet<String>(Arrays.asList("a", "b"))), String.class, SortedSet.class, "SortedSet (unmodifiable) should be wrapped with checkedSortedSet"), // Set handling
        Arguments.of(new HashSet<String>(Arrays.asList("p", "q")), String.class, Set.class, "HashSet should be wrapped with checkedSet"), // List handling
        Arguments.of(new ArrayList<String>(Arrays.asList("l1", "l2")), String.class, List.class, "ArrayList should be wrapped with checkedList"), // Generic Collection handling (ArrayDeque)
        Arguments.of(new ArrayDeque<String>(Arrays.asList("c1", "c2")), String.class, Collection.class, "ArrayDeque should be wrapped with checkedCollection"));
    }

    @Test
    void getCheckedCollection_NavigableSet_ReturnsCheckedNavigableSet() {
        Collection<Double> checked = CollectionUtilities.getCheckedCollection(doubleNavigableSet, Double.class);
        assertTrue(checked instanceof NavigableSet, "Returned collection should be a NavigableSet");
        // The wrapper should enforce type safety
        assertDoesNotThrow(() -> ((NavigableSet<Double>) checked).add(4.4));
        assertThrows(ClassCastException.class, () -> ((NavigableSet<Double>) checked).add((Double) (Object) "not a double"));
    }

    @Test
    void getCheckedCollection_List_ReturnsCheckedList() {
        Collection<Integer> checked = CollectionUtilities.getCheckedCollection(integerList, Integer.class);
        assertTrue(checked instanceof List, "Returned collection should be a List");
        assertDoesNotThrow(() -> ((List<Integer>) checked).add(4));
        assertThrows(ClassCastException.class, () -> ((List<Integer>) checked).add((Integer) (Object) "string"));
    }

    @Test
    void getCheckedCollection_Set_ReturnsCheckedSet() {
        Collection<String> checked = CollectionUtilities.getCheckedCollection(stringSet, String.class);
        assertTrue(checked instanceof Set, "Returned collection should be a Set");
        assertDoesNotThrow(() -> ((Set<String>) checked).add("c"));
        assertThrows(ClassCastException.class, () -> ((Set<String>) checked).add((String) (Object) 123));
    }

    @Test
    void getCheckedCollection_GenericCollection_ReturnsCheckedCollection() {
        Collection<Long> checked = CollectionUtilities.getCheckedCollection(longCollection, Long.class);
        assertTrue(checked instanceof Collection, "Returned collection should be a Collection");
        assertFalse(checked instanceof List, "Should not be a List");
        assertFalse(checked instanceof Set, "Should not be a Set");
        assertDoesNotThrow(() -> checked.add(30L));
        assertThrows(ClassCastException.class, () -> checked.add((Long) (Object) "bad"));
    }

    @Test
    void getCheckedCollection_NullCollection_ThrowsNPE() {
        assertThrows(NullPointerException.class, () -> CollectionUtilities.getCheckedCollection(null, String.class));
    }

    @Test
    void getCheckedCollection_NullType_ThrowsNPE() {
        assertThrows(NullPointerException.class, () -> CollectionUtilities.getCheckedCollection(new ArrayList<>(), null));
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("collectionProvider")
    void getCheckedCollection_TypeSpecificWrapper_ReturnsCorrectCheckedView(Collection<?> collection, Class<?> elementType, Class<?> expectedInterface, String description) {
        Collection<?> checked = CollectionUtilities.getCheckedCollection(collection, elementType);
        assertTrue(expectedInterface.isInstance(checked), () -> "Expected a " + expectedInterface.getSimpleName() + " but got " + checked.getClass());
    }

    /**
     * Verifies that a correctly‑typed element can be added without exception.
     */
    @Test
    void getCheckedCollection_CompatibleAdd_Succeeds() {
        List<Integer> raw = new ArrayList<>(Arrays.asList(1, 2));
        Collection<Integer> checked = CollectionUtilities.getCheckedCollection(raw, Integer.class);
        assertDoesNotThrow(() -> checked.add(3), "Adding a compatible Integer should not throw");
    }

    /**
     * Verifies that adding an element of an incompatible type throws {@link ClassCastException}.
     */
    @Test
    void getCheckedCollection_IncompatibleAdd_ThrowsClassCastException() {
        List<Integer> raw = new ArrayList<>(Arrays.asList(1, 2));
        Collection<Integer> checked = CollectionUtilities.getCheckedCollection(raw, Integer.class);
        assertThrows(ClassCastException.class, () -> checked.add((Integer) (Object) "not an integer"), "Adding a String to a checked Collection<Integer> must fail");
    }

    /**
     * Verifies that {@code addAll} fails with {@link ClassCastException} when the supplied
     * collection contains an element of the wrong type.
     */
    @Test
    void getCheckedCollection_IncompatibleAddAll_ThrowsClassCastException() {
        List<Integer> raw = new ArrayList<>(Arrays.asList(1, 2));
        Collection<Integer> checked = CollectionUtilities.getCheckedCollection(raw, Integer.class);
        // Build a raw collection that mixes a valid Integer and an invalid String.
        List<Object> mixed = new ArrayList<>();
        // valid
        mixed.add(42);
        // invalid
        mixed.add("bad element");
        // Use a raw cast to bypass generic compile‑time checks; the runtime
        // checked wrapper will throw ClassCastException when it encounters the bad element.
        assertThrows(ClassCastException.class, () -> checked.addAll((Collection) mixed), "addAll should fail when the supplied collection contains an element of the wrong type");
    }

    /**
     * Ensures that the {@code NullPointerException}s contain the exact messages defined in the
     * implementation (via {@code Objects.requireNonNull}).
     */
    @Test
    void getCheckedCollection_NullChecks_ExactMessageVerification() {
        NullPointerException npe1 = assertThrows(NullPointerException.class, () -> CollectionUtilities.getCheckedCollection(null, String.class));
        assertEquals("Collection must not be null", npe1.getMessage());
        NullPointerException npe2 = assertThrows(NullPointerException.class, () -> CollectionUtilities.getCheckedCollection(new ArrayList<>(), null));
        assertEquals("Type (Class) must not be null", npe2.getMessage());
    }
}
