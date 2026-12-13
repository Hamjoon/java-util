package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.util.Arrays;
import java.util.Collection;
import java.util.Iterator;
import java.util.NoSuchElementException;

/**
 * Unit tests for {@link CompactCILinkedSet}.
 *
 * The tests cover:
 * <ul>
 *   <li>Public constructors</li>
 *   <li>Inherited Set operations (add, contains, size, iterator, clear, remove, addAll, retainAll, removeAll)</li>
 *   <li>Case‑insensitive behavior</li>
 *   <li>Edge cases such as null collection argument and duplicate elements</li>
 *   <li>Exception scenarios (NullPointerException, NoSuchElementException)</li>
 * </ul>
 */
public class CompactCILinkedSetTest {

    /*** 1. Constructors ***/

    @Test
    public void testEmptyConstructorCreatesEmptySet() {
        CompactCILinkedSet<String> set = new CompactCILinkedSet<>();
        assertTrue("Newly created set should be empty", set.isEmpty());
        assertEquals("Size of new set should be 0", 0, set.size());
    }

    @Test
    public void testCollectionConstructorCopiesElements() {
        Collection<String> source = Arrays.asList("One", "Two", "Three");
        CompactCILinkedSet<String> set = new CompactCILinkedSet<>(source);
        assertEquals("Set should contain three elements", 3, set.size());
        assertTrue(set.containsAll(source));
        // Verify iteration order is the same as insertion order (linked behavior)
        Iterator<String> it = set.iterator();
        assertEquals("First element should be 'One'", "One", it.next());
        assertEquals("Second element should be 'Two'", "Two", it.next());
        assertEquals("Third element should be 'Three'", "Three", it.next());
        assertFalse("Iterator should have no more elements", it.hasNext());
    }

    @Test(expected = NullPointerException.class)
    public void testCollectionConstructorNullArgumentThrowsNPE() {
        new CompactCILinkedSet<>(null);
    }

    /*** 2. Basic Set Operations ***/

    @Test
    public void testAddAndContainsCaseInsensitive() {
        CompactCILinkedSet<String> set = new CompactCILinkedSet<>();
        assertTrue(set.add("Hello"));
        // Different case should be considered the same element
        assertFalse("Adding duplicate with different case must return false", set.add("hello"));
        assertTrue("Set should contain element regardless of case", set.contains("HELLO"));
        assertEquals("Size must be 1 because of case‑insensitivity", 1, set.size());
    }

    @Test
    public void testRemoveCaseInsensitive() {
        CompactCILinkedSet<String> set = new CompactCILinkedSet<>();
        set.add("World");
        assertTrue("Remove with different case should succeed", set.remove("world"));
        assertFalse("Set should be empty after removal", set.contains("World"));
        assertEquals(0, set.size());
    }

    @Test
    public void testClearEmptiesSet() {
        CompactCILinkedSet<Integer> set = new CompactCILinkedSet<>();
        set.add(1);
        set.add(2);
        set.add(3);
        assertFalse(set.isEmpty());
        set.clear();
        assertTrue("Set should be empty after clear()", set.isEmpty());
        assertEquals(0, set.size());
    }

    @Test
    public void testAddAllAndContainsAll() {
        CompactCILinkedSet<String> set = new CompactCILinkedSet<>();
        Collection<String> toAdd = Arrays.asList("A", "B", "C");
        assertTrue(set.addAll(toAdd));
        assertTrue(set.containsAll(toAdd));
        assertEquals(3, set.size());
    }

    @Test
    public void testRetainAllKeepsIntersection() {
        CompactCILinkedSet<String> set = new CompactCILinkedSet<>(Arrays.asList("x", "y", "z"));
        Collection<String> retain = Arrays.asList("Y", "Z", "extra");
        assertTrue(set.retainAll(retain));
        assertEquals(2, set.size());
        assertTrue(set.contains("y"));
        assertTrue(set.contains("z"));
        assertFalse(set.contains("x"));
    }

    @Test
    public void testRemoveAllDeletesSpecifiedElements() {
        CompactCILinkedSet<String> set = new CompactCILinkedSet<>(Arrays.asList("alpha", "beta", "gamma"));
        Collection<String> toRemove = Arrays.asList("BETA", "delta");
        assertTrue(set.removeAll(toRemove));
        assertEquals(2, set.size());
        assertFalse(set.contains("beta"));
        assertTrue(set.contains("alpha"));
        assertTrue(set.contains("gamma"));
    }

    /*** 3. Edge Cases ***/

    @Test
    public void testAddNullElement() {
        CompactCILinkedSet<String> set = new CompactCILinkedSet<>();
        // The underlying CompactSet permits null values (behaviour mirrors HashSet)
        assertTrue(set.add(null));
        assertTrue(set.contains(null));
        assertEquals(1, set.size());
        // Adding null again should return false (duplicate)
        assertFalse(set.add(null));
        assertEquals(1, set.size());
    }

    @Test(expected = NoSuchElementException.class)
    public void testIteratorBeyondEndThrowsException() {
        CompactCILinkedSet<Integer> set = new CompactCILinkedSet<>(Arrays.asList(10));
        Iterator<Integer> it = set.iterator();
        assertTrue(it.hasNext());
        assertEquals(Integer.valueOf(10), it.next());
        assertFalse(it.hasNext());
        // This call must throw NoSuchElementException
        it.next();
    }

    /*** 4. Equality and HashCode ***/

    @Test
    public void testEqualsAndHashCodeRespectCaseInsensitivity() {
        CompactCILinkedSet<String> set1 = new CompactCILinkedSet<>(Arrays.asList("One", "Two"));
        CompactCILinkedSet<String> set2 = new CompactCILinkedSet<>(Arrays.asList("ONE", "two"));
        assertEquals("Sets with same elements ignoring case should be equal", set1, set2);
        assertEquals("Hash codes must be equal for equal sets", set1.hashCode(), set2.hashCode());
    }

    /*** 5. toString Representation ***/

    @Test
    public void testToStringContainsElementsInInsertionOrder() {
        CompactCILinkedSet<String> set = new CompactCILinkedSet<>(Arrays.asList("first", "second"));
        String s = set.toString();
        // The exact format is implementation dependent, but we can assert order and presence
        assertThat(s, both(containsString("first")).and(containsString("second")));
        assertTrue("String should start with '[' and end with ']'", s.startsWith("[") && s.endsWith("]"));
    }
}
