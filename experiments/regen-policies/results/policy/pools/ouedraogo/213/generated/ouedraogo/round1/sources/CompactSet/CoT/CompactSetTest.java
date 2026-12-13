package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.*;

public class CompactSetTest {

    /* -----------------------------------------------------------------
     *  List of public methods (including constructors) in CompactSet
     * -----------------------------------------------------------------
     *
     * Constructors:
     *   public CompactSet()
     *   protected CompactSet(CompactMap<E,Object> map)
     *   public CompactSet(Collection<? extends E> c)
     *
     * Instance methods:
     *   public boolean isDefaultCompactSet()
     *   public int size()
     *   public boolean isEmpty()
     *   public boolean contains(Object o)
     *   public boolean add(E e)
     *   public boolean remove(Object o)
     *   public void clear()
     *   public boolean containsAll(Collection<?> c)
     *   public boolean addAll(Collection<? extends E> c)
     *   public boolean retainAll(Collection<?> c)
     *   public boolean removeAll(Collection<?> c)
     *   public Iterator<E> iterator()
     *   public Object[] toArray()
     *   public <T> T[] toArray(T[] a)
     *   public boolean equals(Object o)
     *   public int hashCode()
     *   public String toString()
     *   public static <E> Builder<E> builder()
     *   public Map<String,Object> getConfig()
     *   public CompactSet<E> withConfig(Map<String,Object> config)
     *
     * Static inner Builder<E> methods (used in tests):
     *   public Builder<E> caseSensitive(boolean caseSensitive)
     *   public Builder<E> compactSize(int size)
     *   public Builder<E> sortedOrder()
     *   public Builder<E> reverseOrder()
     *   public Builder<E> insertionOrder()
     *   public Builder<E> noOrder()
     *   public CompactSet<E> build()
     */

    /* --------------------------- Basic Tests --------------------------- */

    @Test
    public void testDefaultConstructorAndIsDefaultCompactSet() {
        CompactSet<String> set = new CompactSet<>();
        assertTrue("A freshly created set should be default", set.isDefaultCompactSet());
        assertEquals(0, set.size());
        assertTrue(set.isEmpty());
    }

    @Test
    public void testConstructorWithCollection() {
        List<String> src = Arrays.asList("alpha", "beta", "gamma");
        CompactSet<String> set = new CompactSet<>(src);
        assertEquals(3, set.size());
        assertTrue(set.containsAll(src));
    }

    @Test(expected = NullPointerException.class)
    public void testConstructorNullCollectionThrows() {
        new CompactSet<String>((Collection<String>) null);
    }

    @Test
    public void testAddAndRemove() {
        CompactSet<Integer> set = new CompactSet<>();
        assertTrue(set.add(10));          // first time -> true
        assertFalse(set.add(10));         // duplicate -> false
        assertTrue(set.contains(10));
        assertTrue(set.remove(10));       // present -> true
        assertFalse(set.remove(10));      // already removed -> false
        assertFalse(set.contains(10));
    }

    @Test
    public void testAddNullElement() {
        CompactSet<String> set = new CompactSet<>();
        assertTrue(set.add(null));
        assertTrue(set.contains(null));
        assertEquals(1, set.size());
        // second add of null should return false
        assertFalse(set.add(null));
        assertEquals(1, set.size());
    }

    @Test
    public void testRemoveNullElement() {
        CompactSet<String> set = new CompactSet<>();
        set.add(null);
        assertTrue(set.remove(null));
        assertFalse(set.contains(null));
        assertEquals(0, set.size());
        // removing again returns false
        assertFalse(set.remove(null));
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
    public void testContainsAll() {
        CompactSet<Integer> set = new CompactSet<>();
        set.addAll(Arrays.asList(1, 2, 3, 4));
        assertTrue(set.containsAll(Arrays.asList(2, 3)));
        assertFalse(set.containsAll(Arrays.asList(2, 5)));
    }

    @Test
    public void testAddAllModifiedFlag() {
        CompactSet<String> set = new CompactSet<>();
        // first addition, should modify
        assertTrue(set.addAll(Arrays.asList("x", "y")));
        assertEquals(2, set.size());
        // adding same elements again should not modify
        assertFalse(set.addAll(Arrays.asList("x", "y")));
        assertEquals(2, set.size());
    }

    @Test
    public void testRetainAll() {
        CompactSet<Integer> set = new CompactSet<>();
        set.addAll(Arrays.asList(1, 2, 3, 4));
        boolean changed = set.retainAll(Arrays.asList(2, 3, 5));
        assertTrue(changed);
        assertEquals(2, set.size());
        assertTrue(set.containsAll(Arrays.asList(2, 3)));
        assertFalse(set.contains(1));
        assertFalse(set.contains(4));
    }

    @Test
    public void testRemoveAll() {
        CompactSet<String> set = new CompactSet<>();
        set.addAll(Arrays.asList("a", "b", "c"));
        boolean changed = set.removeAll(Arrays.asList("b", "x"));
        assertTrue(changed);
        assertEquals(2, set.size());
        assertFalse(set.contains("b"));
        assertTrue(set.containsAll(Arrays.asList("a", "c")));
    }

    @Test
    public void testIterator() {
        CompactSet<String> set = new CompactSet<>();
        List<String> src = Arrays.asList("one", "two", "three");
        set.addAll(src);
        List<String> collected = new ArrayList<>();
        for (String s : set) {
            collected.add(s);
        }
        // Order is unspecified for default (unordered) set, so we just compare contents
        assertThat(collected, containsInAnyOrder("one", "two", "three"));
    }

    @Test
    public void testToArray() {
        CompactSet<Integer> set = new CompactSet<>();
        set.addAll(Arrays.asList(5, 6, 7));
        Object[] arr = set.toArray();
        assertEquals(3, arr.length);
        assertThat(Arrays.asList(arr), containsInAnyOrder(5, 6, 7));

        Integer[] a = new Integer[0];
        Integer[] typed = set.toArray(a);
        assertEquals(3, typed.length);
        assertThat(Arrays.asList(typed), containsInAnyOrder(5, 6, 7));
    }

    @Test
    public void testEqualsAndHashCode() {
        CompactSet<String> s1 = new CompactSet<>();
        CompactSet<String> s2 = new CompactSet<>();
        s1.addAll(Arrays.asList("a", "b"));
        s2.addAll(Arrays.asList("b", "a"));
        assertEquals(s1, s2);
        assertEquals(s1.hashCode(), s2.hashCode());

        s2.add("c");
        assertNotEquals(s1, s2);
    }

    @Test
    public void testGetConfigUnmodifiable() {
        CompactSet<String> set = new CompactSet<>();
        Map<String, Object> cfg = set.getConfig();
        assertNotNull(cfg);
        try {
            cfg.put(CompactMap.COMPACT_SIZE, 99);
            fail("Config map should be unmodifiable");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
    }

    @Test(expected = NullPointerException.class)
    public void testWithConfigNullThrows() {
        CompactSet<Integer> set = new CompactSet<>();
        set.withConfig(null);
    }

    /* --------------------------- Builder & Edge Cases --------------------------- */

    @Test
    public void testBuilderCaseInsensitiveAndSortedOrder() {
        CompactSet<String> set = CompactSet.<String>builder()
                .caseSensitive(false)   // case‑insensitive
                .sortedOrder()           // natural sorted order
                .compactSize(5)          // a valid compact size (>=2)
                .build();

        // Because of case‑insensitivity, "Apple" and "apple" are considered equal
        assertTrue(set.add("Apple"));
        assertFalse(set.add("apple")); // duplicate per case‑insensitive rule
        assertEquals(1, set.size());

        // Sorted order: iteration should be alphabetical regardless of insertion order
        set.add("banana");
        set.add("cherry");
        List<String> iterated = new ArrayList<>();
        for (String s : set) {
            iterated.add(s);
        }
        assertEquals(Arrays.asList("Apple", "banana", "cherry"), iterated);
    }

    @Test
    public void testBuilderInvalidCompactSizeThrows() {
        try {
            CompactSet<Integer> set = CompactSet.<Integer>builder()
                    .compactSize(1)   // invalid, less than 2
                    .build();
            fail("Expected IllegalStateException due to compactSize < 2");
        } catch (IllegalStateException expected) {
            assertThat(expected.getMessage(), containsString("compactSize() must be >= 2"));
        }
    }

    @Test
    public void testWithConfigOverridesOrdering() {
        // Start with insertion order set
        CompactSet<Integer> original = CompactSet.<Integer>builder()
                .insertionOrder()
                .compactSize(10)
                .build();
        original.addAll(Arrays.asList(3, 1, 2));

        // Prepare config map that changes ordering to SORTED
        Map<String, Object> newConfig = new HashMap<>();
        newConfig.put(CompactMap.ORDERING, CompactMap.SORTED);
        // Do not change compactSize or caseSensitive, they should stay the same
        CompactSet<Integer> transformed = original.withConfig(newConfig);

        // Verify ordering is now sorted (1,2,3)
        List<Integer> iterated = new ArrayList<>();
        for (Integer i : transformed) {
            iterated.add(i);
        }
        assertEquals(Arrays.asList(1, 2, 3), iterated);

        // Verify other configuration (compactSize) stayed unchanged
        assertEquals(original.getConfig().get(CompactMap.COMPACT_SIZE),
                     transformed.getConfig().get(CompactMap.COMPACT_SIZE));
    }

    @Test
    public void testWithConfigKeepsExistingWhenNullValues() {
        CompactSet<String> original = CompactSet.<String>builder()
                .caseSensitive(true)
                .compactSize(8)
                .insertionOrder()
                .build();
        original.addAll(Arrays.asList("x", "y"));

        // Config map with null entries (should fall back to current config)
        Map<String, Object> cfg = new HashMap<>();
        cfg.put(CompactMap.COMPACT_SIZE, null);
        cfg.put(CompactMap.CASE_SENSITIVE, null);
        cfg.put(CompactMap.ORDERING, null);

        CompactSet<String> result = original.withConfig(cfg);
        assertEquals(original.getConfig(), result.getConfig());
        assertThat(result, containsInAnyOrder("x", "y"));
    }

    /* --------------------------- Additional Set Semantics --------------------------- */

    @Test
    public void testAddAllWithEmptyCollectionReturnsFalse() {
        CompactSet<String> set = new CompactSet<>();
        assertFalse(set.addAll(Collections.emptyList()));
        assertTrue(set.isEmpty());
    }

    @Test
    public void testRetainAllWithNoChangeReturnsFalse() {
        CompactSet<Integer> set = new CompactSet<>();
        set.addAll(Arrays.asList(1, 2, 3));
        assertFalse(set.retainAll(Arrays.asList(1, 2, 3, 4)));
    }

    @Test
    public void testRemoveAllWithNoChangeReturnsFalse() {
        CompactSet<Integer> set = new CompactSet<>();
        set.addAll(Arrays.asList(10, 20));
        assertFalse(set.removeAll(Arrays.asList(30, 40)));
    }

    @Test
    public void testToStringRepresentation() {
        CompactSet<String> set = new CompactSet<>();
        set.addAll(Arrays.asList("alpha", "beta"));
        String s = set.toString();
        // The string should contain both elements, order not important
        assertThat(s, both(containsString("alpha")).and(containsString("beta")));
    }
}
