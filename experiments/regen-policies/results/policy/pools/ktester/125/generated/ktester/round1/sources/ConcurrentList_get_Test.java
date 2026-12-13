package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class ConcurrentList_get_Test {

    /**
     * real objects used for “happy‑path” tests **
     */
    private List<Integer> realList;

    private ConcurrentList<Integer> realConcurrentList;

    /**
     * mock objects used to verify delegation **
     */
    @Mock
    private List<Integer> mockList;

    private ConcurrentList<Integer> mockConcurrentList;

    /**
     * called before each test method **
     */
    @BeforeEach
    void setupBeforeEach() {
        // initialise real list and wrapper
        realList = new ArrayList<>();
        realConcurrentList = new ConcurrentList<>(realList);
        // initialise mock and wrapper around it
        MockitoAnnotations.openMocks(this);
        mockConcurrentList = new ConcurrentList<>(mockList);
    }

    /**
     * called after each test method **
     */
    @AfterEach
    void teardownAfterEach() {
        // reset mock interactions so that each test starts clean
        reset(mockList);
    }

    private static Stream<Arguments> normalBehaviorProvider() {
        return Stream.of(Arguments.of(0, "first"), Arguments.of(2, "third"), Arguments.of(4, "fifth"));
    }

    private static Stream<Arguments> boundaryConditionProvider() {
        // size == 5, so index == size is invalid
        return Stream.of(Arguments.of(-1), Arguments.of(5), Arguments.of(6));
    }

    /**
     * 1. Basic functionality – get returns the element at the supplied index **
     */
    @Test
    void getReturnsElementFromUnderlyingList() {
        // given
        realConcurrentList.addAll(Arrays.asList(10, 20, 30));
        // when
        Integer result = (Integer) realConcurrentList.get(1);
        // then
        assertEquals(20, result, "get(1) should return the element stored at index 1");
    }

    /**
     * 2. Delegation – the call is forwarded to the wrapped List **
     */
    @Test
    void getDelegatesToWrappedList() {
        // given
        when(mockList.get(0)).thenReturn(42);
        // when
        Integer result = mockConcurrentList.get(0);
        // then
        assertEquals(42, result, "ConcurrentList should return whatever the wrapped list returns");
        verify(mockList, times(1)).get(0);
    }

    /**
     * 3. Propagation of IndexOutOfBoundsException from the wrapped list **
     */
    @Test
    void getPropagatesIndexOutOfBoundsException() {
        // given
        when(mockList.get(5)).thenThrow(new IndexOutOfBoundsException("index 5 out of bounds"));
        // when / then
        assertThrows(IndexOutOfBoundsException.class, () -> mockConcurrentList.get(5), "ConcurrentList.get should propagate IndexOutOfBoundsException from the underlying list");
        verify(mockList, times(1)).get(5);
    }

    /**
     * 4. get on an empty list should behave like a normal List (throw IOBE) **
     */
    @Test
    void getFromEmptyListThrowsException() {
        // given – realConcurrentList is empty
        // when / then
        assertThrows(IndexOutOfBoundsException.class, () -> realConcurrentList.get(0), "Calling get on an empty ConcurrentList should throw IndexOutOfBoundsException");
    }

    /**
     * Normal behavior – retrieve existing elements **
     */
//     @ParameterizedTest(name = "get({0}) should return \"{2}\"")
//     @MethodSource("normalBehaviorProvider")
//     void getNormalBehavior(int index, String expected) {
//         // given a list with five known values
//         realConcurrentList.addAll(Arrays.asList("first", "second", "third", "fourth", "fifth"));
//         // when
//         String actual = (String) realConcurrentList.get(index);
//         // then
//         assertEquals(expected, actual);
//     }

    /**
     * Boundary conditions – negative and out‑of‑range indexes **
     */
//     @ParameterizedTest(name = "get({0}) should throw IndexOutOfBoundsException")
//     @MethodSource("boundaryConditionProvider")
//     void getBoundaryConditions(int index) {
//         // given a list of size 5
//         realConcurrentList.addAll(Arrays.asList("a", "b", "c", "d", "e"));
//         // when / then
//         assertThrows(IndexOutOfBoundsException.class, () -> realConcurrentList.get(index), "Index " + index + " is out of bounds and must throw IOBE");
//     }

    /**
     * Empty list handling – already covered, but kept for completeness **
     */
    @Test
    void getFromEmptyListThrowsException_JsonCase() {
        assertThrows(IndexOutOfBoundsException.class, () -> realConcurrentList.get(0), "Calling get(0) on an empty ConcurrentList must throw IndexOutOfBoundsException");
    }

    /**
     * Null element retrieval – list contains a null at the requested index **
     */
//     @Test
//     void getReturnsNullWhenElementIsNull() {
//         // given a list with a null at index 1
//         realConcurrentList.addAll(Arrays.asList("notNull", null, "alsoNotNull"));
//         // when
//         String result = (String) realConcurrentList.get(1);
//         // then
//         assertNull(result, "get(1) should return null when the stored element is null");
//     }

    /**
     * Post‑modification consistency – after remove/add operations **
     */
//     @Test
//     void getReflectsChangesAfterRemovalAndInsertion() {
//         // given initial list
//         realConcurrentList.addAll(Arrays.asList("first", "second", "third", "fourth"));
//         // when: remove element at index 1 ("second") and insert "newThird" at index 2
//         realConcurrentList.remove(1);
//         realConcurrentList.add(2, "newThird");
//         // then: element at index 2 should be the newly inserted one
//         assertEquals("newThird", realConcurrentList.get(2));
//     }

    /**
     * Null underlying list – constructor receives null **
     */
    @Test
    void getWithNullUnderlyingListThrowsNPE() {
        // given a ConcurrentList wrapping a null list
        ConcurrentList<String> nullListWrapper = new ConcurrentList<>(null);
        // when / then
        assertThrows(NullPointerException.class, () -> nullListWrapper.get(0), "Instantiating ConcurrentList with a null internal list should cause NPE on get()");
    }

    /**
     * Supplier exception propagation – underlying list throws IllegalStateException **
     */
    @Test
    void getPropagatesIllegalStateExceptionFromUnderlyingList() {
        // given: mock configured to throw IllegalStateException
        when(mockList.get(0)).thenThrow(new IllegalStateException("illegal state"));
        // when / then
        assertThrows(IllegalStateException.class, () -> mockConcurrentList.get(0), "ConcurrentList.get must propagate IllegalStateException from the wrapped list");
        verify(mockList, times(1)).get(0);
    }
}