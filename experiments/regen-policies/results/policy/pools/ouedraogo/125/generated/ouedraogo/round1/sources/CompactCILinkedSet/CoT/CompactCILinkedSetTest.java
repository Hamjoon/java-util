package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.*;

public class CompactCILinkedSetTest {

    /*** PUBLIC METHODS (including inherited) ***/
    // Constructors
    //   CompactCILinkedSet()
    //   CompactCILinkedSet(Collection<E> other)

    // Inherited from CompactSet (and Set)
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

    /* -------------------------------------------------
     * Basic functionality tests for each public method
     * ------------------------------------------------- */

    @Test
    public void testDefaultConstructor_isEmptyAndSizeZero() {
        CompactCILinkedSet<String> set = new CompactCILinkedSet<>();
        assertTrue(set.isEmpty());
        assertEquals(0, set.size());
    }

    @Test
    public void testConstructorWithCollection_populatesSet() {
        List<String> source = Arrays.asList("One", "Two", "Three");
        CompactCILinkedSet<String> set = new CompactCILinkedSet<>(source);
        assertEquals(3, set.size());
        assertTrue(set.containsAll(source));
    }

    @Test(expected = NullPointerException.class)
    public void testConstructorWithNullCollection_throwsNPE() {
        new CompactCILinkedSet<String>(null);
    }

    @Test
    public void testAdd_andContains_caseInsensitive() {
        CompactCILinkedSet<String> set = new CompactCILinkedSet<>();
        assertTrue(set.add("Apple"));
        // second add with different case should be ignored (duplicate)
        assertFalse(set.add("apple"));
        assertTrue(set.contains("APPLE"));
        assertEquals(1, set.size());
    }

    @Test
    public void testRemove_caseInsensitive() {
        CompactCILinkedSet<String> set = new CompactCILinkedSet<>();
        set.add("Banana");
        assertTrue(set.remove("BANANA"));
        assertFalse(set.contains("banana"));
        assertTrue(set.isEmpty());
    }

    @Test
    public void testClear_andIsEmpty() {
        CompactCILinkedSet<Integer> set = new CompactCILinkedSet<>();
        set.add(1);
        set.add(2);
        set.clear();
        assertTrue(set.isEmpty());
        assertEquals(0, set.size());
    }

    @Test
    public void testContainsAll_andAddAll() {
        CompactCILinkedSet<String> set = new CompactCILinkedSet<>();
        List<String> list = Arrays.asList("x", "y", "z");
        assertTrue(set.addAll(list));
        assertTrue(set.containsAll(list));
        // addAll with already present elements should return false (no change)
        assertFalse(set.addAll(list));
    }

    @Test
    public void testRetainAll() {
        CompactCILinkedSet<String> set = new CompactCILinkedSet<>();
        set.addAll(Arrays.asList("a", "b", "c", "d"));
        // retain only a and C (different case)
        assertTrue(set.retainAll(Arrays.asList("A", "c")));
        assertEquals(2, set.size());
        assertTrue(set.contains("a"));
        assertTrue(set.contains("C"));
        assertFalse(set.contains("b"));
    }

    @Test
    public void testRemoveAll() {
        CompactCILinkedSet<String> set = new CompactCILinkedSet<>();
        set.addAll(Arrays.asList("p", "q", "r"));
        assertTrue(set.removeAll(Arrays.asList("Q", "s"))); // removes "q"
        assertEquals(2, set.size());
        assertFalse(set.contains("q"));
        assertTrue(set.contains("p"));
        assertTrue(set.contains("r"));
    }

    @Test
    public void testIterator_preservesInsertionOrder() {
        CompactCILinkedSet<String> set = new CompactCILinkedSet<>();
        List<String> insertionOrder = Arrays.asList("first", "second", "third");
        set.addAll(insertionOrder);
        Iterator<String> it = set.iterator();
        List<String> iterated = new ArrayList<>();
        while (it.hasNext()) {
            iterated.add(it.next());
        }
        assertEquals(insertionOrder, iterated);
    }

    @Test
    public void testToArray_andToArrayTyped() {
        CompactCILinkedSet<Integer> set = new CompactCILinkedSet<>();
        set.addAll(Arrays.asList(10, 20, 30));

        Object[] objArray = set.toArray();
        assertArrayEquals(new Object[]{10, 20, 30}, objArray);

        Integer[] typedArray = set.toArray(new Integer[0]);
        assertArrayEquals(new Integer[]{10, 20, 30}, typedArray);
    }

    @Test
    public void testEquals_andHashCode() {
        CompactCILinkedSet<String> set1 = new CompactCILinkedSet<>();
        CompactCILinkedSet<String> set2 = new CompactCILinkedSet<>();
        set1.addAll(Arrays.asList("alpha", "beta"));
        set2.addAll(Arrays.asList("ALPHA", "BETA")); // different case, should be equal

        assertEquals(set1, set2);
        assertEquals(set1.hashCode(), set2.hashCode());
    }

    @Test
    public void testToString_containsElements() {
        CompactCILinkedSet<String> set = new CompactCILinkedSet<>();
        set.addAll(Arrays.asList("x", "y"));
        String s = set.toString();
        // The exact format is not specified; we just check that it contains the elements
        assertThat(s, both(containsString("x")).and(containsString("y")));
    }

    /* -------------------------------------------------
     * Edge case & exception handling tests
     * ------------------------------------------------- */

    @Test
    public void testAddNullElement() {
        CompactCILinkedSet<String> set = new CompactCILinkedSet<>();
        // CompactSet allows null values (behaviour similar to HashSet). Verify that null can be added.
        assertTrue(set.add(null));
        assertTrue(set.contains(null));
        assertEquals(1, set.size());
        // Adding null again should return false (duplicate)
        assertFalse(set.add(null));
    }

    @Test
    public void testAddAllWithNullCollection_throwsNPE() {
        CompactCILinkedSet<String> set = new CompactCILinkedSet<>();
        try {
            set.addAll(null);
            fail("Expected NullPointerException");
        } catch (NullPointerException e) {
            // expected
        }
    }

    @Test
    public void testContainsNull_whenNotPresent() {
        CompactCILinkedSet<String> set = new CompactCILinkedSet<>();
        assertFalse(set.contains(null));
    }

    @Test
    public void testRemoveNull_whenNotPresent() {
        CompactCILinkedSet<String> set = new CompactCILinkedSet<>();
        assertFalse(set.remove(null));
    }

    @Test
    public void testRetainAllWithEmptyCollection_clearsSet() {
        CompactCILinkedSet<String> set = new CompactCILinkedSet<>();
        set.addAll(Arrays.asList("a", "b"));
        assertTrue(set.retainAll(Collections.emptyList()));
        assertTrue(set.isEmpty());
    }

    @Test
    public void testRemoveAllWithEmptyCollection_noChange() {
        CompactCILinkedSet<String> set = new CompactCILinkedSet<>();
        set.addAll(Arrays.asList("m", "n"));
        assertFalse(set.removeAll(Collections.emptyList()));
        assertEquals(2, set.size());
    }

    @Test
    public void testAddAllWithDuplicates_caseInsensitive() {
        CompactCILinkedSet<String> set = new CompactCILinkedSet<>();
        List<String> dupes = Arrays.asList("dog", "Dog", "DOG");
        assertTrue(set.addAll(dupes)); // first addition adds the element
        assertEquals(1, set.size());
        // second call should return false because nothing new is added
        assertFalse(set.addAll(dupes));
    }

    @Test
    public void testIteratorRemoveFunctionality() {
        CompactCILinkedSet<String> set = new CompactCILinkedSet<>();
        set.addAll(Arrays.asList("one", "two", "three"));
        Iterator<String> it = set.iterator();
        while (it.hasNext()) {
            String val = it.next();
            if ("TWO".equalsIgnoreCase(val)) {
                it.remove(); // remove via iterator
            }
        }
        assertFalse(set.contains("two"));
        assertEquals(2, set.size());
    }
}
