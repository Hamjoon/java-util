package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ConcurrentList_set_Test {

    private ConcurrentList<Integer> list;

    @BeforeEach
    void setupBeforeEach() {
        // Fresh list for each test to guarantee isolation
        list = new ConcurrentList<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly required but keeps the pattern consistent
        list = null;
    }

    private static Stream<Arguments> normalReplacementsProvider() {
        return Stream.of(// Replace element at index 0
        Arguments.of(0, "alpha", "zero", Arrays.asList("alpha", "one", "two")), // Replace element at index 1 (middle)
        Arguments.of(1, "beta", "one", Arrays.asList("zero", "beta", "two")), // Replace element at index 2 (last)
        Arguments.of(2, "gamma", "two", Arrays.asList("zero", "one", "gamma")), // Replace with the same value (no visible change)
        Arguments.of(1, "one", "one", Arrays.asList("zero", "one", "two")), // Replace first element with null (list permits nulls)
        Arguments.of(0, null, "zero", Arrays.asList(null, "one", "two")));
    }

    private static Stream<Arguments> exceptionScenariosProvider() {
        return Stream.of(// Negative index
        Arguments.of(-1, "alpha", IndexOutOfBoundsException.class), // Index equal to size (3) – out of range
        Arguments.of(3, "beta", IndexOutOfBoundsException.class), // Far beyond size
        Arguments.of(5, "gamma", IndexOutOfBoundsException.class));
    }

    @Test
    void set_ReplacesElementAndReturnsPrevious() {
        // given
        list.add(10);
        list.add(20);
        list.add(30);
        // when
        Integer previous = list.set(1, 99);
        // then
        assertEquals(20, previous, "set should return the element that was replaced");
        assertEquals(99, list.get(1), "element at index 1 should be updated to the new value");
        assertEquals(3, list.size(), "size should remain unchanged after set");
    }

    @Test
    void set_WithNullElement() {
        // given
        list.add(1);
        list.add(2);
        list.add(3);
        // when
        Integer previous = list.set(0, null);
        // then
        assertEquals(1, previous, "previous element should be returned even when new element is null");
        assertNull(list.get(0), "the element at index 0 should now be null");
        assertEquals(3, list.size(), "size should remain unchanged when setting null");
    }

    @Test
    void set_IndexOutOfBounds_ThrowsException() {
        // given
        list.add(5);
        list.add(6);
        // when / then
        assertThrows(IndexOutOfBoundsException.class, () -> list.set(-1, 100), "negative index should throw IndexOutOfBoundsException");
        assertThrows(IndexOutOfBoundsException.class, () -> list.set(2, 100), "index equal to size should throw IndexOutOfBoundsException");
        assertThrows(IndexOutOfBoundsException.class, () -> list.set(100, 100), "far out‑of‑range index should throw IndexOutOfBoundsException");
    }

    @Test
    void set_OnWrappedList_UpdatesUnderlyingList() {
        // given: an existing mutable list that we wrap
        List<Integer> backing = new ArrayList<>();
        backing.add(7);
        backing.add(8);
        backing.add(9);
        ConcurrentList<Integer> wrapped = new ConcurrentList<>(backing);
        // when
        Integer old = wrapped.set(2, 42);
        // then
        assertEquals(9, old, "set should return the element that was replaced in the backing list");
        assertEquals(42, wrapped.get(2), "wrapped list should reflect the new value");
        assertEquals(42, backing.get(2), "underlying list must also be updated");
        assertEquals(3, wrapped.size(), "size should stay the same");
    }

    /**
     * Normal replacement scenarios – the list is pre‑populated with
     * ["zero", "one", "two"] and we replace a single element.
     */
    @ParameterizedTest(name = "[{index}] set({0}, \"{1}\") returns \"{2}\"")
    @MethodSource("normalReplacementsProvider")
    void set_NormalReplacements(int index, String newElement, String expectedPrevious, List<String> expectedListAfter) {
        // Arrange – a fresh list for each invocation
        ConcurrentList<String> list = new ConcurrentList<>();
        list.add("zero");
        list.add("one");
        list.add("two");
        // Act
        String previous = list.set(index, newElement);
        // Assert
        assertEquals(expectedPrevious, previous, () -> "Expected previous element to be \"" + expectedPrevious + "\"");
        assertEquals(expectedListAfter, list, () -> "List content after set should be " + expectedListAfter);
    }

    /**
     * Exception scenarios – attempts to set at illegal indexes or on an
     * unmodifiable backing list.
     */
    @ParameterizedTest(name = "[{index}] set({0}, \"{1}\") throws {2}")
    @MethodSource("exceptionScenariosProvider")
    void set_ExceptionScenarios(int index, String newElement, Class<? extends Throwable> expectedException) {
        // Arrange – a fresh list with three elements
        ConcurrentList<String> list = new ConcurrentList<>();
        list.add("zero");
        list.add("one");
        list.add("two");
        // Act & Assert
        assertThrows(expectedException, () -> list.set(index, newElement), () -> "Expected " + expectedException.getSimpleName() + " for set(" + index + ", " + newElement + ")");
    }

    /**
     * Specific test for an unmodifiable backing list – the underlying
     * {@link Collections#unmodifiableList(List)} throws
     * {@link UnsupportedOperationException} on any mutating operation.
     */
    @Test
    void set_UnmodifiableBackingList_ThrowsUnsupportedOperationException() {
        // Arrange – a mutable list wrapped by an unmodifiable view
        List<String> mutable = new ArrayList<>();
        mutable.add("delta");
        mutable.add("epsilon");
        List<String> unmodifiable = Collections.unmodifiableList(mutable);
        ConcurrentList<String> wrapped = new ConcurrentList<>(unmodifiable);
        // Act & Assert
        assertThrows(UnsupportedOperationException.class, () -> wrapped.set(0, "zeta"), "Setting on an unmodifiable backing list should throw UnsupportedOperationException");
    }
}
