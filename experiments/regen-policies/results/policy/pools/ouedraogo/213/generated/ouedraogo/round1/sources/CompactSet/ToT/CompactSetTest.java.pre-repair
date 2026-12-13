package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import com.cedarsoftware.util.CompactMap;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class CompactSetTest {

    /* --------------------------------------------------------------
     *  Helper subclass to trigger IllegalStateException for compactSize < 2
     * -------------------------------------------------------------- */
    private static class BadCompactSet<E> extends CompactSet<E> {
        public BadCompactSet() {
            super(CompactMap.<E, Object>builder().build()); // bypass default ctor
        }

        @Override
        protected int compactSize() {
            return 1; // illegal value
        }
    }

    /* --------------------------------------------------------------
     *  Basic construction & empty‑set behaviour
     * -------------------------------------------------------------- */
    @Test
    public void testDefaultConstructorCreatesEmptySet() {
        CompactSet<String> set = new CompactSet<>();
        assertTrue(set.isEmpty());
        assertEquals(0, set.size());
    }

    @Test(expected = NullPointerException.class)
    public void testConstructorCollectionNullThrowsNPE() {
        new CompactSet<String>((Collection<String>) null);
    }

    /* --------------------------------------------------------------
     *  add / remove / contains
     * -------------------------------------------------------------- */
    @Test
    public void testAddReturnsTrueAndFalseOnDuplicate() {
        CompactSet<String> set = new CompactSet<>();
        assertTrue(set.add("alpha"));
        assertFalse(set.add("alpha")); // duplicate
        assertEquals(1, set.size());
    }

    @Test
    public void testRemoveAndContains() {
        CompactSet<Integer> set = new CompactSet<>();
        set.add(10);
        set.add(20);
        assertTrue(set.contains(20));
        assertTrue(set.remove(20));
        assertFalse(set.contains(20));
        assertFalse(set.remove(30)); // not present
    }

    /* --------------------------------------------------------------
     *  bulk operations: addAll, containsAll, retainAll, removeAll
     * -------------------------------------------------------------- */
    @Test
    public void testAddAllAndContainsAll() {
        CompactSet<String> set = new CompactSet<>();
        List<String> list = Arrays.asList("a", "b", "c");
        assertTrue(set.addAll(list));
        assertEquals(3, set.size());
        assertTrue(set.containsAll(Arrays.asList("a", "c")));
        assertFalse(set.containsAll(Arrays.asList("a", "d")));
    }

    @Test
    public void testRetainAll() {
        CompactSet<String> set = new CompactSet<>();
        set.addAll(Arrays.asList("x", "y", "z"));
        assertTrue(set.retainAll(Arrays.asList("x", "y"))); // keep x and y
        assertEquals(2, set.size());
        assertTrue(set.contains("x"));
        assertTrue(set.contains("y"));
        assertFalse(set.contains("z"));
    }

    @Test
    public void testRemoveAll() {
        CompactSet<String> set = new CompactSet<>();
        set.addAll(Arrays.asList("one", "two", "three"));
        assertTrue(set.removeAll(Arrays.asList("two", "four"))); // only "two" is removed
        assertEquals(2, set.size());
        assertFalse(set.contains("two"));
        assertTrue(set.contains("one"));
        assertTrue(set.contains("three"));
    }

    @Test
    public void testClearEmptiesSet() {
        CompactSet<Integer> set = new CompactSet<>();
        set.addAll(Arrays.asList(1, 2, 3));
        assertFalse(set.isEmpty());
        set.clear();
        assertTrue(set.isEmpty());
        assertEquals(0, set.size());
    }

    /* --------------------------------------------------------------
     *  iterator & toArray
     * -------------------------------------------------------------- */
    @Test
    public void testIteratorReturnsAllElements() {
        CompactSet<String> set = new CompactSet<>();
        set.addAll(Arrays.asList("a", "b", "c"));
        Set<String> collected = new HashSet<>();
        for (String s : set) {
            collected.add(s);
        }
        assertEquals(new HashSet<>(Arrays.asList("a", "b", "c")), collected);
    }

    @Test
    public void testToArray() {
        CompactSet<String> set = new CompactSet<>();
        set.addAll(Arrays.asList("x", "y"));
        Object[] arr = set.toArray();
        assertThat(arr, arrayContainingInAnyOrder("x", "y"));
    }

    @Test
    public void testToArrayTyped() {
        CompactSet<Integer> set = new CompactSet<>();
        set.addAll(Arrays.asList(5, 6));
        Integer[] arr = set.toArray(new Integer[0]);
        assertThat(arr, arrayContainingInAnyOrder(5, 6));
    }

    /* --------------------------------------------------------------
     *  equals, hashCode, toString
     * -------------------------------------------------------------- */
    @Test
    public void testEqualsAndHashCode() {
        CompactSet<String> s1 = new CompactSet<>();
        CompactSet<String> s2 = new CompactSet<>();
        s1.addAll(Arrays.asList("a", "b"));
        s2.addAll(Arrays.asList("b", "a"));
        assertEquals(s1, s2);
        assertEquals(s1.hashCode(), s2.hashCode());
        assertNotEquals(s1, new HashSet<>(Arrays.asList("a"))); // different content
    }

    @Test
    public void testToStringFormat() {
        CompactSet<String> set = new CompactSet<>();
        set.addAll(Arrays.asList("one", "two"));
        String str = set.toString();
        // The toString of the backing keySet is used – it must contain both elements
        assertTrue(str.startsWith("["));
        assertTrue(str.endsWith("]"));
        assertThat(str, containsString("one"));
        assertThat(str, containsString("two"));
    }

    /* --------------------------------------------------------------
     *  Builder customisation
     * -------------------------------------------------------------- */
    @Test
    public void testBuilderCaseInsensitiveSortedOrder() {
        CompactSet<String> set = CompactSet.<String>builder()
                .caseSensitive(false)
                .sortedOrder()
                .compactSize(80)
                .build();

        // case‑insensitive: "Apple" and "apple" are considered the same
        assertTrue(set.add("Apple"));
        assertFalse(set.add("apple")); // duplicate under case‑insensitivity

        // sorted order – iterator should return elements in natural order
        set.add("Banana");
        Iterator<String> it = set.iterator();
        assertEquals("Apple", it.next());
        assertEquals("Banana", it.next());
        assertFalse(it.hasNext());
    }

    @Test
    public void testGetConfigMatchesBuilderSettings() {
        CompactSet<String> set = CompactSet.<String>builder()
                .caseSensitive(false)
                .compactSize(70)
                .insertionOrder()
                .build();

        Map<String, Object> cfg = set.getConfig();

        assertEquals(70, cfg.get(CompactMap.COMPACT_SIZE));
        assertEquals(false, cfg.get(CompactMap.CASE_SENSITIVE));
        assertEquals(CompactMap.INSERTION, cfg.get(CompactMap.ORDERING));
    }

    @Test
    public void testWithConfigOverridesPartialSettings() {
        // start with a default set (case‑sensitive, unordered)
        CompactSet<String> original = new CompactSet<>();

        Map<String, Object> newConfig = new HashMap<>();
        newConfig.put(CompactMap.CASE_SENSITIVE, false);
        newConfig.put(CompactMap.ORDERING, CompactMap.SORTED);
        // compactSize omitted – should stay at default (50)

        CompactSet<String> modified = original.withConfig(newConfig);
        Map<String, Object> cfg = modified.getConfig();

        assertEquals(CompactMap.DEFAULT_COMPACT_SIZE, cfg.get(CompactMap.COMPACT_SIZE));
        assertEquals(false, cfg.get(CompactMap.CASE_SENSITIVE));
        assertEquals(CompactMap.SORTED, cfg.get(CompactMap.ORDERING));

        // Verify behaviour change: case‑insensitive set treats "a" and "A" as same
        assertTrue(modified.add("a"));
        assertFalse(modified.add("A"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testWithConfigNullThrowsException() {
        CompactSet<String> set = new CompactSet<>();
        set.withConfig(null); // should throw
    }

    /* --------------------------------------------------------------
     *  isDefaultCompactSet verification
     * -------------------------------------------------------------- */
    @Test
    public void testIsDefaultCompactSetTrueForDefaultConstruction() {
        CompactSet<String> set = new CompactSet<>();
        assertTrue(set.isDefaultCompactSet());
    }

    /* --------------------------------------------------------------
     *  IllegalStateException when compactSize < 2
     * -------------------------------------------------------------- */
    @Test(expected = IllegalStateException.class)
    public void testIllegalStateExceptionOnInvalidCompactSize() {
        // The BadCompactSet overrides compactSize() to return 1,
        // triggering the check in the default constructor.
        new BadCompactSet<>();
    }

    /* --------------------------------------------------------------
     *  Miscellaneous edge cases
     * -------------------------------------------------------------- */
    @Test
    public void testAddNullElement() {
        CompactSet<String> set = new CompactSet<>();
        // CompactMap permits null keys – the set should mirror that behaviour.
        assertTrue(set.add(null));
        assertTrue(set.contains(null));
        assertTrue(set.remove(null));
        assertFalse(set.contains(null));
    }
}
