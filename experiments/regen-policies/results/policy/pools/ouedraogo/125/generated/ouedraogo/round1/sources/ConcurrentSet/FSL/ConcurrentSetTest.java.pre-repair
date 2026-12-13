package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;
import java.util.concurrent.*;

public class ConcurrentSetTest {

    // ------------------------------------------------------------------------
    // Constructor tests
    // ------------------------------------------------------------------------
    @Test
    public void testEmptyConstructor() {
        ConcurrentSet<String> cs = new ConcurrentSet<>();
        assertTrue(cs.isEmpty());
        assertEquals(0, cs.size());
    }

    @Test
    public void testCollectionConstructor() {
        List<String> list = Arrays.asList("a", null, "b", "a");
        ConcurrentSet<String> cs = new ConcurrentSet<>(list);
        // duplicates are ignored, null is stored once
        assertEquals(3, cs.size());
        assertTrue(cs.contains("a"));
        assertTrue(cs.contains("b"));
        assertTrue(cs.contains(null));
    }

    @Test
    public void testSetConstructor() {
        Set<Integer> src = new HashSet<>(Arrays.asList(1, 2, null));
        ConcurrentSet<Integer> cs = new ConcurrentSet<>(src);
        assertEquals(3, cs.size());
        assertTrue(cs.containsAll(src));
    }

    // ------------------------------------------------------------------------
    // Basic mutating operations
    // ------------------------------------------------------------------------
    @Test
    public void testAddAndContains() {
        ConcurrentSet<String> cs = new ConcurrentSet<>();
        assertTrue(cs.add("x"));
        assertTrue(cs.contains("x"));
        assertFalse(cs.add("x")); // duplicate
        assertTrue(cs.add(null));
        assertTrue(cs.contains(null));
    }

    @Test
    public void testRemove() {
        ConcurrentSet<String> cs = new ConcurrentSet<>();
        cs.add("y");
        cs.add(null);
        assertTrue(cs.remove("y"));
        assertFalse(cs.contains("y"));
        assertTrue(cs.remove(null));
        assertFalse(cs.contains(null));
        assertFalse(cs.remove("non‑existent"));
    }

    @Test
    public void testAddAllAndRemoveAll() {
        ConcurrentSet<Integer> cs = new ConcurrentSet<>();
        List<Integer> toAdd = Arrays.asList(1, 2, null, 2);
        assertTrue(cs.addAll(toAdd));
        assertEquals(3, cs.size());
        assertTrue(cs.containsAll(Arrays.asList(1, 2, null)));

        List<Integer> toRemove = Arrays.asList(2, null);
        assertTrue(cs.removeAll(toRemove));
        assertEquals(1, cs.size());
        assertTrue(cs.contains(1));
        assertFalse(cs.contains(2));
        assertFalse(cs.contains(null));
    }

    @Test
    public void testRetainAll() {
        ConcurrentSet<String> cs = new ConcurrentSet<>();
        cs.addAll(Arrays.asList("a", "b", null, "c"));
        // retain only "b" and null
        assertTrue(cs.retainAll(Arrays.asList("b", null, "x")));
        assertEquals(2, cs.size());
        assertTrue(cs.contains("b"));
        assertTrue(cs.contains(null));
        assertFalse(cs.contains("a"));
        assertFalse(cs.contains("c"));
    }

    @Test
    public void testClearAndIsEmpty() {
        ConcurrentSet<String> cs = new ConcurrentSet<>();
        cs.addAll(Arrays.asList("one", null));
        cs.clear();
        assertTrue(cs.isEmpty());
        assertEquals(0, cs.size());
    }

    // ------------------------------------------------------------------------
    // Iterator behavior
    // ------------------------------------------------------------------------
    @Test
    public void testIteratorUnwrapsNullAndSupportsRemove() {
        ConcurrentSet<String> cs = new ConcurrentSet<>();
        cs.addAll(Arrays.asList("x", null, "y"));
        Iterator<String> it = cs.iterator();

        Set<String> seen = new HashSet<>();
        while (it.hasNext()) {
            String v = it.next();
            assertTrue(seen.add(v)); // ensure each element appears once
            if ("x".equals(v)) {
                it.remove(); // remove via iterator
            }
        }
        assertFalse(cs.contains("x"));
        assertTrue(cs.contains(null));
        assertTrue(cs.contains("y"));
        assertEquals(2, cs.size());
    }

    // ------------------------------------------------------------------------
    // toArray variants
    // ------------------------------------------------------------------------
    @Test
    public void testToArrayObject() {
        ConcurrentSet<String> cs = new ConcurrentSet<>();
        cs.addAll(Arrays.asList("a", null, "b"));
        Object[] arr = cs.toArray();
        assertEquals(3, arr.length);
        List<Object> list = Arrays.asList(arr);
        assertTrue(list.contains("a"));
        assertTrue(list.contains("b"));
        assertTrue(list.contains(null));
    }

    @Test
    public void testToArrayTypedExactSize() {
        ConcurrentSet<Integer> cs = new ConcurrentSet<>();
        cs.addAll(Arrays.asList(1, null, 3));
        Integer[] a = new Integer[3];
        Integer[] result = cs.toArray(a);
        assertSame(a, result);
        assertArrayEquals(new Integer[]{1, null, 3}, result);
    }

    @Test
    public void testToArrayTypedLargerArray() {
        ConcurrentSet<String> cs = new ConcurrentSet<>();
        cs.addAll(Arrays.asList("x", null));
        String[] a = new String[5];
        String[] result = cs.toArray(a);
        assertSame(a, result);
        // first two positions contain elements, third is null terminator, rest unchanged (null)
        assertEquals("x", result[0]);
        assertNull(result[1]);
        assertNull(result[2]); // terminator
        assertNull(result[3]);
        assertNull(result[4]);
    }

    @Test
    public void testToArrayTypedSmallerArray() {
        ConcurrentSet<String> cs = new ConcurrentSet<>();
        cs.addAll(Arrays.asList("p", "q"));
        String[] a = new String[1];
        String[] result = cs.toArray(a);
        assertNotSame(a, result); // a new array is created
        assertEquals(2, result.length);
        List<String> list = Arrays.asList(result);
        assertTrue(list.contains("p"));
        assertTrue(list.contains("q"));
    }

    // ------------------------------------------------------------------------
    // equals, hashCode and toString
    // ------------------------------------------------------------------------
    @Test
    public void testEqualsAndHashCodeWithOtherSetImplementations() {
        Set<String> javaSet = new HashSet<>(Arrays.asList("m", null, "n"));
        ConcurrentSet<String> cs = new ConcurrentSet<>(javaSet);
        assertEquals(cs, javaSet);
        assertEquals(javaSet, cs);
        assertEquals(cs.hashCode(), javaSet.hashCode());
    }

    @Test
    public void testEqualsWithDifferentContent() {
        ConcurrentSet<String> cs1 = new ConcurrentSet<>(Arrays.asList("a", "b"));
        ConcurrentSet<String> cs2 = new ConcurrentSet<>(Arrays.asList("a", "c"));
        assertNotEquals(cs1, cs2);
    }

    @Test
    public void testEqualsWithNonSetObject() {
        ConcurrentSet<String> cs = new ConcurrentSet<>();
        cs.add("x");
        assertNotEquals(cs, "not a set");
    }

    @Test
    public void testEqualsHandlesClassCastExceptionGracefully() {
        ConcurrentSet<String> cs = new ConcurrentSet<>();
        cs.add("value");
        // create a Set that contains an Integer; iteration will cause ClassCastException in equals
        Set<Object> mixed = new HashSet<>();
        mixed.add(123);
        assertFalse(cs.equals(mixed));
    }

    @Test
    public void testHashCodeWithNullElements() {
        ConcurrentSet<String> cs = new ConcurrentSet<>();
        cs.add(null);
        cs.add("abc");
        int expected = 0 + "abc".hashCode(); // null contributes 0
        assertEquals(expected, cs.hashCode());
    }

    @Test
    public void testToStringEmptyAndNonEmpty() {
        ConcurrentSet<String> empty = new ConcurrentSet<>();
        assertEquals("{}", empty.toString());

        ConcurrentSet<String> cs = new ConcurrentSet<>();
        cs.addAll(Arrays.asList("one", null, "two"));
        String s = cs.toString();
        // order is not guaranteed; verify that it contains the expected tokens
        assertTrue(s.startsWith("{"));
        assertTrue(s.endsWith("}"));
        assertThat(s, Matchers.containsString("one"));
        assertThat(s, Matchers.containsString("null"));
        assertThat(s, Matchers.containsString("two"));
    }

    @Test
    public void testToStringSelfReference() {
        ConcurrentSet<Object> cs = new ConcurrentSet<>();
        cs.add(cs); // add itself as an element
        String s = cs.toString();
        // Expected output: {(this Set)}
        assertEquals("{(this Set)}", s);
    }

    // ------------------------------------------------------------------------
    // containsAll and contains with null handling
    // ------------------------------------------------------------------------
    @Test
    public void testContainsAllWithNulls() {
        ConcurrentSet<String> cs = new ConcurrentSet<>();
        cs.addAll(Arrays.asList("a", null, "b"));
        List<String> subset = Arrays.asList("a", null);
        assertTrue(cs.containsAll(subset));

        List<String> notSubset = Arrays.asList("a", "c");
        assertFalse(cs.containsAll(notSubset));
    }

    @Test
    public void testContainsDirectNull() {
        ConcurrentSet<String> cs = new ConcurrentSet<>();
        cs.add(null);
        assertTrue(cs.contains(null));
        cs.remove(null);
        assertFalse(cs.contains(null));
    }

    // ------------------------------------------------------------------------
    // Concurrency sanity check (basic)
    // ------------------------------------------------------------------------
    @Test
    public void testConcurrentAdditions() throws Exception {
        final ConcurrentSet<Integer> cs = new ConcurrentSet<>();
        int threadCount = 10;
        int perThread = 1000;
        ExecutorService exec = Executors.newFixedThreadPool(threadCount);
        List<Callable<Void>> tasks = new ArrayList<>();
        for (int i = 0; i < threadCount; i++) {
            final int base = i * perThread;
            tasks.add(() -> {
                for (int j = 0; j < perThread; j++) {
                    cs.add(base + j);
                }
                return null;
            });
        }
        exec.invokeAll(tasks);
        exec.shutdown();
        assertEquals(threadCount * perThread, cs.size());
        // spot‑check a few values
        assertTrue(cs.contains(0));
        assertTrue(cs.contains(threadCount * perThread - 1));
    }
}
