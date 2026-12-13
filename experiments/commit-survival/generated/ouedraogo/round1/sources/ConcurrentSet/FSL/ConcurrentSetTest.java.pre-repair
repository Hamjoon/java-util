package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.*;

public class ConcurrentSetTest {

    @Test
    public void testEmptyConstructorAndBasicOperations() {
        ConcurrentSet<String> set = new ConcurrentSet<>();
        assertTrue(set.isEmpty());
        assertEquals(0, set.size());

        // add non‑null
        assertTrue(set.add("a"));
        assertTrue(set.contains("a"));
        assertFalse(set.isEmpty());
        assertEquals(1, set.size());

        // duplicate add returns false, size unchanged
        assertFalse(set.add("a"));
        assertEquals(1, set.size());

        // remove existing
        assertTrue(set.remove("a"));
        assertFalse(set.contains("a"));
        assertTrue(set.isEmpty());

        // remove non‑existing
        assertFalse(set.remove("b"));
    }

    @Test
    public void testNullElementHandling() {
        ConcurrentSet<String> set = new ConcurrentSet<>();
        assertTrue(set.add(null));
        assertTrue(set.contains(null));
        assertEquals(1, set.size());

        // duplicate null add
        assertFalse(set.add(null));
        assertEquals(1, set.size());

        // remove null
        assertTrue(set.remove(null));
        assertFalse(set.contains(null));
        assertTrue(set.isEmpty());
    }

    @Test
    public void testCollectionConstructorWithNulls() {
        List<String> list = Arrays.asList("x", null, "y", null);
        ConcurrentSet<String> set = new ConcurrentSet<>(list);
        assertEquals(3, set.size());
        assertTrue(set.contains("x"));
        assertTrue(set.contains("y"));
        assertTrue(set.contains(null));
    }

    @Test
    public void testSetConstructorWithNulls() {
        Set<String> source = new HashSet<>();
        source.add("p");
        source.add(null);
        source.add("q");
        ConcurrentSet<String> set = new ConcurrentSet<>(source);
        assertEquals(3, set.size());
        assertTrue(set.containsAll(source));
    }

    @Test
    public void testAddAllAndContainsAll() {
        ConcurrentSet<Integer> set = new ConcurrentSet<>();
        List<Integer> numbers = Arrays.asList(1, 2, 3, null);
        assertTrue(set.addAll(numbers));
        assertEquals(4, set.size());
        assertTrue(set.containsAll(numbers));

        // addAll with no new elements returns false
        assertFalse(set.addAll(Arrays.asList(1, 2)));
    }

    @Test
    public void testRemoveAll() {
        ConcurrentSet<String> set = new ConcurrentSet<>();
        set.addAll(Arrays.asList("a", "b", "c", null));
        assertTrue(set.removeAll(Arrays.asList("b", null)));
        assertEquals(2, set.size());
        assertFalse(set.contains("b"));
        assertFalse(set.contains(null));

        // removeAll with nothing to remove returns false
        assertFalse(set.removeAll(Arrays.asList("x", "y")));
    }

    @Test
    public void testRetainAll() {
        ConcurrentSet<String> set = new ConcurrentSet<>();
        set.addAll(Arrays.asList("one", "two", "three", null));

        // retain only "two" and null
        boolean changed = set.retainAll(Arrays.asList("two", null));
        assertTrue(changed);
        assertEquals(2, set.size());
        assertTrue(set.contains("two"));
        assertTrue(set.contains(null));
        assertFalse(set.contains("one"));
        assertFalse(set.contains("three"));

        // retain with same collection should return false (no change)
        assertFalse(set.retainAll(Arrays.asList("two", null)));
    }

    @Test
    public void testIteratorAndRemoveViaIterator() {
        ConcurrentSet<Integer> set = new ConcurrentSet<>();
        set.addAll(Arrays.asList(10, 20, 30));
        Iterator<Integer> it = set.iterator();
        assertTrue(it.hasNext());
        int first = it.next();
        assertEquals(Integer.valueOf(10), first);
        it.remove(); // remove 10 via iterator
        assertFalse(set.contains(10));
        assertEquals(2, set.size());

        // consume remaining elements
        List<Integer> remaining = new ArrayList<>();
        while (it.hasNext()) {
            remaining.add(it.next());
        }
        assertThat(remaining, containsInAnyOrder(20, 30));
    }

    @Test
    public void testToArrayAndToArrayTyped() {
        ConcurrentSet<String> set = new ConcurrentSet<>();
        set.addAll(Arrays.asList("alpha", null, "beta"));

        Object[] objArray = set.toArray();
        assertEquals(3, objArray.length);
        List<Object> objList = Arrays.asList(objArray);
        assertTrue(objList.contains("alpha"));
        assertTrue(objList.contains("beta"));
        assertTrue(objList.contains(null));

        // typed array smaller than needed -> new array created
        String[] small = new String[1];
        String[] result = set.toArray(small);
        assertEquals(3, result.length);
        List<String> resultList = Arrays.asList(result);
        assertThat(resultList, containsInAnyOrder("alpha", "beta", null));

        // typed array larger than needed -> trailing null
        String[] large = new String[5];
        String[] resultLarge = set.toArray(large);
        assertSame(large, resultLarge);
        assertEquals(5, resultLarge.length);
        assertNull(resultLarge[3]); // first extra slot null
        assertNull(resultLarge[4]); // second extra slot null
    }

    @Test
    public void testEqualsAndHashCodeWithOtherSetImplementations() {
        ConcurrentSet<String> cs = new ConcurrentSet<>();
        cs.addAll(Arrays.asList("x", "y", null));

        Set<String> hashSet = new HashSet<>();
        hashSet.addAll(Arrays.asList("y", null, "x"));

        assertTrue(cs.equals(hashSet));
        assertTrue(hashSet.equals(cs)); // HashSet uses its own equals, which checks containment

        // hashCode must be sum of element hashCodes (null contributes 0)
        int expectedHash = "x".hashCode() + "y".hashCode() + 0;
        assertEquals(expectedHash, cs.hashCode());

        // Different size
        hashSet.add("extra");
        assertFalse(cs.equals(hashSet));

        // Different element
        hashSet.remove("extra");
        hashSet.remove("x");
        hashSet.add("z");
        assertFalse(cs.equals(hashSet));
    }

    @Test
    public void testEqualsWithNonSetAndWithNull() {
        ConcurrentSet<Integer> cs = new ConcurrentSet<>();
        cs.add(1);
        assertFalse(cs.equals("not a set"));
        assertFalse(cs.equals(null));
    }

    @Test
    public void testToStringFormatting() {
        ConcurrentSet<String> set = new ConcurrentSet<>();
        assertEquals("{}", set.toString());

        set.add("first");
        assertEquals("{first}", set.toString());

        set.add("second");
        // order is not guaranteed, so test both possibilities
        String s = set.toString();
        assertTrue(s.equals("{first, second}") || s.equals("{second, first}"));

        // add the set itself as an element – should render as "(this Set)"
        @SuppressWarnings("unchecked")
        ConcurrentSet<Object> rawSet = (ConcurrentSet<Object>) (ConcurrentSet<?>) set;
        rawSet.add(rawSet);
        String withSelf = rawSet.toString();
        assertThat(withSelf, containsString("(this Set)"));
    }

    @Test
    public void testClear() {
        ConcurrentSet<String> set = new ConcurrentSet<>();
        set.addAll(Arrays.asList("a", "b", null));
        assertFalse(set.isEmpty());
        set.clear();
        assertTrue(set.isEmpty());
        assertEquals(0, set.size());
        assertFalse(set.contains("a"));
        assertFalse(set.contains(null));
    }

    @Test
    public void testConcurrentBehaviorSimulation() throws InterruptedException {
        // Simple concurrency test: multiple threads adding and removing
        final ConcurrentSet<Integer> set = new ConcurrentSet<>();
        Thread t1 = new Thread(() -> {
            for (int i = 0; i < 1000; i++) {
                set.add(i);
            }
        });
        Thread t2 = new Thread(() -> {
            for (int i = 500; i < 1500; i++) {
                set.add(i);
            }
        });
        Thread t3 = new Thread(() -> {
            for (int i = 0; i < 500; i++) {
                set.remove(i);
            }
        });

        t1.start();
        t2.start();
        t1.join();
        t2.join();

        // At this point the set should contain 0..1499
        assertEquals(1500, set.size());

        t3.start();
        t3.join();

        // After removal of 0..499, size should be 1000 (500..1499)
        assertEquals(1000, set.size());
        for (int i = 0; i < 500; i++) {
            assertFalse(set.contains(i));
        }
        for (int i = 500; i < 1500; i++) {
            assertTrue(set.contains(i));
        }
    }
}
