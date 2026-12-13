package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentSet;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Comprehensive JUnit‑4 test suite for {@link ConcurrentSet}.
 * Every public method (including constructors) is exercised,
 * with special attention to null handling, sentinel behaviour,
 * collection contracts and a modest concurrent stress test.
 */
public class ConcurrentSetTest {

    /* --------------------------------------------------------------------- *
     *  Basic construction and empty‑set behaviour
     * --------------------------------------------------------------------- */

    @Test
    public void testEmptySet() {
        ConcurrentSet<String> set = new ConcurrentSet<>();
        assertTrue(set.isEmpty());
        assertEquals(0, set.size());
        assertEquals("{}", set.toString());

        // iterator should have no elements
        Iterator<String> it = set.iterator();
        assertFalse(it.hasNext());

        // toArray() should return empty Object[]
        assertArrayEquals(new Object[0], set.toArray());

        // toArray(T[]) with a larger pre‑allocated array
        String[] pre = new String[5];
        Arrays.fill(pre, "x");
        String[] result = set.toArray(pre);
        assertSame(pre, result);               // same array reused
        assertNull(result[0]);                 // first extra slot set to null
    }

    /* --------------------------------------------------------------------- *
     *  Adding, removing and null handling
     * --------------------------------------------------------------------- */

    @Test
    public void testAddAndContains() {
        ConcurrentSet<String> set = new ConcurrentSet<>();
        assertTrue(set.add("alpha"));
        assertTrue(set.add("beta"));
        assertTrue(set.add(null));          // null is allowed
        assertFalse(set.add("alpha"));      // duplicate -> false

        assertEquals(3, set.size());
        assertTrue(set.contains("alpha"));
        assertTrue(set.contains("beta"));
        assertTrue(set.contains(null));
        assertFalse(set.contains("gamma"));
    }

    @Test
    public void testRemove() {
        ConcurrentSet<Integer> set = new ConcurrentSet<>();
        set.add(1);
        set.add(2);
        set.add(null);
        assertTrue(set.remove(1));
        assertFalse(set.remove(1));            // already removed
        assertTrue(set.remove(null));          // remove null sentinel
        assertFalse(set.remove(99));           // not present

        assertEquals(1, set.size());
        assertTrue(set.contains(2));
        assertFalse(set.contains(null));
    }

    @Test
    public void testIteratorRemove() {
        ConcurrentSet<String> set = new ConcurrentSet<>();
        set.addAll(Arrays.asList("a", "b", "c"));
        Iterator<String> it = set.iterator();
        while (it.hasNext()) {
            String v = it.next();
            if ("b".equals(v)) {
                it.remove();                 // remove via iterator
            }
        }
        assertEquals(2, set.size());
        assertFalse(set.contains("b"));
        assertTrue(set.contains("a"));
        assertTrue(set.contains("c"));
    }

    /* --------------------------------------------------------------------- *
     *  Bulk operations (addAll, removeAll, retainAll, containsAll)
     * --------------------------------------------------------------------- */

    @Test
    public void testAddAllFromCollection() {
        List<String> source = Arrays.asList("x", "y", null, "x");
        ConcurrentSet<String> set = new ConcurrentSet<>();
        assertTrue(set.addAll(source));        // modified
        assertFalse(set.addAll(source));       // no further change

        assertEquals(3, set.size());
        assertTrue(set.containsAll(Arrays.asList("x", "y", null)));
    }

    @Test
    public void testRemoveAll() {
        ConcurrentSet<Integer> set = new ConcurrentSet<>(Arrays.asList(1, 2, 3, null));
        assertTrue(set.removeAll(Arrays.asList(2, null, 99)));
        assertFalse(set.removeAll(Arrays.asList(5, 6)));
        assertEquals(2, set.size());
        assertTrue(set.contains(1));
        assertTrue(set.contains(3));
        assertFalse(set.contains(2));
        assertFalse(set.contains(null));
    }

    @Test
    public void testRetainAll() {
        ConcurrentSet<String> set = new ConcurrentSet<>(Arrays.asList("a", "b", "c", null));
        // retain only "b" and null
        assertTrue(set.retainAll(Arrays.asList("b", null, "z")));
        assertEquals(2, set.size());
        assertTrue(set.contains("b"));
        assertTrue(set.contains(null));
        assertFalse(set.contains("a"));
        assertFalse(set.contains("c"));
    }

    @Test
    public void testContainsAll() {
        ConcurrentSet<String> set = new ConcurrentSet<>(Arrays.asList("p", "q", null));
        assertTrue(set.containsAll(Arrays.asList("p", null)));
        assertFalse(set.containsAll(Arrays.asList("p", "x")));
    }

    /* --------------------------------------------------------------------- *
     *  toArray variants
     * --------------------------------------------------------------------- */

    @Test
    public void testToArrayNoArg() {
        ConcurrentSet<String> set = new ConcurrentSet<>(Arrays.asList("one", null, "two"));
        Object[] array = set.toArray();
        // order is unspecified; sort for deterministic check
        List<Object> list = new ArrayList<>(Arrays.asList(array));
        Collections.sort(list, Comparator.nullsFirst(String::compareTo));
        assertArrayEquals(new Object[]{"one", "two", null}, list.toArray());
    }

    @Test
    public void testToArrayGenericExactSize() {
        ConcurrentSet<Integer> set = new ConcurrentSet<>(Arrays.asList(10, 20));
        Integer[] a = new Integer[2];
        Integer[] result = set.toArray(a);
        assertSame(a, result);
        // order unspecified – verify content via collection
        List<Integer> list = Arrays.asList(result);
        assertTrue(list.containsAll(Arrays.asList(10, 20)));
    }

    @Test
    public void testToArrayGenericLargerArray() {
        ConcurrentSet<String> set = new ConcurrentSet<>(Arrays.asList("x", "y"));
        String[] a = new String[5];
        Arrays.fill(a, "placeholder");
        String[] result = set.toArray(a);
        assertSame(a, result);
        // first two slots contain elements (order unspecified), third is null, rest unchanged
        assertNull(result[2]);
        // verify that result still contains the two added elements
        List<String> elems = new ArrayList<>();
        for (String s : result) {
            if (s != null && !"placeholder".equals(s)) {
                elems.add(s);
            }
        }
        assertTrue(elems.containsAll(Arrays.asList("x", "y")));
    }

    @Test
    public void testToArrayGenericSmallerArray() {
        ConcurrentSet<String> set = new ConcurrentSet<>(Arrays.asList("a", "b"));
        String[] a = new String[1]; // too small
        String[] result = set.toArray(a);
        assertNotSame(a, result);          // a new array must be allocated
        assertEquals(2, result.length);
        List<String> list = Arrays.asList(result);
        assertTrue(list.containsAll(Arrays.asList("a", "b")));
    }

    /* --------------------------------------------------------------------- *
     *  equals, hashCode and toString
     * --------------------------------------------------------------------- */

    @Test
    public void testEqualsAndHashCode() {
        Set<String> reference = new HashSet<>(Arrays.asList("alpha", null, "beta"));
        ConcurrentSet<String> set = new ConcurrentSet<>(reference);

        // Equality with another Set implementation
        assertEquals(reference, set);
        assertEquals(set, reference);
        assertEquals(reference.hashCode(), set.hashCode());

        // Different content
        Set<String> other = new HashSet<>(Arrays.asList("alpha", "beta"));
        assertNotEquals(other, set);
        assertNotEquals(set, other);

        // Equality with self and with non‑Set object
        assertEquals(set, set);
        assertFalse(set.equals("not a set"));
    }

    @Test
    public void testToStringSimple() {
        ConcurrentSet<String> set = new ConcurrentSet<>(Arrays.asList("foo", null, "bar"));
        String s = set.toString();
        // The string must start with '{' and end with '}' and contain the three elements
        assertTrue(s.startsWith("{"));
        assertTrue(s.endsWith("}"));
        // Remove braces and split
        String body = s.substring(1, s.length() - 1);
        List<String> parts = Arrays.asList(body.split(",\\s*"));
        assertThat(parts, containsInAnyOrder("foo", "bar", "null"));
    }

    @Test
    public void testToStringSelfReference() {
        ConcurrentSet<Object> set = new ConcurrentSet<>();
        set.add(set);          // add the set itself
        String s = set.toString();
        assertEquals("{(this Set)}", s);
    }

    /* --------------------------------------------------------------------- *
     *  clear
     * --------------------------------------------------------------------- */

    @Test
    public void testClear() {
        ConcurrentSet<Integer> set = new ConcurrentSet<>(Arrays.asList(1, 2, 3));
        assertFalse(set.isEmpty());
        set.clear();
        assertTrue(set.isEmpty());
        assertEquals(0, set.size());
    }

    /* --------------------------------------------------------------------- *
     *  Minimal concurrent stress test
     * --------------------------------------------------------------------- */

    @Test
    public void testConcurrentAddRemove() throws Exception {
        final ConcurrentSet<Integer> set = new ConcurrentSet<>();
        final int threadCount = 8;
        final int perThread = 1000;
        ExecutorService exec = Executors.newFixedThreadPool(threadCount);
        List<Callable<Void>> tasks = new ArrayList<>();

        // Threads add numbers 0..perThread-1
        for (int i = 0; i < threadCount; i++) {
            final int offset = i * perThread;
            tasks.add(() -> {
                for (int j = 0; j < perThread; j++) {
                    set.add(offset + j);
                }
                return null;
            });
        }

        // Threads remove even numbers
        for (int i = 0; i < threadCount; i++) {
            final int offset = i * perThread;
            tasks.add(() -> {
                for (int j = 0; j < perThread; j += 2) {
                    set.remove(offset + j);
                }
                return null;
            });
        }

        exec.invokeAll(tasks);
        exec.shutdown();
        exec.awaitTermination(5, TimeUnit.SECONDS);

        // Expected: only odd numbers remain
        int expectedSize = threadCount * perThread / 2;
        assertEquals(expectedSize, set.size());

        // Verify a few samples
        for (int i = 0; i < threadCount * perThread; i++) {
            if (i % 2 == 0) {
                assertFalse(set.contains(i));
            } else {
                assertTrue(set.contains(i));
            }
        }
    }
}
