package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentSet;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Set;
import java.util.concurrent.CountDownLatch;

/**
 * Comprehensive JUnit4 tests for {@link ConcurrentSet}.
 */
public class ConcurrentSetTest {

    /* ---------- Constructor Tests ---------- */

    @Test
    public void testEmptyConstructor() {
        ConcurrentSet<String> cs = new ConcurrentSet<>();
        assertTrue(cs.isEmpty());
        assertEquals(0, cs.size());
    }

    @Test
    public void testCollectionConstructorWithNulls() {
        Collection<String> source = Arrays.asList("a", null, "b", null);
        ConcurrentSet<String> cs = new ConcurrentSet<>(source);
        assertEquals(3, cs.size()); // "a", "b", null (null counted once)
        assertTrue(cs.contains("a"));
        assertTrue(cs.contains("b"));
        assertTrue(cs.contains(null));
    }

    @Test
    public void testSetConstructorCopiesElements() {
        Set<Integer> source = new HashSet<>(Arrays.asList(1, 2, 3));
        ConcurrentSet<Integer> cs = new ConcurrentSet<>(source);
        assertEquals(3, cs.size());
        assertTrue(cs.containsAll(source));
    }

    /* ---------- Basic Mutating Operations ---------- */

    @Test
    public void testAddAndContains() {
        ConcurrentSet<String> cs = new ConcurrentSet<>();
        assertTrue(cs.add("x"));
        assertTrue(cs.contains("x"));
        // Adding duplicate should return false and not change size
        assertFalse(cs.add("x"));
        assertEquals(1, cs.size());
    }

    @Test
    public void testAddNullAndContainsNull() {
        ConcurrentSet<String> cs = new ConcurrentSet<>();
        assertTrue(cs.add(null));
        assertTrue(cs.contains(null));
        // Duplicate null should not be added
        assertFalse(cs.add(null));
        assertEquals(1, cs.size());
    }

    @Test
    public void testRemove() {
        ConcurrentSet<Integer> cs = new ConcurrentSet<>();
        cs.add(10);
        cs.add(20);
        assertTrue(cs.remove(10));
        assertFalse(cs.contains(10));
        assertEquals(1, cs.size());
        // Removing non‑existing element returns false
        assertFalse(cs.remove(999));
    }

    @Test
    public void testRemoveNull() {
        ConcurrentSet<String> cs = new ConcurrentSet<>();
        cs.add(null);
        assertTrue(cs.remove(null));
        assertFalse(cs.contains(null));
        assertTrue(cs.isEmpty());
    }

    /* ---------- Bulk Operations ---------- */

    @Test
    public void testAddAll() {
        ConcurrentSet<String> cs = new ConcurrentSet<>();
        Collection<String> col = Arrays.asList("a", "b", "c");
        assertTrue(cs.addAll(col));
        assertEquals(3, cs.size());
        // Adding the same collection again should return false (no modification)
        assertFalse(cs.addAll(col));
    }

    @Test
    public void testAddAllWithNulls() {
        ConcurrentSet<String> cs = new ConcurrentSet<>();
        Collection<String> col = Arrays.asList("x", null, "y");
        assertTrue(cs.addAll(col));
        assertEquals(3, cs.size());
        assertTrue(cs.contains(null));
        assertTrue(cs.contains("x"));
        assertTrue(cs.contains("y"));
    }

    @Test
    public void testRemoveAll() {
        ConcurrentSet<Integer> cs = new ConcurrentSet<>(Arrays.asList(1, 2, 3, 4));
        Collection<Integer> toRemove = Arrays.asList(2, 4, 99);
        assertTrue(cs.removeAll(toRemove));
        assertEquals(2, cs.size());
        assertFalse(cs.contains(2));
        assertFalse(cs.contains(4));
        // Removing again should return false
        assertFalse(cs.removeAll(toRemove));
    }

    @Test
    public void testRetainAll() {
        ConcurrentSet<String> cs = new ConcurrentSet<>(Arrays.asList("a", "b", "c", "d"));
        Collection<String> toRetain = Arrays.asList("b", "c", "x");
        assertTrue(cs.retainAll(toRetain));
        assertEquals(2, cs.size());
        assertTrue(cs.contains("b"));
        assertTrue(cs.contains("c"));
        assertFalse(cs.contains("a"));
        assertFalse(cs.contains("d"));
    }

    @Test
    public void testContainsAll() {
        ConcurrentSet<String> cs = new ConcurrentSet<>(Arrays.asList("one", "two", "three"));
        assertTrue(cs.containsAll(Arrays.asList("one", "three")));
        assertFalse(cs.containsAll(Arrays.asList("one", "four")));
    }

    @Test
    public void testClear() {
        ConcurrentSet<Integer> cs = new ConcurrentSet<>(Arrays.asList(5, 6, 7));
        cs.clear();
        assertTrue(cs.isEmpty());
        assertEquals(0, cs.size());
    }

    /* ---------- Iterator Tests ---------- */

    @Test
    public void testIteratorUnwrapsNull() {
        ConcurrentSet<String> cs = new ConcurrentSet<>(Arrays.asList("alpha", null, "beta"));
        Set<String> seen = new HashSet<>();
        for (String s : cs) {
            seen.add(s);
        }
        assertTrue(seen.contains("alpha"));
        assertTrue(seen.contains("beta"));
        assertTrue(seen.contains(null));
        assertEquals(3, seen.size());
    }

    @Test
    public void testIteratorRemove() {
        ConcurrentSet<Integer> cs = new ConcurrentSet<>(Arrays.asList(1, 2, 3));
        Iterator<Integer> it = cs.iterator();
        while (it.hasNext()) {
            Integer val = it.next();
            if (val == 2) {
                it.remove();
            }
        }
        assertFalse(cs.contains(2));
        assertEquals(2, cs.size());
    }

    /* ---------- toArray Tests ---------- */

    @Test
    public void testToArrayObject() {
        ConcurrentSet<String> cs = new ConcurrentSet<>(Arrays.asList("x", null, "y"));
        Object[] arr = cs.toArray();
        assertEquals(3, arr.length);
        // Order is unspecified because of concurrency, so we verify contents via a Set
        Set<Object> expected = new HashSet<>(Arrays.asList("x", "y", null));
        assertEquals(expected, new HashSet<>(Arrays.asList(arr)));
    }

    @Test
    public void testToArrayTypedExactSize() {
        ConcurrentSet<String> cs = new ConcurrentSet<>(Arrays.asList("p", "q"));
        String[] a = new String[2];
        String[] result = cs.toArray(a);
        assertSame(a, result);
        assertArrayEquals(new String[]{"p", "q"}, result);
    }

    @Test
    public void testToArrayTypedLargerArray() {
        ConcurrentSet<String> cs = new ConcurrentSet<>(Arrays.asList("m", null));
        String[] a = new String[5];
        String[] result = cs.toArray(a);
        // Should be the same array instance
        assertSame(a, result);
        // First two entries should be the elements (order not guaranteed)
        Set<String> firstTwo = new HashSet<>(Arrays.asList(result[0], result[1]));
        assertEquals(new HashSet<>(Arrays.asList("m", null)), firstTwo);
        // The element after the last populated slot must be null per spec
        assertNull(result[2]);
    }

    @Test
    public void testToArrayTypedSmallerArray() {
        ConcurrentSet<Integer> cs = new ConcurrentSet<>(Arrays.asList(10, 20, 30));
        Integer[] a = new Integer[2]; // smaller than needed
        Integer[] result = cs.toArray(a);
        // Should be a new array, not the supplied one
        assertNotSame(a, result);
        assertEquals(3, result.length);
        Set<Integer> expected = new HashSet<>(Arrays.asList(10, 20, 30));
        assertEquals(expected, new HashSet<>(Arrays.asList(result)));
    }

    /* ---------- equals, hashCode, toString ---------- */

    @Test
    public void testEqualsWithSameElements() {
        ConcurrentSet<String> cs = new ConcurrentSet<>(Arrays.asList("a", null, "b"));
        Set<String> hashSet = new HashSet<>(Arrays.asList("b", "a", null));
        assertTrue(cs.equals(hashSet));
        assertTrue(hashSet.equals(cs)); // HashSet uses its own equals (should be true)
    }

    @Test
    public void testEqualsNegativeCases() {
        ConcurrentSet<Integer> cs = new ConcurrentSet<>(Arrays.asList(1, 2));
        assertFalse(cs.equals(null));
        assertFalse(cs.equals("not a set"));
        // Different size
        Set<Integer> other = new HashSet<>(Arrays.asList(1));
        assertFalse(cs.equals(other));
        // Same size but different element
        other = new HashSet<>(Arrays.asList(1, 3));
        assertFalse(cs.equals(other));
    }

    @Test
    public void testHashCodeConsistency() {
        ConcurrentSet<String> cs1 = new ConcurrentSet<>(Arrays.asList("x", null, "y"));
        ConcurrentSet<String> cs2 = new ConcurrentSet<>(Arrays.asList("y", "x", null));
        assertEquals(cs1.hashCode(), cs2.hashCode());

        // Verify that hash code matches manual sum (null contributes 0)
        int expected = "x".hashCode() + "y".hashCode(); // null contributes 0
        assertEquals(expected, cs1.hashCode());
    }

    @Test
    public void testToStringEmpty() {
        ConcurrentSet<Integer> cs = new ConcurrentSet<>();
        assertEquals("{}", cs.toString());
    }

    @Test
    public void testToStringNonEmpty() {
        ConcurrentSet<String> cs = new ConcurrentSet<>(Arrays.asList("alpha", "beta", null));
        String s = cs.toString();
        // The string must start with '{' and end with '}'
        assertTrue(s.startsWith("{") && s.endsWith("}"));
        // Remove braces and split by ", "
        String body = s.substring(1, s.length() - 1);
        String[] parts = body.split(", ");
        Set<String> elements = new HashSet<>(Arrays.asList(parts));
        // Null is represented as the literal "null"
        assertTrue(elements.contains("alpha"));
        assertTrue(elements.contains("beta"));
        assertTrue(elements.contains("null"));
        assertEquals(3, elements.size());
    }

    /* ---------- Concurrency Stress Test ---------- */

    @Test
    public void testConcurrentAddsAndRemoves() throws Exception {
        final ConcurrentSet<Integer> cs = new ConcurrentSet<>();
        final int threadCount = 10;
        final int perThread = 1000;
        final CountDownLatch startLatch = new CountDownLatch(1);
        final CountDownLatch doneLatch = new CountDownLatch(threadCount * 2);

        // Threads that add numbers
        for (int i = 0; i < threadCount; i++) {
            final int base = i * perThread;
            new Thread(() -> {
                try {
                    startLatch.await();
                    for (int j = 0; j < perThread; j++) {
                        cs.add(base + j);
                    }
                } catch (InterruptedException ignored) {
                } finally {
                    doneLatch.countDown();
                }
            }).start();
        }

        // Threads that remove numbers (some overlap with adds)
        for (int i = 0; i < threadCount; i++) {
            final int base = i * perThread / 2; // overlap half
            new Thread(() -> {
                try {
                    startLatch.await();
                    for (int j = 0; j < perThread; j++) {
                        cs.remove(base + j);
                    }
                } catch (InterruptedException ignored) {
                } finally {
                    doneLatch.countDown();
                }
            }).start();
        }

        // Release all threads
        startLatch.countDown();
        // Wait for completion
        doneLatch.await();

        // After concurrent adds and removes, the set should contain at most the numbers
        // that were added after being removed. Exact content is nondeterministic,
        // but size must be between 0 and threadCount * perThread.
        assertThat(cs.size(), Matchers.both(Matchers.greaterThanOrEqualTo(0))
                .and(Matchers.lessThanOrEqualTo(threadCount * perThread)));
    }

    /* ---------- Additional Edge Cases ---------- */

    @Test
    public void testAddAllWithEmptyCollection() {
        ConcurrentSet<String> cs = new ConcurrentSet<>(Arrays.asList("a"));
        assertFalse(cs.addAll(new ArrayList<>()));
        assertEquals(1, cs.size());
    }

    @Test
    public void testRemoveAllWithEmptyCollection() {
        ConcurrentSet<String> cs = new ConcurrentSet<>(Arrays.asList("a", "b"));
        assertFalse(cs.removeAll(new ArrayList<>()));
        assertEquals(2, cs.size());
    }

    @Test
    public void testRetainAllWithEmptyCollectionClearsSet() {
        ConcurrentSet<Integer> cs = new ConcurrentSet<>(Arrays.asList(1, 2, 3));
        assertTrue(cs.retainAll(new HashSet<>())); // retain none
        assertTrue(cs.isEmpty());
    }
}
