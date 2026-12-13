package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.lang.reflect.Field;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

@ExtendWith(MockitoExtension.class)
class ConcurrentList_size_Test {

    /**
     * Instance used for the “stand‑alone” tests (no external list).
     */
    private ConcurrentList<Integer> list;

    /**
     * Mocked backing list used for the “wrapper” tests.
     */
    @Mock
    private List<Integer> mockedBackingList;

    @BeforeEach
    void setupBeforeEach() {
        // Fresh instance for each test – ensures isolation.
        list = new ConcurrentList<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and avoid accidental reuse.
        list = null;
    }

    @Test
    void size_ShouldBeZero_ForNewList() {
        assertTrue(list.isEmpty(), "New list must be empty");
        assertEquals(0, list.size(), "Size of a newly created list must be 0");
    }

    @Test
    void size_ShouldReflectNumberOfElements_AfterAdds() {
        list.add(10);
        list.add(20);
        list.add(30);
        assertEquals(3, list.size(), "Size must match the number of added elements");
    }

    @Test
    void size_ShouldDelegateToWrappedList_WhenUsingWrapperConstructor() {
        // Arrange – the mock will report a size of 5.
        when(mockedBackingList.size()).thenReturn(5);
        // Act – create a ConcurrentList that wraps the mock.
        ConcurrentList<Integer> wrapped = new ConcurrentList<>(mockedBackingList);
        int actualSize = wrapped.size();
        // Assert – size is taken from the backing list and the call occurs exactly once.
        assertEquals(5, actualSize, "Wrapped list should return the size reported by the backing list");
        verify(mockedBackingList, times(1)).size();
    }

    @Test
    void size_ShouldReflectChangesInWrappedList() {
        // Arrange – start with an empty backing list.
        when(mockedBackingList.isEmpty()).thenReturn(true);
        when(mockedBackingList.size()).thenReturn(0);
        // The mock will behave like a real list for add/remove operations.
        // We'll use a real ArrayList as the delegate and forward calls via the mock.
        List<Integer> realDelegate = new ArrayList<>();
        when(mockedBackingList.add(anyInt())).thenAnswer(invocation -> realDelegate.add(invocation.getArgument(0)));
        when(mockedBackingList.size()).thenAnswer(invocation -> realDelegate.size());
        // Act – wrap the mock and perform operations.
        ConcurrentList<Integer> wrapped = new ConcurrentList<>(mockedBackingList);
        wrapped.add(1);
        wrapped.add(2);
        wrapped.add(3);
        // Assert – size reflects the additions.
        assertEquals(3, wrapped.size(), "Size must reflect elements added through the wrapper");
    }

    @Test
    void constructor_ShouldThrowIllegalArgumentException_WhenBackingListIsNull() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> new ConcurrentList<Integer>(null), "Constructor must reject a null backing list");
        assertEquals("List cannot be null", ex.getMessage());
    }

    @Test
    void size_ShouldBeOne_AfterAddingSingleElement() {
        list.add(42);
        assertEquals(1, list.size(), "Size must be 1 after adding a single element");
    }

    @Test
    void size_ShouldBeFive_AfterAddingMultipleElements() {
        list.addAll(Arrays.asList(1, 2, 3, 4, 5));
        assertEquals(5, list.size(), "Size must be 5 after adding five distinct elements");
    }

    @Test
    void size_ShouldCountNullElement() {
        // underlying ArrayList permits nulls
        list.add(null);
        assertEquals(1, list.size(), "Size must count a null entry as an element");
    }

    @Test
    void size_ShouldDecreaseAfterRemovingAnElement() {
        list.addAll(Arrays.asList(10, 20, 30));
        assertEquals(3, list.size(), "Pre‑condition: size should be 3 before removal");
        // remove element at index 1 (value 20)
        list.remove(1);
        assertEquals(2, list.size(), "Size must be 2 after removing one element");
    }

    @Test
    void size_ShouldBeZero_AfterClear() {
        list.addAll(Arrays.asList(7, 8, 9, 10));
        assertFalse(list.isEmpty(), "Pre‑condition: list should not be empty before clear");
        list.clear();
        assertEquals(0, list.size(), "Size must be 0 after clear()");
        assertTrue(list.isEmpty(), "List must report empty after clear()");
    }

    @Test
    void size_ShouldReflectAddAllCollection() {
        Collection<Integer> fourElements = Arrays.asList(100, 200, 300, 400);
        list.addAll(fourElements);
        assertEquals(4, list.size(), "Size must be 4 after addAll(Collection) of four elements");
    }

    @Test
    void size_ShouldBeThousand_AfterConcurrentAdditions() throws InterruptedException {
        final int threadCount = 10;
        final int perThreadAdds = 100;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(threadCount);
        AtomicInteger counter = new AtomicInteger();
        for (int i = 0; i < threadCount; i++) {
            executor.submit(() -> {
                try {
                    // wait for the signal to start
                    startLatch.await();
                    for (int j = 0; j < perThreadAdds; j++) {
                        list.add(counter.incrementAndGet());
                    }
                } catch (InterruptedException ignored) {
                } finally {
                    doneLatch.countDown();
                }
            });
        }
        // Release all threads simultaneously
        startLatch.countDown();
        // Wait for all threads to finish
        doneLatch.await();
        executor.shutdownNow();
        assertEquals(threadCount * perThreadAdds, list.size(), "Size must be " + (threadCount * perThreadAdds) + " after concurrent additions");
    }

    @Test
    void size_ShouldThrowNullPointerException_WhenInternalListIsNull() throws Exception {
        // Use reflection to set the private field 'list' to null.
        Field listField = ConcurrentList.class.getDeclaredField("list");
        listField.setAccessible(true);
        listField.set(list, null);
        // The call should now throw NPE because the delegate is null.
        assertThrows(NullPointerException.class, list::size, "Calling size() when internal list is null must throw NullPointerException");
    }
}
