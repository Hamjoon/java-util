import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.AbstractList;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
// import java.util.Consumer;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ConcurrentList_iterator_Test {

//     private ConcurrentList<Integer> list;

    /**
     * A faulty implementation that throws an exception from iterator()
     * to test exception propagation.
     */
//     class FaultyConcurrentList<E> extends ConcurrentList<E> {

//         @Override
//         public Iterator<E> iterator() {
//             throw new RuntimeException("read lock failure");
//         }
    }

    // Simulate failure inside readOperation
    @BeforeEach
    void setupBeforeEach() {
        // Use the no‑arg constructor – it creates an internal ArrayList that is thread‑safe.
//         list = new ConcurrentList<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the list is cleared after each test to avoid cross‑test contamination.
        list.clear();
    }

    @Test
    void iteratorOnEmptyListReturnsNoElements() {
        assertTrue(list.isEmpty(), "Precondition: list should be empty");
        Iterator<Integer> it = list.iterator();
        assertFalse(it.hasNext(), "Iterator should report no next element for an empty list");
        assertThrows(NoSuchElementException.class, it::next, "Calling next() on an empty iterator must throw NoSuchElementException");
    }

    @Test
    void iteratorProvidesSnapshotOfCurrentState() {
        list.addAll(Arrays.asList(1, 2, 3));
        assertEquals(3, list.size());
        Iterator<Integer> snapshotIt = list.iterator();
        // modify the underlying list after the iterator was created
        list.add(4);
        list.remove(Integer.valueOf(1));
        List<Integer> iterated = new ArrayList<>();
        while (snapshotIt.hasNext()) {
            iterated.add(snapshotIt.next());
        }
        assertEquals(Arrays.asList(1, 2, 3), iterated, "Iterator should reflect the state of the list at the time it was created");
        assertEquals(Arrays.asList(2, 3, 4), list, "List should reflect modifications made after iterator creation");
    }

    @Test
    void iteratorRemoveDoesNotAffectUnderlyingList() {
        list.addAll(Arrays.asList(10, 20));
        assertEquals(2, list.size());
        Iterator<Integer> it = list.iterator();
        assertTrue(it.hasNext());
        Integer first = it.next();
        it.remove();
        assertEquals(2, list.size(), "Underlying list size must stay unchanged after iterator.remove()");
        assertTrue(list.contains(first), "Underlying list must still contain the element removed from the iterator");
    }

    @Test
    void iteratorIteratesAllElementsInOrder() {
        List<Integer> expected = Arrays.asList(5, 1, 3, 7, 9);
        list.addAll(expected);
        assertEquals(expected.size(), list.size());
        Iterator<Integer> it = list.iterator();
        List<Integer> actual = new ArrayList<>();
        while (it.hasNext()) {
            actual.add(it.next());
        }
        assertEquals(expected, actual, "Iterator should traverse elements in the list's order");
    }

    @Test
    void iteratorSizeEqualsListSizeAtCreation() {
        list.addAll(Arrays.asList(1, 2, 3, 4, 5));
        Iterator<Integer> it = list.iterator();
        int count = 0;
        while (it.hasNext()) {
            it.next();
            count++;
        }
        assertEquals(5, count, "Iterator should yield exactly as many elements as the list size at call time");
    }

    @Test
    void iteratorUnchangedAfterRemovalAfterCreation() {
        list.addAll(Arrays.asList(24, 48));
        Iterator<Integer> it = list.iterator();
        // Remove second element from the underlying list
        list.remove(Integer.valueOf(48));
        List<Integer> snapshot = new ArrayList<>();
        while (it.hasNext()) {
            snapshot.add(it.next());
        }
        assertEquals(Arrays.asList(24, 48), snapshot, "Iterator must still contain the element that was removed after its creation");
    }

    @Test
    void iteratorRemoveThrowsIllegalStateIfCalledBeforeNext() {
        list.addAll(Arrays.asList(1, 2));
        Iterator<Integer> it = list.iterator();
        assertThrows(IllegalStateException.class, it::remove, "Calling remove() before next() must throw IllegalStateException");
    }

    @Test
    void iteratorRemoveThrowsIllegalStateIfCalledTwiceConsecutively() {
        list.addAll(Arrays.asList(1, 2));
        Iterator<Integer> it = list.iterator();
        it.next();
        // first removal is ok
        it.remove();
        assertThrows(IllegalStateException.class, it::remove, "Calling remove() twice without an intervening next() must throw IllegalStateException");
    }

    @Test
    void iteratorExhaustionThrowsNoSuchElementException() {
        list.addAll(Arrays.asList(100, 200));
        Iterator<Integer> it = list.iterator();
        assertTrue(it.hasNext());
        it.next();
        assertTrue(it.hasNext());
        it.next();
        assertFalse(it.hasNext());
        assertThrows(NoSuchElementException.class, it::next, "Calling next() after iterator is exhausted must throw NoSuchElementException");
    }

    @Test
    void iteratorAfterClearStillIteratesSnapshot() {
        list.addAll(Arrays.asList(1, 2, 3));
        Iterator<Integer> it = list.iterator();
        list.clear();
        assertTrue(list.isEmpty(), "Underlying list should be empty after clear()");
        List<Integer> snapshot = new ArrayList<>();
        while (it.hasNext()) {
            snapshot.add(it.next());
        }
        assertEquals(Arrays.asList(1, 2, 3), snapshot, "Iterator must continue to return elements that existed at creation time");
    }

//     @Test
//     void iteratorReflectsMutationsOfContainedObjects() {
//         StringBuilder sb1 = new StringBuilder("a");
//         StringBuilder sb2 = new StringBuilder("b");
//         ConcurrentList<StringBuilder> mutableList = new ConcurrentList<>();
//         mutableList.addAll(Arrays.asList(sb1, sb2));
//         Iterator<StringBuilder> it = mutableList.iterator();
//         // mutate objects via original references
//         sb1.append("-changed");
//         sb2.append("-changed");
//         List<String> observed = new ArrayList<>();
//         while (it.hasNext()) {
//             observed.add(it.next().toString());
//         }
//         assertEquals(Arrays.asList("a-changed", "b-changed"), observed, "Iterator must reflect mutations made to the objects referenced in the list");
//     }

    @Test
    void multipleIteratorsIndependence() {
        list.addAll(Arrays.asList(10, 20));
        Iterator<Integer> it1 = list.iterator();
        // modify underlying list before creating second iterator
        list.add(30);
        Iterator<Integer> it2 = list.iterator();
        List<Integer> first = new ArrayList<>();
        while (it1.hasNext()) {
            first.add(it1.next());
        }
        List<Integer> second = new ArrayList<>();
        while (it2.hasNext()) {
            second.add(it2.next());
        }
        assertEquals(Arrays.asList(10, 20), first, "First iterator must not see modifications that occurred after its creation");
        assertEquals(Arrays.asList(10, 20, 30), second, "Second iterator must see the list state at its own creation time");
    }

//     @Test
//     void iteratorForEachRemainingProcessesRemainingElementsInOrder() {
//         list.addAll(Arrays.asList(10, 20, 30, 40));
//         Iterator<Integer> it = list.iterator();
//         assertEquals(10, it.next());
//         List<Integer> collected = new ArrayList<>();
//         Consumer<Integer> action = collected::add;
//         it.forEachRemaining(action);
//         assertEquals(Arrays.asList(20, 30, 40), collected, "forEachRemaining must process remaining elements in order");
//     }

    @Test
    void iteratorForEachRemainingNullActionThrowsNPE() {
        list.addAll(Arrays.asList(1, 2));
        Iterator<Integer> it = list.iterator();
        assertThrows(NullPointerException.class, () -> it.forEachRemaining(null), "Calling forEachRemaining(null) must throw NullPointerException");
    }

    @Test
    void iteratorWithNullElementsPreservesNullPositions() {
        list.addAll(Arrays.asList(null, 42, null));
        Iterator<Integer> it = list.iterator();
        List<Integer> observed = new ArrayList<>();
        while (it.hasNext()) {
            observed.add(it.next());
        }
        assertEquals(Arrays.asList(null, 42, null), observed, "Iterator must return null entries in the correct positions");
    }

//     @Test
//     void iteratorConcurrentSnapshotSemantics() throws Exception {
//         ConcurrentList<String> shared = new ConcurrentList<>();
//         shared.addAll(Arrays.asList("t1", "t2"));
//         Iterator<String> snapshotIt = shared.iterator();
//         Thread modifier = new Thread(() -> {
//             shared.add("t3");
//             shared.remove("t1");
//         });
//         modifier.start();
//         modifier.join();
//         List<String> snapshotValues = new ArrayList<>();
//         while (snapshotIt.hasNext()) {
//             snapshotValues.add(snapshotIt.next());
//         }
//         assertEquals(Arrays.asList("t1", "t2"), snapshotValues, "Iterator created before concurrent modifications must see the original snapshot");
//     }

//     @Test
//     void supplierExceptionPropagation() throws Exception {
//         List<Integer> explodingList = new AbstractList<Integer>() {
// 
//             @Override
//             public Integer get(int index) {
//                 return null;
//             }
// 
//             @Override
//             public int size() {
//                 return 1;
//             }
// 
//             @Override
//             public Iterator<Integer> iterator() {
//                 throw new RuntimeException("boom from supplier");
//             }
//         };
//         ConcurrentList<Integer> custom = new ConcurrentList<>();
//         Field f = ConcurrentList.class.getDeclaredField("list");
//         f.setAccessible(true);
//         f.set(custom, explodingList);
//         RuntimeException ex = assertThrows(RuntimeException.class, custom::iterator, "Exception from supplier must propagate unchanged");
//         assertEquals("boom from supplier", ex.getMessage());
//     }

    @Test
    void iteratorPropagatesExceptionFromReadOperation() {
        FaultyConcurrentList<Integer> faulty = new FaultyConcurrentList<>();
        RuntimeException ex = assertThrows(RuntimeException.class, faulty::iterator);
        assertEquals("read lock failure", ex.getMessage(), "Iterator should propagate exceptions arising from readOperation");
    }
}