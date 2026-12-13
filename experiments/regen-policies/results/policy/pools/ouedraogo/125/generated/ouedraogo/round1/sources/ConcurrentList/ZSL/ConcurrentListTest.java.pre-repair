package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.*;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicInteger;

public class ConcurrentListTest {

    // -------------------------------------------------------------------------
    // Constructor tests
    // -------------------------------------------------------------------------

    @Test
    public void testNoArgConstructorCreatesEmptyList() {
        ConcurrentList<String> list = new ConcurrentList<>();
        assertTrue(list.isEmpty());
        assertEquals(0, list.size());
    }

    @Test
    public void testConstructorWithInitialCapacityCreatesEmptyList() {
        ConcurrentList<Integer> list = new ConcurrentList<>(10);
        assertTrue(list.isEmpty());
        assertEquals(0, list.size());
    }

    @Test
    public void testWrapExistingListReflectsChanges() {
        List<String> backing = new ArrayList<>();
        backing.add("alpha");
        backing.add("beta");
        ConcurrentList<String> list = new ConcurrentList<>(backing);

        // changes via wrapper
        list.add("gamma");
        assertEquals(3, list.size());
        assertEquals("gamma", backing.get(2));

        // changes via backing list
        backing.add("delta");
        assertEquals(4, list.size());
        assertEquals("delta", list.get(3));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testWrapNullListThrows() {
        new ConcurrentList<>(null);
    }

    // -------------------------------------------------------------------------
    // Basic mutation and access tests
    // -------------------------------------------------------------------------

    @Test
    public void testAddAndGet() {
        ConcurrentList<String> list = new ConcurrentList<>();
        assertTrue(list.add("one"));
        assertTrue(list.add("two"));
        assertEquals("one", list.get(0));
        assertEquals("two", list.get(1));
    }

    @Test
    public void testAddAtIndex() {
        ConcurrentList<String> list = new ConcurrentList<>();
        list.add("a");
        list.add("c");
        list.add(1, "b"); // insert in middle
        assertEquals(3, list.size());
        assertEquals("a", list.get(0));
        assertEquals("b", list.get(1));
        assertEquals("c", list.get(2));
    }

    @Test
    public void testSet() {
        ConcurrentList<String> list = new ConcurrentList<>();
        list.add("old");
        String previous = list.set(0, "new");
        assertEquals("old", previous);
        assertEquals("new", list.get(0));
    }

    @Test
    public void testRemoveByIndex() {
        ConcurrentList<String> list = new ConcurrentList<>();
        list.add("first");
        list.add("second");
        String removed = list.remove(0);
        assertEquals("first", removed);
        assertEquals(1, list.size());
        assertEquals("second", list.get(0));
    }

    @Test
    public void testRemoveObject() {
        ConcurrentList<String> list = new ConcurrentList<>();
        list.add("x");
        list.add("y");
        assertTrue(list.remove("x"));
        assertFalse(list.contains("x"));
        assertEquals(1, list.size());
        assertFalse(list.remove("non‑existent"));
    }

    @Test
    public void testAddAll() {
        ConcurrentList<String> list = new ConcurrentList<>();
        List<String> toAdd = Arrays.asList("a", "b", "c");
        assertTrue(list.addAll(toAdd));
        assertEquals(3, list.size());
        assertEquals("a", list.get(0));
    }

    @Test
    public void testAddAllAtIndex() {
        ConcurrentList<String> list = new ConcurrentList<>();
        list.addAll(Arrays.asList("a", "d"));
        List<String> middle = Arrays.asList("b", "c");
        assertTrue(list.addAll(1, middle));
        assertEquals(Arrays.asList("a", "b", "c", "d"), list);
    }

    @Test
    public void testRemoveAll() {
        ConcurrentList<String> list = new ConcurrentList<>();
        list.addAll(Arrays.asList("a", "b", "c", "d"));
        assertTrue(list.removeAll(Arrays.asList("b", "d", "x")));
        assertEquals(Arrays.asList("a", "c"), list);
    }

    @Test
    public void testRetainAll() {
        ConcurrentList<String> list = new ConcurrentList<>();
        list.addAll(Arrays.asList("a", "b", "c"));
        assertTrue(list.retainAll(Arrays.asList("b", "c", "d")));
        assertEquals(Arrays.asList("b", "c"), list);
    }

    @Test
    public void testClear() {
        ConcurrentList<Integer> list = new ConcurrentList<>();
        list.addAll(Arrays.asList(1, 2, 3));
        list.clear();
        assertTrue(list.isEmpty());
        assertEquals(0, list.size());
    }

    // -------------------------------------------------------------------------
    // Query methods
    // -------------------------------------------------------------------------

    @Test
    public void testContainsAndContainsAll() {
        ConcurrentList<String> list = new ConcurrentList<>();
        list.addAll(Arrays.asList("apple", "banana", "cherry"));
        assertTrue(list.contains("banana"));
        assertFalse(list.contains("date"));

        // containsAll uses a HashSet copy internally, order irrelevant
        Collection<String> subset = Arrays.asList("cherry", "apple");
        assertTrue(list.containsAll(subset));

        Collection<String> notSubset = Arrays.asList("apple", "date");
        assertFalse(list.containsAll(notSubset));
    }

    @Test
    public void testIndexOfAndLastIndexOf() {
        ConcurrentList<String> list = new ConcurrentList<>();
        list.addAll(Arrays.asList("x", "y", "x", "z"));
        assertEquals(0, list.indexOf("x"));
        assertEquals(2, list.lastIndexOf("x"));
        assertEquals(-1, list.indexOf("unknown"));
    }

    @Test
    public void testToArrayAndToArrayTyped() {
        ConcurrentList<Integer> list = new ConcurrentList<>();
        list.addAll(Arrays.asList(1, 2, 3));
        Object[] objArray = list.toArray();
        assertArrayEquals(new Object[]{1, 2, 3}, objArray);

        Integer[] intArray = list.toArray(new Integer[0]);
        assertArrayEquals(new Integer[]{1, 2, 3}, intArray);
    }

    @Test
    public void testEqualsHashCodeAndToString() {
        List<String> backing = new ArrayList<>(Arrays.asList("a", "b"));
        ConcurrentList<String> list = new ConcurrentList<>(backing);
        List<String> same = Arrays.asList("a", "b");
        assertTrue(list.equals(same));
        assertEquals(same.hashCode(), list.hashCode());
        assertEquals(same.toString(), list.toString());
    }

    // -------------------------------------------------------------------------
    // Iterator behavior (snapshot semantics)
    // -------------------------------------------------------------------------

    @Test
    public void testIteratorSnapshotIsImmutable() {
        ConcurrentList<String> list = new ConcurrentList<>();
        list.addAll(Arrays.asList("one", "two"));
        Iterator<String> it = list.iterator();

        // Mutate underlying list after iterator creation
        list.add("three");

        List<String> iterated = new ArrayList<>();
        while (it.hasNext()) {
            iterated.add(it.next());
        }
        assertEquals(Arrays.asList("one", "two"), iterated);
        // The new element is not visible to the iterator
        assertEquals(3, list.size());
    }

    @Test
    public void testListIteratorSnapshotIsImmutable() {
        ConcurrentList<Integer> list = new ConcurrentList<>();
        list.addAll(Arrays.asList(10, 20));
        ListIterator<Integer> lit = list.listIterator();

        // Change underlying list
        list.add(30);

        List<Integer> forward = new ArrayList<>();
        while (lit.hasNext()) {
            forward.add(lit.next());
        }
        assertEquals(Arrays.asList(10, 20), forward);
        // ListIterator should not see the element added after its creation
        assertEquals(3, list.size());
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testListIteratorWithIndexUnsupported() {
        ConcurrentList<String> list = new ConcurrentList<>();
        list.listIterator(0);
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testSubListUnsupported() {
        ConcurrentList<String> list = new ConcurrentList<>();
        list.subList(0, 0);
    }

    // -------------------------------------------------------------------------
    // Null handling (ArrayList permits null)
    // -------------------------------------------------------------------------

    @Test
    public void testNullElementsSupported() {
        ConcurrentList<String> list = new ConcurrentList<>();
        assertTrue(list.add(null));
        assertTrue(list.contains(null));
        assertNull(list.get(0));
        assertTrue(list.remove(null));
        assertFalse(list.contains(null));
    }

    // -------------------------------------------------------------------------
    // Simple concurrency test
    // -------------------------------------------------------------------------

    @Test
    public void testConcurrentAdditions() throws Exception {
        final ConcurrentList<Integer> list = new ConcurrentList<>();
        final int threadCount = 10;
        final int perThread = 1000;
        final CountDownLatch startLatch = new CountDownLatch(1);
        final CountDownLatch doneLatch = new CountDownLatch(threadCount);
        final AtomicInteger failures = new AtomicInteger(0);

        for (int t = 0; t < threadCount; t++) {
            final int threadId = t;
            new Thread(() -> {
                try {
                    startLatch.await();
                    for (int i = 0; i < perThread; i++) {
                        int value = threadId * perThread + i;
                        if (!list.add(value)) {
                            failures.incrementAndGet();
                        }
                    }
                } catch (InterruptedException ignored) {
                } finally {
                    doneLatch.countDown();
                }
            }).start();
        }

        // Release all threads simultaneously
        startLatch.countDown();
        // Wait for completion
        doneLatch.await();

        assertEquals(0, failures.get());
        assertEquals(threadCount * perThread, list.size());

        // Verify that all expected values are present (order not guaranteed)
        Set<Integer> expected = new HashSet<>();
        for (int i = 0; i < threadCount * perThread; i++) {
            expected.add(i);
        }
        Set<Integer> actual = new HashSet<>(list);
        assertEquals(expected, actual);
    }

    // -------------------------------------------------------------------------
    // Helper to allow treating ConcurrentList as a regular List for assertions
    // -------------------------------------------------------------------------

    private static <E> boolean listEquals(ConcurrentList<E> cl, List<E> other) {
        return cl.size() == other.size() && cl.iterator().hasNext() && cl.iterator().next().equals(other.get(0));
    }
}
