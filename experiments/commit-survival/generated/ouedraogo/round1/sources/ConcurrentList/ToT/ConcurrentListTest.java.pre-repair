package com.cedarsoftware.util;

import org.junit.Test;
import org.junit.Before;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Comprehensive JUnit‑4 test suite for {@link ConcurrentList}.
 *
 * The tests are grouped by the method they verify.  Each public method of
 * {@code ConcurrentList} is exercised with typical usage, edge cases and
 * error scenarios (including the unsupported operations).  A small
 * concurrency test demonstrates that concurrent writers do not corrupt the
 * underlying data.
 */
public class ConcurrentListTest {

    private ConcurrentList<String> emptyList;
    private List<String> backingList;
    private ConcurrentList<String> wrappedList;

    @Before
    public void setUp() {
        emptyList = new ConcurrentList<>();
        backingList = new ArrayList<>(Arrays.asList("a", "b", "c"));
        wrappedList = new ConcurrentList<>(backingList);
    }

    /* ------------------------------------------------------------
     *  Constructors
     * ------------------------------------------------------------ */
    @Test
    public void testNoArgConstructorCreatesEmptyList() {
        assertTrue(emptyList.isEmpty());
        assertEquals(0, emptyList.size());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testWrappingConstructorRejectsNull() {
        new ConcurrentList<String>(null);
    }

    @Test
    public void testWrappingConstructorSharesBackingList() {
        // modify the original list and see the change reflected
        backingList.add("d");
        assertEquals(4, wrappedList.size());
        assertEquals("d", wrappedList.get(3));

        // modify via the ConcurrentList and see the change in the original list
        wrappedList.remove("a");
        assertFalse(backingList.contains("a"));
        assertEquals(3, backingList.size());
    }

    /* ------------------------------------------------------------
     *  Immutable read‑only APIs
     * ------------------------------------------------------------ */
    @Test
    public void testEqualsAndHashCode() {
        List<String> other = new ArrayList<>(Arrays.asList("a", "b", "c"));
        assertTrue(wrappedList.equals(other));
        assertEquals(other.hashCode(), wrappedList.hashCode());

        // different content -> not equal
        other.add("x");
        assertFalse(wrappedList.equals(other));
    }

    @Test
    public void testToStringRepresentation() {
        assertEquals("[a, b, c]", wrappedList.toString());
    }

    @Test
    public void testSizeAndIsEmpty() {
        assertEquals(3, wrappedList.size());
        assertFalse(wrappedList.isEmpty());

        emptyList.add("x");
        assertEquals(1, emptyList.size());
        assertFalse(emptyList.isEmpty());

        emptyList.clear();
        assertTrue(emptyList.isEmpty());
        assertEquals(0, emptyList.size());
    }

    @Test
    public void testContainsAndContainsAll() {
        assertTrue(wrappedList.contains("b"));
        assertFalse(wrappedList.contains("z"));

        Collection<String> subset = Arrays.asList("a", "c");
        assertTrue(wrappedList.containsAll(subset));

        Collection<String> superset = Arrays.asList("a", "b", "c", "z");
        assertFalse(wrappedList.containsAll(superset));
    }

    @Test
    public void testGetIndexOfLastIndexOf() {
        wrappedList.add("b"); // duplicate element
        assertEquals(1, wrappedList.indexOf("b"));
        assertEquals(4, wrappedList.lastIndexOf("b"));
        assertEquals(-1, wrappedList.indexOf("z"));
    }

    @Test
    public void testIteratorProvidesSnapshot() {
        Iterator<String> it = wrappedList.iterator();
        // modify underlying list after iterator creation
        wrappedList.add("z");
        List<String> snapshot = new ArrayList<>();
        while (it.hasNext()) {
            snapshot.add(it.next());
        }
        assertEquals(Arrays.asList("a", "b", "c"), snapshot);
        // iterator must not see the newly added element
        assertEquals(4, wrappedList.size());
    }

    @Test
    public void testToArrayAndTypedArray() {
        Object[] arr = wrappedList.toArray();
        assertArrayEquals(new Object[]{"a", "b", "c"}, arr);

        String[] typed = wrappedList.toArray(new String[0]);
        assertArrayEquals(new String[]{"a", "b", "c"}, typed);

        // larger pre‑sized array – excess slots should be null per List contract
        String[] larger = new String[5];
        larger[3] = "junk";
        larger[4] = "junk";
        String[] result = wrappedList.toArray(larger);
        assertSame(larger, result);
        assertArrayEquals(new String[]{"a", "b", "c", null, "junk"}, result);
    }

    /* ------------------------------------------------------------
     *  Mutable APIs
     * ------------------------------------------------------------ */
    @Test
    public void testAddAndAddAll() {
        assertTrue(emptyList.add("x"));
        assertEquals(1, emptyList.size());
        assertEquals("x", emptyList.get(0));

        Collection<String> more = Arrays.asList("y", "z");
        assertTrue(emptyList.addAll(more));
        assertEquals(3, emptyList.size());
        assertThat(emptyList, contains("x", "y", "z"));
    }

    @Test
    public void testAddAllAtIndex() {
        List<String> list = new ConcurrentList<>(new ArrayList<>(Arrays.asList("1", "2", "5")));
        Collection<String> toAdd = Arrays.asList("3", "4");
        assertTrue(list.addAll(2, toAdd));
        assertThat(list, contains("1", "2", "3", "4", "5"));
    }

    @Test
    public void testAddAtIndex() {
        wrappedList.add(1, "x");
        assertThat(wrappedList, contains("a", "x", "b", "c"));
    }

    @Test
    public void testSet() {
        String old = wrappedList.set(0, "z");
        assertEquals("a", old);
        assertEquals("z", wrappedList.get(0));
    }

    @Test
    public void testRemoveByIndexAndObject() {
        String removed = wrappedList.remove(1);
        assertEquals("b", removed);
        assertEquals(2, wrappedList.size());
        assertFalse(wrappedList.contains("b"));

        assertTrue(wrappedList.remove("c"));
        assertEquals(1, wrappedList.size());
        assertFalse(wrappedList.contains("c"));
    }

    @Test
    public void testRemoveAllAndRetainAll() {
        wrappedList.addAll(Arrays.asList("x", "y"));
        assertTrue(wrappedList.removeAll(Arrays.asList("a", "x")));
        assertThat(wrappedList, contains("b", "c", "y"));

        assertTrue(wrappedList.retainAll(Arrays.asList("b", "z")));
        assertThat(wrappedList, contains("b"));
    }

    @Test
    public void testClear() {
        wrappedList.clear();
        assertTrue(wrappedList.isEmpty());
        assertEquals(0, wrappedList.size());
    }

    @Test
    public void testListIteratorProvidesSnapshot() {
        ListIterator<String> it = wrappedList.listIterator();
        // modify underlying list after iterator creation
        wrappedList.add("z");
        List<String> snapshot = new ArrayList<>();
        while (it.hasNext()) {
            snapshot.add(it.next());
        }
        assertThat(snapshot, contains("a", "b", "c"));
        // iterator must not see the added element
        assertEquals(4, wrappedList.size());
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testListIteratorWithIndexUnsupported() {
        wrappedList.listIterator(0);
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testSubListUnsupported() {
        wrappedList.subList(0, 1);
    }

    /* ------------------------------------------------------------
     *  Concurrency sanity check
     * ------------------------------------------------------------ */
    @Test
    public void testConcurrentAdditions() throws Exception {
        final int threadCount = 10;
        final int perThread = 1000;
        final ConcurrentList<Integer> cl = new ConcurrentList<>();

        ExecutorService exec = Executors.newFixedThreadPool(threadCount);
        List<Callable<Void>> tasks = new ArrayList<>();
        for (int i = 0; i < threadCount; i++) {
            final int base = i * perThread;
            tasks.add(() -> {
                for (int j = 0; j < perThread; j++) {
                    cl.add(base + j);
                }
                return null;
            });
        }
        exec.invokeAll(tasks);
        exec.shutdown();
        assertTrue(exec.awaitTermination(5, TimeUnit.SECONDS));

        assertEquals(threadCount * perThread, cl.size());

        // Verify that all expected elements are present exactly once
        Set<Integer> distinct = new HashSet<>(cl);
        assertEquals(threadCount * perThread, distinct.size());
        for (int i = 0; i < threadCount * perThread; i++) {
            assertTrue(distinct.contains(i));
        }
    }
}
