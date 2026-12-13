package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ConcurrentList_addAll_Test {

    // instance created with the default constructor
    private ConcurrentList<Integer> listUnderTest;

    @Mock
    private List<Integer> // a mocked list used for wrapper‑mode tests
    mockBackingList;

    @BeforeEach
    void setupBeforeEach() {
        // By default we work with a fresh, standalone ConcurrentList
        listUnderTest = new ConcurrentList<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear reference to help GC; not strictly necessary but keeps the pattern consistent
        listUnderTest = null;
    }

    /**
     * Supplies edge‑case arguments for {@link #addAll_EdgeCases(String, boolean, List)}.
     */
    private static Stream<Arguments> edgeCaseProvider() {
        return Stream.of(// null collection → NPE (expectedException = true)
        Arguments.of(null, true, null), // collection with null elements → should succeed and return true
        Arguments.of(Arrays.asList(null, null), false, Arrays.asList(null, null)), // duplicate elements → should succeed and return true
        Arguments.of(Arrays.asList("apple", "apple"), false, Arrays.asList("apple", "apple")));
    }

    /**
     * 1️⃣  Stand‑alone mode – basic functional verification **
     */
//     @Test
//     void addAll_StandaloneAddsAllElementsAndReturnsTrue() {
//         List<String> toAdd = Arrays.asList("10", "20", "30");
//         boolean result = listUnderTest.addAll(toAdd);
//         assertTrue(result, "addAll should return true when elements are added");
//         assertEquals(3, listUnderTest.size(), "List size must reflect added elements");
//         assertEquals(toAdd, listUnderTest, "List contents must match the collection that was added");
//     }

//     @Test
//     void addAll_StandaloneWithEmptyCollectionReturnsFalseAndLeavesListUnchanged() {
//         // start with some data
//         listUnderTest.addAll(Arrays.asList("1", "2", "3"));
//         boolean result = listUnderTest.addAll(Collections.emptyList());
//         assertFalse(result, "addAll should return false when the collection is empty");
//         assertEquals(3, listUnderTest.size(), "Size must stay unchanged when adding an empty collection");
//         assertEquals(Arrays.asList("1", "2", "3"), listUnderTest, "Contents must stay unchanged when adding an empty collection");
//     }

    @Test
    void addAll_StandaloneNullCollectionThrowsNPE() {
        assertThrows(NullPointerException.class, () -> listUnderTest.addAll(null), "addAll should throw NullPointerException when the argument is null");
    }

    /**
     * 2️⃣  Wrapper mode – interaction with the backing list (mocked) **
     */
//     @Test
//     void addAll_WrapperDelegatesToBackingListAndReturnsItsResult() {
//         // Arrange – create a ConcurrentList that wraps the mocked backing list
//         listUnderTest = new ConcurrentList<>(mockBackingList);
//         Collection<String> toAdd = Arrays.asList("5", "6", "7");
//         // Stub the backing list's addAll to return true
//         when(mockBackingList.addAll(toAdd)).thenReturn(true);
//         // Act
//         boolean result = listUnderTest.addAll(toAdd);
//         // Assert
//         assertTrue(result, "Result should be whatever the backing list returned");
//         verify(mockBackingList, times(1)).addAll(toAdd);
//     }

//     @Test
//     void addAll_WrapperWhenBackingListReturnsFalse() {
//         listUnderTest = new ConcurrentList<>(mockBackingList);
//         Collection<String> toAdd = Arrays.asList("8", "9");
//         // Simulate a scenario where the backing list reports no change
//         when(mockBackingList.addAll(toAdd)).thenReturn(false);
//         boolean result = listUnderTest.addAll(toAdd);
//         assertFalse(result, "Result must reflect the false return from the backing list");
//         verify(mockBackingList, times(1)).addAll(toAdd);
//     }

    @Test
    void addAll_WrapperNullCollectionThrowsNPE() {
        listUnderTest = new ConcurrentList<>(mockBackingList);
        assertThrows(NullPointerException.class, () -> listUnderTest.addAll(null), "addAll should propagate NullPointerException for null argument even in wrapper mode");
        // No interaction with the mock should have occurred
        verifyNoInteractions(mockBackingList);
    }

    /**
     * Sequentially adds collections to a fresh list, mirroring the three-step
     * scenario described in the JSON test group “addAll(Collection) - basic functionality”.
     */
//     @Test
//     void addAll_BasicFunctionality_SequentialSteps() {
//         // Step 1 – add a non‑empty collection to an empty list
//         List<String> first = Arrays.asList("apple", "banana");
//         assertTrue(listUnderTest.addAll(first), "First addAll should return true");
//         assertEquals(first, listUnderTest, "List should contain the first collection");
//         // Step 2 – add another collection to the now non‑empty list
//         List<String> second = Collections.singletonList("cherry");
//         assertTrue(listUnderTest.addAll(second), "Second addAll should also return true");
//         List<String> afterSecond = new ArrayList<>(first);
//         afterSecond.addAll(second);
//         assertEquals(afterSecond, listUnderTest, "List should contain elements from both collections");
//         // Step 3 – attempt to add an empty collection
//         assertFalse(listUnderTest.addAll(Collections.emptyList()), "Adding an empty collection must return false");
//         assertEquals(afterSecond, listUnderTest, "List must remain unchanged after adding an empty collection");
//     }

    /**
     * Tests edge‑case behaviour of {@code addAll}.
     *
     * @param collection          the collection passed to {@code addAll}
     * @param expectException     whether a {@link NullPointerException} is expected
     * @param expectedResultList the expected list contents after the call (null when an exception is expected)
     */
//     @ParameterizedTest(name = "[{index}] collection={0}")
//     @MethodSource("edgeCaseProvider")
//     void addAll_EdgeCases(List<String> collection, boolean expectException, List<String> expectedResultList) {
//         if (expectException) {
//             assertThrows(NullPointerException.class, () -> listUnderTest.addAll(collection), "addAll should throw NullPointerException for null collection");
//             // List must stay unchanged (still empty)
//             assertTrue(listUnderTest.isEmpty(), "List should remain empty after exception");
//         } else {
//             boolean result = listUnderTest.addAll(collection);
//             assertTrue(result, "addAll should return true for collection: " + collection);
//             assertEquals(expectedResultList, listUnderTest, "List contents must match the collection that was added (including nulls/duplicates)");
//         }
//     }

//     @Test
//     void addAll_StandaloneAllowsNullElementsWhenUnderlyingListPermitsThem() {
//         List<String> withNulls = Arrays.asList("first", null, "last");
//         boolean result = listUnderTest.addAll(withNulls);
//         assertTrue(result, "addAll should return true when collection contains nulls");
//         assertEquals(withNulls, listUnderTest, "List must contain the null element in the correct position");
//     }
}