package com.cedarsoftware.util;

import java.util.*;
import java.util.stream.Stream;

import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

// @ExtendWith(MockitoExtension.class)
class ConcurrentList_addAll_2_Test {

    private ConcurrentList<Integer> concurrentList;

    @Mock
    private List<Integer> mockBackingList;

    private Collection<Integer> sampleCollection;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise mock annotations (handled automatically by MockitoExtension,
        // but explicit call makes the intent clear when the test is run outside JUnit5).
        MockitoAnnotations.openMocks(this);
        // Prepare a simple collection that will be passed to addAll.
        sampleCollection = Arrays.asList(10, 20, 30);
        // Create the ConcurrentList that wraps the mock backing list.
        concurrentList = new ConcurrentList<>(mockBackingList);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC and avoid accidental reuse across tests.
        concurrentList = null;
        sampleCollection = null;
    }

    private static Stream<Arguments> provideNormalAdditions() {
        return Stream.of(
                Arguments.of("Add [1,2,3] at index 0 to empty list", 0,
                        Collections.emptyList(),
                        Arrays.asList(1, 2, 3),
                        true,
                        Arrays.asList(1, 2, 3)),
                Arguments.of("Add [8,9] at index 2 to [1,2,3,4]", 2,
                        Arrays.asList(1, 2, 3, 4),
                        Arrays.asList(8, 9),
                        true,
                        Arrays.asList(1, 2, 8, 9, 3, 4)),
                Arguments.of("Add [5] at index 4 to [1,2,3,4]", 4,
                        Arrays.asList(1, 2, 3, 4),
                        Collections.singletonList(5),
                        true,
                        Arrays.asList(1, 2, 3, 4, 5)),
                Arguments.of("Add [] at index 1 to [1,2,3]", 1,
                        Arrays.asList(1, 2, 3),
                        Collections.emptyList(),
                        false,
                        Arrays.asList(1, 2, 3))
        );
    }

    private static Stream<Arguments> provideInvalidIndices() {
        return Stream.of(
                Arguments.of("Negative index -1", -1, Collections.singletonList(1)),
                Arguments.of("Index greater than size (size=3) -> 4", 4, Arrays.asList(5, 6))
        );
    }

    private static Stream<Arguments> provideNullElementScenarios() {
        return Stream.of(
                Arguments.of("Add [null] at index 0 to empty list", 0,
                        Collections.emptyList(),
                        Collections.singletonList(null),
                        true,
                        Collections.singletonList(null)),
                Arguments.of("Add [null,3] at index 1 to [1,2]", 1,
                        Arrays.asList(1, 2),
                        Arrays.asList(null, 3),
                        true,
                        Arrays.asList(1, null, 3, 2))
        );
    }

    @Test
    void addAll_ValidIndex_DelegatesToBackingListAndReturnsTrue() {
        int index = 0;
        when(mockBackingList.addAll(eq(index), eq(sampleCollection))).thenReturn(true);
        boolean result = concurrentList.addAll(index, sampleCollection);
        assertTrue(result, "addAll should return true when the backing list reports success");
        verify(mockBackingList, times(1)).addAll(eq(index), eq(sampleCollection));
    }

    @Test
    void addAll_ValidIndex_DelegatesToBackingListAndReturnsFalse() {
        int index = 1;
        when(mockBackingList.addAll(eq(index), eq(sampleCollection))).thenReturn(false);
        boolean result = concurrentList.addAll(index, sampleCollection);
        assertFalse(result, "addAll should return false when the backing list reports failure");
        verify(mockBackingList, times(1)).addAll(eq(index), eq(sampleCollection));
    }

    @Test
    void addAll_IndexOutOfBounds_PropagatesException() {
        int illegalIndex = 999;
        when(mockBackingList.addAll(eq(illegalIndex), eq(sampleCollection)))
                .thenThrow(new IndexOutOfBoundsException("Index out of range"));
        assertThrows(IndexOutOfBoundsException.class,
                () -> concurrentList.addAll(illegalIndex, sampleCollection),
                "addAll should propagate IndexOutOfBoundsException from the backing list");
        verify(mockBackingList, times(1)).addAll(eq(illegalIndex), eq(sampleCollection));
    }

    @Test
    void addAll_NullCollection_ThrowsNullPointerException() {
        int index = 0;
        assertThrows(NullPointerException.class,
                () -> concurrentList.addAll(index, null),
                "addAll should throw NullPointerException when the collection argument is null");
        verifyNoInteractions(mockBackingList);
    }

    @Test
    void addAll_EmptyCollection_ReturnsTrueAndDoesNotModifyBackingList() {
        int index = 0;
        Collection<Integer> empty = Collections.emptyList();
        when(mockBackingList.addAll(eq(index), eq(empty))).thenReturn(true);
        boolean result = concurrentList.addAll(index, empty);
        assertTrue(result, "addAll should return true even when adding an empty collection");
        verify(mockBackingList, times(1)).addAll(eq(index), eq(empty));
    }

    @Test
    void addAll_EmptyCollection_ReturnsFalseAndDoesNotModifyBackingList() {
        int index = 0;
        Collection<Integer> empty = Collections.emptyList();
        when(mockBackingList.addAll(eq(index), eq(empty))).thenReturn(false);
        boolean result = concurrentList.addAll(index, empty);
        assertFalse(result, "addAll should return false when adding an empty collection");
        verify(mockBackingList, times(1)).addAll(eq(index), eq(empty));
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("provideNormalAdditions")
    void addAll_NormalBehavior(String description, int index, List<Integer> initial,
                               Collection<Integer> toAdd, boolean expectedResult,
                               List<Integer> expectedList) {
        List<Integer> backing = new ArrayList<>(initial);
        ConcurrentList<Integer> list = new ConcurrentList<>(backing);
        boolean result = list.addAll(index, toAdd);
        assertEquals(expectedResult, result, "addAll should return the contract‑defined boolean");
        assertEquals(expectedList, backing, "List contents after addAll do not match expected snapshot");
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("provideInvalidIndices")
    void addAll_InvalidIndex_Throws(String description, int index, Collection<Integer> coll) {
        when(mockBackingList.addAll(eq(index), eq(coll))).thenThrow(new IndexOutOfBoundsException("Invalid index"));
        assertThrows(IndexOutOfBoundsException.class,
                () -> concurrentList.addAll(index, coll),
                "addAll should propagate IndexOutOfBoundsException for index " + index);
        verify(mockBackingList, times(1)).addAll(eq(index), eq(coll));
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("provideNullElementScenarios")
    void addAll_NullElements(String description, int index, List<Integer> initial,
                             Collection<Integer> toAdd, boolean expectedResult,
                             List<Integer> expectedList) {
        List<Integer> backing = new ArrayList<>(initial);
        ConcurrentList<Integer> list = new ConcurrentList<>(backing);
        boolean result = list.addAll(index, toAdd);
        assertEquals(expectedResult, result, "addAll should return true when collection contains null and modifies the list");
        assertEquals(expectedList, backing, "List state after adding null elements does not match expectation");
    }

    @Test
    void addAll_SelfAddition_InsertsSnapshot() {
        List<Integer> backing = new ArrayList<>(Arrays.asList(1, 2, 3));
        ConcurrentList<Integer> list = new ConcurrentList<>(backing);
        boolean result = list.addAll(1, list);
        assertTrue(result, "Self‑addition should return true");
        assertEquals(Arrays.asList(1, 1, 2, 3, 2, 3), backing,
                "Self‑addition should insert a snapshot of the original elements");
    }

    @Test
    void addAll_LargeCollection_InsertsAllElements() {
        List<Integer> backing = new ArrayList<>();
        ConcurrentList<Integer> list = new ConcurrentList<>(backing);
        List<Integer> large = new ArrayList<>();
        for (int i = 0; i < 100; i++) {
            large.add(i);
        }
        boolean result = list.addAll(0, large);
        assertTrue(result, "Adding a large non‑empty collection should return true");
        assertEquals(100, backing.size(), "Resulting list size should be 100");
        assertEquals(large, backing, "The list contents should exactly match the inserted collection");
    }
}