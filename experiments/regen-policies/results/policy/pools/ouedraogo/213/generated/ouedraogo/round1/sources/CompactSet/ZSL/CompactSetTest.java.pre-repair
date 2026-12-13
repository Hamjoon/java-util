package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.*;

public class CompactSetTest {

    /** Helper to create a CompactSet with a specific map configuration. */
    private <E> CompactSet<E> createSet(boolean caseSensitive, int compactSize, String ordering) {
        CompactMap<E, Object> map = CompactSet.createSimpleMap(caseSensitive, compactSize, ordering);
        return new CompactSet<>(map);
    }

    @Test
    public void testDefaultConstructorAndDefaults() {
        CompactSet<String> set = new CompactSet<>();
        assertTrue(set.isEmpty());
        assertEquals(0, set.size());
        assertTrue(set.isDefaultCompactSet());

        Map<String, Object> cfg = set.getConfig();
        assertEquals(CompactMap.DEFAULT_COMPACT_SIZE, cfg.get(CompactMap.COMPACT_SIZE));
        assertEquals(CompactMap.DEFAULT_CASE_SENSITIVE, cfg.get(CompactMap.CASE_SENSITIVE));
        assertEquals(CompactMap.UNORDERED, cfg.get(CompactMap.ORDERING));
    }

    @Test
    public void testAddContainsAndDuplicateAdd() {
        CompactSet<String> set = new CompactSet<>();
        assertTrue(set.add("one"));
        assertTrue(set.contains("one"));
        assertFalse(set.add("one")); // duplicate
        assertEquals(1, set.size());

        assertTrue(set.add(null));
        assertTrue(set.contains(null));
        assertEquals(2, set.size());
    }

    @Test
    public void testRemove() {
        CompactSet<Integer> set = new CompactSet<>();
        set.add(1);
        set.add(2);
        assertTrue(set.remove(1));
        assertFalse(set.contains(1));
        assertFalse(set.remove(3)); // not present
        assertEquals(1, set.size());
    }

    @Test
    public void testIteratorInsertionOrder() {
        CompactSet<String> set = createSet(true, 5, CompactMap.INSERTION);
        set.add("first");
        set.add("second");
        set.add("third");

        List<String> iterated = new ArrayList<>();
        for (String s : set) {
            iterated.add(s);
        }
        assertEquals(Arrays.asList("first", "second", "third"), iterated);
    }

    @Test
    public void testIteratorSortedOrder() {
        CompactSet<String> set = createSet(true, 5, CompactMap.SORTED);
        set.add("b");
        set.add("c");
        set.add("a");

        List<String> iterated = new ArrayList<>();
        for (String s : set) {
            iterated.add(s);
        }
        assertEquals(Arrays.asList("a", "b", "c"), iterated);
    }

    @Test
    public void testIteratorReverseOrder() {
        CompactSet<String> set = createSet(true, 5, CompactMap.REVERSE);
        set.add("a");
        set.add("b");
        set.add("c");

        List<String> iterated = new ArrayList<>();
        for (String s : set) {
            iterated.add(s);
        }
        assertEquals(Arrays.asList("c", "b", "a"), iterated);
    }

    @Test
    public void testCaseInsensitive() {
        CompactSet<String> set = createSet(false, 5, CompactMap.UNORDERED);
        set.add("Hello");
        assertTrue(set.contains("hello"));
        assertTrue(set.contains("HeLLo"));
        // Adding a different case should be considered duplicate
        assertFalse(set.add("HELLO"));
        assertEquals(1, set.size());
    }

    @Test
    public void testAddAllRetainAllRemoveAll() {
        CompactSet<Integer> set = new CompactSet<>();
        List<Integer> source = Arrays.asList(1, 2, 3, 4);
        assertTrue(set.addAll(source));
        assertEquals(4, set.size());

        // retain only 2 and 3
        assertTrue(set.retainAll(Arrays.asList(2, 3, 5)));
        assertEquals(2, set.size());
        assertTrue(set.containsAll(Arrays.asList(2, 3)));

        // removeAll 3
        assertTrue(set.removeAll(Collections.singleton(3)));
        assertEquals(1, set.size());
        assertTrue(set.contains(2));
    }

    @Test
    public void testClear() {
        CompactSet<String> set = new CompactSet<>();
        set.addAll(Arrays.asList("a", "b", "c"));
        assertFalse(set.isEmpty());
        set.clear();
        assertTrue(set.isEmpty());
        assertEquals(0, set.size());
    }

    @Test
    public void testToArray() {
        CompactSet<String> set = new CompactSet<>();
        set.addAll(Arrays.asList("x", "y"));
        Object[] arr = set.toArray();
        assertEquals(2, arr.length);
        assertThat(Arrays.asList(arr), containsInAnyOrder("x", "y"));

        String[] a = new String[0];
        String[] arr2 = set.toArray(a);
        assertEquals(2, arr2.length);
        assertThat(Arrays.asList(arr2), containsInAnyOrder("x", "y"));
    }

    @Test
    public void testEqualsAndHashCode() {
        CompactSet<String> set1 = new CompactSet<>();
        CompactSet<String> set2 = new CompactSet<>();
        set1.addAll(Arrays.asList("a", "b"));
        set2.addAll(Arrays.asList("b", "a"));
        assertEquals(set1, set2);
        assertEquals(set1.hashCode(), set2.hashCode());

        Set<String> hashSet = new HashSet<>(Arrays.asList("a", "b"));
        assertEquals(set1, hashSet);
        assertEquals(hashSet, set1);
    }

    @Test
    public void testToStringContainsElements() {
        CompactSet<Integer> set = new CompactSet<>();
        set.addAll(Arrays.asList(5, 10));
        String s = set.toString();
        assertTrue(s.startsWith("["));
        assertTrue(s.endsWith("]"));
        assertThat(s, anyOf(containsString("5"), containsString("10")));
    }

    @Test
    public void testGetConfig() {
        CompactSet<String> set = CompactSet.builder()
                .caseSensitive(false)
                .compactSize(8)
                .sortedOrder()
                .build();

        Map<String, Object> cfg = set.getConfig();
        assertEquals(8, cfg.get(CompactMap.COMPACT_SIZE));
        assertEquals(Boolean.FALSE, cfg.get(CompactMap.CASE_SENSITIVE));
        assertEquals(CompactMap.SORTED, cfg.get(CompactMap.ORDERING));
    }

    @Test
    public void testWithConfigOverrides() {
        // Original set: caseSensitive true, unordered, compactSize 50
        CompactSet<String> original = new CompactSet<>();
        original.addAll(Arrays.asList("A", "B", "C"));

        Map<String, Object> newCfg = new HashMap<>();
        newCfg.put(CompactMap.CASE_SENSITIVE, Boolean.FALSE);
        newCfg.put(CompactMap.COMPACT_SIZE, 3);
        newCfg.put(CompactMap.ORDERING, CompactMap.SORTED);

        CompactSet<String> transformed = original.withConfig(newCfg);
        // Verify config changes
        Map<String, Object> cfg = transformed.getConfig();
        assertEquals(3, cfg.get(CompactMap.COMPACT_SIZE));
        assertEquals(Boolean.FALSE, cfg.get(CompactMap.CASE_SENSITIVE));
        assertEquals(CompactMap.SORTED, cfg.get(CompactMap.ORDERING));

        // Verify elements are still present (case-insensitive now)
        assertTrue(transformed.contains("a"));
        assertTrue(transformed.containsAll(Arrays.asList("a", "b", "c")));

        // Verify sorting order
        List<String> iterated = new ArrayList<>();
        for (String s : transformed) {
            iterated.add(s);
        }
        assertEquals(Arrays.asList("a", "b", "c"), iterated);
    }

    @Test
    public void testBuilderConvenienceMethods() {
        CompactSet<Integer> set = CompactSet.builder()
                .compactSize(2)
                .caseSensitive(true)
                .insertionOrder()
                .build();
        assertEquals(2, set.getConfig().get(CompactMap.COMPACT_SIZE));
        assertEquals(Boolean.TRUE, set.getConfig().get(CompactMap.CASE_SENSITIVE));
        assertEquals(CompactMap.INSERTION, set.getConfig().get(CompactMap.ORDERING));

        set.addAll(Arrays.asList(10, 5, 20));
        List<Integer> iterated = new ArrayList<>();
        for (Integer i : set) {
            iterated.add(i);
        }
        assertEquals(Arrays.asList(10, 5, 20), iterated);
    }

    @Test(expected = IllegalStateException.class)
    public void testIllegalCompactSizeThrows() {
        // Use createSimpleMap with size 1 (below allowed threshold) -> constructor should throw
        CompactMap<String, Object> map = CompactSet.createSimpleMap(true, 1, CompactMap.UNORDERED);
        new CompactSet<>(map);
    }
}
