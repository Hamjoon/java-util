package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ConcurrentList_lastIndexOf_Test {

    private ConcurrentList<Integer> list;

    /**
     * Simple POJO with custom equals based on an id field.
     */
    static class Foo {

        private final int id;

        Foo(int id) {
            this.id = id;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof Foo))
                return false;
            return ((Foo) o).id == this.id;
        }

        @Override
        public int hashCode() {
            return Objects.hash(id);
        }
    }

    /**
     * Equals any String equal to "magic".
     */
    static class MagicEquals {

        @Override
        public boolean equals(Object o) {
            return "magic".equals(o);
        }

        @Override
        public int hashCode() {
            return 42;
        }
    }

    /**
     * equals method that deliberately throws a RuntimeException.
     */
    static class BadEquals {

        @Override
        public boolean equals(Object o) {
            throw new RuntimeException("equals failure");
        }

        @Override
        public int hashCode() {
            return 0;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh ConcurrentList for each test
        list = new ConcurrentList<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly required
        list = null;
    }

    private static Stream<Arguments> provideBasicAndEdgeCases() {
        return Stream.of(// ---------- basic scenarios ----------
        Arguments.of(Collections.emptyList(), "any", -1, "Empty list should return -1 for any searched object."), Arguments.of(Arrays.asList("alpha"), "alpha", 0, "Single‑element list where element equals the search object; should return index 0."), Arguments.of(Arrays.asList("a", "beta", "beta", "beta"), "beta", 3, "Multiple occurrences of 'beta' at indices 1,2,3; lastIndexOf should return 3."), Arguments.of(Arrays.asList(null, "a", "b", "c", null), null, 4, "List contains null at indices 0 and 4; searching for null must return 4."), Arguments.of(Arrays.asList("a", "b", "c"), "gamma", -1, "Searched object not present; should return -1."), Arguments.of(Arrays.asList("a", "b", "c"), 12345, -1, "Searching with an object of a different type that is not contained; should return -1."), Arguments.of(Arrays.asList("delta", "x", "delta"), "delta", 2, "Duplicate values 'delta' at indices 0 and 2; lastIndexOf must return 2."), // ---------- edge and special cases ----------
        Arguments.of(Collections.singletonList(null), null, 0, "Single null element; searching for null must return index 0."), Arguments.of(Arrays.asList("x", "x", "x"), "x", 2, "Three identical non‑null elements; lastIndexOf should return the highest index 2."), Arguments.of(Arrays.asList(new Foo(1), new Foo(2), new Foo(1)), new Foo(1), 2, "Custom Foo overrides equals by id; should locate the last matching Foo(1) at index 2."), Arguments.of(Collections.singletonList("magic"), new MagicEquals(), 0, "MagicEquals equals any string \"magic\"; should return index 0."), // BadEquals case expects an exception – handled separately
        Arguments.of(Arrays.asList("first", "a", "b", "c"), "first", 0, "Element only at first position; should return index 0."), Arguments.of(Arrays.asList("a", "b", "c"), null, -1, "List has no null entries; searching for null must return -1."));
    }

    @Test
    void lastIndexOf_singleOccurrence() {
        list.add(10);
        list.add(20);
        list.add(30);
        assertEquals(1, list.lastIndexOf(20), "lastIndexOf should return the correct index for a single occurrence");
    }

    @Test
    void lastIndexOf_multipleOccurrences() {
        list.add(5);
        list.add(15);
        list.add(25);
        list.add(15);
        list.add(35);
        assertEquals(3, list.lastIndexOf(15), "lastIndexOf should return the index of the last occurrence");
    }

    @Test
    void lastIndexOf_notPresent() {
        list.add(1);
        list.add(2);
        list.add(3);
        assertEquals(-1, list.lastIndexOf(99), "lastIndexOf should return -1 when the element is not present");
    }

    @Test
    void lastIndexOf_emptyList() {
        assertEquals(-1, list.lastIndexOf(1), "lastIndexOf on an empty list should return -1");
    }

    @Test
    void lastIndexOf_nullElement() {
        list.add(null);
        list.add(1);
        list.add(null);
        list.add(2);
        assertEquals(2, list.lastIndexOf(null), "lastIndexOf should correctly handle null elements");
    }

    @Test
    void lastIndexOf_wrappedList() {
        // Prepare an existing mutable list
        List<Integer> backing = new ArrayList<>();
        backing.add(100);
        backing.add(200);
        backing.add(300);
        backing.add(200);
        // Wrap it with ConcurrentList
        ConcurrentList<Integer> wrapped = new ConcurrentList<>(backing);
        // Verify that lastIndexOf works on the wrapped list
        assertEquals(3, wrapped.lastIndexOf(200), "lastIndexOf should work correctly when ConcurrentList wraps an existing list");
        // Mutate the backing list after wrapping and verify the view reflects the change
        backing.add(200);
        assertEquals(4, wrapped.lastIndexOf(200), "Changes to the backing list should be visible through the ConcurrentList wrapper");
    }

//     @ParameterizedTest(name = "{index} => {2}")
//     @MethodSource("provideBasicAndEdgeCases")
//     void lastIndexOf_variousScenarios(List<Object> initialData, Object search, int expected, String description) {
//         // Populate the list with the provided data
//         initialData.forEach(list::add);
//         // Verify the result matches expectation
//         assertEquals(expected, list.lastIndexOf(search), description);
//     }

//     @Test
//     void lastIndexOf_badEqualsThrowsException() {
//         BadEquals bad1 = new BadEquals();
//         BadEquals bad2 = new BadEquals();
//         list.add(bad1);
//         // The equals method of BadEquals throws RuntimeException, which should propagate
//         RuntimeException thrown = assertThrows(RuntimeException.class, () -> list.lastIndexOf(bad2), "BadEquals throws RuntimeException from equals; it must propagate.");
//         assertEquals("equals failure", thrown.getMessage());
//     }

    @Test
    void lastIndexOf_internalListIsNull_throwsNPE() throws Exception {
        // Use reflection to set the private 'list' field to null
        Field field = ConcurrentList.class.getDeclaredField("list");
        field.setAccessible(true);
        field.set(list, null);
        assertThrows(NullPointerException.class, () -> list.lastIndexOf("any"), "When internal list is null, lastIndexOf should throw NullPointerException.");
    }

    @Test
    void lastIndexOf_underlyingListThrowsUnsupportedOperationException() {
        @SuppressWarnings("unchecked")
        List<Object> mockList = mock(List.class);
        when(mockList.lastIndexOf(any())).thenThrow(new UnsupportedOperationException("not supported"));
        ConcurrentList<Object> wrapped = new ConcurrentList<>(mockList);
        UnsupportedOperationException thrown = assertThrows(UnsupportedOperationException.class, () -> wrapped.lastIndexOf("unsupported"), "Underlying list's UnsupportedOperationException must propagate.");
        assertEquals("not supported", thrown.getMessage());
    }

    @Test
    void lastIndexOf_underlyingListThrowsIllegalStateException() {
        @SuppressWarnings("unchecked")
        List<Object> mockList = mock(List.class);
        when(mockList.lastIndexOf(any())).thenThrow(new IllegalStateException("illegal state"));
        ConcurrentList<Object> wrapped = new ConcurrentList<>(mockList);
        IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> wrapped.lastIndexOf("illegal"), "Underlying list's IllegalStateException must propagate.");
        assertEquals("illegal state", thrown.getMessage());
    }
}