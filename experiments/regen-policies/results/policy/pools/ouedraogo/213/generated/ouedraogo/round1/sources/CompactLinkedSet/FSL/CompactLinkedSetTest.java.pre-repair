package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class CompactLinkedSetTest {

    /*** Basic construction and empty‑state checks ***/
    @Test
    public void testEmptySet() {
        CompactLinkedSet<String> set = new CompactLinkedSet<>();
        assertTrue("New set must be empty", set.isEmpty());
        assertEquals("Size of new set must be 0", 0, set.size());
        assertFalse("Empty set must not contain any element", set.contains("anything"));
    }

    /*** Adding elements and case‑insensitive deduplication ***/
    @Test
    public void testAddAndCaseInsensitiveContains() {
        CompactLinkedSet<String> set = new CompactLinkedSet<>();
        assertTrue(set.add("Foo"));
        assertTrue(set.add("bar"));
        // Adding same string with different case must be ignored (case‑insensitive)
        assertFalse("Adding duplicate with different case should return false", set.add("FOO"));
        assertEquals("Set size must be 2 after case‑insensitive duplicate", 2, set.size());

        // contains must be case‑insensitive as well
        assertTrue(set.contains("foo"));
        assertTrue(set.contains("BAR"));
        assertFalse(set.contains("baz"));
    }

    /*** Removing elements (case‑insensitive) ***/
    @Test
    public void testRemoveCaseInsensitive() {
        CompactLinkedSet<String> set = new CompactLinkedSet<>();
        set.add("Alpha");
        set.add("Beta");
        assertTrue(set.remove("ALPHA")); // should remove regardless of case
        assertEquals(1, set.size());
        assertFalse(set.contains("alpha"));
        assertTrue(set.contains("Beta"));
    }

    /*** clear() empties the set ***/
    @Test
    public void testClear() {
        CompactLinkedSet<String> set = new CompactLinkedSet<>();
        set.addAll(Arrays.asList("one", "two", "three"));
        assertEquals(3, set.size());
        set.clear();
        assertTrue(set.isEmpty());
        assertEquals(0, set.size());
    }

    /*** iterator() must preserve insertion order (linked behavior) ***/
    @Test
    public void testIteratorOrder() {
        CompactLinkedSet<String> set = new CompactLinkedSet<>();
        List<String> expected = Arrays.asList("first", "second", "third");
        set.addAll(expected);
        Iterator<String> it = set.iterator();
        List<String> actual = new ArrayList<>();
        while (it.hasNext()) {
            actual.add(it.next());
        }
        assertEquals("Iterator should return elements in insertion order", expected, actual);
    }

    /*** Constructor that accepts a collection ***/
    @Test
    public void testConstructorFromCollection() {
        List<String> source = Arrays.asList("Apple", "Banana", "apple", "Cherry");
        CompactLinkedSet<String> set = new CompactLinkedSet<>(source);
        // "Apple" and "apple" collapse to one entry because of case‑insensitivity
        assertEquals(3, set.size());
        assertTrue(set.containsAll(Arrays.asList("apple", "banana", "cherry")));
    }

    /*** Passing a null collection to the collection constructor must throw NPE ***/
    @Test(expected = NullPointerException.class)
    public void testConstructorFromNullCollection() {
        new CompactLinkedSet<String>((Collection<String>) null);
    }

    /*** containsAll, addAll, retainAll, removeAll behaviours ***/
    @Test
    public void testBulkOperations() {
        CompactLinkedSet<String> set = new CompactLinkedSet<>();
        set.addAll(Arrays.asList("a", "b", "c"));
        assertTrue(set.containsAll(Arrays.asList("A", "B"))); // case‑insensitive

        // retainAll – keep only "b" (case‑insensitive)
        set.retainAll(Arrays.asList("B"));
        assertEquals(1, set.size());
        assertTrue(set.contains("b"));

        // addAll again
        set.addAll(Arrays.asList("x", "y"));
        assertEquals(3, set.size());

        // removeAll – remove "x" using different case
        set.removeAll(Arrays.asList("X"));
        assertEquals(2, set.size());
        assertFalse(set.contains("x"));
    }

    /*** toArray() and generic toArray(T[]) ***/
    @Test
    public void testToArray() {
        CompactLinkedSet<String> set = new CompactLinkedSet<>();
        set.addAll(Arrays.asList("one", "two"));
        Object[] objArray = set.toArray();
        assertArrayEquals(new Object[]{"one", "two"}, objArray);

        String[] strArray = set.toArray(new String[0]);
        assertArrayEquals(new String[]{"one", "two"}, strArray);
    }

    /*** equals() and hashCode() must be consistent with Set contract ***/
    @Test
    public void testEqualsAndHashCode() {
        CompactLinkedSet<String> set1 = new CompactLinkedSet<>();
        CompactLinkedSet<String> set2 = new CompactLinkedSet<>();

        set1.addAll(Arrays.asList("x", "y", "z"));
        set2.addAll(Arrays.asList("Z", "Y", "X")); // different order, different case

        assertEquals("Sets with same logical elements must be equal", set1, set2);
        assertEquals("Equal sets must have same hashCode", set1.hashCode(), set2.hashCode());
    }

    /*** Adding null element – most Set implementations allow a single null ***/
    @Test
    public void testNullElementHandling() {
        CompactLinkedSet<String> set = new CompactLinkedSet<>();
        assertTrue(set.add(null));
        assertTrue(set.contains(null));
        assertEquals(1, set.size());

        // Adding another null should be ignored (duplicate)
        assertFalse(set.add(null));
        assertEquals(1, set.size());

        // Remove null
        assertTrue(set.remove(null));
        assertFalse(set.contains(null));
        assertTrue(set.isEmpty());
    }

    /*** isCaseInsensitive() is protected – we verify behavior through public API ***/
    @Test
    public void testCaseInsensitiveBehaviorViaPublicApi() {
        CompactLinkedSet<String> set = new CompactLinkedSet<>();
        set.add("MiXeD");
        assertTrue(set.contains("mixed"));
        assertTrue(set.contains("MIXED"));
        assertFalse(set.contains("mixedd"));
    }

    /*** getConfig() should never be null and withConfig returns a set with the same content ***/
    @Test
    public void testConfigRoundTrip() {
        CompactLinkedSet<String> set = new CompactLinkedSet<>();
        set.addAll(Arrays.asList("a", "b"));
        Map<String, Object> config = set.getConfig();
        assertNotNull("Config map must not be null", config);

        CompactLinkedSet<String> set2 = (CompactLinkedSet<String>) set.withConfig(config);
        assertEquals("Set after withConfig must retain elements", set, set2);
    }
}
