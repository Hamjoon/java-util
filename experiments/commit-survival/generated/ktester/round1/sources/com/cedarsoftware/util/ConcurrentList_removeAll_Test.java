package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ConcurrentList_removeAll_Test {

    // The mock that backs the ConcurrentList when we want to verify delegation
    @Mock
    List<Integer> mockBackingList;

    // The ConcurrentList instance under test – will be re‑initialised before each test
    ConcurrentList<Integer> concurrentList;

    // -------------------------------------------------------------------------
    private static class BadEquals {

        @Override
        public boolean equals(Object o) {
            throw new RuntimeException("BadEquals equals invoked");
        }

        @Override
        public int hashCode() {
            return 0;
        }
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the mock to avoid cross‑test interference
        reset(mockBackingList);
    }

    @Test
    void removeAll_delegatesToBackingList_andReturnsTrue() {
        // Arrange
        Collection<Integer> toRemove = Arrays.asList(1, 2, 3);
        when(mockBackingList.removeAll(toRemove)).thenReturn(true);
        concurrentList = new ConcurrentList<>(mockBackingList);
        // Act
        boolean result = concurrentList.removeAll(toRemove);
        // Assert
        assertTrue(result, "removeAll should return true when the backing list reports removal");
        verify(mockBackingList, times(1)).removeAll(toRemove);
    }

    @Test
    void removeAll_delegatesToBackingList_andReturnsFalse() {
        // Arrange
        Collection<Integer> toRemove = Collections.singleton(99);
        when(mockBackingList.removeAll(toRemove)).thenReturn(false);
        concurrentList = new ConcurrentList<>(mockBackingList);
        // Act
        boolean result = concurrentList.removeAll(toRemove);
        // Assert
        assertFalse(result, "removeAll should return false when the backing list reports no removal");
        verify(mockBackingList, times(1)).removeAll(toRemove);
    }

    @Test
    void removeAll_withRealList_removesExistingElements() {
        // Arrange – use the no‑arg constructor for a real, thread‑safe list
        concurrentList = new ConcurrentList<>();
        concurrentList.addAll(Arrays.asList(10, 20, 30, 40, 50));
        // Act – remove a subset that actually exists
        boolean changed = concurrentList.removeAll(Arrays.asList(20, 40, 60));
        // Assert
        assertTrue(changed, "removeAll should return true when at least one element is removed");
        assertEquals(3, concurrentList.size(), "Size should reflect the removed elements");
        assertFalse(concurrentList.contains(20), "Element 20 should have been removed");
        assertFalse(concurrentList.contains(40), "Element 40 should have been removed");
        assertTrue(concurrentList.containsAll(Arrays.asList(10, 30, 50)), "Remaining elements should stay untouched");
    }

    @Test
    void removeAll_withRealList_noElementsRemoved() {
        // Arrange
        concurrentList = new ConcurrentList<>();
        concurrentList.addAll(Arrays.asList(1, 2, 3));
        // Act – try to remove elements that are not present
        boolean changed = concurrentList.removeAll(Arrays.asList(4, 5));
        // Assert
        assertFalse(changed, "removeAll should return false when nothing is removed");
        assertEquals(3, concurrentList.size(), "Size should stay the same when nothing is removed");
        assertTrue(concurrentList.containsAll(Arrays.asList(1, 2, 3)), "Original elements must remain unchanged");
    }

    @Test
    void removeAll_nullCollection_throwsNullPointerException() {
        // Passing null should throw NPE (mirrors List.removeAll(null)).
        concurrentList = new ConcurrentList<>();
        concurrentList.addAll(Arrays.asList(1, 2, 3));
        assertThrows(NullPointerException.class, () -> concurrentList.removeAll(null), "removeAll should throw NPE when the collection argument is null");
    }

    @Test
    void removeAll_removesExistingElements_andReturnsTrue() {
        // List contains 1,2,3. Removing [2,3] should delete them, return true, leaving [1].
        concurrentList = new ConcurrentList<>();
        concurrentList.addAll(Arrays.asList(1, 2, 3));
        boolean changed = concurrentList.removeAll(Arrays.asList(2, 3));
        assertTrue(changed, "Expected true because elements were removed");
        assertEquals(1, concurrentList.size());
        assertEquals(Collections.singletonList(1), new ArrayList<>(concurrentList));
    }

    @Test
    void removeAll_noMatchingElements_andReturnsFalse() {
        // List contains 1,2,3. Removing [4] should not modify the list and return false.
        concurrentList = new ConcurrentList<>();
        concurrentList.addAll(Arrays.asList(1, 2, 3));
        boolean changed = concurrentList.removeAll(Collections.singletonList(4));
        assertFalse(changed, "Expected false because nothing was removed");
        assertEquals(3, concurrentList.size());
        assertEquals(Arrays.asList(1, 2, 3), new ArrayList<>(concurrentList));
    }

    @Test
    void removeAll_emptyCollection_returnsFalse() {
        // Removing an empty collection from a non‑empty list should return false.
        concurrentList = new ConcurrentList<>();
        concurrentList.addAll(Arrays.asList(1, 2, 3));
        boolean changed = concurrentList.removeAll(Collections.emptyList());
        assertFalse(changed, "Expected false when removing an empty collection");
        assertEquals(3, concurrentList.size());
    }

    @Test
    void removeAll_emptyList_anyNonEmptyCollection_returnsFalse() {
        // Underlying list is empty; removing any non‑empty collection returns false.
        concurrentList = new ConcurrentList<>();
        boolean changed = concurrentList.removeAll(Collections.singletonList(1));
        assertFalse(changed, "Expected false because the list is empty");
        assertTrue(concurrentList.isEmpty());
    }

    @Test
    void removeAll_emptyCollectionOnEmptyList_returnsFalse() {
        // Removing an empty collection from an empty list returns false.
        concurrentList = new ConcurrentList<>();
        boolean changed = concurrentList.removeAll(Collections.emptyList());
        assertFalse(changed, "Expected false when both list and collection are empty");
        assertTrue(concurrentList.isEmpty());
    }

    @Test
    void removeAll_duplicatesInList_allOccurrencesRemoved() {
        // List [1,2,2,3]; removing [2] should delete both 2's, return true, leaving [1,3].
        concurrentList = new ConcurrentList<>();
        concurrentList.addAll(Arrays.asList(1, 2, 2, 3));
        boolean changed = concurrentList.removeAll(Collections.singletonList(2));
        assertTrue(changed);
        assertEquals(Arrays.asList(1, 3), new ArrayList<>(concurrentList));
    }

    @Test
    void removeAll_nullElementRemoved() {
        // List [null, 1]; removing collection containing null should delete the null.
        concurrentList = new ConcurrentList<>();
        concurrentList.addAll(Arrays.asList(null, 1));
        boolean changed = concurrentList.removeAll(Collections.singletonList(null));
        assertTrue(changed);
        assertEquals(Collections.singletonList(1), new ArrayList<>(concurrentList));
    }

    @Test
    void removeAll_partialRemovalWithNonexistentElement() {
        // List [1,2,3,4]; removing [2,5] should delete 2, ignore 5, return true.
        concurrentList = new ConcurrentList<>();
        concurrentList.addAll(Arrays.asList(1, 2, 3, 4));
        boolean changed = concurrentList.removeAll(Arrays.asList(2, 5));
        assertTrue(changed);
        assertEquals(Arrays.asList(1, 3, 4), new ArrayList<>(concurrentList));
    }

    @Test
    void removeAll_nullAndNonexistentElement() {
        // List [null,1,2]; removing [null,3] should delete null, ignore 3, return true.
        concurrentList = new ConcurrentList<>();
        concurrentList.addAll(Arrays.asList(null, 1, 2));
        boolean changed = concurrentList.removeAll(Arrays.asList(null, 3));
        assertTrue(changed);
        assertEquals(Arrays.asList(1, 2), new ArrayList<>(concurrentList));
    }

    @Test
    void removeAll_exactMatchEmptiesList() {
        // List [1,2,3]; removing [1,2,3] should clear the list and return true.
        concurrentList = new ConcurrentList<>();
        concurrentList.addAll(Arrays.asList(1, 2, 3));
        boolean changed = concurrentList.removeAll(Arrays.asList(1, 2, 3));
        assertTrue(changed);
        assertTrue(concurrentList.isEmpty());
    }

    @Test
    void removeAll_collectionWithDuplicateEntries() {
        // List [1,2,3]; removing [2,2] should delete the single 2, return true.
        concurrentList = new ConcurrentList<>();
        concurrentList.addAll(Arrays.asList(1, 2, 3));
        boolean changed = concurrentList.removeAll(Arrays.asList(2, 2));
        assertTrue(changed);
        assertEquals(Arrays.asList(1, 3), new ArrayList<>(concurrentList));
    }

    @Test
    void removeAll_mismatchedElementTypes() {
        // List holds integers; collection holds strings – nothing matches.
        concurrentList = new ConcurrentList<>();
        concurrentList.addAll(Arrays.asList(1, 2, 3));
        boolean changed = concurrentList.removeAll(Arrays.asList("a", "b"));
        assertFalse(changed);
        assertEquals(Arrays.asList(1, 2, 3), new ArrayList<>(concurrentList));
    }

    @Test
    void removeAll_selfCollectionRemovesAllElements() {
        // Passing the list itself as the collection should clear it (List.removeAll semantics).
        concurrentList = new ConcurrentList<>();
        concurrentList.addAll(Arrays.asList(1, 2));
        // The ConcurrentList implements Collection, so we can pass it directly.
        boolean changed = concurrentList.removeAll(concurrentList);
        assertTrue(changed, "Self‑collection should cause all elements to be removed");
        assertTrue(concurrentList.isEmpty(), "List should be empty after self‑removal");
    }

    @Test
    void removeAll_badEqualsElementPropagatesException() {
        // Collection contains an element whose equals() throws RuntimeException.
        concurrentList = new ConcurrentList<>();
        concurrentList.addAll(Arrays.asList(1, 2, 3));
        Collection<Object> badCollection = Collections.singletonList(new BadEquals());
        RuntimeException ex = assertThrows(RuntimeException.class, () -> concurrentList.removeAll(badCollection), "Exception from BadEquals.equals should propagate");
        assertEquals("BadEquals equals invoked", ex.getMessage());
    }
}