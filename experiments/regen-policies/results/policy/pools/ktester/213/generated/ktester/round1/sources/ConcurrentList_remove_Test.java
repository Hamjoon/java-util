package com.cedarsoftware.util;

import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.stream.Stream;

import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ConcurrentList_remove_Test {

    /**
     * Instance used for the “stand‑alone” mode tests.
     */
    private ConcurrentList<Integer> list;

    /**
     * Mock backing list used to verify delegation in “wrapper” mode.
     */
    @Mock
    private List<Integer> mockBacking;

    @BeforeEach
    void setupBeforeEach() {
        // fresh stand‑alone list for each test
        list = new ConcurrentList<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear any interactions with the mock to keep tests independent.
        clearInvocations(mockBacking);
    }

    private static Stream<Arguments> validRemovalProvider() {
        return Stream.of(
                Arguments.of(0, Arrays.asList(5, 6, 7, 8, 9), 5, Arrays.asList(6, 7, 8, 9)),
                Arguments.of(2, Arrays.asList(10, 11, 12, 13, 14), 12, Arrays.asList(10, 11, 13, 14)),
                Arguments.of(4, Arrays.asList(20, 21, 22, 23, 24), 24, Collections.emptyList())
        );
    }

    private static Stream<Arguments> invalidIndexProvider() {
        return Stream.of(
                Arguments.of(-1, Arrays.asList(1, 2, 3)),
                Arguments.of(3, Arrays.asList(1, 2, 3)),
                Arguments.of(10, Arrays.asList(1, 2, 3)),
                Arguments.of(0, Collections.emptyList())
        );
    }

    private static Stream<Arguments> nullElementProvider() {
        return Stream.of(
                Arguments.of(0, Arrays.asList(null, "A", null), Arrays.asList("A", null)),
                Arguments.of(2, Arrays.asList("X", "Y", null), Arrays.asList("X", "Y"))
        );
    }

    @Test
    void removeAtIndex_returnsRemovedElement_andShiftsElements() {
        list.addAll(Arrays.asList(0, 1, 2, 3, 4));
        int removed = list.remove(2);
        assertEquals(2, removed, "remove(int) should return the element that was removed");
        assertEquals(Arrays.asList(0, 1, 3, 4), list, "List contents should reflect the removal");
    }

    @Test
    void removeAtFirstAndLastIndex_behavesCorrectly() {
        list.addAll(Arrays.asList(10, 20, 30));
        int first = list.remove(0);
        assertEquals(10, first);
        assertEquals(Arrays.asList(20, 30), list);
        int last = list.remove(1);
        assertEquals(30, last);
        assertEquals(Collections.singletonList(20), list);
    }

    @Test
    void removeAtIndex_onEmptyList_throwsIndexOutOfBoundsException() {
        assertThrows(IndexOutOfBoundsException.class, () -> list.remove(0));
    }

    @Test
    void removeAtIndex_withNegativeIndex_throwsIndexOutOfBoundsException() {
        list.addAll(Arrays.asList(1, 2, 3));
        assertThrows(IndexOutOfBoundsException.class, () -> list.remove(-1));
    }

    @Test
    void removeAtIndex_withIndexEqualToSize_throwsIndexOutOfBoundsException() {
        list.addAll(Arrays.asList(1, 2, 3));
        assertThrows(IndexOutOfBoundsException.class, () -> list.remove(3));
    }

    @Test
    void removeAtIndex_delegatesToBackingList_andReturnsItsResult() {
        when(mockBacking.remove(1)).thenReturn(99);
        ConcurrentList<Integer> wrapper = new ConcurrentList<>(mockBacking);
        int result = wrapper.remove(1);
        assertEquals(99, result, "The value returned by the backing list should be propagated");
        verify(mockBacking, times(1)).remove(1);
        verifyNoMoreInteractions(mockBacking);
    }

    @Test
    void removeAtIndex_delegatesAndPropagatesExceptionFromBackingList() {
        when(mockBacking.remove(5)).thenThrow(new IndexOutOfBoundsException("bad index"));
        ConcurrentList<Integer> wrapper = new ConcurrentList<>(mockBacking);
        IndexOutOfBoundsException ex = assertThrows(IndexOutOfBoundsException.class,
                () -> wrapper.remove(5));
        assertEquals("bad index", ex.getMessage());
        verify(mockBacking, times(1)).remove(5);
        verifyNoMoreInteractions(mockBacking);
    }

    @ParameterizedTest(name = "{index} => remove index {0}")
    @MethodSource("validRemovalProvider")
    void remove_validIndices_returnsElementAndShrinksList(int index,
                                                          List<Integer> initial,
                                                          Integer expectedRemoved,
                                                          List<Integer> expectedRemaining) {
        list.addAll(initial);
        Integer removed = list.remove(index);
        assertEquals(expectedRemoved, removed, "Returned element must match expected");
        assertEquals(expectedRemaining, list, "List content after removal must match expected");
    }

    @ParameterizedTest(name = "{index} => remove index {0} on list {1}")
    @MethodSource("invalidIndexProvider")
    void remove_invalidIndices_throwsIndexOutOfBoundsException(int index, List<Integer> initial) {
        list.addAll(initial);
        assertThrows(IndexOutOfBoundsException.class, () -> list.remove(index));
    }

    @Test
    void remove_singleElementList_returnsElementAndEmptiesList() {
        list.add(42);
        Integer removed = list.remove(0);
        assertEquals(42, removed);
        assertTrue(list.isEmpty(), "List should be empty after removing its sole element");
    }

    @ParameterizedTest(name = "{index} => remove index {0} from {1}")
    @MethodSource("nullElementProvider")
    void remove_nullElements_returnsNullAndShifts(int index,
                                                 List<String> initial,
                                                 List<String> expectedRemaining) {
        ConcurrentList<String> stringList = new ConcurrentList<>();
        stringList.addAll(initial);
        String removed = stringList.remove(index);
        assertNull(removed, "Removing a null element should return null");
        assertEquals(expectedRemaining, stringList);
    }

    @Test
    void remove_lastIndexAfterPriorRemovals_behavesCorrectly() {
        list.addAll(Arrays.asList("a".hashCode(), "b".hashCode(),
                "c".hashCode(), "d".hashCode()));
        Integer removed = list.remove(3);
        assertEquals("d".hashCode(), removed);
        assertEquals(Arrays.asList("a".hashCode(), "b".hashCode(), "c".hashCode()), list);
    }

    @Test
    void remove_outOfBoundsAfterShrink_throwsException() {
        list.addAll(Arrays.asList(0, 1, 2));
        assertThrows(IndexOutOfBoundsException.class, () -> list.remove(3));
    }

    @Test
    void remove_concurrentRemovals_resultsInCorrectFinalState() throws Exception {
        List<String> initial = Arrays.asList("a", "b", "c", "d");
        ConcurrentList<String> concurrentList = new ConcurrentList<>();
        concurrentList.addAll(initial);
        ExecutorService exec = Executors.newFixedThreadPool(2);
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(2);

        exec.submit(() -> {
            try {
                startLatch.await();
                concurrentList.remove(1);
            } catch (Exception ignored) {
            } finally {
                doneLatch.countDown();
            }
        });

        exec.submit(() -> {
            try {
                startLatch.await();
                concurrentList.remove(3);
            } catch (Exception ignored) {
            } finally {
                doneLatch.countDown();
            }
        });

        startLatch.countDown();
        assertTrue(doneLatch.await(2, TimeUnit.SECONDS), "Both removal threads should finish");
        exec.shutdownNow();

        List<String> expected = Arrays.asList("a", "c");
        assertEquals(2, concurrentList.size());
        assertTrue(concurrentList.containsAll(expected) && expected.containsAll(concurrentList),
                "Final list should contain the remaining elements regardless of order");
    }

    @Test
    void remove_duplicateElement_atSpecificIndex() {
        list.addAll(Arrays.asList(100, 200, 100, 300));
        Integer removed = list.remove(2);
        assertEquals(100, removed, "Removed element should be the second duplicate");
        assertEquals(Arrays.asList(100, 200, 300), list);
    }

    @Test
    void remove_onUnmodifiableBackingList_throwsUnsupportedOperationException() {
        List<Integer> unmodifiable = Collections.unmodifiableList(
                new ArrayList<>(Arrays.asList(1, 2, 3)));
        ConcurrentList<Integer> wrapper = new ConcurrentList<>(unmodifiable);
        assertThrows(UnsupportedOperationException.class, () -> wrapper.remove(0));
    }

    @Test
    void remove_onUnmodifiableBackingList_atMiddle_throwsUnsupportedOperationException() {
        List<String> unmodifiable = Collections.unmodifiableList(
                new ArrayList<>(Arrays.asList("x", "y", "z")));
        ConcurrentList<String> wrapper = new ConcurrentList<>(unmodifiable);
        assertThrows(UnsupportedOperationException.class, () -> wrapper.remove(2));
    }

    @Test
    void remove_withNullBackingList_throwsNullPointerException() {
        ConcurrentList<Integer> wrapper = new ConcurrentList<>(null);
        assertThrows(NullPointerException.class, () -> wrapper.remove(0));
    }

    @Test
    void remove_withNullBackingList_validIndex_throwsNullPointerException() {
        ConcurrentList<Integer> wrapper = new ConcurrentList<>(null);
        assertThrows(NullPointerException.class, () -> wrapper.remove(5));
    }
}