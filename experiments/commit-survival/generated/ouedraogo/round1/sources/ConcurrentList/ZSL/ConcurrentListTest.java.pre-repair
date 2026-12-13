package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.ListIterator;
import java.util.concurrent.CountDownLatch;

/**
 * Comprehensive JUnit‑4 test suite for {@link ConcurrentList}.
 * Covers constructors, all immutable and mutable APIs, iterator semantics,
 * unsupported operations and a basic concurrent scenario.
 */
public class ConcurrentListTest {

    @Test
    public void testNoArgConstructorAndSimpleAdd() {
        ConcurrentList<String> cl = new ConcurrentList<>();
        assertTrue(cl.isEmpty());
        assertEquals(0, cl.size());

        assertTrue(cl.add("A"));
        assertTrue(cl.add("B"));
        assertEquals(2, cl.size());
        assertFalse(cl.isEmpty());

        // verify order
        assertEquals("A", cl.get(0));
        assertEquals("B", cl.get(1));
    }

    @Test
    public void testWrapExistingList() {
        List<Integer> backing = new ArrayList<>(Arrays.asList(1, 2, 3));
        ConcurrentList<Integer> cl = new ConcurrentList<>(backing);

        // changes through ConcurrentList affect the original list
        cl.add(4);
        assertEquals(Arrays.asList(1, 2, 3, 4), backing);
        assertEquals(4, cl.size());

        // changes directly on backing list are visible through the wrapper
        backing.add(5);
        assertEquals(Integer.valueOf(5), cl.get(4));
        assertEquals(5, cl.size());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testConstructorNullThrows() {
        new ConcurrentList<>(null);
    }

    @Test
    public void testImmutableMethods() {
        ConcurrentList<String> cl = new ConcurrentList<>(new ArrayList<>(Arrays.asList("x", "y", "z")));

        // equals & hashCode delegate to underlying list
        List<String> plain = Arrays.asList("x", "y", "z");
        assertTrue(cl.equals(plain));
        assertEquals(plain.hashCode(), cl.hashCode());

        // toString
        assertEquals(plain.toString(), cl.toString());

        // size / isEmpty
        assertEquals(3, cl.size());
        assertFalse(cl.isEmpty());

        // contains / containsAll
        assertTrue(cl.contains("y"));
        assertFalse(cl.contains("a"));
        Collection<String> sub = Arrays.asList("x", "z");
        assertTrue(cl.containsAll(sub));
        Collection<String> notAll = Arrays.asList("x", "a");
        assertFalse(cl.containsAll(notAll));

        // get / indexOf / lastIndexOf
        assertEquals("y", cl.get(1));
        assertEquals(2, cl.lastIndexOf("z"));
        assertEquals(-1, cl.indexOf("unknown"));
    }

    @Test
    public void testIteratorSnapshot() {
        ConcurrentList<Integer> cl = new ConcurrentList<>(new ArrayList<>(Arrays.asList(1, 2, 3)));
        Iterator<Integer> it = cl.iterator();

        // modify underlying list after iterator creation
        cl.add(4);
        cl.remove(Integer.valueOf(2));

        // iterator should reflect the state at creation time (1,2,3)
        assertTrue(it.hasNext());
        assertEquals(Integer.valueOf(1), it.next());
        assertEquals(Integer.valueOf(2), it.next());
        assertEquals(Integer.valueOf(3), it.next());
        assertFalse(it.hasNext());
    }

    @Test
    public void testListIteratorSnapshot() {
        ConcurrentList<String> cl = new ConcurrentList<>(new ArrayList<>(Arrays.asList("a", "b")));
        ListIterator<String> lit = cl.listIterator();

        // mutate after iterator creation
        cl.add("c");
        cl.set(0, "z");

        // iterator should still see original snapshot ("a","b")
        assertTrue(lit.hasNext());
        assertEquals("a", lit.next());
        assertEquals("b", lit.next());
        assertFalse(lit.hasNext());
    }

    @Test
    public void testToArrayMethods() {
        ConcurrentList<String> cl = new ConcurrentList<>(new ArrayList<>(Arrays.asList("one", "two")));
        Object[] objArray = cl.toArray();
        assertArrayEquals(new Object[]{"one", "two"}, objArray);

        String[] strArray = cl.toArray(new String[0]);
        assertArrayEquals(new String[]{"one", "two"}, strArray);
    }

    @Test
    public void testMutableAddAndRemoveOperations() {
        ConcurrentList<String> cl = new ConcurrentList<>();

        // add(E)
        cl.add("first");
        assertEquals(1, cl.size());

        // add(int, E)
        cl.add(0, "zero");
        assertEquals("zero", cl.get(0));
        assertEquals("first", cl.get(1));

        // set
        String old = cl.set(1, "changed");
        assertEquals("first", old);
        assertEquals("changed", cl.get(1));

        // remove by index
        String removed = cl.remove(0);
        assertEquals("zero", removed);
        assertEquals(1, cl.size());

        // remove by object
        assertTrue(cl.remove("changed"));
        assertTrue(cl.isEmpty());
    }

    @Test
    public void testAddAllOperations() {
        ConcurrentList<Integer> cl = new ConcurrentList<>(new ArrayList<>(Arrays.asList(1, 2, 3)));

        // addAll(Collection)
        assertTrue(cl.addAll(Arrays.asList(4, 5)));
        assertEquals(Arrays.asList(1, 2, 3, 4, 5), new ArrayList<>(cl));

        // addAll(int, Collection)
        assertTrue(cl.addAll(2, Arrays.asList(99, 100)));
        assertEquals(Arrays.asList(1, 2, 99, 100, 3, 4, 5), new ArrayList<>(cl));
    }

    @Test
    public void testRemoveAllAndRetainAll() {
        ConcurrentList<String> cl = new ConcurrentList<>(new ArrayList<>(Arrays.asList("a", "b", "c", "d")));

        // removeAll
        assertTrue(cl.removeAll(Arrays.asList("b", "c", "x")));
        assertEquals(Arrays.asList("a", "d"), new ArrayList<>(cl));

        // retainAll
        assertTrue(cl.retainAll(Arrays.asList("d", "e")));
        assertEquals(Arrays.asList("d"), new ArrayList<>(cl));
    }

    @Test
    public void testClear() {
        ConcurrentList<Integer> cl = new ConcurrentList<>(new ArrayList<>(Arrays.asList(10, 20, 30)));
        cl.clear();
        assertTrue(cl.isEmpty());
        assertEquals(0, cl.size());
    }

    @Test
    public void testUnsupportedOperations() {
        ConcurrentList<String> cl = new ConcurrentList<>();

        try {
            cl.listIterator(0);
            fail("Expected UnsupportedOperationException for listIterator(int)");
        } catch (UnsupportedOperationException ex) {
            // expected
        }

        try {
            cl.subList(0, 1);
            fail("Expected UnsupportedOperationException for subList");
        } catch (UnsupportedOperationException ex) {
            // expected
        }
    }

    @Test
    public void testConcurrentAdditions() throws Exception {
        final ConcurrentList<Integer> cl = new ConcurrentList<>();
        final int threadCount = 5;
        final int perThreadAdds = 1000;
        final CountDownLatch startLatch = new CountDownLatch(1);
        final CountDownLatch doneLatch = new CountDownLatch(threadCount);

        for (int t = 0; t < threadCount; t++) {
            final int threadId = t;
            new Thread(() -> {
                try {
                    startLatch.await();
                    for (int i = 0; i < perThreadAdds; i++) {
                        cl.add(threadId * perThreadAdds + i);
                    }
                } catch (InterruptedException ignored) {
                } finally {
                    doneLatch.countDown();
                }
            }).start();
        }

        // start all threads
        startLatch.countDown();
        // wait for completion
        doneLatch.await();

        // verify total size and content uniqueness
        assertEquals(threadCount * perThreadAdds, cl.size());

        // Ensure no duplicates (set size should equal list size)
        HashSet<Integer> set = new HashSet<>(cl);
        assertEquals(cl.size(), set.size());
    }
}
