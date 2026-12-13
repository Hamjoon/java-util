package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import java.util.*;

public class CompactCILinkedSetTest {

    /**
     * Expert 1 – Constructor & basic add/contains behavior (including case‑insensitivity)
     */
    @Test
    public void testEmptyConstructorAndCaseInsensitiveAddContains() {
        CompactCILinkedSet<String> set = new CompactCILinkedSet<>();

        // initially empty
        assertTrue(set.isEmpty());
        assertEquals(0, set.size());

        // add a string
        assertTrue(set.add("Hello"));
        assertFalse(set.isEmpty());
        assertEquals(1, set.size());

        // duplicate with same case → false
        assertFalse(set.add("Hello"));
        assertEquals(1, set.size());

        // duplicate with different case → false (case‑insensitive)
        assertFalse(set.add("heLLo"));
        assertEquals(1, set.size());

        // contains should be case‑insensitive
        assertTrue(set.contains("HELLO"));
        assertTrue(set.contains("hello"));
        assertFalse(set.contains("World"));
    }

    /**
     * Expert 2 – Constructor with collection, null handling, bulk operations and iterator order
     */
    @Test
    public void testCollectionConstructorAndBulkOperations() {
        List<String> source = Arrays.asList("One", "Two", "Three", "two");
        CompactCILinkedSet<String> set = new CompactCILinkedSet<>(source);

        // “two” should be considered duplicate of “Two” (case‑insensitive)
        assertEquals(3, set.size());
        assertTrue(set.containsAll(Arrays.asList("one", "TWO", "three")));

        // iterator must reflect insertion order (first occurrence kept)
        Iterator<String> it = set.iterator();
        assertEquals("One", it.next());
        assertEquals("Two", it.next());
        assertEquals("Three", it.next());
        assertFalse(it.hasNext());

        // bulk addAll with new and duplicate elements
        List<String> more = Arrays.asList("Four", "ONE", "five");
        assertTrue(set.addAll(more)); // at least one new element
        assertEquals(5, set.size());
        assertTrue(set.containsAll(Arrays.asList("four", "five")));

        // retainAll – keep only “two” and “five” (case‑insensitive)
        assertTrue(set.retainAll(Arrays.asList("TWO", "FIVE")));
        assertEquals(2, set.size());
        assertTrue(set.contains("two"));
        assertTrue(set.contains("FIVE"));
        assertFalse(set.contains("One"));

        // removeAll – remove “TWO”
        assertTrue(set.removeAll(Collections.singleton("tWo")));
        assertEquals(1, set.size());
        assertFalse(set.contains("two"));
        assertTrue(set.contains("FIVE"));
    }

    /**
     * Expert 3 – Edge cases, error scenarios, configuration and overridden methods
     */
    @Test(expected = NullPointerException.class)
    public void testConstructorWithNullCollectionThrows() {
        // The constructor must throw NPE when passed a null collection
        new CompactCILinkedSet<String>(null);
    }

    @Test
    public void testIsCaseInsensitiveAndGetNewSet() {
        CompactCILinkedSet<String> set = new CompactCILinkedSet<>();

        // The overridden method must return true
        assertTrue(set.isCaseInsensitive());

        // getNewSet is defined to return null – verify it does not affect normal operation
        assertNull(set.getNewSet());
    }

    @Test
    public void testClearAndToArray() {
        CompactCILinkedSet<Integer> set = new CompactCILinkedSet<>();
        set.add(10);
        set.add(20);
        set.add(30);

        // toArray should preserve insertion order
        Object[] arr = set.toArray();
        assertArrayEquals(new Object[]{10, 20, 30}, arr);

        // clear empties the set
        set.clear();
        assertTrue(set.isEmpty());
        assertEquals(0, set.size());
        assertArrayEquals(new Object[]{}, set.toArray());
    }

    @Test
    public void testEqualityAndHashCodeConsistency() {
        CompactCILinkedSet<String> set1 = new CompactCILinkedSet<>();
        set1.add("Alpha");
        set1.add("Beta");

        CompactCILinkedSet<String> set2 = new CompactCILinkedSet<>();
        set2.add("ALPHA");
        set2.add("beta");

        // Equality must be case‑insensitive and order‑preserving
        assertEquals(set1, set2);
        assertEquals(set1.hashCode(), set2.hashCode());

        // Changing order breaks equality (Linked nature)
        CompactCILinkedSet<String> set3 = new CompactCILinkedSet<>();
        set3.add("Beta");
        set3.add("Alpha");
        assertNotEquals(set1, set3);
    }

    @Test
    public void testRemoveCaseInsensitive() {
        CompactCILinkedSet<String> set = new CompactCILinkedSet<>();
        set.add("CaseTest");
        assertTrue(set.contains("casetest"));

        // remove using different case
        assertTrue(set.remove("CASEtest"));
        assertFalse(set.contains("CaseTest"));
        assertTrue(set.isEmpty());
    }

    @Test
    public void testAddNonStringElements() {
        CompactCILinkedSet<Object> set = new CompactCILinkedSet<>();
        Integer i = 42;
        Double d = 42.0;
        String s = "42";

        assertTrue(set.add(i));
        assertTrue(set.add(d));
        assertTrue(set.add(s));

        // Non‑String elements are compared using normal equals (case‑insensitivity does not apply)
        assertFalse(set.add(new Integer(42))); // duplicate integer
        assertFalse(set.add(new Double(42.0))); // duplicate double
        assertFalse(set.add("42")); // duplicate string

        assertEquals(3, set.size());
        assertTrue(set.contains(i));
        assertTrue(set.contains(d));
        assertTrue(set.contains(s));
    }
}
