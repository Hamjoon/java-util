package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Set;

/**
 * Comprehensive JUnit‑4 test suite for {@link ConcurrentSet}.
 *
 * The tests cover:
 * <ul>
 *   <li>All constructors (empty, from Collection, from Set) – including handling of {@code null} elements.</li>
 *   <li>Core Set operations: {@code add}, {@code remove}, {@code contains}, {@code iterator},
 *       {@code toArray()}, {@code toArray(T[])}.</li>
 *   <li>Immutable contracts: {@code equals}, {@code hashCode}, {@code toString}.</li>
 *   <li>Bulk operations: {@code addAll}, {@code removeAll}, {@code retainAll}, {@code containsAll}.</li>
 *   <li>Edge cases such as duplicate adds, self‑reference in {@code toString}, and iterator removal.</li>
 * </ul>
 *
 * No mocking frameworks are used – all objects are real instances created via the public API.
 */
public class ConcurrentSetTest {

    /* --------------------------------------------------------------------- */
    /*  Constructors                                                         */
    /* --------------------------------------------------------------------- */

    @Test
    public void testEmptyConstructor() {
        ConcurrentSet<String> set = new ConcurrentSet<>();
        assertTrue("New set should be empty", set.isEmpty());
        assertEquals("Size should be 0", 0, set.size());
    }

    @Test
    public void testConstructorFromCollection_WithNulls() {
        Collection<String> src = Arrays.asList("a", null, "b", null);
        ConcurrentSet<String> set = new ConcurrentSet<>(src);
        assertEquals("All elements (including null) should be present", 3, set.size());
        assertTrue(set.contains("a"));
        assertTrue(set.contains("b"));
        assertTrue(set.contains(null));
    }

    @Test
    public void testConstructorFromSet_WithNulls() {
        Set<String> src = new HashSet<>(Arrays.asList("x", null, "y"));
        ConcurrentSet<String> set = new ConcurrentSet<>(src);
        assertEquals(3, set.size());
        assertTrue(set.contains("x"));
        assertTrue(set.contains("y"));
        assertTrue(set.contains(null));
    }

    /* --------------------------------------------------------------------- */
    /*  Basic add / contains / remove                                         */
    /* --------------------------------------------------------------------- */

    @Test
    public void testAddAndContains() {
        ConcurrentSet<Integer> set = new ConcurrentSet<>();
        assertTrue(set.add(10));
        assertTrue(set.contains(10));
        assertFalse(set.add(10)); // duplicate, should return false
        assertTrue(set.add(null));
        assertTrue(set.contains(null));
        assertFalse(set.add(null)); // duplicate null
    }

    @Test
    public void testRemove() {
        ConcurrentSet<String> set = new ConcurrentSet<>();
        set.add("alpha");
        set.add(null);
        assertTrue(set.remove("alpha"));
        assertFalse(set.contains("alpha"));
        assertTrue(set.remove(null));
        assertFalse(set.contains(null));
        assertFalse(set.remove("non‑existent"));
    }

    /* --------------------------------------------------------------------- */
    /*  Iterator behavior                                                     */
    /* --------------------------------------------------------------------- */

    @Test
    public void testIteratorAndRemoveViaIterator() {
        ConcurrentSet<String> set = new ConcurrentSet<>(Arrays.asList("one", "two", "three"));
        Iterator<String> it = set.iterator();
        assertTrue(it.hasNext());
        String first = it.next();
        assertNotNull(first);
        it.remove(); // remove the element just returned
        assertFalse(set.contains(first));
        assertEquals(2, set.size());
    }

    /* --------------------------------------------------------------------- */
    /*  toArray() variants                                                     */
    /* --------------------------------------------------------------------- */

    @Test
    public void testToArray_NoArg() {
        ConcurrentSet<String> set = new ConcurrentSet<>(Arrays.asList("a", null, "b"));
        Object[] arr = set.toArray();
        assertEquals(3, arr.length);
        List<Object> list = Arrays.asList(arr);
        assertTrue(list.contains("a"));
        assertTrue(list.contains("b"));
        assertTrue(list.contains(null));
    }

    @Test
    public void testToArray_Generic_SmallerArray() {
        ConcurrentSet<Integer> set = new ConcurrentSet<>(Arrays.asList(1, 2, 3));
        Integer[] supplied = new Integer[2]; // smaller than needed
        Integer[] result = set.toArray(supplied);
        assertEquals(3, result.length);
        assertArrayEquals(new Integer[]{1, 2, 3}, result);
    }

    @Test
    public void testToArray_Generic_LargerArray() {
        ConcurrentSet<String> set = new ConcurrentSet<>(Arrays.asList("x", "y"));
        String[] supplied = new String[5];
        supplied[0] = "pre";
        String[] result = set.toArray(supplied);
        // result should be the same array instance (size >= needed)
        assertSame(supplied, result);
        // first elements are the set contents (order not guaranteed)
        List<String> content = Arrays.asList(result[0], result[1]);
        assertThat(content, containsInAnyOrder("x", "y"));
        // next element must be null per contract
        assertNull(result[2]);
    }

    /* --------------------------------------------------------------------- */
    /*  equals / hashCode / toString                                           */
    /* --------------------------------------------------------------------- */

    @Test
    public void testEqualsAndHashCode_WithDifferentImplementations() {
        Set<String> javaSet = new HashSet<>(Arrays.asList("p", "q", null));
        ConcurrentSet<String> concurrentSet = new ConcurrentSet<>(javaSet);
        assertEquals("ConcurrentSet should be equal to a regular Set with same elements", javaSet, concurrentSet);
        assertEquals("Hash codes must match for equal sets", javaSet.hashCode(), concurrentSet.hashCode());

        // inequality with different elements
        ConcurrentSet<String> other = new ConcurrentSet<>(Arrays.asList("p", "r"));
        assertNotEquals(javaSet, other);
    }

    @Test
    public void testEquals_WithSelfReferenceAndNonSet() {
        ConcurrentSet<Object> set = new ConcurrentSet<>();
        set.add(set); // add self-reference
        assertTrue(set.contains(set));

        // equals should return false when compared with non‑Set
        assertFalse(set.equals("not a set"));
    }

    @Test
    public void testToString_VariousScenarios() {
        // Empty set
        ConcurrentSet<Integer> empty = new ConcurrentSet<>();
        assertEquals("{}", empty.toString());

        // Single element
        ConcurrentSet<String> single = new ConcurrentSet<>();
        single.add("solo");
        assertEquals("{solo}", single.toString());

        // Multiple elements (order not guaranteed)
        ConcurrentSet<String> multi = new ConcurrentSet<>(Arrays.asList("a", "b", null));
        String str = multi.toString();
        assertTrue(str.startsWith("{"));
        assertTrue(str.endsWith("}"));
        assertThat(str, containsString("a"));
        assertThat(str, containsString("b"));
        assertThat(str, containsString("null"));

        // Self‑reference handling
        ConcurrentSet<Object> selfRef = new ConcurrentSet<>();
        selfRef.add(selfRef);
        assertEquals("{(this Set)}", selfRef.toString());
    }

    /* --------------------------------------------------------------------- */
    /*  Bulk operations                                                       */
    /* --------------------------------------------------------------------- */

    @Test
    public void testContainsAll() {
        ConcurrentSet<String> set = new ConcurrentSet<>(Arrays.asList("a", "b", null));
        assertTrue(set.containsAll(Arrays.asList("a", null)));
        assertFalse(set.containsAll(Arrays.asList("a", "c")));
    }

    @Test
    public void testAddAll() {
        ConcurrentSet<Integer> set = new ConcurrentSet<>();
        assertFalse(set.addAll(new ArrayList<>())); // empty collection, no modification

        Collection<Integer> col = Arrays.asList(1, 2, 3);
        assertTrue(set.addAll(col));
        assertEquals(3, set.size());

        // Adding again should return false (no new elements)
        assertFalse(set.addAll(col));
    }

    @Test
    public void testRemoveAll() {
        ConcurrentSet<String> set = new ConcurrentSet<>(Arrays.asList("x", "y", "z"));
        assertTrue(set.removeAll(Arrays.asList("y", "nonexistent")));
        assertEquals(2, set.size());
        assertFalse(set.contains("y"));

        // Removing a collection that has no members in the set -> false
        assertFalse(set.removeAll(Arrays.asList("a", "b")));
    }

    @Test
    public void testRetainAll() {
        ConcurrentSet<String> set = new ConcurrentSet<>(Arrays.asList("keep", "discard", null));
        // Retain only "keep" and null
        assertTrue(set.retainAll(Arrays.asList("keep", null)));
        assertEquals(2, set.size());
        assertTrue(set.contains("keep"));
        assertTrue(set.contains(null));
        assertFalse(set.contains("discard"));

        // Retain with identical collection -> false (no change)
        assertFalse(set.retainAll(Arrays.asList("keep", null)));
    }

    @Test
    public void testClear() {
        ConcurrentSet<Integer> set = new ConcurrentSet<>(Arrays.asList(5, 6, 7));
        assertFalse(set.isEmpty());
        set.clear();
        assertTrue(set.isEmpty());
        assertEquals(0, set.size());
    }

    /* --------------------------------------------------------------------- */
    /*  Size / isEmpty shortcuts                                               */
    /* --------------------------------------------------------------------- */

    @Test
    public void testSizeAndIsEmpty() {
        ConcurrentSet<String> set = new ConcurrentSet<>();
        assertTrue(set.isEmpty());
        assertEquals(0, set.size());

        set.add("elem");
        assertFalse(set.isEmpty());
        assertEquals(1, set.size());
    }
}
