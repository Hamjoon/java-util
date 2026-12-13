package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link ConcurrentSet}.
 *
 * The tests cover:
 * <ul>
 *   <li>All constructors (empty, from Collection, from Set)</li>
 *   <li>Basic mutable operations (add, remove, addAll, removeAll, retainAll, clear)</li>
 *   <li>Read‑only operations (size, isEmpty, contains, containsAll, iterator, toArray)</li>
 *   <li>Special handling of {@code null} elements via the internal sentinel</li>
 *   <li>Object contract methods (equals, hashCode, toString)</li>
 *   <li>Edge cases such as self‑reference, duplicate additions and type mismatches</li>
 * </ul>
 *
 * No mocking or external libraries are used – only the public API of {@link ConcurrentSet}
 * and standard JDK collections.
 */
public class ConcurrentSetTest {

    /* ---------------------------------------------------------
     *  Constructor tests
     * ------------------------------------------------------- */

    @Test
    public void emptyConstructorCreatesEmptySet() {
        ConcurrentSet<String> cs = new ConcurrentSet<>();
        assertTrue(cs.isEmpty());
        assertEquals(0, cs.size());
    }

    @Test
    public void collectionConstructorCopiesElementsIncludingNull() {
        List<String> src = Arrays.asList("a", null, "b");
        ConcurrentSet<String> cs = new ConcurrentSet<>(src);
        assertEquals(3, cs.size());
        assertTrue(cs.contains("a"));
        assertTrue(cs.contains("b"));
        assertTrue(cs.contains(null));
    }

    @Test
    public void setConstructorCopiesElementsIncludingNull() {
        Set<Integer> src = new HashSet<>(Arrays.asList(1, null, 2));
        ConcurrentSet<Integer> cs = new ConcurrentSet<>(src);
        assertEquals(3, cs.size());
        assertTrue(cs.contains(1));
        assertTrue(cs.contains(2));
        assertTrue(cs.contains(null));
    }

    /* ---------------------------------------------------------
     *  Basic mutable operations
     * ------------------------------------------------------- */

    @Test
    public void addAndContainsWorksForNullAndNonNull() {
        ConcurrentSet<String> cs = new ConcurrentSet<>();
        assertTrue(cs.add("x"));
        assertTrue(cs.add(null));
        assertTrue(cs.contains("x"));
        assertTrue(cs.contains(null));
        // duplicate add must return false and not change size
        assertFalse(cs.add("x"));
        assertEquals(2, cs.size());
    }

    @Test
    public void removeHandlesNullAndNonNull() {
        ConcurrentSet<String> cs = new ConcurrentSet<>();
        cs.add("y");
        cs.add(null);
        assertTrue(cs.remove("y"));
        assertFalse(cs.contains("y"));
        assertTrue(cs.remove(null));
        assertFalse(cs.contains(null));
        assertEquals(0, cs.size());
    }

    @Test
    public void addAllAddsAllElementsAndIgnoresDuplicates() {
        ConcurrentSet<Integer> cs = new ConcurrentSet<>();
        List<Integer> list = Arrays.asList(1, 2, 2, null);
        assertTrue(cs.addAll(list));          // at least one new element
        assertEquals(3, cs.size());           // 1,2,null
        // second call should report no modification
        assertFalse(cs.addAll(list));
    }

    @Test
    public void removeAllRemovesOnlyPresentElements() {
        ConcurrentSet<String> cs = new ConcurrentSet<>(Arrays.asList("a", "b", null));
        List<String> toRemove = Arrays.asList("b", "c", null);
        assertTrue(cs.removeAll(toRemove));
        assertEquals(1, cs.size());
        assertTrue(cs.contains("a"));
        assertFalse(cs.contains("b"));
        assertFalse(cs.contains(null));
    }

    @Test
    public void retainAllKeepsOnlyElementsInGivenCollection() {
        ConcurrentSet<String> cs = new ConcurrentSet<>(Arrays.asList("a", "b", null, "c"));
        List<String> keep = Arrays.asList("b", null);
        assertTrue(cs.retainAll(keep));
        assertEquals(2, cs.size());
        assertTrue(cs.contains("b"));
        assertTrue(cs.contains(null));
        assertFalse(cs.contains("a"));
        assertFalse(cs.contains("c"));
    }

    @Test
    public void clearEmptiesTheSet() {
        ConcurrentSet<Integer> cs = new ConcurrentSet<>(Arrays.asList(1, 2, 3));
        cs.clear();
        assertTrue(cs.isEmpty());
        assertEquals(0, cs.size());
    }

    /* ---------------------------------------------------------
     *  Read‑only operations
     * ------------------------------------------------------- */

    @Test
    public void iteratorReturnsUnwrappedElementsAndSupportsRemoval() {
        ConcurrentSet<String> cs = new ConcurrentSet<>(Arrays.asList("x", null, "y"));
        Iterator<String> it = cs.iterator();
        Set<String> seen = new HashSet<>();
        while (it.hasNext()) {
            String val = it.next();
            assertTrue(seen.add(val)); // ensure each element appears once
            if ("x".equals(val)) {
                it.remove(); // remove via iterator
            }
        }
        assertFalse(cs.contains("x"));
        assertEquals(2, cs.size());
        assertTrue(seen.contains(null));
        assertTrue(seen.contains("y"));
    }

    @Test
    public void toArrayReturnsArrayWithNullUnwrapped() {
        ConcurrentSet<String> cs = new ConcurrentSet<>(Arrays.asList("a", null));
        Object[] arr = cs.toArray();
        assertEquals(2, arr.length);
        List<Object> list = Arrays.asList(arr);
        assertTrue(list.contains("a"));
        assertTrue(list.contains(null));
    }

    @Test
    public void toArrayTypedHandlesSmallerAndLargerTargetArrays() {
        ConcurrentSet<Integer> cs = new ConcurrentSet<>(Arrays.asList(1, null, 3));

        // Target array smaller than needed – a new array must be allocated
        Integer[] small = new Integer[1];
        Integer[] resultSmall = cs.toArray(small);
        assertEquals(3, resultSmall.length);
        assertArrayContaining(resultSmall, 1, null, 3);

        // Target array larger than needed – extra slot must be set to null
        Integer[] large = new Integer[5];
        Integer[] resultLarge = cs.toArray(large);
        assertSame(large, resultLarge); // same instance reused
        assertArrayContaining(resultLarge, 1, null, 3);
        assertNull(resultLarge[3]); // sentinel after the last element
        assertNull(resultLarge[4]); // untouched tail remains null
    }

    private static void assertArrayContaining(Integer[] actual, Integer... expected) {
        List<Integer> actualList = Arrays.asList(actual);
        for (Integer e : expected) {
            assertTrue("Array should contain " + e, actualList.contains(e));
        }
        assertEquals("Array length should match expected", expected.length, actualList.size());
    }

    @Test
    public void containsAllWorksForMixedCollections() {
        ConcurrentSet<String> cs = new ConcurrentSet<>(Arrays.asList("a", null, "b"));
        List<String> superset = Arrays.asList("a", null, "b", "c");
        List<String> subset = Arrays.asList(null, "a");
        List<String> notSubset = Arrays.asList("a", "d");

        assertTrue(cs.containsAll(subset));
        assertFalse(cs.containsAll(notSubset));
        // superset contains more elements than cs – still true because cs only needs to contain the queried ones
        assertTrue(cs.containsAll(Arrays.asList("a", null)));
    }

    /* ---------------------------------------------------------
     *  Object contract methods
     * ------------------------------------------------------- */

    @Test
    public void equalsConsidersNullElementsAndSelfReference() {
        ConcurrentSet<String> cs1 = new ConcurrentSet<>(Arrays.asList("x", null));
        ConcurrentSet<String> cs2 = new ConcurrentSet<>(Arrays.asList(null, "x"));
        assertEquals(cs1, cs2);
        assertEquals(cs2, cs1);
        assertTrue(cs1.equals(cs1)); // reflexive

        // Different content
        ConcurrentSet<String> cs3 = new ConcurrentSet<>(Arrays.asList("x"));
        assertNotEquals(cs1, cs3);
    }

    @Test
    public void equalsHandlesOtherSetImplementationsAndWrongTypes() {
        Set<String> hashSet = new HashSet<>(Arrays.asList("p", null));
        ConcurrentSet<String> cs = new ConcurrentSet<>(Arrays.asList(null, "p"));
        assertEquals(cs, hashSet);
        assertEquals(hashSet, cs); // symmetry via Set's equals

        // Not a Set
        assertFalse(cs.equals("not a set"));
        // Different size
        Set<String> smaller = new HashSet<>(Collections.singleton("p"));
        assertFalse(cs.equals(smaller));
    }

    @Test
    public void hashCodeMatchesSumOfElementHashCodesExcludingNull() {
        ConcurrentSet<String> cs = new ConcurrentSet<>(Arrays.asList("a", "b", null));
        int expected = "a".hashCode() + "b".hashCode(); // null contributes 0
        assertEquals(expected, cs.hashCode());
    }

    @Test
    public void toStringFormatsEmptyAndNonEmptySetsIncludingSelfReference() {
        ConcurrentSet<String> empty = new ConcurrentSet<>();
        assertEquals("{}", empty.toString());

        ConcurrentSet<Object> cs = new ConcurrentSet<>();
        cs.add("hello");
        cs.add(null);
        cs.add(cs); // self‑reference – should appear as "(this Set)"
        String str = cs.toString();

        // Order is undefined due to concurrency set; verify presence of each token
        assertThat(str, both(startsWith("{")).and(endsWith("}")));
        assertThat(str, containsString("hello"));
        assertThat(str, containsString("null"));
        assertThat(str, containsString("(this Set)"));
        // Ensure commas are placed correctly (either 2 commas for 3 elements)
        assertEquals(2, str.chars().filter(ch -> ch == ',').count());
    }

    /* ---------------------------------------------------------
     *  Additional edge cases
     * ------------------------------------------------------- */

    @Test
    public void containsHandlesWrongTypeGracefully() {
        ConcurrentSet<String> cs = new ConcurrentSet<>(Arrays.asList("a"));
        // Passing an Integer – should simply return false, not throw
        assertFalse(cs.contains(123));
    }

    @Test
    public void retainAllWithEmptyCollectionClearsSet() {
        ConcurrentSet<Integer> cs = new ConcurrentSet<>(Arrays.asList(1, 2, 3));
        assertTrue(cs.retainAll(Collections.emptyList()));
        assertTrue(cs.isEmpty());
    }
}
