package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Comprehensive JUnit‑4 test suite for {@link ConcurrentList}.
 *
 * The suite is organized as follows:
 * <ul>
 *   <li>Constructor validation (including illegal arguments)</li>
 *   <li>Basic read‑only API tests (equals, hashCode, toString, size, isEmpty, contains, …)</li>
 *   <li>Mutable API tests (add, addAll, set, remove, clear, …)</li>
 *   <li>Unsupported operations (listIterator(int), subList)</li>
 *   <li>Edge‑case scenarios (null elements, out‑of‑bounds indices, snapshot iterators, empty collections)</li>
 *   <li>Simple concurrent modifications to prove thread‑safety of basic operations</li>
 * </ul>
 *
 * Only the public API defined in the source file is used – no mocking or external libraries beyond JUnit
 * and the standard JDK.
 */
public class ConcurrentListTest {

    /* ----------------------------------------------------------------------
     *  Constructor tests
     * ---------------------------------------------------------------------- */

    @Test
    public void testNoArgConstructorCreatesEmptyList() {
        ConcurrentList<String> list = new ConcurrentList<>();
        assertTrue(list.isEmpty());
        assertEquals(0, list.size());
    }

    @Test
    public void testCapacityConstructorCreatesEmptyList() {
        ConcurrentList<Integer> list = new ConcurrentList<>(10);
        assertTrue(list.isEmpty());
        assertEquals(0, list.size());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testWrappingConstructorRejectsNull() {
        new ConcurrentList<>(null);
    }

    @Test
    public void testWrappingConstructorUsesProvidedList() {
        List<String> backing = new ArrayList<>();
        backing.add("alpha");
        ConcurrentList<String> clist = new ConcurrentList<>(backing);
        assertEquals(1, clist.size());
        assertEquals("alpha", clist.get(0));
        // Mutate backing list directly and verify view reflects change (wrapper mode)
        backing.add("beta");
        assertEquals(2, clist.size());
        assertEquals("beta", clist.get(1));
    }

    /* ----------------------------------------------------------------------
     *  Immutable / read‑only API tests
     * ---------------------------------------------------------------------- */

    @Test
    public void testEqualsAndHashCode() {
        ConcurrentList<String> a = new ConcurrentList<>();
        ConcurrentList<String> b = new ConcurrentList<>();
        a.add("x");
        b.add("x");
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());

        // Different content
        b.add("y");
        assertNotEquals(a, b);
    }

    @Test
    public void testEqualsWithDifferentObjectTypes() {
        ConcurrentList<String> clist = new ConcurrentList<>();
        clist.add("test");
        assertFalse(clist.equals("test"));
        assertFalse(clist.equals(null));
    }

    @Test
    public void testToStringReflectsContents() {
        ConcurrentList<Integer> list = new ConcurrentList<>();
        list.addAll(Arrays.asList(1, 2, 3));
        assertEquals("[1, 2, 3]", list.toString());
    }

    @Test
    public void testContainsAndContainsAll() {
        ConcurrentList<String> list = new ConcurrentList<>();
        list.addAll(Arrays.asList("a", "b", "c"));
        assertTrue(list.contains("b"));
        assertFalse(list.contains("z"));

        Collection<String> subset = Arrays.asList("a", "c");
        assertTrue(list.containsAll(subset));

        Collection<String> superset = Arrays.asList("a", "b", "c", "d");
        assertFalse(list.containsAll(superset));
    }

    @Test
    public void testIndexOfAndLastIndexOf() {
        ConcurrentList<String> list = new ConcurrentList<>();
        list.addAll(Arrays.asList("x", "y", "x", "z"));
        assertEquals(0, list.indexOf("x"));
        assertEquals(2, list.lastIndexOf("x"));
        assertEquals(-1, list.indexOf("not-present"));
    }

    @Test
    public void testGetValidAndInvalidIndex() {
        ConcurrentList<String> list = new ConcurrentList<>();
        list.addAll(Arrays.asList("first", "second"));
        assertEquals("first", list.get(0));
        assertEquals("second", list.get(1));

        try {
            list.get(2);
            fail("Expected IndexOutOfBoundsException for index 2");
        } catch (IndexOutOfBoundsException expected) {
        }

        try {
            list.get(-1);
            fail("Expected IndexOutOfBoundsException for negative index");
        } catch (IndexOutOfBoundsException expected) {
        }
    }

    @Test
    public void testIteratorSnapshot() {
        ConcurrentList<Integer> list = new ConcurrentList<>();
        list.addAll(Arrays.asList(1, 2, 3));
        Iterator<Integer> it = list.iterator();

        // Modify the list after iterator creation
        list.add(4);
        list.remove(Integer.valueOf(2));

        // Iterator should reflect the snapshot taken at creation time
        List<Integer> iterated = new ArrayList<>();
        it.forEachRemaining(iterated::add);
        assertThat(iterated, contains(1, 2, 3));
        assertEquals(3, list.size()); // after modifications size is still 3 (1,3,4)
    }

    @Test
    public void testListIteratorSnapshot() {
        ConcurrentList<String> list = new ConcurrentList<>();
        list.addAll(Arrays.asList("a", "b"));
        ListIterator<String> li = list.listIterator();

        // Change list after iterator obtained
        list.add("c");

        // Iterator should not see the new element
        assertTrue(li.hasNext());
        assertEquals("a", li.next());
        assertEquals("b", li.next());
        assertFalse(li.hasNext());
    }

    @Test
    public void testToArrayVariants() {
        ConcurrentList<String> list = new ConcurrentList<>();
        list.addAll(Arrays.asList("x", "y"));

        Object[] arr = list.toArray();
        assertArrayEquals(new Object[]{"x", "y"}, arr);

        String[] typed = list.toArray(new String[0]);
        assertArrayEquals(new String[]{"x", "y"}, typed);

        // Provide a larger array – the extra slot should be set to null per List contract
        String[] larger = new String[5];
        larger[3] = "preserve";
        String[] result = list.toArray(larger);
        assertSame(larger, result);
        assertArrayEquals(new String[]{"x", "y", null, "preserve", null}, result);
    }

    /* ----------------------------------------------------------------------
     *  Mutable API tests
     * ---------------------------------------------------------------------- */

    @Test
    public void testAddAndAddAtIndex() {
        ConcurrentList<String> list = new ConcurrentList<>();
        assertTrue(list.add("first"));
        list.add(0, "zero");
        assertEquals(2, list.size());
        assertEquals("zero", list.get(0));
        assertEquals("first", list.get(1));
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testAddAtInvalidIndexThrows() {
        ConcurrentList<Integer> list = new ConcurrentList<>();
        list.add(5, 99); // list is empty, index 5 invalid
    }

    @Test
    public void testAddAllAndAddAllAtIndex() {
        ConcurrentList<Integer> list = new ConcurrentList<>();
        list.addAll(Arrays.asList(1, 2));
        assertEquals(2, list.size());

        List<Integer> extra = Arrays.asList(3, 4);
        assertTrue(list.addAll(extra));
        assertEquals(Arrays.asList(1, 2, 3, 4), toList(list));

        List<Integer> atIndex = Arrays.asList(9, 8);
        assertTrue(list.addAll(2, atIndex));
        assertEquals(Arrays.asList(1, 2, 9, 8, 3, 4), toList(list));
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testAddAllAtInvalidIndexThrows() {
        ConcurrentList<String> list = new ConcurrentList<>();
        list.addAll(1, Arrays.asList("a"));
    }

    @Test
    public void testSetAndRemoveByIndex() {
        ConcurrentList<String> list = new ConcurrentList<>();
        list.addAll(Arrays.asList("a", "b", "c"));
        String old = list.set(1, "beta");
        assertEquals("b", old);
        assertEquals("beta", list.get(1));

        String removed = list.remove(0);
        assertEquals("a", removed);
        assertEquals(2, list.size());
        assertEquals("beta", list.get(0));
    }

    @Test
    public void testRemoveObjectAndRemoveAll() {
        ConcurrentList<Integer> list = new ConcurrentList<>();
        list.addAll(Arrays.asList(1, 2, 3, 2));
        assertTrue(list.remove(Integer.valueOf(2)));
        assertEquals(Arrays.asList(1, 3, 2), toList(list));

        // Remove non‑existent element
        assertFalse(list.remove(Integer.valueOf(99)));

        // removeAll
        assertTrue(list.removeAll(Arrays.asList(1, 2)));
        assertEquals(Collections.singletonList(3), toList(list));
    }

    @Test
    public void testRetainAll() {
        ConcurrentList<String> list = new ConcurrentList<>();
        list.addAll(Arrays.asList("a", "b", "c"));
        assertTrue(list.retainAll(Arrays.asList("b", "c", "d")));
        assertEquals(Arrays.asList("b", "c"), toList(list));

        // Retain with empty collection should clear the list
        assertTrue(list.retainAll(Collections.emptyList()));
        assertTrue(list.isEmpty());
    }

    @Test
    public void testClear() {
        ConcurrentList<String> list = new ConcurrentList<>();
        list.addAll(Arrays.asList("x", "y"));
        list.clear();
        assertTrue(list.isEmpty());
        assertEquals(0, list.size());
    }

    @Test
    public void testAddNullElementIfBackingAllowsIt() {
        ConcurrentList<String> list = new ConcurrentList<>();
        assertTrue(list.add(null));
        assertEquals(1, list.size());
        assertNull(list.get(0));
        assertTrue(list.contains(null));
    }

    /* ----------------------------------------------------------------------
     *  Unsupported operations
     * ---------------------------------------------------------------------- */

    @Test(expected = UnsupportedOperationException.class)
    public void testListIteratorWithIndexUnsupported() {
        new ConcurrentList<>().listIterator(5);
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testSubListUnsupported() {
        new ConcurrentList<>().subList(0, 0);
    }

    /* ----------------------------------------------------------------------
     *  Simple concurrency sanity check
     * ---------------------------------------------------------------------- */

    @Test
    public void testConcurrentAdditionsDoNotCorruptState() throws Exception {
        final ConcurrentList<Integer> list = new ConcurrentList<>();
        final int threadCount = 10;
        final int perThread = 1000;
        ExecutorService exec = Executors.newFixedThreadPool(threadCount);
        List<Future<?>> futures = new ArrayList<>();

        for (int i = 0; i < threadCount; i++) {
            final int base = i * perThread;
            futures.add(exec.submit(() -> {
                for (int j = 0; j < perThread; j++) {
                    list.add(base + j);
                }
            }));
        }

        // Wait for all tasks
        for (Future<?> f : futures) {
            f.get(5, TimeUnit.SECONDS);
        }
        exec.shutdownNow();

        assertEquals(threadCount * perThread, list.size());

        // Verify that all expected numbers are present (order not guaranteed)
        Set<Integer> expected = new HashSet<>();
        for (int i = 0; i < threadCount * perThread; i++) {
            expected.add(i);
        }
        assertEquals(expected, new HashSet<>(toList(list)));
    }

    /* ----------------------------------------------------------------------
     *  Helper utilities
     * ---------------------------------------------------------------------- */

    /** Convenience method to materialize the contents of a ConcurrentList into a regular List. */
    private static <E> List<E> toList(ConcurrentList<E> clist) {
        List<E> copy = new ArrayList<>(clist.size());
        for (E e : clist) {
            copy.add(e);
        }
        return copy;
    }
}
