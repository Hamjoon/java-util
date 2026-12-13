package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.function.Supplier;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class SealableList_equals_Test {

    private SealableList<Integer> list;

    private volatile boolean sealedState = false;

    private Supplier<Boolean> sealedSupplier = () -> sealedState;

    @BeforeEach
    void setupBeforeEach() {
        // Ensure a fresh, mutable list for each test.
        sealedState = false;
        list = new SealableList<>(new ArrayList<>(), sealedSupplier);
        list.add(10);
        list.add(20);
        list.add(30);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC; not strictly required.
        list = null;
    }

    /**
     * Helper to create a SealableList wrapping a mutable {@link ArrayList}
     * populated with the supplied elements.
     */
    private static SealableList<String> createSealableList(List<String> data, Supplier<Boolean> sealedSupplier) {
        SealableList<String> sl = new SealableList<>(new ArrayList<>(data), sealedSupplier);
        // Populate the underlying list (the constructor already added the data)
        return sl;
    }

    @Test
    void testEqualsSameContent() {
        SealableList<Integer> other = new SealableList<>(sealedSupplier);
        other.add(10);
        other.add(20);
        other.add(30);
        assertEquals(list, other, "Lists with identical elements should be equal");
        assertEquals(other, list, "Symmetry: other should equal list");
    }

    @Test
    void testEqualsDifferentContent() {
        SealableList<Integer> other = new SealableList<>(sealedSupplier);
        other.add(10);
        other.add(20);
        other.add(30);
        // extra element
        other.add(40);
        assertNotEquals(list, other, "Lists with different sizes should not be equal");
        assertNotEquals(other, list, "Symmetry for inequality");
    }

    @Test
    void testEqualsWithNull() {
        assertNotEquals(list, null, "A list should not be equal to null");
    }

    @Test
    void testEqualsWithDifferentType() {
        List<Integer> plainList = new ArrayList<>();
        plainList.add(10);
        plainList.add(20);
        plainList.add(30);
        // List implementations delegate to underlying list.equals, so a plain List with same content is equal.
        assertEquals(list, plainList, "SealableList should be equal to a plain List with same elements");
        // Conversely, plain List should also consider SealableList equal because List.equals is symmetric.
        assertEquals(plainList, list);
    }

    @Test
    void testEqualsSelf() {
        assertEquals(list, list, "A list should be equal to itself");
    }

    @Test
    void testEqualsWhenSealedDoesNotAffectEquality() {
        // Seal the list and verify equality semantics remain unchanged.
        sealedState = true;
        SealableList<Integer> other = new SealableList<>(sealedSupplier);
        other.add(10);
        other.add(20);
        other.add(30);
        assertEquals(list, other, "Sealed state should not influence equals");
    }

    /**
     * Reflectively obtains the private {@code list} field from a SealableList instance.
     * Used for the “underlying list instance” test case.
     */
    @SuppressWarnings("unchecked")
    private static <T> List<T> getUnderlyingList(SealableList<T> sealable) {
        try {
            Field f = SealableList.class.getDeclaredField("list");
            f.setAccessible(true);
            return (List<T>) f.get(sealable);
        } catch (Exception e) {
            throw new RuntimeException("Unable to access underlying list via reflection", e);
        }
    }

    @Test
    void testEqualityWithIdenticalEmptyContents() {
        SealableList<String> emptySealable = new SealableList<>(new ArrayList<>(), sealedSupplier);
        List<String> other = new ArrayList<>();
        assertTrue(emptySealable.equals(other), "Empty SealableList should be equal to an empty List");
        assertTrue(other.equals(emptySealable), "Symmetry: empty List should be equal to empty SealableList");
    }

    @Test
    void testEqualityWithIdenticalNonEmptyArrayList() {
        List<String> data = Arrays.asList("a", "b", "c");
        SealableList<String> sealable = createSealableList(data, sealedSupplier);
        List<String> other = new ArrayList<>(data);
        assertTrue(sealable.equals(other), "SealableList should be equal to ArrayList with same elements");
        assertTrue(other.equals(sealable), "Symmetry with ArrayList");
    }

    @Test
    void testEqualityWithIdenticalNonEmptyLinkedList() {
        List<String> data = Arrays.asList("a", "b", "c");
        SealableList<String> sealable = createSealableList(data, sealedSupplier);
        List<String> other = new LinkedList<>(data);
        assertTrue(sealable.equals(other), "SealableList should be equal to LinkedList with same elements");
        assertTrue(other.equals(sealable), "Symmetry with LinkedList");
    }

    @Test
    void testEqualityWithSelfComparisonString() {
        List<String> data = Arrays.asList("a", "b", "c");
        SealableList<String> sealable = createSealableList(data, sealedSupplier);
        assertTrue(sealable.equals(sealable), "A SealableList must be equal to itself");
    }

    @Test
    void testEqualityWithUnderlyingListInstance() {
        List<String> data = Arrays.asList("a", "b", "c");
        SealableList<String> sealable = createSealableList(data, sealedSupplier);
        List<String> underlying = getUnderlyingList(sealable);
        assertTrue(sealable.equals(underlying), "SealableList should be equal to its underlying List instance");
        assertTrue(underlying.equals(sealable), "Symmetry with underlying List");
    }

    @Test
    void testInequalityDueToDifferentElementOrder() {
        List<String> data = Arrays.asList("a", "b", "c");
        SealableList<String> sealable = createSealableList(data, sealedSupplier);
        // reversed order
        List<String> other = Arrays.asList("c", "b", "a");
        assertFalse(sealable.equals(other), "Different order should make lists unequal");
        assertFalse(other.equals(sealable), "Symmetry for order‑sensitive inequality");
    }

    @Test
    void testInequalityDueToDifferentSize() {
        List<String> data = Arrays.asList("a", "b", "c");
        SealableList<String> sealable = createSealableList(data, sealedSupplier);
        List<String> other = Collections.singletonList("a");
        assertFalse(sealable.equals(other), "Different sizes must result in inequality");
        assertFalse(other.equals(sealable), "Symmetry for size‑based inequality");
    }

    @Test
    void testInequalityWhenOtherIsNull() {
        List<String> data = Arrays.asList("a", "b", "c");
        SealableList<String> sealable = createSealableList(data, sealedSupplier);
        assertFalse(sealable.equals(null), "equals(null) must return false");
    }

    @Test
    void testInequalityWhenOtherIsNonListObject() {
        List<String> data = Arrays.asList("a", "b", "c");
        SealableList<String> sealable = createSealableList(data, sealedSupplier);
        String notAList = "not a list";
        assertFalse(sealable.equals(notAList), "SealableList should not be equal to a non‑List object");
        // The non‑list object's equals implementation is irrelevant; we only test the SealableList side.
    }

    @Test
    void testEqualityWithNullElementsAtSamePositions() {
        List<String> data = Arrays.asList(null, "x", null);
        SealableList<String> sealable = createSealableList(data, sealedSupplier);
        List<String> other = Arrays.asList(null, "x", null);
        assertTrue(sealable.equals(other), "Lists with nulls in identical positions should be equal");
        assertTrue(other.equals(sealable), "Symmetry with null elements");
    }

    @Test
    void testInequalityWithNullElementsAtDifferentPositions() {
        List<String> data = Arrays.asList(null, "x", null);
        SealableList<String> sealable = createSealableList(data, sealedSupplier);
        List<String> other = Arrays.asList("x", null, null);
        assertFalse(sealable.equals(other), "Same multiset but different null positions must be unequal");
        assertFalse(other.equals(sealable), "Symmetry for null‑position inequality");
    }
}
