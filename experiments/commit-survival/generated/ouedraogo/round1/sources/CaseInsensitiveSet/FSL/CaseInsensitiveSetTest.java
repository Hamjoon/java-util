package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;

public class CaseInsensitiveSetTest {

    /* ----------------------------------------------------------------------
     * Helper methods
     * ---------------------------------------------------------------------- */
    private static Set<String> asSet(String... items) {
        return new HashSet<>(Arrays.asList(items));
    }

    /* ----------------------------------------------------------------------
     * Constructor tests
     * ---------------------------------------------------------------------- */

    @Test
    public void testDefaultConstructorIsEmpty() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        assertTrue(set.isEmpty());
        assertEquals(0, set.size());
    }

    @Test
    public void testConstructorWithCollectionKeepsCaseInsensitivity() {
        List<String> list = Arrays.asList("Apple", "apple", "Banana");
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>(list);
        // "Apple" and "apple" should be considered the same element
        assertEquals(2, set.size());
        assertTrue(set.contains("APPLE"));
        assertTrue(set.contains("banana"));
        // iterator should return the first inserted form ("Apple")
        Iterator<String> it = set.iterator();
        assertEquals("Apple", it.next());
    }

    @Test
    public void testConstructorWithSortedSetUsesTreeMapInternally() {
        SortedSet<String> tree = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
        tree.addAll(Arrays.asList("c", "B", "a"));
        // The collection is a SortedSet, so the constructor will pick a TreeMap internally.
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>(tree);
        assertEquals(3, set.size());
        // Verify ordering through toString (TreeMap keySet retains natural order)
        assertEquals("[a, B, c]", set.toString());
    }

    @Test
    public void testConstructorWithBackingMapReflectsExternalChanges() {
        Map<String, Object> backing = new HashMap<>();
        List<String> source = Arrays.asList("x", "y");
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>(source, backing);
        // The backing map now contains the elements
        assertEquals(2, backing.size());
        assertTrue(backing.containsKey("x"));
        // Mutate backing map directly and see the set reflect the change
        backing.put("Z", null);
        assertTrue(set.contains("z"));
        assertEquals(3, set.size());
    }

    @Test
    public void testConstructorWithInitialCapacity() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>(10);
        assertTrue(set.isEmpty());
        set.add("one");
        assertEquals(1, set.size());
    }

    @Test
    public void testConstructorWithInitialCapacityAndLoadFactor() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>(10, 0.75f);
        set.addAll(Arrays.asList("a", "b", "c"));
        assertEquals(3, set.size());
    }

    /* ----------------------------------------------------------------------
     * Basic Set operations – add / remove / contains
     * ---------------------------------------------------------------------- */

    @Test
    public void testAddAndContainsCaseInsensitive() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        assertTrue(set.add("Hello"));
        assertFalse(set.add("hello")); // duplicate in different case
        assertEquals(1, set.size());
        assertTrue(set.contains("HELLO"));
        assertTrue(set.contains("hello"));
    }

    @Test
    public void testAddNonStringElements() {
        CaseInsensitiveSet<Object> set = new CaseInsensitiveSet<>();
        Integer i1 = 42;
        Integer i2 = 42; // equal by value
        assertTrue(set.add(i1));
        assertFalse(set.add(i2)); // duplicate integer
        assertTrue(set.contains(i1));
        assertTrue(set.contains(42));
        assertEquals(1, set.size());
    }

    @Test
    public void testRemoveAndContainsAfterRemoval() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.addAll(Arrays.asList("One", "Two", "Three"));
        assertTrue(set.remove("two")); // case‑insensitive removal
        assertFalse(set.contains("TWO"));
        assertEquals(2, set.size());
        // Removing a non‑present element returns false
        assertFalse(set.remove("four"));
    }

    @Test
    public void testNullHandling() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        assertTrue(set.add(null));
        assertTrue(set.contains(null));
        assertEquals(1, set.size());
        assertTrue(set.remove(null));
        assertFalse(set.contains(null));
        assertTrue(set.isEmpty());
    }

    /* ----------------------------------------------------------------------
     * Bulk operations – addAll, containsAll, retainAll, removeAll
     * ---------------------------------------------------------------------- */

    @Test
    public void testAddAllAndContainsAll() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        List<String> source = Arrays.asList("Alpha", "beta", "GAMMA");
        assertTrue(set.addAll(source));
        assertEquals(3, set.size());
        // containsAll should be case‑insensitive
        assertTrue(set.containsAll(Arrays.asList("ALPHA", "Beta")));
        // Adding the same collection again returns false (no change)
        assertFalse(set.addAll(source));
    }

    @Test
    public void testRetainAllKeepsOnlySpecifiedElements() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.addAll(Arrays.asList("a", "b", "c", "d"));
        // Retain using a collection with different case
        boolean changed = set.retainAll(Arrays.asList("B", "D", "e"));
        assertTrue(changed);
        assertEquals(2, set.size());
        assertTrue(set.containsAll(Arrays.asList("b", "d")));
        assertFalse(set.contains("a"));
    }

    @Test
    public void testRemoveAllRemovesSpecifiedElements() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.addAll(Arrays.asList("x", "y", "z"));
        boolean changed = set.removeAll(Arrays.asList("Y", "Z"));
        assertTrue(changed);
        assertEquals(1, set.size());
        assertTrue(set.contains("x"));
        assertFalse(set.contains("y"));
    }

    /* ----------------------------------------------------------------------
     * Equality and hashCode
     * ---------------------------------------------------------------------- */

    @Test
    public void testEqualsWithOtherSetImplementations() {
        CaseInsensitiveSet<String> ciSet = new CaseInsensitiveSet<>();
        ciSet.addAll(Arrays.asList("One", "Two"));
        Set<String> hashSet = new HashSet<>(Arrays.asList("ONE", "two"));
        assertTrue(ciSet.equals(hashSet));
        assertTrue(hashSet.equals(ciSet)); // HashSet's equals uses containsAll as well
    }

    @Test
    public void testEqualsReflexiveAndNull() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.add("test");
        assertTrue(set.equals(set));
        assertFalse(set.equals(null));
        assertFalse(set.equals("not a set"));
    }

    @Test
    public void testHashCodeIsCaseInsensitiveForStrings() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.addAll(Arrays.asList("AbC", "def"));
        int expected = StringUtilities.hashCodeIgnoreCase("AbC") + StringUtilities.hashCodeIgnoreCase("def");
        assertEquals(expected, set.hashCode());
    }

    @Test
    public void testHashCodeIgnoresNullsAndNonStrings() {
        CaseInsensitiveSet<Object> set = new CaseInsensitiveSet<>();
        set.add("foo");
        set.add(null);
        set.add(123);
        int expected = StringUtilities.hashCodeIgnoreCase("foo") + Integer.valueOf(123).hashCode();
        assertEquals(expected, set.hashCode());
    }

    /* ----------------------------------------------------------------------
     * toArray, iterator, toString, clear
     * ---------------------------------------------------------------------- */

    @Test
    public void testToArrayAndGenericToArray() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.addAll(Arrays.asList("a", "b"));
        Object[] arr = set.toArray();
        assertArrayEquals(new Object[]{"a", "b"}, arr);

        String[] strArr = set.toArray(new String[0]);
        assertArrayEquals(new String[]{"a", "b"}, strArr);
    }

    @Test
    public void testIteratorPreservesOriginalCase() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.addAll(Arrays.asList("First", "second"));
        List<String> iterated = new ArrayList<>();
        for (String s : set) {
            iterated.add(s);
        }
        // The first inserted form for each distinct case‑insensitive value should be returned
        assertEquals(Arrays.asList("First", "second"), iterated);
    }

    @Test
    public void testToStringShowsUnderlyingKeySet() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.addAll(Arrays.asList("X", "Y"));
        // The toString format comes from the underlying keySet's toString()
        assertEquals("[X, Y]", set.toString());
    }

    @Test
    public void testClearEmptiesSet() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.addAll(Arrays.asList("one", "two"));
        assertFalse(set.isEmpty());
        set.clear();
        assertTrue(set.isEmpty());
        assertEquals(0, set.size());
    }

    /* ----------------------------------------------------------------------
     * Deprecated plus / minus methods
     * ---------------------------------------------------------------------- */

    @Test
    public void testMinusIterableRemovesElements() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.addAll(Arrays.asList("a", "b", "c"));
        set.minus(Arrays.asList("B", "c"));
        assertEquals(1, set.size());
        assertTrue(set.contains("a"));
        assertFalse(set.contains("b"));
    }

    @Test
    public void testMinusSingleElementRemovesIt() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.addAll(Arrays.asList("alpha", "beta"));
        set.minus("ALPHA");
        assertEquals(1, set.size());
        assertFalse(set.contains("alpha"));
    }

    @Test
    public void testPlusIterableAddsElements() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.add("one");
        set.plus(Arrays.asList("TWO", "three"));
        assertEquals(3, set.size());
        assertTrue(set.containsAll(Arrays.asList("one", "two", "THREE")));
    }

    @Test
    public void testPlusSingleObjectAddsIt() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.plus("single");
        assertTrue(set.contains("SINGLE"));
        assertEquals(1, set.size());
    }
}
