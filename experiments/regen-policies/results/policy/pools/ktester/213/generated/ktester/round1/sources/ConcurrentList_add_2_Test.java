package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import java.util.concurrent.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ConcurrentList_add_2_Test {

    /**
     * ----------  Fixtures ---------- **
     */
    private ConcurrentList<Integer> listUnderTest;

    private List<Integer> backingMock;

    @BeforeEach
    void setupBeforeEach() {
        // fresh instance for each test (stand‑alone mode)
        listUnderTest = new ConcurrentList<>();
        // mock used only for wrapper‑mode tests; created lazily in the test that needs it
        backingMock = null;
    }

    @AfterEach
    void teardownAfterEach() {
        // nothing to clean up – the garbage collector will reclaim the objects
        listUnderTest = null;
        backingMock = null;
    }

    // overload improves readability in the test body.
    private static void assertEquals(List<Integer> expected, List<Integer> actual, String message) {
        Assertions.assertEquals(expected, actual, message);
    }

    private static Stream<Arguments> successfulInsertionsProvider() {
        return Stream.of(// case 1 – empty list, insert at 0
        Arguments.of(0, "first", Collections.emptyList(), Collections.singletonList("first")), // case 2 – pre‑populated ["a","b"], insert "middle" at index 1
        Arguments.of(1, "middle", Arrays.asList("a", "b"), Arrays.asList("a", "middle", "b")), // case 3 – pre‑populated ["x","y"], insert null at index 2 (append)
        Arguments.of(2, null, Arrays.asList("x", "y"), Arrays.asList("x", "y", null)));
    }

    @Test
    void addAtStartMiddleAndEnd_Standalone() {
        // pre‑populate list with known values
        listUnderTest.addAll(Arrays.asList(1, 3, 4));
        // add at start
        listUnderTest.add(0, 0);
        assertEquals(Arrays.asList(0, 1, 3, 4), listUnderTest, "Adding at index 0 should prepend the element");
        // add at middle
        listUnderTest.add(2, 2);
        assertEquals(Arrays.asList(0, 1, 2, 3, 4), listUnderTest, "Adding at a middle index should insert the element without overwriting");
        // add at end (size == 5, valid index is 5)
        listUnderTest.add(5, 5);
        assertEquals(Arrays.asList(0, 1, 2, 3, 4, 5), listUnderTest, "Adding at the list size should append the element");
    }

    @Test
    void addWithInvalidIndex_ThrowsException() {
        listUnderTest.addAll(Arrays.asList(10, 20));
        // negative index
        assertThrows(IndexOutOfBoundsException.class, () -> listUnderTest.add(-1, 99), "Negative index should throw IndexOutOfBoundsException");
        // index greater than size
        assertThrows(IndexOutOfBoundsException.class, () -> listUnderTest.add(3, 99), "Index larger than current size should throw IndexOutOfBoundsException");
    }

    @Test
    void addDelegatesToUnderlyingList() {
        // create a mock backing list and inject it via the wrapper constructor
        backingMock = mock(List.class);
        // No need to stub size() – the test only cares about the add(int,E) call
        ConcurrentList<Integer> wrapper = new ConcurrentList<>(backingMock);
        // perform the operation under test
        wrapper.add(0, 42);
        // verify that the underlying list received exactly one call with the same arguments
        verify(backingMock, times(1)).add(0, 42);
    }

    /**
     * Group: add(int, E) - unsupported operation
     *
     * Wrapping an unmodifiable list must propagate {@link UnsupportedOperationException}
     * when a structural modification is attempted.
     */
    @Test
    void addWithUnmodifiableBackingList_ThrowsUnsupportedOperationException() {
        List<String> unmodifiable = Collections.unmodifiableList(new ArrayList<>());
        ConcurrentList<String> wrapper = new ConcurrentList<>(unmodifiable);
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> wrapper.add(0, "testElement"), "Adding to an unmodifiable backing list must throw UnsupportedOperationException");
        // Message is implementation‑specific; we only assert the type.
        assertNotNull(ex);
    }

    /**
     * Group: add(int, E) - null backing list
     *
     * Creating a {@code ConcurrentList} with a {@code null} backing list should
     * result in a {@link NullPointerException} when {@code add} is invoked.
     */
    @Test
    void addWithNullBackingList_ThrowsNullPointerException() {
        // The constructor that accepts a List is assumed to exist.
        ConcurrentList<Integer> listWithNullBacking = new ConcurrentList<>(null);
        NullPointerException npe = assertThrows(NullPointerException.class, () -> listWithNullBacking.add(0, 42), "Calling add on a ConcurrentList with a null internal list must throw NPE");
        assertNotNull(npe);
    }

    /**
     * Group: add(int, E) - null backing list
     *
     * Creating a {@code ConcurrentList} with a {@code null} backing list should
     * result in an {@link IllegalArgumentException} (as per current implementation)
     * when {@code add} is invoked.
     */
    @Test
    void addWithNullBackingList_ThrowsIllegalArgumentException() {
        // The constructor that accepts a List is assumed to exist.
        ConcurrentList<Integer> listWithNullBacking = new ConcurrentList<>(null);
        IllegalArgumentException iae = assertThrows(IllegalArgumentException.class, () -> listWithNullBacking.add(0, 42), "Calling add on a ConcurrentList with a null internal list must throw IllegalArgumentException");
        assertNotNull(iae);
    }
}
