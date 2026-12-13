package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.util.*;

public class CompactCILinkedSetTest {

    /** Helper subclass to expose the protected getNewSet() method for testing. */
    private static class ExposedCompactCILinkedSet<E> extends CompactCILinkedSet<E> {
        public ExposedCompactCILinkedSet() {
            super();
        }

        public ExposedCompactCILinkedSet(Collection<E> c) {
            super(c);
        }

        public Set<E> exposeGetNewSet() {
            return super.getNewSet();
        }
    }

    /* -------------------------------------------------
       Constructor Tests
       ------------------------------------------------- */

    @Test
    public void testDefaultConstructorCreatesEmptySet() {
        CompactCILinkedSet<String> set = new CompactCILinkedSet<>();
        assertTrue("Set should be empty after default construction", set.isEmpty());
        assertEquals("Size should be 0", 0, set.size());
    }

    @Test
    public void testConstructorWithCollectionCopiesElements() {
        List<String> source = Arrays.asList("One", "Two", "Three");
        CompactCILinkedSet<String> set = new CompactCILinkedSet<>(source);
        assertEquals("Size should match source collection", source.size(), set.size());
        for (String s : source) {
            assertTrue("Set should contain element from source collection: " + s, set.contains(s));
        }
    }

    @Test(expected = NullPointerException.class)
    public void testConstructorWithNullCollectionThrowsNPE() {
        new CompactCILinkedSet<String>((Collection<String>) null);
    }

    /* -------------------------------------------------
       Overridden Behaviour Tests
       ------------------------------------------------- */

    @Test
    public void testIsCaseInsensitiveReturnsTrue() {
        CompactCILinkedSet<String> set = new CompactCILinkedSet<>();
        // Use reflection to invoke the protected method
        try {
            java.lang.reflect.Method m = CompactCILinkedSet.class.getDeclaredMethod("isCaseInsensitive");
            m.setAccessible(true);
            boolean result = (boolean) m.invoke(set);
            assertTrue("isCaseInsensitive() should return true", result);
        } catch (Exception e) {
            fail("Reflection failed: " + e);
        }
    }

    @Test
    public void testGetNewSetReturnsNullViaSubclass() {
        ExposedCompactCILinkedSet<String> set = new ExposedCompactCILinkedSet<>();
        assertNull("getNewSet() should return null as per implementation", set.exposeGetNewSet());
    }

    /* -------------------------------------------------
       Core Set Operations – case‑insensitive behaviour
       ------------------------------------------------- */

    @Test
    public void testAddCaseInsensitiveDuplicates() {
        CompactCILinkedSet<String> set = new CompactCILinkedSet<>();
        assertTrue(set.add("Hello"));
        assertFalse("Adding a case‑insensitive duplicate should return false", set.add("hello"));
        assertEquals("Size should be 1 after duplicate add", 1, set.size());
    }

    @Test
    public void testContainsCaseInsensitive() {
        CompactCILinkedSet<String> set = new CompactCILinkedSet<>();
        set.add("World");
        assertTrue("Set should contain value irrespective of case", set.contains("world"));
        assertTrue("Set should contain value irrespective of case", set.contains("WORLD"));
    }

    @Test
    public void testRemoveCaseInsensitive() {
        CompactCILinkedSet<String> set = new CompactCILinkedSet<>();
        set.add("Test");
        assertTrue("Removing with different case should succeed", set.remove("test"));
        assertTrue("Set should be empty after removal", set.isEmpty());
    }

    @Test
    public void testAddAllPreservesCaseInsensitivity() {
        CompactCILinkedSet<String> set = new CompactCILinkedSet<>();
        List<String> items = Arrays.asList("Alpha", "beta", "ALPHA", "Beta");
        boolean changed = set.addAll(items);
        assertTrue("addAll should report change", changed);
        assertEquals("Duplicate case‑insensitive entries should be collapsed", 2, set.size());
        assertTrue(set.contains("alpha"));
        assertTrue(set.contains("BETA"));
    }

    @Test
    public void testContainsAllWithMixedCase() {
        CompactCILinkedSet<String> set = new CompactCILinkedSet<>();
        set.addAll(Arrays.asList("One", "Two", "Three"));
        List<String> query = Arrays.asList("one", "TWO");
        assertTrue("containsAll should be case‑insensitive", set.containsAll(query));
    }

    @Test
    public void testRetainAllCaseInsensitive() {
        CompactCILinkedSet<String> set = new CompactCILinkedSet<>();
        set.addAll(Arrays.asList("A", "B", "C"));
        List<String> retain = Arrays.asList("a", "c");
        boolean changed = set.retainAll(retain);
        assertTrue("retainAll should modify the set", changed);
        assertEquals("Only two elements should remain", 2, set.size());
        assertTrue(set.contains("A"));
        assertTrue(set.contains("c"));
        assertFalse(set.contains("B"));
    }

    @Test
    public void testRemoveAllCaseInsensitive() {
        CompactCILinkedSet<String> set = new CompactCILinkedSet<>();
        set.addAll(Arrays.asList("X", "Y", "Z"));
        List<String> remove = Arrays.asList("x", "z");
        boolean changed = set.removeAll(remove);
        assertTrue("removeAll should modify the set", changed);
        assertEquals("One element should remain", 1, set.size());
        assertTrue(set.contains("Y"));
    }

    @Test
    public void testClearEmptiesSet() {
        CompactCILinkedSet<Integer> set = new CompactCILinkedSet<>();
        set.addAll(Arrays.asList(1, 2, 3));
        assertFalse(set.isEmpty());
        set.clear();
        assertTrue("Set should be empty after clear()", set.isEmpty());
        assertEquals(0, set.size());
    }

    @Test
    public void testIterationOrderPreserved() {
        CompactCILinkedSet<String> set = new CompactCILinkedSet<>();
        List<String> insertionOrder = Arrays.asList("first", "second", "third");
        set.addAll(insertionOrder);
        List<String> iterated = new ArrayList<>();
        for (String s : set) {
            iterated.add(s);
        }
        assertEquals("Iteration order should follow insertion order", insertionOrder, iterated);
    }

    @Test
    public void testToArrayProducesCorrectContent() {
        CompactCILinkedSet<String> set = new CompactCILinkedSet<>();
        set.addAll(Arrays.asList("a", "b", "c"));
        Object[] array = set.toArray();
        assertArrayEquals("toArray should contain all elements", new Object[]{"a", "b", "c"}, array);
    }

    @Test
    public void testToTypedArrayProducesCorrectContent() {
        CompactCILinkedSet<String> set = new CompactCILinkedSet<>();
        set.addAll(Arrays.asList("x", "y"));
        String[] typed = set.toArray(new String[0]);
        assertArrayEquals("Typed toArray should match", new String[]{"x", "y"}, typed);
    }

    @Test
    public void testAddNullElement() {
        CompactCILinkedSet<String> set = new CompactCILinkedSet<>();
        assertTrue("Adding null should succeed (as per Set contract)", set.add(null));
        assertTrue("Set should contain null after addition", set.contains(null));
        assertEquals("Size should be 1 after adding null", 1, set.size());
        // Adding null again should be considered a duplicate
        assertFalse("Adding null a second time should return false", set.add(null));
        assertEquals("Size should remain 1", 1, set.size());
    }

    @Test
    public void testEqualsAndHashCodeContract() {
        CompactCILinkedSet<String> set1 = new CompactCILinkedSet<>();
        CompactCILinkedSet<String> set2 = new CompactCILinkedSet<>();

        set1.addAll(Arrays.asList("a", "b"));
        set2.addAll(Arrays.asList("A", "B")); // different case

        assertEquals("Sets with case‑insensitive equal contents should be equal", set1, set2);
        assertEquals("Hash codes should be equal for equal sets", set1.hashCode(), set2.hashCode());
    }

    @Test
    public void testToStringContainsElements() {
        CompactCILinkedSet<String> set = new CompactCILinkedSet<>();
        set.addAll(Arrays.asList("one", "two"));
        String s = set.toString();
        assertThat("toString should contain the element 'one'", s, containsString("one"));
        assertThat("toString should contain the element 'two'", s, containsString("two"));
    }
}
