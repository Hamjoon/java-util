package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.function.Executable;
import java.lang.reflect.Field;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

@ExtendWith(MockitoExtension.class)
class ConcurrentSet_clear_Test {

    /**
     * Instance under test – created fresh for each test method.
     */
    private ConcurrentSet<Integer> set;

    @BeforeEach
    void setupBeforeEach() {
        // A new, empty ConcurrentSet for every test ensures isolation.
        set = new ConcurrentSet<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly release the reference; not strictly required but keeps the
        // pattern symmetrical with the other lifecycle methods.
        set = null;
    }

    @Test
    @DisplayName("clear() empties a populated set")
    void testClearEmptiesPopulatedSet() {
        // given
        set.addAll(Arrays.asList(1, 2, 3, 4, 5));
        // when
        set.clear();
        // then
        assertTrue(set.isEmpty(), "Set should be empty after clear()");
        assertEquals(0, set.size(), "Size should be 0 after clear()");
    }

    @Test
    @DisplayName("clear() on an already empty set leaves it empty")
    void testClearOnEmptySet() {
        // given – set is already empty (created in @BeforeEach)
        // when
        set.clear();
        // then
        assertTrue(set.isEmpty(), "Set should remain empty after clear()");
        assertEquals(0, set.size(), "Size should remain 0 after clear()");
    }

    @Test
    @DisplayName("set remains usable after clear()")
    void testSetUsableAfterClear() {
        // given
        set.addAll(Arrays.asList(10, 20, 30));
        set.clear();
        // when
        boolean added = set.add(40);
        boolean contains = set.contains(40);
        int size = set.size();
        // then
        assertTrue(added, "Adding after clear should succeed");
        assertTrue(contains, "Set should contain the newly added element");
        assertEquals(1, size, "Size should reflect only the newly added element");
    }

    @Test
    @DisplayName("clear() after partial removals results in an empty set")
    void testClearAfterPartialRemovals() {
        // given
        set.addAll(Arrays.asList(100, 200, 300));
        assertTrue(set.remove(200), "Pre‑condition: element 200 should be removable");
        // when
        set.clear();
        // then
        assertTrue(set.isEmpty(), "Set should be empty after clear()");
        assertEquals(0, set.size(), "Size should be 0 after clear()");
    }

    @Test
    @DisplayName("clear() does not affect the original collection used for construction")
    void testClearDoesNotAffectSourceCollection() throws Exception {
        // given – a source HashSet with three elements
        Set<Integer> source = new HashSet<>(Arrays.asList(1, 2, 3));
        // create a ConcurrentSet and inject the source set as its backing set via reflection
        ConcurrentSet<Integer> cs = new ConcurrentSet<>();
        Field f = ConcurrentSet.class.getDeclaredField("set");
        f.setAccessible(true);
        // now cs operates directly on 'source'
        f.set(cs, source);
        // sanity check before clear
        assertEquals(3, cs.size(), "Pre‑condition: ConcurrentSet should reflect source size");
        // when
        cs.clear();
        // then – the ConcurrentSet reports empty
        assertTrue(cs.isEmpty(), "ConcurrentSet should be empty after clear()");
        assertEquals(0, cs.size(), "ConcurrentSet size should be 0 after clear()");
        // and the original source collection is untouched
        assertEquals(3, source.size(), "Original source collection must remain unchanged");
        assertTrue(source.containsAll(Arrays.asList(1, 2, 3)), "Original source collection must still contain its elements");
    }

    @Test
    @DisplayName("clear() is thread‑safe – basic concurrency sanity check")
    void testClearThreadSafety() throws Exception {
        final int THREAD_COUNT = 8;
        // total 1000 elements
        final int ELEMENTS_PER_THREAD = 125;
        ExecutorService executor = Executors.newFixedThreadPool(THREAD_COUNT);
        ConcurrentSet<Integer> cs = new ConcurrentSet<>();
        // launch threads that add distinct elements
        List<Callable<Void>> tasks = new ArrayList<>();
        AtomicInteger counter = new AtomicInteger(0);
        for (int i = 0; i < THREAD_COUNT; i++) {
            tasks.add(() -> {
                for (int j = 0; j < ELEMENTS_PER_THREAD; j++) {
                    cs.add(counter.getAndIncrement());
                }
                return null;
            });
        }
        // start adding
        List<Future<Void>> futures = executor.invokeAll(tasks);
        // while adds are in progress, invoke clear from the main thread
        cs.clear();
        // wait for all add tasks to finish
        for (Future<Void> f : futures) {
            // re‑throw any exception
            f.get();
        }
        executor.shutdownNow();
        // The set must be empty after the explicit clear, regardless of concurrent adds
        assertTrue(cs.isEmpty(), "Set should be empty after concurrent adds and clear()");
        assertEquals(0, cs.size(), "Size should be 0 after clear()");
    }

    @Test
    @DisplayName("clear() after adding a null element")
    void testClearAfterAddingNullElement() {
        // given – add a null (ConcurrentSet supports null via a sentinel)
        assertTrue(set.add(null), "Adding null should succeed");
        // when
        set.clear();
        // then
        assertTrue(set.isEmpty(), "Set should be empty after clear()");
        assertEquals(0, set.size(), "Size should be 0 after clear()");
    }

    @Test
    @DisplayName("clear() on a set backed by an unmodifiable collection throws UnsupportedOperationException")
    void testClearOnUnmodifiableBackingSet() throws Exception {
        // given – an unmodifiable backing set
        Set<Integer> unmodifiable = Collections.unmodifiableSet(new HashSet<>(Arrays.asList(9, 10)));
        ConcurrentSet<Integer> cs = new ConcurrentSet<>();
        Field f = ConcurrentSet.class.getDeclaredField("set");
        f.setAccessible(true);
        f.set(cs, unmodifiable);
        // when / then – clear should propagate the UnsupportedOperationException
        Executable clearCall = cs::clear;
        assertThrows(UnsupportedOperationException.class, clearCall, "clear() should throw UnsupportedOperationException when backing set is unmodifiable");
    }
}
