package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.util.*;

public class CompactLinkedSetTest {

    /* ----------------------------------------------------------------------
     *  1.  Public API extraction (for reference in the test suite)
     * ----------------------------------------------------------------------
     *
     * Constructors
     *   CompactLinkedSet()
     *   CompactLinkedSet(Collection<E> other)
     *
     * Inherited public methods from CompactSet<E> (Set<E>)
     *   boolean isDefaultCompactSet()
     *   int size()
     *   boolean isEmpty()
     *   boolean contains(Object o)
     *   boolean add(E e)
     *   boolean remove(Object o)
     *   void clear()
     *   boolean containsAll(Collection<?> c)
     *   boolean addAll(Collection<? extends E> c)
     *   boolean retainAll(Collection<?> c)
     *   boolean removeAll(Collection<?> c)
     *   Iterator<E> iterator()
     *   Object[] toArray()
     *   <T> T[] toArray(T[] a)
     *   boolean equals(Object o)
     *   int hashCode()
     *   String toString()
     *   static <E> CompactSet.Builder<E> builder()
     *   protected int compactSize()
     *   protected boolean isCaseInsensitive()
     *   protected Set<E> getNewSet()
     *   Map<String, Object> getConfig()
     *   CompactSet<E> withConfig(Map<String, Object> config)
     */

    /* ----------------------------------------------------------------------
     *  2.  Basic functionality tests (one test per public method)
     * ---------------------------------------------------------------------- */

    @Test
    public void testDefaultConstructorCreatesEmptySet() {
        CompactLinkedSet<String> set = new CompactLinkedSet<>();
        assertTrue("New set should be empty", set.isEmpty());
        assertEquals("Size should be 0", 0, set.size());
    }

    @Test
    public void testCollectionConstructorCopiesElements() {
        List<String> source = Arrays.asList("One", "Two", "Three");
        CompactLinkedSet<String> set = new CompactLinkedSet<>(source);
        assertEquals("Size must match source size", source.size(), set.size());
        assertTrue(set.containsAll(source));
    }

    @Test(expected = NullPointerException.class)
    public void testCollectionConstructorNullArgumentThrowsNPE() {
        new CompactLinkedSet<String>(null);
    }

    @Test
    public void testAddAndContains() {
        CompactLinkedSet<String> set = new CompactLinkedSet<>();
        assertTrue(set.add("Alpha"));
        assertTrue(set.contains("Alpha"));
        assertFalse(set.add("Alpha")); // duplicate (case‑sensitive same)
        assertEquals(1, set.size());
    }

    @Test
    public void testCaseInsensitiveAddAndContains() {
        CompactLinkedSet<String> set = new CompactLinkedSet<>();
        assertTrue(set.add("Beta"));
        // because the set is case‑insensitive, "beta" is considered equal
        assertFalse(set.add("beta"));
        assertTrue(set.contains("BETA"));
        assertEquals(1, set.size());
    }

    @Test
    public void testRemove() {
        CompactLinkedSet<String> set = new CompactLinkedSet<>();
        set.add("Gamma");
        assertTrue(set.remove("Gamma"));
        assertFalse(set.contains("Gamma"));
        assertTrue(set.isEmpty());
    }

    @Test
    public void testCaseInsensitiveRemove() {
        CompactLinkedSet<String> set = new CompactLinkedSet<>();
        set.add("Delta");
        assertTrue(set.remove("delta")); // different case, should succeed
        assertTrue(set.isEmpty());
    }

    @Test
    public void testClear() {
        CompactLinkedSet<String> set = new CompactLinkedSet<>();
        set.addAll(Arrays.asList("a", "b", "c"));
        assertFalse(set.isEmpty());
        set.clear();
        assertTrue(set.isEmpty());
        assertEquals(0, set.size());
    }

    @Test
    public void testContainsAll() {
        CompactLinkedSet<String> set = new CompactLinkedSet<>();
        set.addAll(Arrays.asList("one", "two", "three"));
        List<String> subset = Arrays.asList("ONE", "Two");
        assertTrue(set.containsAll(subset));
    }

    @Test
    public void testAddAll() {
        CompactLinkedSet<String> set = new CompactLinkedSet<>();
        List<String> toAdd = Arrays.asList("x", "y", "X"); // "x" and "X" are duplicates case‑insensitively
        assertTrue(set.addAll(toAdd));
        assertEquals(2, set.size());
        assertTrue(set.contains("x"));
        assertTrue(set.contains("y"));
    }

    @Test
    public void testRetainAll() {
        CompactLinkedSet<String> set = new CompactLinkedSet<>();
        set.addAll(Arrays.asList("a", "b", "c"));
        List<String> retain = Arrays.asList("A", "C"); // case‑insensitive retain
        assertTrue(set.retainAll(retain));
        assertEquals(2, set.size());
        assertTrue(set.contains("a"));
        assertTrue(set.contains("c"));
        assertFalse(set.contains("b"));
    }

    @Test
    public void testRemoveAll() {
        CompactLinkedSet<String> set = new CompactLinkedSet<>();
        set.addAll(Arrays.asList("p", "q", "r"));
        List<String> toRemove = Arrays.asList("Q", "R");
        assertTrue(set.removeAll(toRemove));
        assertEquals(1, set.size());
        assertTrue(set.contains("p"));
        assertFalse(set.contains("q"));
        assertFalse(set.contains("r"));
    }

    @Test
    public void testIteratorOrderPreservesInsertion() {
        CompactLinkedSet<String> set = new CompactLinkedSet<>();
        set.addAll(Arrays.asList("first", "second", "third"));
        Iterator<String> it = set.iterator();
        assertEquals("first", it.next());
        assertEquals("second", it.next());
        assertEquals("third", it.next());
        assertFalse(it.hasNext());
    }

    @Test
    public void testToArrayObject() {
        CompactLinkedSet<String> set = new CompactLinkedSet<>();
        set.addAll(Arrays.asList("one", "two"));
        Object[] array = set.toArray();
        assertArrayEquals(new Object[]{"one", "two"}, array);
    }

    @Test
    public void testToArrayTyped() {
        CompactLinkedSet<String> set = new CompactLinkedSet<>();
        set.addAll(Arrays.asList("alpha", "beta"));
        String[] a = new String[0];
        String[] array = set.toArray(a);
        assertArrayEquals(new String[]{"alpha", "beta"}, array);
    }

    @Test
    public void testEqualsAndHashCode() {
        CompactLinkedSet<String> s1 = new CompactLinkedSet<>();
        CompactLinkedSet<String> s2 = new CompactLinkedSet<>();
        s1.addAll(Arrays.asList("A", "B"));
        s2.addAll(Arrays.asList("a", "b"));
        assertEquals(s1, s2);
        assertEquals(s1.hashCode(), s2.hashCode());
    }

    @Test
    public void testToStringContainsElements() {
        CompactLinkedSet<String> set = new CompactLinkedSet<>();
        set.addAll(Arrays.asList("x", "y"));
        String str = set.toString();
        assertThat(str, allOf(containsString("x"), containsString("y")));
    }

    @Test
    public void testGetConfigAndWithConfig() {
        CompactLinkedSet<String> set = new CompactLinkedSet<>();
        Map<String, Object> config = new HashMap<>();
        config.put("dummy", "value");
        CompactSet<String> newSet = set.withConfig(config);
        assertNotNull(newSet);
        assertEquals("value", newSet.getConfig().get("dummy"));
    }

    @Test
    public void testIsDefaultCompactSet() {
        CompactLinkedSet<String> set = new CompactLinkedSet<>();
        // The default implementation of CompactSet.isDefaultCompactSet() returns true
        // for a freshly created set (no custom config).  This assertion documents that
        // expectation.
        assertTrue(set.isDefaultCompactSet());
    }

    /* ----------------------------------------------------------------------
     *  3.  Edge‑case & exception tests
     * ---------------------------------------------------------------------- */

    @Test(expected = IllegalArgumentException.class)
    public void testIllegalCompactSizeThrowsException() throws Exception {
        // The only way to trigger the IllegalArgumentException in the constructor
        // is to create a subclass of CompactSet with a compactSize() < 2.
        // Since we cannot subclass (the library forbids mocking/subclassing),
        // we use reflection to invoke the protected constructor with a
        // deliberately broken CompactMap (compactSize = 1).
        java.lang.reflect.Constructor<CompactSet> ctor =
                CompactSet.class.getDeclaredConstructor(CompactMap.class);
        ctor.setAccessible(true);
        CompactMap<String, Object> badMap = CompactMap.createSimpleMap(true, 1, CompactMap.INSERTION);
        ctor.newInstance(badMap);
    }

    @Test
    public void testAddNullElement() {
        CompactLinkedSet<String> set = new CompactLinkedSet<>();
        try {
            set.add(null);
            // If the implementation permits null, the size should increase.
            assertTrue(set.contains(null));
        } catch (NullPointerException | IllegalArgumentException e) {
            // Acceptable behaviour – the set rejects null keys.
            assertTrue(set.isEmpty());
        }
    }

    @Test
    public void testAddAllWithNullCollectionThrowsNPE() {
        CompactLinkedSet<String> set = new CompactLinkedSet<>();
        try {
            set.addAll(null);
            fail("addAll(null) should throw NullPointerException");
        } catch (NullPointerException e) {
            // expected
        }
    }

    @Test
    public void testRemoveNonExistingElementReturnsFalse() {
        CompactLinkedSet<String> set = new CompactLinkedSet<>();
        set.add("present");
        assertFalse(set.remove("absent"));
    }

    @Test
    public void testRetainAllWithEmptyCollectionClearsSet() {
        CompactLinkedSet<String> set = new CompactLinkedSet<>();
        set.addAll(Arrays.asList("a", "b"));
        assertTrue(set.retainAll(Collections.emptyList()));
        assertTrue(set.isEmpty());
    }

    @Test
    public void testEqualsWithDifferentImplementation() {
        CompactLinkedSet<String> linkedSet = new CompactLinkedSet<>();
        linkedSet.addAll(Arrays.asList("x", "y"));
        Set<String> hashSet = new LinkedHashSet<>(Arrays.asList("X", "Y"));
        // Equality should be based on Set semantics (size and elements) and be case‑insensitive.
        assertEquals(linkedSet, hashSet);
        assertEquals(hashSet, linkedSet);
    }

    @Test
    public void testIteratorRemoveUnsupported() {
        CompactLinkedSet<String> set = new CompactLinkedSet<>();
        set.add("elem");
        Iterator<String> it = set.iterator();
        it.next();
        try {
            it.remove();
            fail("Iterator.remove() should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException e) {
            // Expected – CompactLinkedSet iterator is immutable.
        }
    }
}
