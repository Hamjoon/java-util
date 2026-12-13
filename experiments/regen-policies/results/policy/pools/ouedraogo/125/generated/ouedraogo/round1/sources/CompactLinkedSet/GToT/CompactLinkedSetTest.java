package com.cedarsoftware.util;

import org.junit.Test;
import java.util.*;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class CompactLinkedSetTest {

    /* -------------------------------------------------
     *  1.  PUBLIC CONSTRUCTORS
     * ------------------------------------------------- */

    @Test
    public void testDefaultConstructorCreatesEmptySet() {
        CompactLinkedSet<String> set = new CompactLinkedSet<>();
        assertTrue("Set should be empty after default construction", set.isEmpty());
        assertEquals("Size must be 0", 0, set.size());
    }

    @Test(expected = NullPointerException.class)
    public void testCollectionConstructorRejectsNull() {
        new CompactLinkedSet<String>(null);
    }

    @Test
    public void testCollectionConstructorCopiesElements() {
        List<String> source = Arrays.asList("One", "Two", "Three");
        CompactLinkedSet<String> set = new CompactLinkedSet<>(source);
        assertEquals("All elements must be copied", source.size(), set.size());
        for (String s : source) {
            assertTrue("Set must contain element: " + s, set.contains(s));
        }
    }

    /* -------------------------------------------------
     *  2.  BASIC Set Operations (inherited from CompactSet)
     * ------------------------------------------------- */

    @Test
    public void testAddAndContains() {
        CompactLinkedSet<String> set = new CompactLinkedSet<>();
        assertTrue(set.add("Apple"));
        assertTrue(set.contains("Apple"));
        // case‑insensitive check
        assertTrue("Should contain \"apple\" regardless of case", set.contains("apple"));
    }

    @Test
    public void testAddDuplicateIsIgnored() {
        CompactLinkedSet<String> set = new CompactLinkedSet<>();
        assertTrue(set.add("Banana"));
        assertFalse("Adding duplicate (same case) must return false", set.add("Banana"));
        assertFalse("Adding duplicate with different case must also return false", set.add("BANANA"));
        assertEquals(1, set.size());
    }

    @Test
    public void testRemove() {
        CompactLinkedSet<String> set = new CompactLinkedSet<>();
        set.add("Cherry");
        assertTrue(set.remove("CHERRY"));               // case‑insensitive removal
        assertFalse(set.contains("cherry"));
        assertTrue(set.isEmpty());
    }

    @Test
    public void testClear() {
        CompactLinkedSet<Integer> set = new CompactLinkedSet<>();
        set.add(1);
        set.add(2);
        set.clear();
        assertTrue(set.isEmpty());
    }

    @Test
    public void testContainsAllAndAddAll() {
        CompactLinkedSet<String> set = new CompactLinkedSet<>();
        List<String> list = Arrays.asList("Dog", "Elephant", "Frog");
        assertTrue(set.addAll(list));
        assertTrue(set.containsAll(list));
        // case‑insensitive containsAll
        List<String> mixedCase = Arrays.asList("dog", "ELEPHANT", "fRoG");
        assertTrue(set.containsAll(mixedCase));
    }

    @Test
    public void testRetainAll() {
        CompactLinkedSet<String> set = new CompactLinkedSet<>();
        set.addAll(Arrays.asList("Giraffe", "Hippo", "Iguana"));
        // retain only Giraffe (different case)
        assertTrue(set.retainAll(Collections.singleton("giraffe")));
        assertEquals(1, set.size());
        assertTrue(set.contains("GIRAFFE"));
    }

    @Test
    public void testRemoveAll() {
        CompactLinkedSet<String> set = new CompactLinkedSet<>();
        set.addAll(Arrays.asList("Jaguar", "Kangaroo", "Lemur"));
        // remove a subset (different case)
        assertTrue(set.removeAll(Arrays.asList("jaguar", "LEMUR")));
        assertEquals(1, set.size());
        assertTrue(set.contains("Kangaroo"));
    }

    @Test
    public void testIteratorOrderPreserved() {
        CompactLinkedSet<String> set = new CompactLinkedSet<>();
        List<String> order = Arrays.asList("Mango", "Nectarine", "Orange");
        set.addAll(order);
        Iterator<String> it = set.iterator();
        List<String> iterated = new ArrayList<>();
        while (it.hasNext()) {
            iterated.add(it.next());
        }
        assertEquals("Insertion order must be preserved", order, iterated);
    }

    @Test
    public void testToArray() {
        CompactLinkedSet<String> set = new CompactLinkedSet<>();
        set.addAll(Arrays.asList("Papaya", "Quince"));
        Object[] arr = set.toArray();
        assertArrayEquals(new Object[]{"Papaya", "Quince"}, arr);
    }

    @Test
    public void testToTypedArray() {
        CompactLinkedSet<String> set = new CompactLinkedSet<>();
        set.addAll(Arrays.asList("Raspberry", "Strawberry"));
        String[] arr = set.toArray(new String[0]);
        assertArrayEquals(new String[]{"Raspberry", "Strawberry"}, arr);
    }

    @Test
    public void testEqualsAndHashCode() {
        CompactLinkedSet<String> a = new CompactLinkedSet<>();
        CompactLinkedSet<String> b = new CompactLinkedSet<>();
        a.addAll(Arrays.asList("Tomato", "Ugli Fruit"));
        b.addAll(Arrays.asList("tomato", "ugli fruit")); // different case
        assertEquals("Sets with same logical elements must be equal", a, b);
        assertEquals("Hash codes must match for equal sets", a.hashCode(), b.hashCode());
    }

    @Test
    public void testToStringContainsElements() {
        CompactLinkedSet<String> set = new CompactLinkedSet<>();
        set.addAll(Arrays.asList("Vanilla", "Watermelon"));
        String str = set.toString();
        assertThat(str, both(containsString("Vanilla")).and(containsString("Watermelon")));
    }

    /* -------------------------------------------------
     *  3.  PROTECTED BEHAVIOUR (accessed via reflection)
     * ------------------------------------------------- */

    @Test
    public void testIsCaseInsensitiveReturnsTrue() throws Exception {
        CompactLinkedSet<String> set = new CompactLinkedSet<>();
        java.lang.reflect.Method m = CompactSet.class.getDeclaredMethod("isCaseInsensitive");
        m.setAccessible(true);
        boolean result = (Boolean) m.invoke(set);
        assertTrue("CompactLinkedSet must report case‑insensitive behavior", result);
    }

    @Test
    public void testGetNewSetReturnsNull() throws Exception {
        CompactLinkedSet<String> set = new CompactLinkedSet<>();
        java.lang.reflect.Method m = CompactSet.class.getDeclaredMethod("getNewSet");
        m.setAccessible(true);
        Object result = m.invoke(set);
        assertNull("Deprecated getNewSet() should return null", result);
    }

    /* -------------------------------------------------
     *  4.  EDGE CASES FOR NULL ELEMENTS
     * ------------------------------------------------- */

    @Test
    public void testAddNullElement() {
        CompactLinkedSet<String> set = new CompactLinkedSet<>();
        // The contract of Set permits a single null element
        assertTrue(set.add(null));
        assertTrue(set.contains(null));
        assertEquals(1, set.size());
        // Adding null again must return false
        assertFalse(set.add(null));
    }

    @Test
    public void testRemoveNullElement() {
        CompactLinkedSet<String> set = new CompactLinkedSet<>();
        set.add(null);
        assertTrue(set.remove(null));
        assertFalse(set.contains(null));
        assertTrue(set.isEmpty());
    }

    @Test
    public void testContainsNullWhenAbsent() {
        CompactLinkedSet<String> set = new CompactLinkedSet<>();
        assertFalse(set.contains(null));
    }
}
