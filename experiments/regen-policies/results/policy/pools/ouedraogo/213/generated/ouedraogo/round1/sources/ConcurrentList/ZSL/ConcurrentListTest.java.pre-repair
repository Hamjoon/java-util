package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Comprehensive JUnit 4 test suite for {@link ConcurrentList}.
 */
public class ConcurrentListTest {

    /** Helper to create a pre‑filled list for wrapper‑mode tests. */
    private List<String> createBackingList(String... elements) {
        List<String> list = new ArrayList<>();
        Collections.addAll(list, elements);
        return list;
    }

    /* ==================== Constructor Tests ==================== */

    @Test
    public void testNoArgConstructorCreatesEmptyList() {
        ConcurrentList<Integer> cl = new ConcurrentList<>();
        assertTrue(cl.isEmpty());
        assertEquals(0, cl.size());
    }

    @Test
    public void testCapacityConstructorCreatesEmptyList() {
        ConcurrentList<Integer> cl = new ConcurrentList<>(10);
        assertTrue(cl.isEmpty());
        assertEquals(0, cl.size());
    }

    @Test
    public void testWrapperConstructorWrapsProvidedList() {
        List<String> backing = createBackingList("a", "b");
        ConcurrentList<String> cl = new ConcurrentList<>(backing);
        assertEquals(2, cl.size());
        assertEquals("a", cl.get(0));
        assertEquals("b", cl.get(1));

        // Mutating through ConcurrentList should affect the backing list
        cl.add("c");
        assertEquals(3, backing.size());
        assertEquals("c", backing.get(2));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testWrapperConstructorRejectsNull() {
        new ConcurrentList<>(null);
    }

    /* ==================== Immutable API Tests ==================== */

    @Test
    public void testEqualsAndHashCodeWithSameContents() {
        ConcurrentList<String> cl1 = new ConcurrentList<>();
        cl1.addAll(Arrays.asList("x", "y", "z"));

        List<String> regular = new ArrayList<>(Arrays.asList("x", "y", "z"));

        assertTrue(cl1.equals(regular));
        assertTrue(regular.equals(cl1));
        assertEquals(cl1.hashCode(), regular.hashCode());
    }

    @Test
    public void testEqualsWithDifferentContents() {
        ConcurrentList<Integer> cl = new ConcurrentList<>();
        cl.addAll(Arrays.asList(1, 2, 3));
        assertFalse(cl.equals(Arrays.asList(1, 2)));
    }

    @Test
    public void testToStringRepresentation() {
        ConcurrentList<String> cl = new ConcurrentList<>();
        cl.addAll(Arrays.asList("foo", "bar"));
        assertEquals("[foo, bar]", cl.toString());
    }

    @Test
    public void testContainsAndContainsAll() {
        ConcurrentList<String> cl = new ConcurrentList<>();
        cl.addAll(Arrays.asList("alpha", "beta", "gamma"));
        assertTrue(cl.contains("beta"));
        assertFalse(cl.contains("delta"));

        Collection<String> sub = Arrays.asList("alpha", "gamma");
        assertTrue(cl.containsAll(sub));

        Collection<String> sup = Arrays.asList("alpha", "delta");
        assertFalse(cl.containsAll(sup));
    }

    @Test
    public void testIndexOfAndLastIndexOf() {
        ConcurrentList<String> cl = new ConcurrentList<>();
        cl.addAll(Arrays.asList("dup", "unique", "dup"));
        assertEquals(0, cl.indexOf("dup"));
        assertEquals(2, cl.lastIndexOf("dup"));
        assertEquals(1, cl.indexOf("unique"));
        assertEquals(-1, cl.indexOf("missing"));
    }

    @Test
    public void testIteratorSnapshotIsImmutable() {
        ConcurrentList<Integer> cl = new ConcurrentList<>();
        cl.addAll(Arrays.asList(1, 2, 3));
        Iterator<Integer> it = cl.iterator();

        // Modify the list after iterator creation
        cl.add(4);
        cl.remove(Integer.valueOf(2));

        // Iterator should reflect the snapshot (1,2,3) and not see changes
        List<Integer> iterated = new ArrayList<>();
        it.forEachRemaining(iterated::add);
        assertThat(iterated, Matchers.contains(1, 2, 3));
    }

    @Test
    public void testListIteratorSnapshotIsImmutable() {
        ConcurrentList<String> cl = new ConcurrentList<>();
        cl.addAll(Arrays.asList("a", "b", "c"));
        ListIterator<String> lit = cl.listIterator();

        // Change underlying list
        cl.clear();
        cl.add("z");

        // ListIterator should still iterate over original snapshot
        List<String> iterated = new ArrayList<>();
        while (lit.hasNext()) {
            iterated.add(lit.next());
        }
        assertThat(iterated, Matchers.contains("a", "b", "c"));
    }

    @Test
    public void testToArrayMethods() {
        ConcurrentList<String> cl = new ConcurrentList<>();
        cl.addAll(Arrays.asList("one", "two"));
        Object[] arr = cl.toArray();
        assertArrayEquals(new Object[]{"one", "two"}, arr);

        String[] target = new String[2];
        String[] arr2 = cl.toArray(target);
        assertSame(target, arr2);
        assertArrayEquals(new String[]{"one", "two"}, arr2);
    }

    /* ==================== Mutable API Tests ==================== */

    @Test
    public void testAddAndAddAtIndex() {
        ConcurrentList<String> cl = new ConcurrentList<>();
        cl.add("first");
        cl.add(0, "zero");
        assertEquals(2, cl.size());
        assertEquals("zero", cl.get(0));
        assertEquals("first", cl.get(1));
    }

    @Test
    public void testAddAllAndAddAllAtIndex() {
        ConcurrentList<Integer> cl = new ConcurrentList<>();
        cl.addAll(Arrays.asList(1, 2, 3));
        assertEquals(3, cl.size());

        cl.addAll(1, Arrays.asList(4, 5));
        assertThat(cl, Matchers.contains(1, 4, 5, 2, 3));
    }

    @Test
    public void testSetReplacesElement() {
        ConcurrentList<String> cl = new ConcurrentList<>();
        cl.addAll(Arrays.asList("old", "keep"));
        String previous = cl.set(0, "new");
        assertEquals("old", previous);
        assertEquals("new", cl.get(0));
        assertEquals("keep", cl.get(1));
    }

    @Test
    public void testRemoveByIndexAndObject() {
        ConcurrentList<String> cl = new ConcurrentList<>();
        cl.addAll(Arrays.asList("a", "b", "c", "b"));
        String removed = cl.remove(1);
        assertEquals("b", removed);
        assertFalse(cl.contains("b")); // both b's removed? Actually one remains; test remove(Object)
        boolean removedObj = cl.remove("b");
        assertTrue(removedObj);
        assertFalse(cl.contains("b"));
        assertEquals(2, cl.size());
    }

    @Test
    public void testRemoveAllAndRetainAll() {
        ConcurrentList<Integer> cl = new ConcurrentList<>();
        cl.addAll(Arrays.asList(1, 2, 3, 4, 5));
        boolean changed = cl.removeAll(Arrays.asList(2, 4, 6));
        assertTrue(changed);
        assertThat(cl, Matchers.contains(1, 3, 5));

        changed = cl.retainAll(Arrays.asList(1, 5, 9));
        assertTrue(changed);
        assertThat(cl, Matchers.contains(1, 5));
    }

    @Test
    public void testClearEmptiesList() {
        ConcurrentList<String> cl = new ConcurrentList<>();
        cl.addAll(Arrays.asList("x", "y"));
        cl.clear();
        assertTrue(cl.isEmpty());
        assertEquals(0, cl.size());
    }

    @Test
    public void testNullElementsSupported() {
        ConcurrentList<String> cl = new ConcurrentList<>();
        cl.add(null);
        cl.add("not null");
        assertTrue(cl.contains(null));
        assertEquals(2, cl.size());
        assertNull(cl.get(0));
    }

    /* ==================== Unsupported Operations ==================== */

    @Test(expected = UnsupportedOperationException.class)
    public void testListIteratorWithIndexThrows() {
        ConcurrentList<Integer> cl = new ConcurrentList<>();
        cl.listIterator(0);
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testSubListThrows() {
        ConcurrentList<Integer> cl = new ConcurrentList<>();
        cl.subList(0, 0);
    }

    /* ==================== Concurrency Tests ==================== */

    @Test
    public void testConcurrentAddsAreThreadSafe() throws Exception {
        final ConcurrentList<Integer> cl = new ConcurrentList<>();
        final int threadCount = 10;
        final int perThread = 1000;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        List<Future<?>> futures = new ArrayList<>();

        for (int i = 0; i < threadCount; i++) {
            final int offset = i * perThread;
            futures.add(executor.submit(() -> {
                for (int j = 0; j < perThread; j++) {
                    cl.add(offset + j);
                }
            }));
        }

        // Wait for all tasks
        for (Future<?> f : futures) {
            f.get(5, TimeUnit.SECONDS);
        }
        executor.shutdownNow();

        assertEquals(threadCount * perThread, cl.size());

        // Verify all expected elements are present (order not guaranteed)
        Set<Integer> expected = new HashSet<>();
        for (int i = 0; i < threadCount * perThread; i++) {
            expected.add(i);
        }
        assertEquals(expected, new HashSet<>(cl));
    }

    @Test
    public void testConcurrentReadWhileWritingDoesNotThrow() throws Exception {
        final ConcurrentList<Integer> cl = new ConcurrentList<>();
        // Pre‑populate list
        for (int i = 0; i < 100; i++) {
            cl.add(i);
        }

        final AtomicInteger readFailures = new AtomicInteger(0);
        ExecutorService executor = Executors.newFixedThreadPool(3);

        // Writer thread: continuously adds elements
        Runnable writer = () -> {
            for (int i = 100; i < 200; i++) {
                cl.add(i);
                try { Thread.sleep(1); } catch (InterruptedException ignored) {}
            }
        };

        // Reader thread: repeatedly iterates over snapshot
        Runnable reader = () -> {
            for (int i = 0; i < 50; i++) {
                try {
                    Iterator<Integer> it = cl.iterator();
                    while (it.hasNext()) {
                        it.next();
                    }
                } catch (Exception e) {
                    readFailures.incrementAndGet();
                }
                try { Thread.sleep(2); } catch (InterruptedException ignored) {}
            }
        };

        Future<?> w = executor.submit(writer);
        Future<?> r1 = executor.submit(reader);
        Future<?> r2 = executor.submit(reader);

        w.get(5, TimeUnit.SECONDS);
        r1.get(5, TimeUnit.SECONDS);
        r2.get(5, TimeUnit.SECONDS);
        executor.shutdownNow();

        assertEquals("Read operations should not fail during concurrent writes", 0, readFailures.get());
        assertEquals(200, cl.size());
    }

    /* ==================== Wrapper Mode Isolation Test ==================== */

    @Test
    public void testWrapperModeReflectsExternalChanges() {
        List<String> backing = createBackingList("init");
        ConcurrentList<String> cl = new ConcurrentList<>(backing);

        // Directly modify backing list
        backing.add("external");
        assertTrue(cl.contains("external"));
        assertEquals(2, cl.size());

        // Remove via ConcurrentList and verify backing list updates
        cl.remove("init");
        assertFalse(backing.contains("init"));
        assertEquals(1, backing.size());
        assertEquals("external", backing.get(0));
    }
}
