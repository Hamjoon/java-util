package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import java.util.*;

public class CompactLinkedSetTest {

    /**
     * Helper subclass to expose the protected {@code isCaseInsensitive()} method.
     */
    private static class ExposedCompactLinkedSet<E> extends CompactLinkedSet<E> {
        public ExposedCompactLinkedSet() {
            super();
        }
        public ExposedCompactLinkedSet(Collection<E> c) {
            super(c);
        }
        public boolean exposeIsCaseInsensitive() {
            return super.isCaseInsensitive();
        }
    }

    /* --------------------------------------------------------------------- */
    /*  List of public constructors and methods (inherited from CompactSet) */
    /* --------------------------------------------------------------------- */
    // Constructors
    //   CompactLinkedSet()
    //   CompactLinkedSet(Collection<E> other)

    // Inherited public methods (selected, all are exercised in tests)
    //   int size()
    //   boolean isEmpty()
    //   boolean contains(Object o)
    //   boolean add(E e)
    //   boolean remove(Object o)
    //   void clear()
    //   boolean containsAll(Collection<?> c)
    //   boolean addAll(Collection<? extends E> c)
    //   boolean retainAll(Collection<?> c)
    //   boolean removeAll(Collection<?> c)
    //   Iterator<E> iterator()
    //   Object[] toArray()
    //   <T> T[] toArray(T[] a)
    //   boolean equals(Object o)
    //   int hashCode()
    //   String toString()

    /* --------------------------------------------------------------------- */
    /*  Basic functionality tests                                            */
    /* --------------------------------------------------------------------- */

    @Test
    public void testDefaultConstructorCreatesEmptySet() {
        CompactLinkedSet<String> set = new CompactLinkedSet<>();
        assertTrue("New set should be empty", set.isEmpty());
        assertEquals("Size should be 0", 0, set.size());
    }

    @Test
    public void testConstructorWithCollectionCopiesElements() {
        List<String> source = Arrays.asList("one", "two", "three");
        CompactLinkedSet<String> set = new CompactLinkedSet<>(source);
        assertEquals("Size should match source size", source.size(), set.size());
        for (String s : source) {
            assertTrue("Set should contain element from source: " + s, set.contains(s));
        }
    }

    @Test(expected = NullPointerException.class)
    public void testConstructorWithNullCollectionThrowsNPE() {
        new CompactLinkedSet<>(null);
    }

    @Test
    public void testAddAndContains() {
        CompactLinkedSet<Integer> set = new CompactLinkedSet<>();
        assertTrue("Add should return true for new element", set.add(10));
        assertTrue("Set should contain added element", set.contains(10));
        assertEquals("Size should be 1 after add", 1, set.size());
    }

    @Test
    public void testAddDuplicateReturnsFalseAndSizeUnchanged() {
        CompactLinkedSet<String> set = new CompactLinkedSet<>();
        assertTrue(set.add("dup"));
        assertFalse("Adding duplicate should return false", set.add("dup"));
        assertEquals("Size should remain 1 after duplicate add", 1, set.size());
    }

    @Test
    public void testCaseSensitivity() {
        CompactLinkedSet<String> set = new CompactLinkedSet<>();
        set.add("Apple");
        assertTrue("Set should contain exact case", set.contains("Apple"));
        assertFalse("Set should NOT contain different case", set.contains("APPLE"));
    }

    @Test
    public void testRemove() {
        CompactLinkedSet<String> set = new CompactLinkedSet<>();
        set.add("removeMe");
        assertTrue("Remove should succeed for existing element", set.remove("removeMe"));
        assertFalse("Set should no longer contain removed element", set.contains("removeMe"));
        assertEquals("Size should be 0 after removal", 0, set.size());
    }

    @Test
    public void testRemoveNonExistingElement() {
        CompactLinkedSet<String> set = new CompactLinkedSet<>();
        set.add("present");
        assertFalse("Removing non‑existing element should return false", set.remove("absent"));
        assertEquals("Size should stay unchanged", 1, set.size());
    }

    @Test
    public void testClear() {
        CompactLinkedSet<Integer> set = new CompactLinkedSet<>();
        set.addAll(Arrays.asList(1, 2, 3));
        set.clear();
        assertTrue("Set should be empty after clear", set.isEmpty());
        assertEquals("Size should be 0 after clear", 0, set.size());
    }

    @Test
    public void testContainsAll() {
        CompactLinkedSet<String> set = new CompactLinkedSet<>();
        set.addAll(Arrays.asList("a", "b", "c"));
        List<String> sub = Arrays.asList("a", "c");
        assertTrue("Set should contain all elements of sub collection", set.containsAll(sub));
        List<String> notSub = Arrays.asList("a", "d");
        assertFalse("Set should NOT contain all elements when one is missing", set.containsAll(notSub));
    }

    @Test
    public void testAddAll() {
        CompactLinkedSet<String> set = new CompactLinkedSet<>();
        List<String> toAdd = Arrays.asList("x", "y", "z");
        assertTrue("addAll should return true when new elements are added", set.addAll(toAdd));
        assertEquals("Size should equal number of added elements", toAdd.size(), set.size());

        // Adding again should return false (nothing new)
        assertFalse("addAll with all duplicates should return false", set.addAll(toAdd));
        assertEquals("Size should stay the same after duplicate addAll", toAdd.size(), set.size());
    }

    @Test
    public void testRetainAll() {
        CompactLinkedSet<Integer> set = new CompactLinkedSet<>();
        set.addAll(Arrays.asList(1, 2, 3, 4));
        List<Integer> retain = Arrays.asList(2, 4);
        assertTrue("retainAll should modify the set when elements are removed", set.retainAll(retain));
        assertEquals("Size should be 2 after retainAll", 2, set.size());
        assertTrue(set.containsAll(retain));
        assertFalse(set.contains(1));
        assertFalse(set.contains(3));

        // Retaining the same collection again should return false (no change)
        assertFalse("retainAll with no actual change should return false", set.retainAll(retain));
    }

    @Test
    public void testRemoveAll() {
        CompactLinkedSet<String> set = new CompactLinkedSet<>();
        set.addAll(Arrays.asList("a", "b", "c", "d"));
        List<String> toRemove = Arrays.asList("b", "c");
        assertTrue("removeAll should return true when elements are removed", set.removeAll(toRemove));
        assertEquals("Size should be 2 after removal", 2, set.size());
        assertFalse(set.contains("b"));
        assertFalse(set.contains("c"));
        assertTrue(set.contains("a"));
        assertTrue(set.contains("d"));

        // Removing again should return false (nothing left to remove)
        assertFalse("removeAll with no matching elements should return false", set.removeAll(toRemove));
    }

    @Test
    public void testIteratorOrderPreservesInsertionOrder() {
        CompactLinkedSet<String> set = new CompactLinkedSet<>();
        List<String> insertion = Arrays.asList("first", "second", "third");
        set.addAll(insertion);
        Iterator<String> it = set.iterator();
        List<String> iterated = new ArrayList<>();
        while (it.hasNext()) {
            iterated.add(it.next());
        }
        assertEquals("Iterator should preserve insertion order", insertion, iterated);
    }

    @Test
    public void testIteratorRemove() {
        CompactLinkedSet<Integer> set = new CompactLinkedSet<>();
        set.addAll(Arrays.asList(1, 2, 3));
        Iterator<Integer> it = set.iterator();
        while (it.hasNext()) {
            Integer val = it.next();
            if (val.equals(2)) {
                it.remove();
            }
        }
        assertFalse("Element 2 should have been removed via iterator", set.contains(2));
        assertEquals("Size should be 2 after iterator remove", 2, set.size());
    }

    @Test
    public void testToArray() {
        CompactLinkedSet<String> set = new CompactLinkedSet<>();
        set.addAll(Arrays.asList("a", "b", "c"));
        Object[] arr = set.toArray();
        assertArrayEquals("toArray should return all elements", new Object[]{"a", "b", "c"}, arr);
    }

    @Test
    public void testToArrayTyped() {
        CompactLinkedSet<String> set = new CompactLinkedSet<>();
        set.addAll(Arrays.asList("x", "y"));
        String[] a = new String[0];
        String[] result = set.toArray(a);
        assertArrayEquals("Typed toArray should return correct elements", new String[]{"x", "y"}, result);
    }

    @Test
    public void testEqualsAndHashCode() {
        CompactLinkedSet<String> set1 = new CompactLinkedSet<>();
        CompactLinkedSet<String> set2 = new CompactLinkedSet<>();
        set1.addAll(Arrays.asList("a", "b"));
        set2.addAll(Arrays.asList("b", "a"));
        assertTrue("Sets with same elements should be equal", set1.equals(set2));
        assertEquals("Equal sets must have same hashCode", set1.hashCode(), set2.hashCode());

        set2.add("c");
        assertFalse("Sets with different elements should not be equal", set1.equals(set2));
    }

    @Test
    public void testAddNullElement() {
        CompactLinkedSet<String> set = new CompactLinkedSet<>();
        assertTrue("Adding null should succeed", set.add(null));
        assertTrue("Set should contain null after addition", set.contains(null));
        assertEquals("Size should be 1 after adding null", 1, set.size());

        // Adding null again should be treated as duplicate
        assertFalse("Adding null a second time should return false", set.add(null));
        assertEquals("Size should remain 1 after duplicate null add", 1, set.size());
    }

    @Test
    public void testProtectedIsCaseInsensitiveViaSubclass() {
        ExposedCompactLinkedSet<String> set = new ExposedCompactLinkedSet<>();
        assertTrue("isCaseInsensitive() should return true as declared", set.exposeIsCaseInsensitive());
    }

    /* --------------------------------------------------------------------- */
    /*  Edge case / exception handling tests                                 */
    /* --------------------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void testAddAllWithNullCollectionThrowsNPE() {
        CompactLinkedSet<String> set = new CompactLinkedSet<>();
        set.addAll(null);
    }

    @Test(expected = NullPointerException.class)
    public void testContainsAllWithNullCollectionThrowsNPE() {
        CompactLinkedSet<String> set = new CompactLinkedSet<>();
        set.containsAll(null);
    }

    @Test(expected = NullPointerException.class)
    public void testRemoveAllWithNullCollectionThrowsNPE() {
        CompactLinkedSet<String> set = new CompactLinkedSet<>();
        set.removeAll(null);
    }

    @Test(expected = NullPointerException.class)
    public void testRetainAllWithNullCollectionThrowsNPE() {
        CompactLinkedSet<String> set = new CompactLinkedSet<>();
        set.retainAll(null);
    }

    @Test
    public void testToStringNotNull() {
        CompactLinkedSet<Integer> set = new CompactLinkedSet<>();
        set.addAll(Arrays.asList(1, 2, 3));
        String str = set.toString();
        assertNotNull("toString should never return null", str);
        assertThat("toString should contain the elements", str, containsString("1"));
        assertThat(str, containsString("2"));
        assertThat(str, containsString("3"));
    }
}
