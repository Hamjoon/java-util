package com.cedarsoftware.util;

import org.junit.Test;
import org.junit.Before;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.ListIterator;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ConcurrentListTest {

    private ConcurrentList<String> emptyList;
    private ConcurrentList<Integer> intList;

    @Before
    public void setUp() {
        emptyList = new ConcurrentList<>();
        intList = new ConcurrentList<>(new ArrayList<Integer>());
    }

    // -----------------------------------------------------------------
    // Constructor tests
    // -----------------------------------------------------------------
    @Test
    public void testNoArgConstructorCreatesEmptyList() {
        assertEquals(0, emptyList.size());
        assertTrue(emptyList.isEmpty());
    }

    @Test
    public void testConstructorWithInitialCapacityCreatesEmptyList() {
        ConcurrentList<String> list = new ConcurrentList<>(20);
        assertEquals(0, list.size());
        assertTrue(list.isEmpty());
    }

    @Test
    public void testWrapExistingListReflectsChanges() {
        List<String> backing = new ArrayList<>(Arrays.asList("a", "b"));
        ConcurrentList<String> wrapped = new ConcurrentList<>(backing);

        // modify via wrapped list
        wrapped.add("c");
        assertEquals(3, wrapped.size());
        assertEquals("[a, b, c]", wrapped.toString());

        // modify via original backing list
        backing.remove("b");
        assertEquals(2, wrapped.size());
        assertFalse(wrapped.contains("b"));
    }

    @Test
    public void testWrapNullThrowsException() {
        try {
            new ConcurrentList<>(null);
            fail("Expected IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            assertEquals("List cannot be null", e.getMessage());
        }
    }

    // -----------------------------------------------------------------
    // Immutable API tests
    // -----------------------------------------------------------------
    @Test
    public void testEqualsAndHashCode() {
        List<String> backing = new ArrayList<>(Arrays.asList("x", "y"));
        ConcurrentList<String> list1 = new ConcurrentList<>(backing);
        ConcurrentList<String> list2 = new ConcurrentList<>(new ArrayList<>(backing));

        assertTrue(list1.equals(list2));
        assertEquals(list1.hashCode(), list2.hashCode());

        // modify one side and verify inequality
        list2.add("z");
        assertFalse(list1.equals(list2));
    }

    @Test
    public void testToStringMatchesBackingList() {
        List<Integer> backing = new ArrayList<>(Arrays.asList(1, 2, 3));
        ConcurrentList<Integer> list = new ConcurrentList<>(backing);
        assertEquals("[1, 2, 3]", list.toString());
    }

    @Test
    public void testContainsAndContainsAll() {
        emptyList.addAll(Arrays.asList("alpha", "beta", "gamma"));
        assertTrue(emptyList.contains("beta"));
        assertFalse(emptyList.contains("delta"));

        Collection<String> subset = Arrays.asList("alpha", "gamma");
        Collection<String> superset = Arrays.asList("alpha", "gamma", "delta");
        assertTrue(emptyList.containsAll(subset));
        assertFalse(emptyList.containsAll(superset));
    }

    @Test
    public void testIndexOfAndLastIndexOf() {
        emptyList.addAll(Arrays.asList("dup", "unique", "dup"));
        assertEquals(0, emptyList.indexOf("dup"));
        assertEquals(2, emptyList.lastIndexOf("dup"));
        assertEquals(1, emptyList.indexOf("unique"));
        assertEquals(-1, emptyList.indexOf("missing"));
    }

    @Test
    public void testIteratorIsSnapshot() {
        emptyList.addAll(Arrays.asList("one", "two"));
        Iterator<String> it = emptyList.iterator();

        // modify underlying list after iterator creation
        emptyList.add("three");

        // iterator should not see "three"
        assertTrue(it.hasNext());
        assertEquals("one", it.next());
        assertTrue(it.hasNext());
        assertEquals("two", it.next());
        assertFalse(it.hasNext());
    }

    @Test
    public void testListIteratorIsSnapshot() {
        emptyList.addAll(Arrays.asList("a", "b", "c"));
        ListIterator<String> lit = emptyList.listIterator();

        // modify list after iterator creation
        emptyList.add("d");

        assertTrue(lit.hasNext());
        assertEquals("a", lit.next());
        assertEquals(0, lit.previousIndex());

        assertTrue(lit.hasNext());
        assertEquals("b", lit.next());
        assertEquals(1, lit.previousIndex());

        // go backwards
        assertEquals("b", lit.previous());
        assertEquals(0, lit.nextIndex());

        // iterator still does not see "d"
        while (lit.hasNext()) lit.next();
        assertEquals("c", lit.previous());
    }

    @Test
    public void testToArray() {
        emptyList.addAll(Arrays.asList("x", "y"));
        Object[] arr = emptyList.toArray();
        assertArrayEquals(new Object[]{"x", "y"}, arr);
    }

    @Test
    public void testToArrayTyped() {
        emptyList.addAll(Arrays.asList("p", "q"));
        String[] arr = emptyList.toArray(new String[0]);
        assertArrayEquals(new String[]{"p", "q"}, arr);
    }

    // -----------------------------------------------------------------
    // Mutable API tests
    // -----------------------------------------------------------------
    @Test
    public void testAddAndSize() {
        assertTrue(emptyList.add("first"));
        assertEquals(1, emptyList.size());
        assertTrue(emptyList.add("second"));
        assertEquals(2, emptyList.size());
    }

    @Test
    public void testAddAll() {
        Collection<String> coll = Arrays.asList("a", "b", "c");
        assertTrue(emptyList.addAll(coll));
        assertEquals(3, emptyList.size());
        assertEquals("[a, b, c]", emptyList.toString());
    }

    @Test
    public void testAddAllAtIndex() {
        emptyList.addAll(Arrays.asList("x", "y", "z"));
        List<String> toInsert = Arrays.asList("a", "b");
        assertTrue(emptyList.addAll(1, toInsert));
        assertEquals("[x, a, b, y, z]", emptyList.toString());
    }

    @Test
    public void testAddAtIndex() {
        emptyList.addAll(Arrays.asList("one", "three"));
        emptyList.add(1, "two");
        assertEquals("[one, two, three]", emptyList.toString());
    }

    @Test
    public void testSet() {
        emptyList.addAll(Arrays.asList("old"));
        String previous = emptyList.set(0, "new");
        assertEquals("old", previous);
        assertEquals("[new]", emptyList.toString());
    }

    @Test
    public void testRemoveByIndex() {
        emptyList.addAll(Arrays.asList("a", "b", "c"));
        String removed = emptyList.remove(1);
        assertEquals("b", removed);
        assertEquals("[a, c]", emptyList.toString());
    }

    @Test
    public void testRemoveObject() {
        emptyList.addAll(Arrays.asList("x", "y", "z"));
        assertTrue(emptyList.remove("y"));
        assertFalse(emptyList.contains("y"));
        assertEquals(2, emptyList.size());
    }

    @Test
    public void testRemoveAll() {
        emptyList.addAll(Arrays.asList("a", "b", "c", "d"));
        assertTrue(emptyList.removeAll(Arrays.asList("b", "d", "missing")));
        assertEquals("[a, c]", emptyList.toString());
    }

    @Test
    public void testRetainAll() {
        emptyList.addAll(Arrays.asList("a", "b", "c"));
        assertTrue(emptyList.retainAll(Arrays.asList("b", "c", "d")));
        assertEquals("[b, c]", emptyList.toString());
    }

    @Test
    public void testClear() {
        emptyList.addAll(Arrays.asList("x", "y"));
        emptyList.clear();
        assertTrue(emptyList.isEmpty());
        assertEquals(0, emptyList.size());
    }

    // -----------------------------------------------------------------
    // Unsupported operation tests
    // -----------------------------------------------------------------
    @Test
    public void testListIteratorWithIndexUnsupported() {
        try {
            emptyList.listIterator(0);
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException e) {
            assertThat(e.getMessage(), containsString("listIterator(index)"));
        }
    }

    @Test
    public void testSubListUnsupported() {
        try {
            emptyList.subList(0, 0);
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException e) {
            assertThat(e.getMessage(), containsString("subList"));
        }
    }

    // -----------------------------------------------------------------
    // Concurrency sanity check (simple stress test)
    // -----------------------------------------------------------------
    @Test
    public void testConcurrentAdditions() throws Exception {
        final int threadCount = 10;
        final int perThread = 1000;
        final ConcurrentList<Integer> shared = new ConcurrentList<>(new ArrayList<Integer>());
        final CountDownLatch startLatch = new CountDownLatch(1);
        final CountDownLatch doneLatch = new CountDownLatch(threadCount);
        final AtomicInteger failures = new AtomicInteger(0);

        for (int i = 0; i < threadCount; i++) {
            final int threadId = i;
            new Thread(() -> {
                try {
                    startLatch.await();
                    for (int j = 0; j < perThread; j++) {
                        shared.add(threadId * perThread + j);
                    }
                } catch (Exception e) {
                    failures.incrementAndGet();
                } finally {
                    doneLatch.countDown();
                }
            }).start();
        }

        // start all threads
        startLatch.countDown();
        // wait for completion
        doneLatch.await();

        assertEquals(0, failures.get());
        assertEquals(threadCount * perThread, shared.size());

        // Verify that all expected integers are present (order not guaranteed)
        boolean[] present = new boolean[threadCount * perThread];
        for (Integer val : shared) {
            present[val] = true;
        }
        for (int i = 0; i < present.length; i++) {
            assertTrue("Missing value: " + i, present[i]);
        }
    }
}
