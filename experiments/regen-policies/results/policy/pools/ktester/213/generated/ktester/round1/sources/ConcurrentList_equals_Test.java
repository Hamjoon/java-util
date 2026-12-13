package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.function.Supplier;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ConcurrentList_equals_Test {

    /**
     * Supplies the arguments for {@link #equalsParameterized(String, Supplier, Object, boolean)}.
     *
     * <p>
     * The data mirrors the JSON test cases.  For readability each case is built
     * directly in Java – the same logical values are used (e.g. {@code List.of(...)}).
     * </p>
     *
     * @return a stream of arguments
     */
    static Stream<Arguments> equalsTestCases() {
        // Helper to create a default ConcurrentList containing ["a","b","c"]
        Supplier<ConcurrentList<String>> defaultList = () -> {
            ConcurrentList<String> cl = new ConcurrentList<>();
            cl.addAll(Arrays.asList("a", "b", "c"));
            return cl;
        };
        // Helper to create an empty ConcurrentList
        Supplier<ConcurrentList<String>> emptyList = () -> new ConcurrentList<>();
        // Helper to create a list containing ["a", null, "c"]
        Supplier<ConcurrentList<String>> listWithNullMiddle = () -> {
            ConcurrentList<String> cl = new ConcurrentList<>();
            cl.addAll(Arrays.asList("a", null, "c"));
            return cl;
        };
        // Helper to create a list containing [null, "b"]
        Supplier<ConcurrentList<String>> listNullFirst = () -> {
            ConcurrentList<String> cl = new ConcurrentList<>();
            cl.addAll(Arrays.asList(null, "b"));
            return cl;
        };
        // Helper to create a list containing ["a", null]
        Supplier<ConcurrentList<String>> listNullSecond = () -> {
            ConcurrentList<String> cl = new ConcurrentList<>();
            cl.addAll(Arrays.asList("a", null));
            return cl;
        };
        // Helper to create a list containing [null, null]
        Supplier<ConcurrentList<String>> listAllNull = () -> {
            ConcurrentList<String> cl = new ConcurrentList<>();
            cl.addAll(Arrays.asList(null, null));
            return cl;
        };
        // Helper to create a list containing ["a", "a", "b"]
        Supplier<ConcurrentList<String>> listWithDuplicates = () -> {
            ConcurrentList<String> cl = new ConcurrentList<>();
            cl.addAll(Arrays.asList("a", "a", "b"));
            return cl;
        };
        // Helper to create a list containing ["a", "b", null]
        Supplier<ConcurrentList<String>> listWithTrailingNull = () -> {
            ConcurrentList<String> cl = new ConcurrentList<>();
            cl.addAll(Arrays.asList("a", "b", null));
            return cl;
        };
        return Stream.of(// null comparison
        Arguments.of("Comparing with null should return false.", defaultList, null, false), // self comparison
        Arguments.of("Comparing the list with itself (same instance) should return true.", defaultList, defaultList.get(), true), // plain ArrayList same elements
        Arguments.of("A plain List with the same elements in the same order should be considered equal.", defaultList, new ArrayList<>(List.of("a", "b", "c")), true), // plain ArrayList different element
        Arguments.of("A plain List with a different element should cause equals to return false.", defaultList, new ArrayList<>(List.of("a", "x", "c")), false), // another ConcurrentList same elements
        Arguments.of("Another ConcurrentList containing the same elements should be equal.", defaultList, new ConcurrentList<>(List.of("a", "b", "c")), true), // another ConcurrentList different size
        Arguments.of("Another ConcurrentList with a different size/contents should not be equal.", defaultList, new ConcurrentList<>(List.of("a", "b")), false), // completely different type
        Arguments.of("Comparing with an object of a completely different type should return false.", defaultList, "some string", false), // both empty
        Arguments.of("Both the ConcurrentList and the other List are empty; equals should return true.", emptyList, Collections.emptyList(), true), // lists containing null elements (null in middle)
        Arguments.of("Lists containing null elements are compared; equality should handle nulls correctly.", listWithNullMiddle, new ArrayList<>(List.of("a", null, "c")), true), // same size but different null placement
        Arguments.of("Same size but different null placement; equals should return false.", listWithNullMiddle, new ArrayList<>(List.of("a", "b", null)), false), // empty vs non‑empty
        Arguments.of("When the ConcurrentList is empty, comparing it to a non‑empty List should return false.", emptyList, List.of("x"), false), // different List implementation (LinkedList)
        Arguments.of("A different List implementation (LinkedList) with the same elements in the same order should be considered equal.", defaultList, new LinkedList<>(List.of("a", "b", "c")), true), // unmodifiable view
        Arguments.of("An unmodifiable view of a List with identical contents should be equal to the ConcurrentList.", defaultList, Collections.unmodifiableList(List.of("a", "b", "c")), true), // same elements different order
        Arguments.of("Same elements but in a different order should cause equals to return false.", defaultList, List.of("c", "b", "a"), false), // duplicate elements same order
        Arguments.of("Lists containing duplicate elements in the same order should be considered equal.", listWithDuplicates, List.of("a", "a", "b"), true), // extra null element (different size)
        Arguments.of("A List with an extra null element (different size) should not be equal.", defaultList, List.of("a", "b", null), false), // both lists only null elements
        Arguments.of("Both lists contain only null elements in the same positions; equality should handle multiple nulls correctly.", listAllNull, List.of(null, null), true), // subList view equal
        Arguments.of("A subList view that contains the same elements as the ConcurrentList should be equal.", defaultList, List.of("a", "b", "c").subList(0, 3), true), // different String instance but equal content
        Arguments.of("Elements that are equal but not the same object (different String instance) should still be considered equal.", defaultList, List.of(new String("a"), "b", "c"), true));
    }

    @Test
    void equalsSameInstance() {
        List<Integer> list = new ConcurrentList<>();
        list.addAll(Arrays.asList(1, 2, 3));
        assertTrue(list.equals(list), "A list should be equal to itself");
    }

    @Test
    void equalsDifferentInstanceSameElements() {
        List<Integer> list1 = new ConcurrentList<>();
        List<Integer> list2 = new ConcurrentList<>();
        list1.addAll(Arrays.asList(4, 5, 6));
        list2.addAll(Arrays.asList(4, 5, 6));
        assertTrue(list1.equals(list2), "Two ConcurrentList instances with the same elements should be equal");
        assertTrue(list2.equals(list1), "Equality should be symmetric");
    }

    @Test
    void equalsDifferentInstanceDifferentElements() {
        List<Integer> list1 = new ConcurrentList<>();
        List<Integer> list2 = new ConcurrentList<>();
        list1.addAll(Arrays.asList(1, 2, 3));
        list2.addAll(Arrays.asList(1, 2, 4));
        assertFalse(list1.equals(list2), "Lists with different elements must not be equal");
    }

    @Test
    void equalsAgainstPlainArrayListSameElements() {
        List<Integer> concurrent = new ConcurrentList<>();
        List<Integer> plain = new ArrayList<>();
        concurrent.addAll(Arrays.asList(7, 8, 9));
        plain.addAll(Arrays.asList(7, 8, 9));
        // ConcurrentList delegates to its internal list for equals, so this should be true
        assertTrue(concurrent.equals(plain), "ConcurrentList should be equal to a plain List with the same elements");
        assertTrue(plain.equals(concurrent), "Symmetry: plain List should be equal to ConcurrentList with same elements");
    }

    @Test
    void equalsWhenWrappedListIsProvided() {
        List<Integer> backing = new ArrayList<>(Arrays.asList(10, 11, 12));
        List<Integer> wrapped = new ConcurrentList<>(backing);
        List<Integer> other = new ArrayList<>(Arrays.asList(10, 11, 12));
        assertTrue(wrapped.equals(other), "Wrapped ConcurrentList should equal another List with identical contents");
    }

    @Test
    void equalsNull() {
        List<Integer> list = new ConcurrentList<>();
        list.addAll(Arrays.asList(1, 2, 3));
        assertFalse(list.equals(null), "A list should not be equal to null");
    }

    @Test
    void equalsDifferentClass() {
        List<Integer> list = new ConcurrentList<>();
        list.addAll(Arrays.asList(1, 2, 3));
        String notAList = "not a list";
        assertFalse(list.equals(notAList), "A ConcurrentList should not be equal to an object of a different class");
    }

    @Test
    void equalsWithNullElementsSupportedByBackingList() {
        List<Integer> list = new ConcurrentList<>();
        list.addAll(Arrays.asList(1, null, 3));
        List<Integer> other = new ArrayList<>(Arrays.asList(1, null, 3));
        assertTrue(list.equals(other), "Lists containing null elements should compare equal when underlying lists support nulls");
    }

    /**
     * Executes all JSON‑driven test cases for {@code ConcurrentList.equals(Object)}.
     *
     * @param description human‑readable description of the scenario
     * @param listSupplier supplies a freshly‑initialized {@code ConcurrentList}
     * @param other        the object to compare against
     * @param expected     the expected result of {@code equals}
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("equalsTestCases")
    void equalsParameterized(String description, Supplier<ConcurrentList<String>> listSupplier, Object other, boolean expected) {
        ConcurrentList<String> list = listSupplier.get();
        boolean actual = list.equals(other);
        assertEquals(expected, actual, description);
    }
}
