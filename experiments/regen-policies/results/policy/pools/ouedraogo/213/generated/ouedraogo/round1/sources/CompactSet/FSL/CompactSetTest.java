package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import java.util.*;

public class CompactSetTest {

    /* --------------------------------------------------------------
     * Basic default constructor behaviour
     * -------------------------------------------------------------- */
    @Test
    public void testDefaultConstructorAndBasicOperations() {
        CompactSet<String> set = new CompactSet<>();

        // initially empty
        assertTrue(set.isEmpty());
        assertEquals(0, set.size());

        // add elements
        assertTrue(set.add("one"));
        assertTrue(set.add("two"));
        assertFalse(set.add("one")); // duplicate

        assertEquals(2, set.size());
        assertTrue(set.contains("one"));
        assertTrue(set.contains("two"));
        assertFalse(set.contains("three"));

        // remove
        assertTrue(set.remove("one"));
        assertFalse(set.remove("one")); // already removed
        assertEquals(1, set.size());
        assertFalse(set.contains("one"));
        assertTrue(set.contains("two"));

        // clear
        set.clear();
        assertTrue(set.isEmpty());
        assertEquals(0, set.size());
    }

    /* --------------------------------------------------------------
     * Constructor from a Collection
     * -------------------------------------------------------------- */
    @Test
    public void testConstructorFromCollection() {
        List<String> list = Arrays.asList("a", "b", "c", "a");
        CompactSet<String> set = new CompactSet<>(list);

        assertEquals(3, set.size());
        assertTrue(set.containsAll(Arrays.asList("a", "b", "c")));
        assertFalse(set.isEmpty());
    }

    /* --------------------------------------------------------------
     * Builder – case‑insensitivity and ordering
     * -------------------------------------------------------------- */
    @Test
    public void testBuilderCaseInsensitiveSorted() {
        CompactSet<String> set = CompactSet.<String>builder()
                .caseSensitive(false)
                .sortedOrder()
                .compactSize(10)
                .build();

        // case‑insensitive – "Apple" and "apple" are the same key
        assertTrue(set.add("Apple"));
        assertFalse(set.add("apple")); // duplicate (case‑insensitive)
        assertTrue(set.add("banana"));

        assertEquals(2, set.size());
        assertTrue(set.contains("APPLE"));
        assertTrue(set.contains("banana"));

        // verify natural order (ignoring case)
        Iterator<String> it = set.iterator();
        assertEquals("Apple", it.next());   // "Apple" (or "apple") first
        assertEquals("banana", it.next());
        assertFalse(it.hasNext());
    }

    @Test
    public void testBuilderReverseOrder() {
        CompactSet<Integer> set = CompactSet.<Integer>builder()
                .reverseOrder()
                .compactSize(5)
                .build();

        set.addAll(Arrays.asList(1, 2, 3));
        Iterator<Integer> it = set.iterator();
        assertEquals(Integer.valueOf(3), it.next());
        assertEquals(Integer.valueOf(2), it.next());
        assertEquals(Integer.valueOf(1), it.next());
        assertFalse(it.hasNext());
    }

    @Test
    public void testBuilderInsertionOrder() {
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

    @Test
    public void testBuilderNoOrderIsDefault() {
        CompactSet<String> set = CompactSet.<String>builder()
                .noOrder()
                .build();

        set.addAll(Arrays.asList("x", "y", "z"));
        // No guaranteed ordering – just verify all elements are present
        assertThat(set, containsInAnyOrder("x", "y", "z"));
    }

    /* --------------------------------------------------------------
     * isDefaultCompactSet()
     * -------------------------------------------------------------- */
    @Test
    public void testIsDefaultCompactSet() {
        CompactSet<String> defaultSet = new CompactSet<>();
        assertTrue(defaultSet.isDefaultCompactSet());

        CompactSet<String> custom = CompactSet.<String>builder()
                .compactSize(80)
                .caseSensitive(false)
                .sortedOrder()
                .build();
        assertFalse(custom.isDefaultCompactSet());
    }

    /* --------------------------------------------------------------
     * Illegal compact size (size < 2) – should throw IllegalStateException
     * -------------------------------------------------------------- */
    @Test(expected = IllegalStateException.class)
    public void testIllegalCompactSizeInConstructor() {
        // create a simple map with compactSize = 1 (illegal)
        CompactMap<String, Object> badMap = CompactSet.createSimpleMap(true, 1, CompactMap.UNORDERED);
        // The constructor validates the size and must throw
        new CompactSet<>(badMap);
    }

    /* --------------------------------------------------------------
     * getConfig() returns the expected map entries
     * -------------------------------------------------------------- */
    @Test
    public void testGetConfig() {
        CompactSet<String> set = CompactSet.<String>builder()
                .caseSensitive(false)
                .compactSize(12)
                .insertionOrder()
                .build();

        Map<String, Object> cfg = set.getConfig();

        assertEquals(Integer.valueOf(12), cfg.get(CompactMap.COMPACT_SIZE));
        assertEquals(Boolean.FALSE, cfg.get(CompactMap.CASE_SENSITIVE));
        assertEquals(CompactMap.INSERTION, cfg.get(CompactMap.ORDERING));
        // No extra keys should be present
        assertEquals(3, cfg.size());
    }

    /* --------------------------------------------------------------
     * withConfig – overrides and retains configuration correctly
     * -------------------------------------------------------------- */
    @Test
    public void testWithConfigOverrides() {
        CompactSet<String> original = new CompactSet<>();

        Map<String, Object> newCfg = new HashMap<>();
        newCfg.put(CompactMap.CASE_SENSITIVE, Boolean.FALSE);
        newCfg.put(CompactMap.ORDERING, CompactMap.SORTED);
        newCfg.put(CompactMap.COMPACT_SIZE, Integer.valueOf(5));

        CompactSet<String> derived = original.withConfig(newCfg);
        Map<String, Object> derivedCfg = derived.getConfig();

        assertEquals(Integer.valueOf(5), derivedCfg.get(CompactMap.COMPACT_SIZE));
        assertEquals(Boolean.FALSE, derivedCfg.get(CompactMap.CASE_SENSITIVE));
        assertEquals(CompactMap.SORTED, derivedCfg.get(CompactMap.ORDERING));

        // Verify that ordering really is sorted (case‑insensitive)
        derived.addAll(Arrays.asList("b", "a", "c"));
        Iterator<String> it = derived.iterator();
        assertEquals("a", it.next());
        assertEquals("b", it.next());
        assertEquals("c", it.next());
    }

    /* --------------------------------------------------------------
     * Equality, hashCode and toString
     * -------------------------------------------------------------- */
    @Test
    public void testEqualsHashCodeAndToString() {
        CompactSet<Integer> set1 = new CompactSet<>();
        CompactSet<Integer> set2 = new CompactSet<>();

        set1.addAll(Arrays.asList(1, 2, 3));
        set2.addAll(Arrays.asList(3, 2, 1));

        assertTrue(set1.equals(set2));
        assertEquals(set1.hashCode(), set2.hashCode());

        // compare with a standard HashSet
        Set<Integer> hashSet = new HashSet<>(Arrays.asList(1, 2, 3));
        assertTrue(set1.equals(hashSet));
        assertTrue(hashSet.equals(set1));

        // toString contains the elements (order may differ for unordered)
        String s = set1.toString();
        assertTrue(s.startsWith("["));
        assertTrue(s.endsWith("]"));
        assertThat(s, containsString("1"));
        assertThat(s, containsString("2"));
        assertThat(s, containsString("3"));
    }

    /* --------------------------------------------------------------
     * Iterator remove()
     * -------------------------------------------------------------- */
    @Test
    public void testIteratorRemove() {
        CompactSet<String> set = new CompactSet<>();
        set.addAll(Arrays.asList("alpha", "beta", "gamma"));

        Iterator<String> it = set.iterator();
        while (it.hasNext()) {
            String v = it.next();
            if ("beta".equals(v)) {
                it.remove();
            }
        }
        assertFalse(set.contains("beta"));
        assertEquals(2, set.size());
    }

    /* --------------------------------------------------------------
     * toArray() overloads
     * -------------------------------------------------------------- */
    @Test
    public void testToArrayVariants() {
        CompactSet<String> set = new CompactSet<>();
        set.addAll(Arrays.asList("x", "y"));

        Object[] objArray = set.toArray();
        assertEquals(2, objArray.length);
        assertThat(Arrays.asList(objArray), containsInAnyOrder("x", "y"));

        String[] strArray = set.toArray(new String[0]);
        assertEquals(2, strArray.length);
        assertThat(Arrays.asList(strArray), containsInAnyOrder("x", "y"));
    }

    /* --------------------------------------------------------------
     * containsAll, retainAll, removeAll
     * -------------------------------------------------------------- */
    @Test
    public void testBulkOperations() {
        CompactSet<Integer> set = new CompactSet<>();
        set.addAll(Arrays.asList(1, 2, 3, 4, 5));

        // containsAll
        assertTrue(set.containsAll(Arrays.asList(2, 4)));
        assertFalse(set.containsAll(Arrays.asList(2, 6)));

        // retainAll
        assertTrue(set.retainAll(Arrays.asList(2, 3, 7)));
        assertEquals(2, set.size());
        assertTrue(set.containsAll(Arrays.asList(2, 3)));

        // removeAll
        assertTrue(set.removeAll(Arrays.asList(2)));
        assertEquals(1, set.size());
        assertFalse(set.contains(2));
        assertTrue(set.contains(3));
    }

    /* --------------------------------------------------------------
     * Null handling – CompactSet should accept a null element
     * -------------------------------------------------------------- */
    @Test
    public void testNullElementHandling() {
        CompactSet<String> set = new CompactSet<>();
        assertTrue(set.add(null));
        assertTrue(set.contains(null));
        assertEquals(1, set.size());

        // adding null again returns false (duplicate)
        assertFalse(set.add(null));

        // removal
        assertTrue(set.remove(null));
        assertFalse(set.contains(null));
        assertTrue(set.isEmpty());
    }
}
