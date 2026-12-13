package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentSet;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.*;

public class ConcurrentSetTest {

    /* ---------- Constructor Tests ---------- */

    @Test
    public void testDefaultConstructorCreatesEmptySet() {
        ConcurrentSet<String> cs = new ConcurrentSet<>();
        assertTrue(cs.isEmpty());
        assertEquals(0, cs.size());
    }

    @Test
    public void testCollectionConstructorCopiesElementsIncludingNull() {
        List<String> list = Arrays.asList("a", null, "b", "a");
        ConcurrentSet<String> cs = new ConcurrentSet<>(list);
        assertEquals(3, cs.size()); // duplicate "a" ignored, null counted once
        assertTrue(cs.contains("a"));
        assertTrue(cs.contains("b"));
        assertTrue(cs.contains(null));
    }

    @Test
    public void testSetConstructorWrapsNullsAndCopiesElements() {
        Set<String> source = new HashSet<>();
        source.add(null);
        source.add("x");
        source.add("y");
        ConcurrentSet<String> cs = new ConcurrentSet<>(source);
        assertEquals(3, cs.size());
        assertTrue(cs.contains(null));
        assertTrue(cs.contains("x"));
        assertTrue(cs.contains("y"));
    }

    /* ---------- Basic Mutating Operations ---------- */

    @Test
    public void testAddAndContainsHandlesNullAndDuplicates() {
        ConcurrentSet<String> cs = new ConcurrentSet<>();
        assertTrue(cs.add("foo"));
        assertFalse(cs.add("foo")); // duplicate
        assertTrue(cs.add(null));
        assertFalse(cs.add(null)); // duplicate null
        assertTrue(cs.contains("foo"));
        assertTrue(cs.contains(null));
        assertFalse(cs.contains("bar"));
        assertEquals(2, cs.size());
    }

    @Test
    public void testRemoveWorksForNullAndNonNull() {
        ConcurrentSet<String> cs = new ConcurrentSet<>();
        cs.add("alpha");
        cs.add(null);
        assertTrue(cs.remove("alpha"));
        assertFalse(cs.contains("alpha"));
        assertTrue(cs.remove(null));
        assertFalse(cs.contains(null));
        assertEquals(0, cs.size());
    }

    @Test
    public void testClearEmptiesSet() {
        ConcurrentSet<Integer> cs = new ConcurrentSet<>();
        cs.add(1);
        cs.add(2);
        cs.add(null);
        cs.clear();
        assertTrue(cs.isEmpty());
        assertEquals(0, cs.size());
    }

    /* ---------- Bulk Operations ---------- */

    @Test
    public void testAddAllAddsAllElementsIncludingNullAndIgnoresDuplicates() {
        List<String> src = Arrays.asList("a", "b", null, "a");
        ConcurrentSet<String> cs = new ConcurrentSet<>();
        assertTrue(cs.addAll(src));
        assertEquals(3, cs.size());
        // Adding again should return false (no modification)
        assertFalse(cs.addAll(src));
    }

    @Test
    public void testRemoveAllRemovesExistingElementsAndIgnoresMissingOnes() {
        ConcurrentSet<String> cs = new ConcurrentSet<>();
        cs.addAll(Arrays.asList("x", "y", null));
        List<String> toRemove = Arrays.asList("y", "z", null);
        assertTrue(cs.removeAll(toRemove));
        assertFalse(cs.contains("y"));
        assertFalse(cs.contains(null));
        assertTrue(cs.contains("x"));
        assertEquals(1, cs.size());
        // Removing again should return false (nothing changed)
        assertFalse(cs.removeAll(toRemove));
    }

    @Test
    public void testRetainAllKeepsOnlySpecifiedElements() {
        ConcurrentSet<String> cs = new ConcurrentSet<>();
        cs.addAll(Arrays.asList("keep1", "keep2", "discard", null));
        List<String> retain = Arrays.asList("keep1", null);
        assertTrue(cs.retainAll(retain));
        assertTrue(cs.contains("keep1"));
        assertTrue(cs.contains(null));
        assertFalse(cs.contains("keep2"));
        assertFalse(cs.contains("discard"));
        assertEquals(2, cs.size());

        // Retaining with a superset should not modify
        List<String> superset = Arrays.asList("keep1", null, "extra");
        assertFalse(cs.retainAll(superset));
    }

    @Test
    public void testContainsAllWorksWithNullsAndDifferentCollections() {
        ConcurrentSet<String> cs = new ConcurrentSet<>();
        cs.addAll(Arrays.asList("a", null, "b"));
        assertTrue(cs.containsAll(Arrays.asList("a", null)));
        assertFalse(cs.containsAll(Arrays.asList("a", "c")));
    }

    /* ---------- Query Operations ---------- */

    @Test
    public void testSizeAndIsEmptyReflectCurrentState() {
        ConcurrentSet<Integer> cs = new ConcurrentSet<>();
        assertTrue(cs.isEmpty());
        cs.add(10);
        assertFalse(cs.isEmpty());
        assertEquals(1, cs.size());
        cs.remove(10);
        assertTrue(cs.isEmpty());
        assertEquals(0, cs.size());
    }

    @Test
    public void testIteratorIteratesUnwrappedElementsAndSupportsRemove() {
        ConcurrentSet<String> cs = new ConcurrentSet<>();
        cs.addAll(Arrays.asList("one", null, "two"));
        Set<String> seen = new HashSet<>();
        Iterator<String> it = cs.iterator();
        while (it.hasNext()) {
            String val = it.next();
            seen.add(val);
            if ("one".equals(val)) {
                it.remove(); // remove while iterating
            }
        }
        assertTrue(seen.contains("one"));
        assertTrue(seen.contains("two"));
        assertTrue(seen.contains(null));
        assertFalse(cs.contains("one"));
        assertEquals(2, cs.size());
    }

    @Test
    public void testToArrayReturnsObjectArrayWithNullsUnwrapped() {
        ConcurrentSet<String> cs = new ConcurrentSet<>();
        cs.addAll(Arrays.asList("x", null, "y"));
        Object[] arr = cs.toArray();
        List<Object> list = Arrays.asList(arr);
        assertTrue(list.contains("x"));
        assertTrue(list.contains("y"));
        assertTrue(list.contains(null));
        assertEquals(3, arr.length);
    }

    @Test
    public void testToArrayWithTypedArrayHandlesSizeVariations() {
        ConcurrentSet<Integer> cs = new ConcurrentSet<>();
        cs.addAll(Arrays.asList(1, null, 3));

        // Case 1: supplied array large enough
        Integer[] supplied = new Integer[5];
        Integer[] result = cs.toArray(supplied);
        assertSame(supplied, result);
        assertEquals(3, result.length);
        assertArrayContaining(result, 1, null, 3);
        assertNull(result[3]); // trailing null per spec

        // Case 2: supplied array too small -> new array allocated
        Integer[] small = new Integer[2];
        Integer[] newArr = cs.toArray(small);
        assertNotSame(small, newArr);
        assertEquals(3, newArr.length);
        assertArrayContaining(newArr, 1, null, 3);
    }

    private void assertArrayContaining(Integer[] actual, Integer... expected) {
        List<Integer> actualList = Arrays.asList(actual);
        for (Integer exp : expected) {
            assertTrue("Expected element " + exp + " not found", actualList.contains(exp));
        }
    }

    /* ---------- Equality, Hashing, and String Representation ---------- */

    @Test
    public void testEqualsWithAnotherSetIncludingNulls() {
        Set<String> other = new HashSet<>(Arrays.asList("a", null, "b"));
        ConcurrentSet<String> cs = new ConcurrentSet<>(other);
        assertEquals(other, cs);
        assertEquals(cs, other);
        // Different ordering shouldn't matter
        Set<String> differentOrder = new LinkedHashSet<>(Arrays.asList(null, "b", "a"));
        assertEquals(cs, differentOrder);
    }

    @Test
    public void testEqualsReturnsFalseWhenSizesDifferOrElementsMissing() {
        ConcurrentSet<String> cs = new ConcurrentSet<>();
        cs.add("x");
        Set<String> other = new HashSet<>(Arrays.asList("x", "y"));
        assertNotEquals(cs, other);
        other.clear();
        other.add("y");
        assertNotEquals(cs, other);
    }

    @Test
    public void testHashCodeMatchesSumOfElementHashCodesIncludingNulls() {
        ConcurrentSet<String> cs = new ConcurrentSet<>();
        cs.add("a");
        cs.add(null);
        cs.add("b");
        int expected = "a".hashCode() + "b".hashCode(); // null contributes 0
        assertEquals(expected, cs.hashCode());
    }

    @Test
    public void testToStringFormatsElementsAndHandlesSelfReference() {
        ConcurrentSet<Object> cs = new ConcurrentSet<>();
        cs.add("elem");
        cs.add(cs); // add self-reference
        String s = cs.toString();
        // Order is nondeterministic due to set, so we check both possibilities
        assertThat(s, Matchers.anyOf(
                Matchers.is("{elem, (this Set)}"),
                Matchers.is("{(this Set), elem}")
        ));
        // Empty set string
        ConcurrentSet<Integer> empty = new ConcurrentSet<>();
        assertEquals("{}", empty.toString());
    }

    @Test
    public void testEqualsHandlesClassCastExceptionGracefully() {
        ConcurrentSet<String> cs = new ConcurrentSet<>();
        cs.add("hello");
        // Compare with a Set containing an incompatible type
        Set<Object> other = new HashSet<>();
        other.add(123); // Integer, not String
        assertFalse(cs.equals(other));
    }

    @Test
    public void testEqualsHandlesNullPointerExceptionGracefullyWhenIterating() {
        // Create a malicious Set that throws NPE on iterator()
        Set<String> badSet = new AbstractSet<String>() {
            @Override
            public Iterator<String> iterator() {
                throw new NullPointerException("forced");
            }

            @Override
            public int size() {
                return 1;
            }
        };
        ConcurrentSet<String> cs = new ConcurrentSet<>();
        cs.add("test");
        assertFalse(cs.equals(badSet));
    }
}
