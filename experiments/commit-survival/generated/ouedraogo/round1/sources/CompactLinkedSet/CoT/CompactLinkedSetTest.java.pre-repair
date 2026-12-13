package com.cedarsoftware.util;

import org.junit.Test;
import java.util.*;
import static org.junit.Assert.*;

public class CompactLinkedSetTest {

    /*** 1. List of public methods (including inherited) ***/
    // Constructors
    //   CompactLinkedSet()
    //   CompactLinkedSet(Collection<E> other)

    // Inherited from CompactSet
    //   int size()
    //   boolean isEmpty()
    //   boolean contains(Object item)
    //   Iterator<E> iterator()
    //   boolean add(E item)
    //   boolean remove(Object item)
    //   void clear()

    /*** 2. Basic functionality tests ***/

    @Test
    public void testDefaultConstructorCreatesEmptySet() {
        CompactLinkedSet<String> set = new CompactLinkedSet<>();
        assertTrue("Set should be empty after default construction", set.isEmpty());
        assertEquals("Size should be 0", 0, set.size());
    }

    @Test
    public void testConstructorFromCollectionCopiesElements() {
        List<String> source = Arrays.asList("a", "b", "c");
        CompactLinkedSet<String> set = new CompactLinkedSet<>(source);
        assertEquals("Size should match source collection size", source.size(), set.size());
        for (String s : source) {
            assertTrue("Set should contain element from source collection: " + s, set.contains(s));
        }
    }

    @Test
    public void testAddIncreasesSizeAndReturnsTrue() {
        CompactLinkedSet<Integer> set = new CompactLinkedSet<>();
        assertTrue(set.add(1));
        assertEquals(1, set.size());
        assertTrue(set.contains(1));
    }

    @Test
    public void testAddDuplicateReturnsFalseAndSizeUnchanged() {
        CompactLinkedSet<Integer> set = new CompactLinkedSet<>();
        assertTrue(set.add(10));
        assertFalse("Adding duplicate should return false", set.add(10));
        assertEquals("Size should remain 1 after duplicate add", 1, set.size());
    }

    @Test
    public void testContainsWorksForExistingAndMissingElements() {
        CompactLinkedSet<String> set = new CompactLinkedSet<>();
        set.add("hello");
        assertTrue(set.contains("hello"));
        assertFalse(set.contains("world"));
    }

    @Test
    public void testRemoveExistingElement() {
        CompactLinkedSet<String> set = new CompactLinkedSet<>();
        set.add("x");
        assertTrue("Remove should succeed for existing element", set.remove("x"));
        assertFalse("Set should no longer contain removed element", set.contains("x"));
        assertEquals(0, set.size());
    }

    @Test
    public void testRemoveNonExistingElementReturnsFalse() {
        CompactLinkedSet<String> set = new CompactLinkedSet<>();
        set.add("present");
        assertFalse("Removing non‑existing element should return false", set.remove("absent"));
        assertEquals("Size should stay unchanged", 1, set.size());
    }

    @Test
    public void testClearEmptiesSet() {
        CompactLinkedSet<Integer> set = new CompactLinkedSet<>();
        set.add(5);
        set.add(6);
        set.clear();
        assertTrue(set.isEmpty());
        assertEquals(0, set.size());
    }

    @Test
    public void testIteratorOrderBelowCompactThreshold() {
        CompactLinkedSet<Integer> set = new CompactLinkedSet<>();
        set.add(3);
        set.add(1);
        set.add(4);
        Iterator<Integer> it = set.iterator();
        List<Integer> order = new ArrayList<>();
        while (it.hasNext()) {
            order.add(it.next());
        }
        assertEquals(Arrays.asList(3, 1, 4), order);
    }

    /*** 3. Edge cases & exception handling ***/

    @Test
    public void testAddNullElement() {
        CompactLinkedSet<String> set = new CompactLinkedSet<>();
        // CompactSet (and thus CompactLinkedSet) permits null values – verify behavior
        assertTrue(set.add(null));
        assertTrue(set.contains(null));
        assertEquals(1, set.size());
        // Removing null should work as well
        assertTrue(set.remove(null));
        assertFalse(set.contains(null));
        assertEquals(0, set.size());
    }

    @Test(expected = NullPointerException.class)
    public void testConstructorFromNullCollectionThrowsException() {
        // CompactSet constructor forwards the collection to super; a null collection should NPE
        new CompactLinkedSet<>(null);
    }

    @Test
    public void testInsertionOrderPreservedWhenSwitchingToLinkedHashSet() {
        CompactLinkedSet<Integer> set = new CompactLinkedSet<>();
        // Use protected method (accessible because test is in same package) to obtain threshold
        int threshold = set.compactSize();

        // Add exactly threshold elements – still using compact representation
        for (int i = 0; i < threshold; i++) {
            set.add(i);
        }
        // Verify order before crossing threshold
        List<Integer> before = new ArrayList<>();
        for (Integer v : set) before.add(v);
        assertEquals("Order before crossing threshold should be natural insertion order",
                generateList(0, threshold - 1), before);

        // Add one more element to trigger switch to LinkedHashSet
        set.add(threshold);
        // Verify that order of all elements (including the new one) is still insertion order
        List<Integer> after = new ArrayList<>();
        for (Integer v : set) after.add(v);
        assertEquals("Order after crossing threshold should preserve insertion order",
                generateList(0, threshold), after);
    }

    /*** Helper method to generate a list of integers from start to end inclusive ***/
    private List<Integer> generateList(int start, int end) {
        List<Integer> list = new ArrayList<>();
        for (int i = start; i <= end; i++) {
            list.add(i);
        }
        return list;
    }

    /*** 4. Additional basic tests for iterator behavior ***/

    @Test
    public void testIteratorHasNextAndNextBehavior() {
        CompactLinkedSet<String> set = new CompactLinkedSet<>();
        set.add("first");
        set.add("second");
        Iterator<String> it = set.iterator();
        assertTrue(it.hasNext());
        assertEquals("first", it.next());
        assertTrue(it.hasNext());
        assertEquals("second", it.next());
        assertFalse(it.hasNext());
    }

    @Test(expected = NoSuchElementException.class)
    public void testIteratorNextThrowsExceptionWhenNoElements() {
        CompactLinkedSet<String> set = new CompactLinkedSet<>();
        Iterator<String> it = set.iterator();
        it.next(); // should throw NoSuchElementException
    }
}
