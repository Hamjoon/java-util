package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;

/**
 * Comprehensive JUnit‑4 test suite for {@link CompactCILinkedSet}.
 *
 * <p>The tests cover:
 * <ul>
 *   <li>Construction (default and collection‑based) including null‑argument handling.</li>
 *   <li>Case‑insensitive behavior for {@code add}, {@code contains}, {@code remove},
 *       {@code addAll}, {@code retainAll}, {@code removeAll}.</li>
 *   <li>Insertion‑order semantics of the iterator and {@code toString} output.</li>
 *   <li>Set contract methods: {@code size}, {@code isEmpty}, {@code equals},
 *       {@code hashCode}.</li>
 *   <li>Protected API exposure via reflection for {@code isCaseInsensitive},
 *       {@code getNewSet} and {@code compactSize}.</li>
 *   <li>Edge cases such as duplicate elements with different cases and empty collections.</li>
 * </ul>
 * </p>
 */
public class CompactCILinkedSetTest {

    /** Helper to invoke a protected method via reflection. */
    private static Object invokeProtected(Object target, String methodName, Class<?>... paramTypes) throws Exception {
        java.lang.reflect.Method m = target.getClass().getDeclaredMethod(methodName, paramTypes);
        m.setAccessible(true);
        return m.invoke(target);
    }

    /* -------------------------------------------------
     *  Construction tests
     * ------------------------------------------------- */

    @Test
    public void testDefaultConstructorCreatesEmptyCaseInsensitiveSet() throws Exception {
        CompactCILinkedSet<String> set = new CompactCILinkedSet<>();

        // basic contract
        assertTrue(set.isEmpty());
        assertEquals(0, set.size());

        // protected flag must be true
        assertTrue((Boolean) invokeProtected(set, "isCaseInsensitive"));
    }

    @Test(expected = NullPointerException.class)
    public void testCollectionConstructorRejectsNull() {
        new CompactCILinkedSet<String>(null);
    }

    @Test
    public void testCollectionConstructorCopiesElementsCaseInsensitively() throws Exception {
        List<String> source = Arrays.asList("Apple", "Banana", "apple");
        CompactCILinkedSet<String> set = new CompactCILinkedSet<>(source);

        // "Apple" and "apple" are considered the same → size 2
        assertEquals(2, set.size());
        assertTrue(set.contains("APPLE"));
        assertTrue(set.contains("banana"));
        assertFalse(set.contains("Cherry"));
    }

    /* -------------------------------------------------
     *  Basic Set operations – case‑insensitivity
     * ------------------------------------------------- */

    @Test
    public void testAddAndContainsAreCaseInsensitive() {
        CompactCILinkedSet<String> set = new CompactCILinkedSet<>();

        assertTrue(set.add("Hello"));
        assertFalse(set.add("HELLO")); // duplicate in different case, should not be added
        assertEquals(1, set.size());

        assertTrue(set.contains("hello"));
        assertTrue(set.contains("HeLLo"));
    }

    @Test
    public void testRemoveIsCaseInsensitive() {
        CompactCILinkedSet<String> set = new CompactCILinkedSet<>();
        set.add("World");

        assertTrue(set.remove("world")); // different case
        assertTrue(set.isEmpty());
    }

    @Test
    public void testClearEmptiesSet() {
        CompactCILinkedSet<Integer> set = new CompactCILinkedSet<>();
        set.addAll(Arrays.asList(1, 2, 3));
        assertFalse(set.isEmpty());

        set.clear();
        assertTrue(set.isEmpty());
        assertEquals(0, set.size());
    }

    /* -------------------------------------------------
     *  Bulk operations – addAll, retainAll, removeAll
     * ------------------------------------------------- */

    @Test
    public void testAddAllHandlesDuplicatesAndCase() {
        CompactCILinkedSet<String> set = new CompactCILinkedSet<>();
        Collection<String> toAdd = Arrays.asList("One", "Two", "ONE", "three");
        assertTrue(set.addAll(toAdd));

        // "One" and "ONE" collapse → total distinct elements = 3
        assertEquals(3, set.size());
        assertTrue(set.containsAll(Arrays.asList("one", "TWO", "THREE")));
    }

    @Test
    public void testRetainAllIsCaseInsensitive() {
        CompactCILinkedSet<String> set = new CompactCILinkedSet<>();
        set.addAll(Arrays.asList("A", "B", "C", "D"));

        // retain only a, c (different cases)
        assertTrue(set.retainAll(Arrays.asList("a", "c")));
        assertEquals(2, set.size());
        assertTrue(set.containsAll(Arrays.asList("A", "c")));
        assertFalse(set.contains("B"));
    }

    @Test
    public void testRemoveAllIsCaseInsensitive() {
        CompactCILinkedSet<String> set = new CompactCILinkedSet<>();
        set.addAll(Arrays.asList("x", "y", "z"));

        // remove Y and Z using upper case
        assertTrue(set.removeAll(Arrays.asList("Y", "Z")));
        assertEquals(1, set.size());
        assertTrue(set.contains("x"));
        assertFalse(set.contains("y"));
        assertFalse(set.contains("z"));
    }

    @Test
    public void testContainsAllWorksWithMixedCase() {
        CompactCILinkedSet<String> set = new CompactCILinkedSet<>();
        set.addAll(Arrays.asList("alpha", "beta"));

        assertTrue(set.containsAll(Arrays.asList("ALPHA", "Beta")));
        assertFalse(set.containsAll(Arrays.asList("alpha", "gamma")));
    }

    /* -------------------------------------------------
     *  Iterator and ordering (Linked behavior)
     * ------------------------------------------------- */

    @Test
    public void testIteratorPreservesInsertionOrder() {
        CompactCILinkedSet<String> set = new CompactCILinkedSet<>();
        List<String> input = Arrays.asList("first", "Second", "THIRD");
        set.addAll(input);

        Iterator<String> it = set.iterator();
        List<String> iterated = new ArrayList<>();
        while (it.hasNext()) {
            iterated.add(it.next());
        }

        // iterator should follow insertion order (original case preserved)
        assertEquals(input, iterated);
    }

    @Test
    public void testToArrayPreservesOrderAndCase() {
        CompactCILinkedSet<String> set = new CompactCILinkedSet<>();
        set.addAll(Arrays.asList("One", "Two", "Three"));

        Object[] arr = set.toArray();
        assertArrayEquals(new Object[]{"One", "Two", "Three"}, arr);
    }

    @Test
    public void testToArrayTypedPreservesOrder() {
        CompactCILinkedSet<String> set = new CompactCILinkedSet<>();
        set.addAll(Arrays.asList("A", "B"));

        String[] a = set.toArray(new String[0]);
        assertArrayEquals(new String[]{"A", "B"}, a);
    }

    /* -------------------------------------------------
     *  Equality, hashCode and toString
     * ------------------------------------------------- */

    @Test
    public void testEqualsAndHashCodeCaseInsensitive() {
        CompactCILinkedSet<String> set1 = new CompactCILinkedSet<>();
        set1.addAll(Arrays.asList("x", "Y"));

        CompactCILinkedSet<String> set2 = new CompactCILinkedSet<>();
        set2.addAll(Arrays.asList("X", "y"));

        assertTrue(set1.equals(set2));
        assertEquals(set1.hashCode(), set2.hashCode());
    }

    @Test
    public void testEqualsWithDifferentImplementation() {
        CompactCILinkedSet<String> ciSet = new CompactCILinkedSet<>();
        ciSet.addAll(Arrays.asList("a", "b"));

        CompactSet<String> plainSet = new CompactSet<>();
        plainSet.addAll(Arrays.asList("A", "B"));

        // CompactSet's equals should respect case‑insensitivity of the other set
        assertTrue(ciSet.equals(plainSet));
        assertTrue(plainSet.equals(ciSet));
    }

    @Test
    public void testToStringShowsElementsInInsertionOrder() {
        CompactCILinkedSet<String> set = new CompactCILinkedSet<>();
        set.addAll(Arrays.asList("one", "Two", "THREE"));
        String s = set.toString();

        // Expected format similar to java.util.AbstractCollection: [one, Two, THREE]
        assertThat(s, matchesPattern("\\[one, Two, THREE\\]"));
    }

    /* -------------------------------------------------
     *  Protected API via reflection
     * ------------------------------------------------- */

    @Test
    public void testGetNewSetIsDeprecatedAndReturnsNull() throws Exception {
        CompactCILinkedSet<String> set = new CompactCILinkedSet<>();
        Object result = invokeProtected(set, "getNewSet");
        assertNull(result);
    }

    @Test
    public void testCompactSizeIsAtLeastTwo() throws Exception {
        CompactCILinkedSet<String> set = new CompactCILinkedSet<>();
        int size = (Integer) invokeProtected(set, "compactSize");
        assertTrue("compactSize should be >= 2", size >= 2);
    }
}
