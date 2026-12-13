package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.*;

public class CompactSetTest {

    /*------------------------------------------------------------*/
    /*  Basic constructors and core Set operations                */
    /*------------------------------------------------------------*/

    @Test
    public void testDefaultConstructorAndBasicOperations() {
        CompactSet<String> set = new CompactSet<>();

        // initially empty
        assertTrue(set.isEmpty());
        assertEquals(0, set.size());

        // add elements
        assertTrue(set.add("one"));
        assertTrue(set.add("two"));
        assertFalse(set.add("one")); // duplicate, should return false

        assertEquals(2, set.size());
        assertFalse(set.isEmpty());

        // contains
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

    @Test
    public void testCollectionConstructorDeduplicates() {
        List<String> list = Arrays.asList("a", "b", "a", "c", "b");
        CompactSet<String> set = new CompactSet<>(list);

        // duplicates should be removed
        assertEquals(3, set.size());
        assertTrue(set.containsAll(Arrays.asList("a", "b", "c")));
    }

    @Test
    public void testAddAllAndContainsAll() {
        CompactSet<Integer> set = new CompactSet<>();
        List<Integer> toAdd = Arrays.asList(1, 2, 3, 2, 4);
        assertTrue(set.addAll(toAdd)); // at least one new element

        // adding the same collection again should return false (no modification)
        assertFalse(set.addAll(toAdd));

        // containsAll
        assertTrue(set.containsAll(Arrays.asList(1, 2, 3, 4)));
        assertFalse(set.containsAll(Arrays.asList(1, 5)));
    }

    @Test
    public void testRetainAll() {
        CompactSet<String> set = new CompactSet<>(Arrays.asList("a", "b", "c", "d"));
        Collection<String> retain = Arrays.asList("b", "c", "x");
        assertTrue(set.retainAll(retain)); // should modify the set
        assertEquals(2, set.size());
        assertTrue(set.containsAll(Arrays.asList("b", "c")));
        assertFalse(set.contains("a"));
        assertFalse(set.contains("d"));
    }

    @Test
    public void testRemoveAll() {
        CompactSet<String> set = new CompactSet<>(Arrays.asList("alpha", "beta", "gamma"));
        Collection<String> toRemove = Arrays.asList("beta", "delta");
        assertTrue(set.removeAll(toRemove)); // beta is removed
        assertEquals(2, set.size());
        assertFalse(set.contains("beta"));
        assertTrue(set.containsAll(Arrays.asList("alpha", "gamma")));
    }

    @Test
    public void testIteratorAndToArray() {
        CompactSet<Integer> set = new CompactSet<>(Arrays.asList(10, 20, 30));
        Iterator<Integer> it = set.iterator();

        List<Integer> iterated = new ArrayList<>();
        while (it.hasNext()) {
            iterated.add(it.next());
        }
        Collections.sort(iterated);
        List<Integer> expected = Arrays.asList(10, 20, 30);
        Collections.sort(expected);
        assertEquals(expected, iterated);

        // toArray()
        Object[] array = set.toArray();
        List<Object> arrayList = Arrays.asList(array);
        assertTrue(arrayList.containsAll(expected));

        // toArray(T[])
        Integer[] typed = set.toArray(new Integer[0]);
        List<Integer> typedList = Arrays.asList(typed);
        assertTrue(typedList.containsAll(expected));
    }

    @Test
    public void testEqualsHashCodeAndToString() {
        CompactSet<String> set = new CompactSet<>(Arrays.asList("x", "y", "z"));
        Set<String> javaSet = new HashSet<>(Arrays.asList("x", "y", "z"));

        // equals should be true when compared with a standard Set having same elements
        assertTrue(set.equals(javaSet));
        assertTrue(javaSet.equals(set));

        // hashCode should match
        assertEquals(javaSet.hashCode(), set.hashCode());

        // toString should contain all elements (order not guaranteed)
        String s = set.toString();
        assertThat(s, allOf(containsString("x"), containsString("y"), containsString("z")));
        assertTrue(s.startsWith("[") && s.endsWith("]"));
    }

    /*------------------------------------------------------------*/
    /*  Builder customizations                                      */
    /*------------------------------------------------------------*/

    @Test
    public void testBuilderCaseInsensitive() {
        CompactSet<String> set = CompactSet.<String>builder()
                .caseSensitive(false) // enable case‑insensitive comparison
                .build();

        assertTrue(set.add("Hello"));
        // Different case should be considered equal
        assertFalse(set.add("hello"));
        assertTrue(set.contains("HELLO"));
        assertEquals(1, set.size());
    }

    @Test
    public void testBuilderSortedOrder() {
        CompactSet<Integer> set = CompactSet.<Integer>builder()
                .sortedOrder()
                .build();

        set.add(30);
        set.add(10);
        set.add(20);

        // iterator should return natural sorted order
        List<Integer> iterated = new ArrayList<>();
        for (Integer i : set) {
            iterated.add(i);
        }
        assertEquals(Arrays.asList(10, 20, 30), iterated);
    }

    @Test
    public void testBuilderReverseOrder() {
        CompactSet<Integer> set = CompactSet.<Integer>builder()
                .reverseOrder()
                .build();

        set.add(1);
        set.add(3);
        set.add(2);

        // iterator should return reverse sorted order
        List<Integer> iterated = new ArrayList<>();
        for (Integer i : set) {
            iterated.add(i);
        }
        assertEquals(Arrays.asList(3, 2, 1), iterated);
    }

    @Test
    public void testBuilderInsertionOrder() {
        CompactSet<String> set = CompactSet.<String>builder()
                .insertionOrder()
                .build();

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
    public void testBuilderNoOrder() {
        CompactSet<String> set = CompactSet.<String>builder()
                .noOrder()
                .build();

        set.addAll(Arrays.asList("a", "b", "c"));
        // No specific order is required; just verify all elements are present
        assertTrue(set.containsAll(Arrays.asList("a", "b", "c")));
        assertEquals(3, set.size());
    }

    @Test(expected = IllegalStateException.class)
    public void testBuilderCompactSizeTooSmallThrows() {
        // compactSize less than 2 should trigger IllegalStateException
        CompactSet.builder()
                .compactSize(1) // invalid
                .build();
    }

    @Test
    public void testBuilderCompactSizeValid() {
        // Verify that a valid compactSize works and does not throw
        CompactSet<Integer> set = CompactSet.<Integer>builder()
                .compactSize(5) // >=2, valid
                .build();

        set.addAll(Arrays.asList(1, 2, 3, 4, 5));
        assertEquals(5, set.size());
    }

    /*------------------------------------------------------------*/
    /*  Edge cases & defensive behavior                            */
    /*------------------------------------------------------------*/

    @Test(expected = NullPointerException.class)
    public void testConstructorNullCollectionThrows() {
        new CompactSet<String>((Collection<String>) null);
    }

    @Test
    public void testAddNullElement() {
        // CompactMap (and thus CompactSet) support null keys unless configured otherwise.
        CompactSet<String> set = new CompactSet<>();
        assertTrue(set.add(null));
        assertTrue(set.contains(null));
        assertEquals(1, set.size());

        // Adding null again should return false (no change)
        assertFalse(set.add(null));
        assertEquals(1, set.size());

        // Remove null
        assertTrue(set.remove(null));
        assertFalse(set.contains(null));
        assertTrue(set.isEmpty());
    }
}
