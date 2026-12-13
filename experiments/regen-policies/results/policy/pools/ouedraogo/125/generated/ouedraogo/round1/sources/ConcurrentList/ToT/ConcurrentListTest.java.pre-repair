package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.ListIterator;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Comprehensive JUnit‑4 test suite for {@link ConcurrentList}.
 *
 * <p>Each public method of {@code ConcurrentList} is exercised with
 * typical use cases, edge cases, and expected error conditions.
 * The suite also includes basic concurrency checks to ensure that
 * the read/write lock is functional.</p>
 */
public class ConcurrentListTest {

    /* --------------------------------------------------------------------- */
    /* Constructor Tests                                                     */
    /* --------------------------------------------------------------------- */

    @Test
    public void testNoArgConstructorCreatesEmptyList() {
        ConcurrentList<String> list = new ConcurrentList<>();
        assertTrue(list.isEmpty());
        assertEquals(0, list.size());
    }

    @Test
    public void testSizeConstructorCreatesEmptyListWithCapacity() {
        // Capacity is not directly observable; we just verify the list is empty.
        ConcurrentList<Integer> list = new ConcurrentList<>(10);
        assertTrue(list.isEmpty());
        assertEquals(0, list.size());
    }

    @Test
    public void testWrappingConstructorUsesProvidedList() {
        List<String> backing = new ArrayList<>();
        backing.add("alpha");
        ConcurrentList<String> list = new ConcurrentList<>(backing);
        assertEquals(1, list.size());
        assertEquals("alpha", list.get(0));
        // Mutating the backing list should be reflected in the ConcurrentList
        backing.add("beta");
        assertEquals(2, list.size());
        assertEquals("beta", list.get(1));
    }

    @Test
    public void testWrappingConstructorRejectsNull() {
        try {
            new ConcurrentList<>(null);
            fail("Expected IllegalArgumentException for null backing list");
        } catch (IllegalArgumentException e) {
            assertEquals("List cannot be null", e.getMessage());
        }
    }

    /* --------------------------------------------------------------------- */
    /* Immutable API Tests                                                   */
    /* --------------------------------------------------------------------- */

    @Test
    public void testEqualsAndHashCode() {
        List<String> base = new ArrayList<>(Arrays.asList("a", "b", "c"));
        ConcurrentList<String> clist = new ConcurrentList<>(base);
        assertTrue(clist.equals(base));
        assertTrue(base.equals(clist));
        assertEquals(base.hashCode(), clist.hashCode());

        // Different content => not equal
        ConcurrentList<String> other = new ConcurrentList<>();
        other.add("x");
        assertFalse(clist.equals(other));
    }

    @Test
    public void testToString() {
        ConcurrentList<Integer> list = new ConcurrentList<>();
        list.add(1);
        list.add(2);
        assertEquals("[1, 2]", list.toString());
    }

    @Test
    public void testSizeAndIsEmpty() {
        ConcurrentList<String> list = new ConcurrentList<>();
        assertTrue(list.isEmpty());
        assertEquals(0, list.size());

        list.add("item");
        assertFalse(list.isEmpty());
        assertEquals(1, list.size());
    }

    @Test
    public void testContainsAndContainsAll() {
        ConcurrentList<String> list = new ConcurrentList<>();
        list.addAll(Arrays.asList("one", "two", "three"));

        assertTrue(list.contains("two"));
        assertFalse(list.contains("four"));

        Collection<String> subset = Arrays.asList("one", "three");
        Collection<String> superset = Arrays.asList("one", "two", "three", "four");
        assertTrue(list.containsAll(subset));
        assertFalse(list.containsAll(superset));
    }

    @Test
    public void testGetIndexOfLastIndexOf() {
        ConcurrentList<String> list = new ConcurrentList<>();
        list.addAll(Arrays.asList("a", "b", "a", "c"));

        assertEquals(0, list.indexOf("a"));
        assertEquals(2, list.lastIndexOf("a"));
        assertEquals(-1, list.indexOf("z"));
    }

    @Test
    public void testIteratorSnapshotBehaviour() {
        ConcurrentList<Integer> list = new ConcurrentList<>();
        list.addAll(Arrays.asList(1, 2, 3));

        Iterator<Integer> it = list.iterator(); // snapshot at this moment
        list.add(4); // modify after iterator creation

        // Iterator should not see the new element
        assertTrue(it.hasNext());
        assertEquals(Integer.valueOf(1), it.next());
        assertEquals(Integer.valueOf(2), it.next());
        assertEquals(Integer.valueOf(3), it.next());
        assertFalse(it.hasNext());
    }

    @Test
    public void testListIteratorSnapshotBehaviour() {
        ConcurrentList<String> list = new ConcurrentList<>();
        list.addAll(Arrays.asList("x", "y"));

        ListIterator<String> lit = list.listIterator();
        list.clear(); // modify after iterator creation

        assertTrue(lit.hasNext());
        assertEquals("x", lit.next());
        assertEquals("y", lit.next());
        assertFalse(lit.hasNext());
    }

    @Test
    public void testToArray() {
        ConcurrentList<String> list = new ConcurrentList<>();
        list.addAll(Arrays.asList("a", "b", "c"));

        Object[] arr = list.toArray();
        assertArrayEquals(new Object[]{"a", "b", "c"}, arr);
    }

    @Test
    public void testToArrayTyped() {
        ConcurrentList<Integer> list = new ConcurrentList<>();
        list.addAll(Arrays.asList(10, 20));

        Integer[] dest = new Integer[2];
        Integer[] result = list.toArray(dest);
        assertSame(dest, result);
        assertArrayEquals(new Integer[]{10, 20}, result);
    }

    /* --------------------------------------------------------------------- */
    /* Mutable API Tests                                                     */
    /* --------------------------------------------------------------------- */

    @Test
    public void testAddAndAddAtIndex() {
        ConcurrentList<String> list = new ConcurrentList<>();
        assertTrue(list.add("first"));
        list.add(0, "zero");
        assertEquals(2, list.size());
        assertEquals("zero", list.get(0));
        assertEquals("first", list.get(1));
    }

    @Test
    public void testAddAllAndAddAllAtIndex() {
        ConcurrentList<Integer> list = new ConcurrentList<>();
        list.addAll(Arrays.asList(1, 2));
        assertEquals(2, list.size());

        List<Integer> extra = Arrays.asList(3, 4);
        assertTrue(list.addAll(extra));
        assertEquals(4, list.size());
        assertEquals(Integer.valueOf(3), list.get(2));

        List<Integer> more = Arrays.asList(0, -1);
        assertTrue(list.addAll(0, more));
        assertEquals(6, list.size());
        assertEquals(Integer.valueOf(0), list.get(0));
        assertEquals(Integer.valueOf(-1), list.get(1));
    }

    @Test
    public void testSet() {
        ConcurrentList<String> list = new ConcurrentList<>();
        list.addAll(Arrays.asList("old", "value"));
        String previous = list.set(1, "new");
        assertEquals("value", previous);
        assertEquals("new", list.get(1));
    }

    @Test
    public void testRemoveByIndexAndObject() {
        ConcurrentList<String> list = new ConcurrentList<>();
        list.addAll(Arrays.asList("a", "b", "c"));

        String removed = list.remove(1);
        assertEquals("b", removed);
        assertEquals(2, list.size());
        assertFalse(list.contains("b"));

        assertTrue(list.remove("c"));
        assertEquals(1, list.size());
        assertFalse(list.contains("c"));
    }

    @Test
    public void testRemoveAllAndRetainAll() {
        ConcurrentList<Integer> list = new ConcurrentList<>();
        list.addAll(Arrays.asList(1, 2, 3, 4, 5));

        assertTrue(list.removeAll(Arrays.asList(2, 4)));
        assertEquals(Arrays.asList(1, 3, 5), list);

        assertTrue(list.retainAll(Arrays.asList(1, 5)));
        assertEquals(Arrays.asList(1, 5), list);
    }

    @Test
    public void testClear() {
        ConcurrentList<String> list = new ConcurrentList<>();
        list.addAll(Arrays.asList("x", "y"));
        list.clear();
        assertTrue(list.isEmpty());
        assertEquals(0, list.size());
    }

    /* --------------------------------------------------------------------- */
    /* Unsupported Operations Tests                                          */
    /* --------------------------------------------------------------------- */

    @Test
    public void testListIteratorWithIndexUnsupported() {
        ConcurrentList<String> list = new ConcurrentList<>();
        try {
            list.listIterator(5);
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException e) {
            assertThat(e.getMessage(), containsString("listIterator(index)"));
        }
    }

    @Test
    public void testSubListUnsupported() {
        ConcurrentList<Integer> list = new ConcurrentList<>();
        try {
            list.subList(0, 1);
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException e) {
            assertThat(e.getMessage(), containsString("subList"));
        }
    }

    /* --------------------------------------------------------------------- */
    /* Concurrency Checks                                                    */
    /* --------------------------------------------------------------------- */

    @Test
    public void testConcurrentAdditionsMaintainSize() throws Exception {
        final ConcurrentList<Integer> list = new ConcurrentList<>();
        final int threadCount = 10;
        final int perThread = 1000;
        final CountDownLatch start = new CountDownLatch(1);
        final CountDownLatch done = new CountDownLatch(threadCount);
        final AtomicInteger failures = new AtomicInteger(0);

        for (int i = 0; i < threadCount; i++) {
            final int threadId = i;
            new Thread(() -> {
                try {
                    start.await(); // wait for the signal to start
                    for (int j = 0; j < perThread; j++) {
                        list.add(threadId * perThread + j);
                    }
                } catch (Exception e) {
                    failures.incrementAndGet();
                } finally {
                    done.countDown();
                }
            }).start();
        }

        start.countDown(); // let all threads run
        done.await(); // wait for all to finish

        assertEquals(0, failures.get());
        assertEquals(threadCount * perThread, list.size());

        // Verify that all expected numbers are present (order not guaranteed)
        for (int i = 0; i < threadCount * perThread; i++) {
            assertTrue("Missing element " + i, list.contains(i));
        }
    }

    @Test
    public void testIteratorIsThreadSafeDuringConcurrentModifications() throws Exception {
        final ConcurrentList<Integer> list = new ConcurrentList<>();
        for (int i = 0; i < 100; i++) {
            list.add(i);
        }

        // Obtain iterator snapshot
        Iterator<Integer> iterator = list.iterator();

        // Concurrently modify the list
        Thread modifier = new Thread(() -> {
            for (int i = 100; i < 200; i++) {
                list.add(i);
            }
            list.remove(Integer.valueOf(0));
        });
        modifier.start();
        modifier.join();

        // Iterator should still reflect the original 0‑99 values
        int count = 0;
        while (iterator.hasNext()) {
            Integer val = iterator.next();
            assertTrue(val >= 0 && val < 100);
            count++;
        }
        assertEquals(100, count);
    }

    /* --------------------------------------------------------------------- */
    /* Additional Edge Cases                                                 */
    /* --------------------------------------------------------------------- */

    @Test
    public void testAllowNullElementsIfBackingListAllowsIt() {
        ConcurrentList<String> list = new ConcurrentList<>();
        assertTrue(list.add(null));
        assertTrue(list.contains(null));
        assertEquals(1, list.size());
        assertNull(list.get(0));

        // remove null
        assertTrue(list.remove(null));
        assertTrue(list.isEmpty());
    }

    @Test
    public void testIndexOutOfBoundsExceptionPropagation() {
        ConcurrentList<String> list = new ConcurrentList<>();
        list.add("only");

        try {
            list.get(5);
            fail("Expected IndexOutOfBoundsException");
        } catch (IndexOutOfBoundsException e) {
            // expected
        }

        try {
            list.add(2, "oops");
            fail("Expected IndexOutOfBoundsException");
        } catch (IndexOutOfBoundsException e) {
            // expected
        }

        try {
            list.set(-1, "neg");
            fail("Expected IndexOutOfBoundsException");
        } catch (IndexOutOfBoundsException e) {
            // expected
        }
    }
}
