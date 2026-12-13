package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.*;

public class CompactSetTest {

    /* -------------------------------------------------------------
     *  Helper methods
     * ------------------------------------------------------------- */
    private CompactSet<String> createDefaultSet() {
        return new CompactSet<>();
    }

    private CompactSet<String> createSetWithElements(String... elems) {
        CompactSet<String> set = new CompactSet<>();
        Collections.addAll(set, elems);
        return set;
    }

    /* -------------------------------------------------------------
     *  Constructor & isDefaultCompactSet()
     * ------------------------------------------------------------- */
    @Test
    public void testDefaultConstructor_isDefaultCompactSet_true() {
        CompactSet<String> set = new CompactSet<>();
        assertTrue("A freshly created default CompactSet should be default", set.isDefaultCompactSet());
    }

    @Test(expected = NullPointerException.class)
    public void testCollectionConstructor_nullCollection_throwsNPE() {
        new CompactSet<String>((Collection<String>) null);
    }

    @Test
    public void testCollectionConstructor_copiesElements() {
        List<String> list = Arrays.asList("a", "b", "c");
        CompactSet<String> set = new CompactSet<>(list);
        assertEquals(3, set.size());
        assertTrue(set.containsAll(list));
    }

    /* -------------------------------------------------------------
     *  Basic Set operations
     * ------------------------------------------------------------- */
    @Test
    public void testAdd_contains_remove() {
        CompactSet<String> set = new CompactSet<>();
        assertTrue(set.add("one"));
        assertTrue(set.contains("one"));
        assertTrue(set.remove("one"));
        assertFalse(set.contains("one"));
    }

    @Test
    public void testAdd_duplicateReturnsFalse() {
        CompactSet<String> set = new CompactSet<>();
        assertTrue(set.add("dup"));
        assertFalse("Adding a duplicate element must return false", set.add("dup"));
        assertEquals(1, set.size());
    }

    @Test
    public void testRemove_nonExisting_returnsFalse() {
        CompactSet<String> set = new CompactSet<>();
        set.add("x");
        assertFalse(set.remove("y"));
    }

    @Test
    public void testClear_and_isEmpty() {
        CompactSet<Integer> set = new CompactSet<>();
        set.addAll(Arrays.asList(1, 2, 3));
        assertFalse(set.isEmpty());
        set.clear();
        assertTrue(set.isEmpty());
        assertEquals(0, set.size());
    }

    @Test
    public void testAddAll_and_containsAll() {
        CompactSet<String> set = new CompactSet<>();
        List<String> items = Arrays.asList("a", "b", "c", "a"); // duplicate "a"
        assertTrue(set.addAll(items));
        assertEquals(3, set.size());
        assertTrue(set.containsAll(Arrays.asList("a", "b", "c")));
    }

    @Test
    public void testRetainAll() {
        CompactSet<String> set = createSetWithElements("a", "b", "c", "d");
        assertTrue(set.retainAll(Arrays.asList("b", "c", "x")));
        assertEquals(2, set.size());
        assertTrue(set.containsAll(Arrays.asList("b", "c")));
        assertFalse(set.contains("a"));
        assertFalse(set.contains("d"));
    }

    @Test
    public void testRemoveAll() {
        CompactSet<String> set = createSetWithElements("a", "b", "c", "d");
        assertTrue(set.removeAll(Arrays.asList("b", "c", "x")));
        assertEquals(2, set.size());
        assertTrue(set.containsAll(Arrays.asList("a", "d")));
        assertFalse(set.contains("b"));
        assertFalse(set.contains("c"));
    }

    @Test
    public void testIterator_unordered_default() {
        CompactSet<Integer> set = createSetWithElements(3, 1, 2);
        Set<Integer> iterated = new HashSet<>();
        for (Integer i : set) {
            iterated.add(i);
        }
        assertEquals(new HashSet<>(Arrays.asList(1,2,3)), iterated);
    }

    @Test
    public void testToArray_and_toArray_generic() {
        CompactSet<String> set = createSetWithElements("x", "y");
        Object[] arr = set.toArray();
        assertThat(Arrays.asList(arr), containsInAnyOrder("x","y"));

        String[] genArr = set.toArray(new String[0]);
        assertThat(Arrays.asList(genArr), containsInAnyOrder("x","y"));
    }

    @Test
    public void testEquals_and_hashCode_and_toString() {
        CompactSet<String> s1 = createSetWithElements("a","b");
        CompactSet<String> s2 = createSetWithElements("b","a");
        assertEquals(s1, s2);
        assertEquals(s1.hashCode(), s2.hashCode());
        assertEquals("[a, b]", s1.toString().replaceAll("\\s+", "")); // order not guaranteed for default unordered
    }

    /* -------------------------------------------------------------
     *  Builder configuration tests
     * ------------------------------------------------------------- */
    @Test
    public void testBuilder_caseInsensitive() {
        CompactSet<String> set = CompactSet.<String>builder()
                .caseSensitive(false)
                .build();
        assertTrue(set.add("Hello"));
        assertTrue(set.contains("hello")); // case‑insensitive
        assertFalse(set.add("HELLO")); // duplicate under case‑insensitivity
    }

    @Test
    public void testBuilder_sortedOrder_iteration() {
        CompactSet<String> set = CompactSet.<String>builder()
                .sortedOrder()
                .build();
        set.addAll(Arrays.asList("banana", "apple", "cherry"));
        Iterator<String> it = set.iterator();
        assertEquals("apple", it.next());
        assertEquals("banana", it.next());
        assertEquals("cherry", it.next());
        assertFalse(it.hasNext());
    }

    @Test
    public void testBuilder_reverseOrder_iteration() {
        CompactSet<Integer> set = CompactSet.<Integer>builder()
                .reverseOrder()
                .build();
        set.addAll(Arrays.asList(1, 3, 2));
        Iterator<Integer> it = set.iterator();
        assertEquals(Integer.valueOf(3), it.next());
        assertEquals(Integer.valueOf(2), it.next());
        assertEquals(Integer.valueOf(1), it.next());
        assertFalse(it.hasNext());
    }

    @Test
    public void testBuilder_insertionOrder_iteration() {
        CompactSet<String> set = CompactSet.<String>builder()
                .insertionOrder()
                .build();
        set.addAll(Arrays.asList("first", "second", "third"));
        Iterator<String> it = set.iterator();
        assertEquals("first", it.next());
        assertEquals("second", it.next());
        assertEquals("third", it.next());
        assertFalse(it.hasNext());
    }

    @Test(expected = IllegalStateException.class)
    public void testBuilder_compactSizeTooSmall_throws() {
        CompactSet.<String>builder()
                .compactSize(1) // below the minimum of 2
                .build();
    }

    /* -------------------------------------------------------------
     *  Configuration inspection & mutation
     * ------------------------------------------------------------- */
    @Test
    public void testGetConfig_returnsExpectedKeys() {
        CompactSet<String> set = CompactSet.<String>builder()
                .caseSensitive(false)
                .compactSize(80)
                .insertionOrder()
                .build();

        Map<String, Object> cfg = set.getConfig();
        assertEquals(80, cfg.get(CompactMap.COMPACT_SIZE));
        assertEquals(Boolean.FALSE, cfg.get(CompactMap.CASE_SENSITIVE));
        assertEquals(CompactMap.INSERTION, cfg.get(CompactMap.ORDERING));
        assertEquals(3, cfg.size()); // only the three expected entries
    }

    @Test(expected = IllegalArgumentException.class)
    public void testWithConfig_nullConfig_throws() {
        CompactSet<String> set = new CompactSet<>();
        set.withConfig(null);
    }

    @Test
    public void testWithConfig_changesOrderingAndPreservesElements() {
        CompactSet<Integer> original = CompactSet.<Integer>builder()
                .insertionOrder()
                .build();
        original.addAll(Arrays.asList(5, 1, 3));

        Map<String, Object> newCfg = new HashMap<>();
        newCfg.put(CompactMap.ORDERING, CompactMap.SORTED);

        CompactSet<Integer> changed = original.withConfig(newCfg);
        // ordering should now be sorted
        Iterator<Integer> it = changed.iterator();
        assertEquals(Integer.valueOf(1), it.next());
        assertEquals(Integer.valueOf(3), it.next());
        assertEquals(Integer.valueOf(5), it.next());
        assertFalse(it.hasNext());

        // all original elements must still be present
        assertTrue(changed.containsAll(Arrays.asList(1,3,5)));
        // original set must remain unchanged
        assertEquals(CompactMap.INSERTION, original.getConfig().get(CompactMap.ORDERING));
    }

    /* -------------------------------------------------------------
     *  Edge case: null element handling (CompactMap permits null keys)
     * ------------------------------------------------------------- */
    @Test
    public void testAdd_nullElement() {
        CompactSet<String> set = new CompactSet<>();
        assertTrue(set.add(null));
        assertTrue(set.contains(null));
        assertFalse(set.add(null)); // duplicate null
        assertTrue(set.remove(null));
        assertFalse(set.contains(null));
    }
}
