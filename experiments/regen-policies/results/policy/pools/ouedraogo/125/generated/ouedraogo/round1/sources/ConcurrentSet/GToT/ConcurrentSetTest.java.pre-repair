package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Comprehensive JUnit‑4 test suite for {@link ConcurrentSet}.
 *
 * The suite covers:
 *   • All public constructors
 *   • All public methods (basic behaviour)
 *   • Edge‑cases especially around {@code null} handling (sentinel logic)
 *   • Equality, hash‑code, toString contracts
 *   • Array conversion edge cases (size of supplied array)
 *   • Mutating operations (add, remove, retainAll, clear, etc.)
 */
public class ConcurrentSetTest {

    /* ---------------------------------------------------------------------- */
    /*  Helper utilities                                                       */
    /* ---------------------------------------------------------------------- */

    /** Returns a simple {@code ConcurrentSet} pre‑populated with the given elements. */
    private ConcurrentSet<String> setOf(String... elems) {
        return new ConcurrentSet<>(Arrays.asList(elems));
    }

    /* ---------------------------------------------------------------------- */
    /*  Constructor tests                                                      */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testDefaultConstructorCreatesEmptySet() {
        ConcurrentSet<Integer> cs = new ConcurrentSet<>();
        assertTrue(cs.isEmpty());
        assertEquals(0, cs.size());
    }

    @Test
    public void testCollectionConstructorCopiesElementsIncludingNull() {
        List<String> src = Arrays.asList("a", null, "b");
        ConcurrentSet<String> cs = new ConcurrentSet<>(src);
        assertEquals(3, cs.size());
        assertTrue(cs.contains("a"));
        assertTrue(cs.contains("b"));
        assertTrue(cs.contains(null));
    }

    @Test
    public void testSetConstructorCopiesElementsIncludingNull() {
        Set<String> src = new HashSet<>(Arrays.asList(null, "x"));
        ConcurrentSet<String> cs = new ConcurrentSet<>(src);
        assertEquals(2, cs.size());
        assertTrue(cs.contains(null));
        assertTrue(cs.contains("x"));
    }

    /* ---------------------------------------------------------------------- */
    /*  Basic immutable API tests                                            */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testEqualsSameInstance() {
        ConcurrentSet<Integer> cs = setOf("1", "2");
        assertTrue(cs.equals(cs));
    }

    @Test
    public void testEqualsDifferentSetSameElements() {
        ConcurrentSet<String> cs1 = setOf("a", "b", null);
        Set<String> other = new HashSet<>(Arrays.asList(null, "b", "a"));
        assertTrue(cs1.equals(other));
        assertTrue(other.equals(cs1)); // HashSet's equals should also succeed
    }

    @Test
    public void testEqualsDifferentSizeFails() {
        ConcurrentSet<String> cs = setOf("a", "b");
        Set<String> other = new HashSet<>(Collections.singletonList("a"));
        assertFalse(cs.equals(other));
    }

    @Test
    public void testEqualsFailsWhenOtherMissingElement() {
        ConcurrentSet<String> cs = setOf("a", "b");
        Set<String> other = new HashSet<>(Collections.singletonList("a"));
        assertFalse(cs.equals(other));
    }

    @Test
    public void testEqualsHandlesClassCastExceptionGracefully() {
        ConcurrentSet<String> cs = setOf("a");
        // A Set that contains an Integer will cause a ClassCastException when iterated as String
        Set raw = new HashSet();
        raw.add(10);
        assertFalse(cs.equals(raw));
    }

    @Test
    public void testHashCodeConsistentWithEquals() {
        ConcurrentSet<String> cs1 = setOf("x", null, "y");
        Set<String> cs2 = new HashSet<>(Arrays.asList("y", "x", null));
        assertEquals(cs1, cs2);
        assertEquals(cs1.hashCode(), cs2.hashCode());
    }

    @Test
    public void testToStringEmpty() {
        ConcurrentSet<Integer> cs = new ConcurrentSet<>();
        assertEquals("{}", cs.toString());
    }

    @Test
    public void testToStringWithElementsIncludingNullAndSelfReference() {
        ConcurrentSet<Object> cs = new ConcurrentSet<>();
        cs.add("foo");
        cs.add(null);
        cs.add(cs); // self‑reference should be printed as "(this Set)"
        String s = cs.toString();
        // Order is unspecified, so we verify using contains()
        assertThat(s, allOf(
                containsString("{"),
                containsString("}"),
                containsString("foo"),
                containsString("null"),
                containsString("(this Set)")
        ));
    }

    @Test
    public void testSizeAndIsEmpty() {
        ConcurrentSet<String> cs = new ConcurrentSet<>();
        assertTrue(cs.isEmpty());
        cs.add("x");
        assertFalse(cs.isEmpty());
        assertEquals(1, cs.size());
    }

    @Test
    public void testContainsHandlesNullAndSentinel() {
        ConcurrentSet<String> cs = new ConcurrentSet<>();
        cs.add(null);
        cs.add("hello");
        assertTrue(cs.contains(null));
        assertTrue(cs.contains("hello"));
        assertFalse(cs.contains("world"));
    }

    @Test
    public void testContainsAllWithMixedElements() {
        ConcurrentSet<String> cs = setOf("a", "b", null);
        List<Object> query = Arrays.asList("a", null);
        assertTrue(cs.containsAll(query));

        query = Arrays.asList("a", "c");
        assertFalse(cs.containsAll(query));
    }

    @Test
    public void testIteratorReturnsUnwrappedElementsAndSupportsRemove() {
        ConcurrentSet<String> cs = setOf("x", null, "y");
        Iterator<String> it = cs.iterator();

        Set<String> seen = new HashSet<>();
        while (it.hasNext()) {
            String val = it.next();
            assertTrue(seen.add(val)); // ensure each element appears once
            if ("x".equals(val)) {
                it.remove(); // remove while iterating
            }
        }
        assertFalse(cs.contains("x"));
        assertEquals(2, cs.size());
    }

    /* ---------------------------------------------------------------------- */
    /*  Array conversion tests                                                */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testToArrayReturnsObjectArrayWithNullUnwrapped() {
        ConcurrentSet<String> cs = setOf("a", null, "b");
        Object[] arr = cs.toArray();
        List<Object> list = Arrays.asList(arr);
        assertTrue(list.contains("a"));
        assertTrue(list.contains("b"));
        assertTrue(list.contains(null));
        assertEquals(3, arr.length);
    }

    @Test
    public void testToArrayTypedArraySmallerThanSet() {
        ConcurrentSet<Integer> cs = new ConcurrentSet<>();
        cs.addAll(Arrays.asList(1, 2, 3));

        Integer[] supplied = new Integer[2]; // smaller than actual size
        Integer[] result = cs.toArray(supplied);

        assertEquals(3, result.length);
        assertThat(Arrays.asList(result), containsInAnyOrder(1, 2, 3));
        // supplied array should NOT be the same instance
        assertNotSame(supplied, result);
    }

    @Test
    public void testToArrayTypedArrayLargerThanSet() {
        ConcurrentSet<String> cs = setOf("a", "b");
        String[] supplied = new String[5]; // larger than actual size
        String[] result = cs.toArray(supplied);

        // Should be the same array instance (per java.util.Collection contract)
        assertSame(supplied, result);
        // Elements occupy first positions, next element must be null
        assertThat(Arrays.asList(result).subList(0, 2), containsInAnyOrder("a", "b"));
        assertNull(result[2]);
        assertNull(result[3]);
        assertNull(result[4]);
    }

    @Test
    public void testToArrayTypedArrayWithNullElements() {
        ConcurrentSet<String> cs = setOf("x", null);
        String[] supplied = new String[0];
        String[] result = cs.toArray(supplied);
        assertEquals(2, result.length);
        assertThat(Arrays.asList(result), containsInAnyOrder("x", null));
    }

    /* ---------------------------------------------------------------------- */
    /*  Mutating API tests                                                    */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testAddAndRemoveBasic() {
        ConcurrentSet<String> cs = new ConcurrentSet<>();
        assertTrue(cs.add("hello"));
        assertTrue(cs.contains("hello"));
        assertFalse(cs.add("hello")); // duplicate, should not modify
        assertTrue(cs.remove("hello"));
        assertFalse(cs.contains("hello"));
        assertFalse(cs.remove("hello")); // already removed
    }

    @Test
    public void testAddNullAndRemoveNull() {
        ConcurrentSet<String> cs = new ConcurrentSet<>();
        assertTrue(cs.add(null));
        assertTrue(cs.contains(null));
        assertTrue(cs.remove(null));
        assertFalse(cs.contains(null));
    }

    @Test
    public void testAddAllWithDuplicatesAndNulls() {
        List<String> src = Arrays.asList("a", null, "b", "a");
        ConcurrentSet<String> cs = new ConcurrentSet<>();
        assertTrue(cs.addAll(src));
        assertEquals(3, cs.size()); // "a" counted once, null counted once
        assertTrue(cs.containsAll(src));
    }

    @Test
    public void testRemoveAllRemovesOnlySpecifiedElements() {
        ConcurrentSet<String> cs = setOf("a", "b", "c", null);
        List<Object> toRemove = Arrays.asList("b", null);
        assertTrue(cs.removeAll(toRemove));
        assertEquals(2, cs.size());
        assertFalse(cs.contains("b"));
        assertFalse(cs.contains(null));
        assertTrue(cs.contains("a"));
        assertTrue(cs.contains("c"));
    }

    @Test
    public void testRetainAllKeepsOnlySpecifiedElements() {
        ConcurrentSet<String> cs = setOf("a", "b", null, "c");
        List<Object> toRetain = Arrays.asList("b", null);
        assertTrue(cs.retainAll(toRetain));
        assertEquals(2, cs.size());
        assertTrue(cs.contains("b"));
        assertTrue(cs.contains(null));
        assertFalse(cs.contains("a"));
        assertFalse(cs.contains("c"));
    }

    @Test
    public void testRetainAllWithNoIntersectionClearsSet() {
        ConcurrentSet<Integer> cs = setOf(1, 2, 3);
        List<Integer> empty = Collections.emptyList();
        assertTrue(cs.retainAll(empty));
        assertTrue(cs.isEmpty());
    }

    @Test
    public void testClearEmptiesSet() {
        ConcurrentSet<String> cs = setOf("x", "y");
        cs.clear();
        assertTrue(cs.isEmpty());
        assertEquals(0, cs.size());
    }

    /* ---------------------------------------------------------------------- */
    /*  Concurrency sanity check (basic)                                       */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testConcurrentAddRemoveFromMultipleThreads() throws Exception {
        final ConcurrentSet<Integer> cs = new ConcurrentSet<>();
        Thread t1 = new Thread(() -> {
            for (int i = 0; i < 1000; i++) cs.add(i);
        });
        Thread t2 = new Thread(() -> {
            for (int i = 500; i < 1500; i++) cs.remove(i);
        });
        t1.start();
        t2.start();
        t1.join();
        t2.join();

        // After execution, only numbers 0‑499 should remain
        for (int i = 0; i < 500; i++) {
            assertTrue(cs.contains(i));
        }
        for (int i = 500; i < 1500; i++) {
            assertFalse(cs.contains(i));
        }
    }
}
