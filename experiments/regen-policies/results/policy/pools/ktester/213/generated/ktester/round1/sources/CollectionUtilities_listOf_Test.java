package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.*;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.function.Executable;

@ExtendWith(MockitoExtension.class)
class CollectionUtilities_listOf_Test {

    private static Stream<Arguments> provideNonEmptyInputs() {
        return Stream.of(// single element
        Arguments.of(new Object[] { "alpha" }, 1, List.of("alpha")), // multiple elements
        Arguments.of(new Object[] { 1, 2, 3 }, 3, List.of(1, 2, 3)), // null elements intermixed
        Arguments.of(new Object[] { null, "beta", null }, 3, List.of(null, "beta", null)), // duplicate elements
        Arguments.of(new Object[] { "dup", "dup", "dup" }, 3, List.of("dup", "dup", "dup")), // mixed numeric types (Number supertype)
        Arguments.of(new Object[] { 1, 2.5 }, 2, List.of(1, 2.5)), // single null element (must not be the shared empty list)
        Arguments.of(new Object[] { null }, 1, List.of((Object) null)));
    }

//     private static Stream<Arguments> provideMutatingOperations() {
//         return Stream.of(// add
//         Arguments.of(new Object[] { "x", "y" }, "add", (Executable) () -> CollectionUtilities.listOf("x", "y").add("z")), // clear
//         Arguments.of(new Object[] {}, "clear", (Executable) () -> CollectionUtilities.listOf().clear()), // remove by index
//         Arguments.of(new Object[] { "alpha", "beta" }, "remove(0)", (Executable) () -> CollectionUtilities.listOf("alpha", "beta").remove(0)), // set
//         Arguments.of(new Object[] { 1, 2, 3 }, "set(1,99)", (Executable) () -> CollectionUtilities.listOf(1, 2, 3).set(1, 99)), // addAll
//         Arguments.of(new Object[] { "one", "two" }, "addAll", (Executable) () -> CollectionUtilities.listOf("one", "two").addAll(Collections.singleton("three"))), // iterator.remove
//         Arguments.of(new Object[] { "elem1", "elem2", "elem3" }, "iterator.remove()", (Executable) () -> {
//             Iterator<?> it = CollectionUtilities.listOf("elem1", "elem2", "elem3").iterator();
//             it.next();
//             it.remove();
//         }), // listIterator.add
//         Arguments.of(new Object[] { 10, 20, 30 }, "listIterator.add(40)", (Executable) () -> {
//             ListIterator<?> lit = CollectionUtilities.listOf(10, 20, 30).listIterator();
//             lit.add(40);
//         }), // listIterator.set
//         Arguments.of(new Object[] { 10, 20, 30 }, "listIterator.set(99)", (Executable) () -> {
//             ListIterator<?> lit = CollectionUtilities.listOf(10, 20, 30).listIterator();
//             // move to first element
//             lit.next();
//             lit.set(99);
//         }), // subList.clear
//         Arguments.of(new Object[] { "a", "b", "c", "d" }, "subList.clear()", (Executable) () -> {
//             List<?> sub = CollectionUtilities.listOf("a", "b", "c", "d").subList(0, 2);
//             sub.clear();
//         }), // subList.remove
//         Arguments.of(new Object[] { "a", "b", "c", "d" }, "subList.remove(0)", (Executable) () -> {
//             List<?> sub = CollectionUtilities.listOf("a", "b", "c", "d").subList(0, 2);
//             sub.remove(0);
//         }));
//     }

    @Test
    void listOf_NullArray_ReturnsSharedEmptyUnmodifiableList() {
        // given
        String[] items = null;
        // when
        List<String> result = CollectionUtilities.listOf(items);
        // then
        assertSame(CollectionUtilities.listOf(), result, "Calling listOf(null) should return the same instance as the zero‑argument overload");
        assertTrue(result.isEmpty(), "Resulting list must be empty");
        assertThrows(UnsupportedOperationException.class, () -> result.add("x"));
    }

    @Test
    void listOf_EmptyArray_ReturnsSharedEmptyUnmodifiableList() {
        // given
        Integer[] items = new Integer[0];
        // when
        List<Integer> result = CollectionUtilities.listOf(items);
        // then
        assertSame(CollectionUtilities.listOf(), result, "Calling listOf() with an empty array should return the shared empty list");
        assertTrue(result.isEmpty(), "Resulting list must be empty");
        assertThrows(UnsupportedOperationException.class, () -> result.remove(0));
    }

    @Test
    void listOf_SingleElement_ReturnsUnmodifiableListContainingElement() {
        // given
        String element = "single";
        // when
        List<String> result = CollectionUtilities.listOf(element);
        // then
        assertEquals(1, result.size(), "List should contain exactly one element");
        assertEquals(element, result.get(0), "Element should be the one supplied");
        assertThrows(UnsupportedOperationException.class, () -> result.clear(), "List must be unmodifiable");
    }

    @Test
    void listOf_MultipleElements_ReturnsUnmodifiableListPreservingOrder() {
        // given
        String a = "A";
        String b = "B";
        String c = "C";
        // when
        List<String> result = CollectionUtilities.listOf(a, b, c);
        // then
        assertEquals(3, result.size(), "List should contain three elements");
        assertIterableEquals(List.of(a, b, c), result, "Order must be preserved");
        assertThrows(UnsupportedOperationException.class, () -> result.add("D"));
    }

    @Test
    void listOf_ReturnedListIsIndependentFromOriginalArray() {
        // given
        String[] source = new String[] { "first", "second" };
        List<String> result = CollectionUtilities.listOf(source);
        // mutate the original array after the call
        source[0] = "changed";
        // when / then
        assertEquals("first", result.get(0), "The list must contain a copy of the original values, not reflect later array changes");
    }

    @Test
    void listOf_ImmutableListCannotBeModifiedThroughIterator() {
        // given
        List<Integer> list = CollectionUtilities.listOf(1, 2, 3);
        var iterator = list.iterator();
        // when
        // advance to first element
        iterator.next();
        // then
        assertThrows(UnsupportedOperationException.class, iterator::remove, "Iterator.remove() must throw UnsupportedOperationException for an immutable list");
    }

    /* -------------------------------------------------------------
     *  Shared Empty List Instance
     * ------------------------------------------------------------- */
    @Test
    void listOf_NullAndEmptyArray_ReturnSameInstance() {
        List<Object> nullList = CollectionUtilities.listOf((Object[]) null);
        List<Object> emptyList = CollectionUtilities.listOf(new Object[0]);
        assertSame(nullList, emptyList, "Both null and empty array calls must return the same singleton instance");
    }

    /* -------------------------------------------------------------
     *  Non‑Empty Input (including null elements)
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: items={0} → expectedSize={1}")
    @MethodSource("provideNonEmptyInputs")
    void listOf_NonEmptyInput_ReturnsUnmodifiableList(Object[] items, int expectedSize, List<?> expectedContent) {
        @SuppressWarnings("unchecked")
        List<Object> result = CollectionUtilities.listOf(items);
        assertEquals(expectedSize, result.size(), "Size must match expected");
        assertIterableEquals(expectedContent, result, "Content must be preserved in order");
        assertThrows(UnsupportedOperationException.class, () -> result.add(new Object()), "List must be immutable");
    }

    /* -------------------------------------------------------------
     *  Large Input Size
     * ------------------------------------------------------------- */
    @Test
    void listOf_LargeInput_ReturnsCorrectUnmodifiableList() {
        Integer[] many = new Integer[100];
        for (int i = 0; i < many.length; i++) {
            many[i] = i;
        }
        List<Integer> result = CollectionUtilities.listOf(many);
        assertEquals(100, result.size(), "List size must be 100");
        assertIterableEquals(Arrays.asList(many), result, "All elements must be present in original order");
        assertThrows(UnsupportedOperationException.class, () -> result.add(101));
    }

    /* -------------------------------------------------------------
     *  Mutable Element Mutability
     * ------------------------------------------------------------- */
    @Test
    void listOf_ContainsMutableElements_ElementsCanBeMutated() {
        StringBuilder sb1 = new StringBuilder("foo");
        StringBuilder sb2 = new StringBuilder("bar");
        List<StringBuilder> result = CollectionUtilities.listOf(sb1, sb2);
        // list itself must be immutable
        assertThrows(UnsupportedOperationException.class, () -> result.add(new StringBuilder("baz")));
        // but contained objects are still mutable
        result.get(0).append("baz");
        assertEquals("foobaz", result.get(0).toString(), "Mutating an element inside the list should affect the stored object");
    }

    /* -------------------------------------------------------------
     *  Immutability Verification – various mutating operations
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: operation={1}")
    @MethodSource("provideMutatingOperations")
    void listOf_ImmutableList_ThrowsOnMutatingOperation(Object[] items, String operationDescription, Executable mutatingCall) {
        List<Object> list = CollectionUtilities.listOf(items);
        assertThrows(UnsupportedOperationException.class, mutatingCall, "Operation '" + operationDescription + "' must throw UnsupportedOperationException");
    }

    /* -------------------------------------------------------------
     *  Additional Specific Tests (for clarity)
     * ------------------------------------------------------------- */
    @Test
    void listOf_SingleNullElement_IsNotSharedEmptyList() {
        List<Object> result = CollectionUtilities.listOf((Object) null);
        assertEquals(1, result.size(), "List should contain exactly one element");
        assertNull(result.get(0), "The sole element must be null");
        assertNotSame(CollectionUtilities.listOf(), result, "A list containing a null element must not be the shared empty singleton");
    }

    @Test
    void listOf_IteratorRemove_ThrowsUnsupportedOperationException() {
        List<Integer> list = CollectionUtilities.listOf(1, 2, 3);
        Iterator<Integer> it = list.iterator();
        // advance
        it.next();
        assertThrows(UnsupportedOperationException.class, it::remove, "Iterator.remove() must throw UnsupportedOperationException for an immutable list");
    }

    @Test
    void listOf_ListIteratorAddAndSet_ThrowUnsupportedOperationException() {
        List<Integer> list = CollectionUtilities.listOf(10, 20, 30);
        ListIterator<Integer> lit = list.listIterator();
        // add
        assertThrows(UnsupportedOperationException.class, () -> lit.add(40), "listIterator.add() must be unsupported");
        // set after moving to an element
        lit.next();
        assertThrows(UnsupportedOperationException.class, () -> lit.set(99), "listIterator.set() must be unsupported");
    }

    @Test
    void listOf_SubListIsImmutable() {
        List<String> list = CollectionUtilities.listOf("a", "b", "c", "d");
        List<String> sub = list.subList(1, 3);
        assertThrows(UnsupportedOperationException.class, sub::clear, "subList.clear() must throw UnsupportedOperationException");
        assertThrows(UnsupportedOperationException.class, () -> sub.remove(0), "subList.remove() must throw UnsupportedOperationException");
    }
}