package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentSet;
import org.junit.Test;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ConcurrentSetTest {

    @Test
    public void testDefaultConstructorIsEmpty() {
        ConcurrentSet<String> cs = new ConcurrentSet<>();
        assertTrue("New set should be empty", cs.isEmpty());
        assertEquals("Size should be 0", 0, cs.size());
        assertEquals("toString of empty set", "{}", cs.toString());
    }

    @Test
    public void testAddAndContainsNonNull() {
        ConcurrentSet<Integer> cs = new ConcurrentSet<>();
        assertTrue(cs.add(1));
        assertTrue(cs.contains(1));
        assertFalse(cs.add(1)); // duplicate, not modified
        assertEquals(1, cs.size());
    }

    @Test
    public void testAddAndContainsNull() {
        ConcurrentSet<String> cs = new ConcurrentSet<>();
        assertTrue(cs.add(null));
        assertTrue(cs.contains(null));
        assertFalse(cs.add(null)); // duplicate null
        assertEquals(1, cs.size());

        // iterator should return null
        Iterator<String> it = cs.iterator();
        assertTrue(it.hasNext());
        assertNull(it.next());
        assertFalse(it.hasNext());
    }

    @Test
    public void testRemove() {
        ConcurrentSet<String> cs = new ConcurrentSet<>();
        cs.add("a");
        cs.add(null);
        assertTrue(cs.remove("a"));
        assertFalse(cs.contains("a"));
        assertTrue(cs.remove(null));
        assertFalse(cs.contains(null));
        assertTrue(cs.isEmpty());
    }

    @Test
    public void testToArrayWithoutType() {
        ConcurrentSet<String> cs = new ConcurrentSet<>();
        cs.add("x");
        cs.add(null);
        Object[] arr = cs.toArray();
        assertThat(arr, arrayContainingInAnyOrder("x", null));
    }

    @Test
    public void testToArrayWithType_SmallerArray() {
        ConcurrentSet<String> cs = new ConcurrentSet<>();
        cs.add("alpha");
        cs.add(null);
        String[] target = new String[1]; // smaller than needed
        String[] result = cs.toArray(target);
        assertEquals(2, result.length);
        assertThat(Arrays.asList(result), containsInAnyOrder("alpha", null));
    }

    @Test
    public void testToArrayWithType_LargerArray() {
        ConcurrentSet<Integer> cs = new ConcurrentSet<>();
        cs.add(10);
        Integer[] target = new Integer[3];
        target[0] = -1; // will be overwritten
        target[2] = -2; // should become null terminator
        Integer[] result = cs.toArray(target);
        assertEquals(3, result.length);
        // first element should be 10, second null, third null terminator
        assertEquals(Integer.valueOf(10), result[0]);
        assertNull(result[1]);
        assertNull(result[2]); // null terminator
    }

    @Test
    public void testEqualsAndHashCode() {
        Set<String> javaSet = new HashSet<>();
        javaSet.add("one");
        javaSet.add(null);
        ConcurrentSet<String> cs = new ConcurrentSet<>(javaSet);

        assertTrue(cs.equals(javaSet));
        assertTrue(javaSet.equals(cs));

        // hashCode should be sum of element hashCodes (null contributes 0)
        int expectedHash = "one".hashCode(); // null contributes 0
        assertEquals(expectedHash, cs.hashCode());

        // Different content
        javaSet.add("two");
        assertFalse(cs.equals(javaSet));
    }

    @Test
    public void testEqualsWithNonSet() {
        ConcurrentSet<String> cs = new ConcurrentSet<>();
        cs.add("x");
        assertFalse(cs.equals("not a set"));
    }

    @Test
    public void testToStringVariousCases() {
        // Empty set
        ConcurrentSet<String> empty = new ConcurrentSet<>();
        assertEquals("{}", empty.toString());

        // Single element
        ConcurrentSet<Integer> single = new ConcurrentSet<>();
        single.add(5);
        assertEquals("{5}", single.toString());

        // Null element
        ConcurrentSet<String> withNull = new ConcurrentSet<>();
        withNull.add(null);
        assertEquals("{null}", withNull.toString());

        // Self-reference
        ConcurrentSet<Object> self = new ConcurrentSet<>();
        self.add(self);
        assertEquals("{(this Set)}", self.toString());
    }

    @Test
    public void testAddAllAndContainsAll() {
        List<String> list = Arrays.asList("a", "b", null);
        ConcurrentSet<String> cs = new ConcurrentSet<>();
        assertTrue(cs.addAll(list));
        assertEquals(3, cs.size());
        assertTrue(cs.containsAll(list));

        // Adding same collection again should not modify
        assertFalse(cs.addAll(list));
    }

    @Test
    public void testRemoveAll() {
        ConcurrentSet<String> cs = new ConcurrentSet<>();
        cs.addAll(Arrays.asList("x", "y", null));
        assertTrue(cs.removeAll(Arrays.asList("x", null)));
        assertFalse(cs.contains("x"));
        assertFalse(cs.contains(null));
        assertTrue(cs.contains("y"));
        assertEquals(1, cs.size());

        // Removing non-existing elements should not modify
        assertFalse(cs.removeAll(Arrays.asList("z")));
    }

    @Test
    public void testRetainAll() {
        ConcurrentSet<String> cs = new ConcurrentSet<>();
        cs.addAll(Arrays.asList("p", "q", null));
        // Retain only "p" and null
        assertTrue(cs.retainAll(Arrays.asList("p", null)));
        assertTrue(cs.contains("p"));
        assertTrue(cs.contains(null));
        assertFalse(cs.contains("q"));
        assertEquals(2, cs.size());

        // Retain with same collection should return false (no change)
        assertFalse(cs.retainAll(Arrays.asList("p", null)));
    }

    @Test
    public void testClear() {
        ConcurrentSet<Integer> cs = new ConcurrentSet<>();
        cs.addAll(Arrays.asList(1, 2, 3));
        assertFalse(cs.isEmpty());
        cs.clear();
        assertTrue(cs.isEmpty());
        assertEquals(0, cs.size());
    }

    @Test
    public void testIteratorRemove() {
        ConcurrentSet<String> cs = new ConcurrentSet<>();
        cs.addAll(Arrays.asList("one", "two", "three"));
        Iterator<String> it = cs.iterator();
        while (it.hasNext()) {
            String val = it.next();
            if ("two".equals(val)) {
                it.remove();
            }
        }
        assertFalse(cs.contains("two"));
        assertEquals(2, cs.size());
    }

    @Test
    public void testConstructorFromCollection() {
        List<String> src = Arrays.asList("a", null, "b");
        ConcurrentSet<String> cs = new ConcurrentSet<>(src);
        assertTrue(cs.containsAll(src));
        assertEquals(3, cs.size());
    }

    @Test
    public void testConstructorFromSet() {
        Set<String> src = new HashSet<>();
        src.add("alpha");
        src.add(null);
        ConcurrentSet<String> cs = new ConcurrentSet<>(src);
        assertTrue(cs.containsAll(src));
        assertEquals(2, cs.size());
    }

    @Test
    public void testConcurrentBehaviorBasic() throws InterruptedException {
        // Simple concurrency test: multiple threads adding distinct values
        final ConcurrentSet<Integer> cs = new ConcurrentSet<>();
        Thread t1 = new Thread(() -> {
            for (int i = 0; i < 500; i++) {
                cs.add(i);
            }
        });
        Thread t2 = new Thread(() -> {
            for (int i = 500; i < 1000; i++) {
                cs.add(i);
            }
        });
        t1.start();
        t2.start();
        t1.join();
        t2.join();

        assertEquals(1000, cs.size());
        for (int i = 0; i < 1000; i++) {
            assertTrue(cs.contains(i));
        }
    }
}
