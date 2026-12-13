package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import com.cedarsoftware.util.CompactMap;
import com.cedarsoftware.util.CompactSet.Builder;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class CompactSetTest {

    /* --------------------------------------------------------------
     *  Basic construction & default behaviour tests
     * -------------------------------------------------------------- */

    @Test
    public void defaultConstructorCreatesEmptySet() {
        CompactSet<String> set = new CompactSet<>();
        assertTrue("New set must be empty", set.isEmpty());
        assertEquals("Size of new set must be 0", 0, set.size());
    }

    @Test
    public void collectionConstructorCopiesElements() {
        List<String> list = Arrays.asList("a", "b", "c", "a");
        CompactSet<String> set = new CompactSet<>(list);
        assertEquals("Duplicates must be eliminated", 3, set.size());
        assertTrue(set.containsAll(Arrays.asList("a", "b", "c")));
    }

    @Test(expected = IllegalStateException.class)
    public void compactSizeLessThanTwoThrowsException() {
        // Subclass to override compactSize to 1, forcing the IllegalStateException
        CompactSet<Integer> broken = new CompactSet<Integer>() {
            @Override
            protected int compactSize() {
                return 1; // illegal value
            }
        };
        // constructor should have already thrown; line below is never reached
        broken.size();
    }

    /* --------------------------------------------------------------
     *  Builder configuration tests
     * -------------------------------------------------------------- */

    @Test
    public void builderCaseInsensitiveSortedSetWorks() {
        CompactSet<String> set = CompactSet.<String>builder()
                .caseSensitive(false)   // case‑insensitive
                .sortedOrder()          // natural order
                .compactSize(80)
                .build();

        assertTrue(set.add("Apple"));
        assertFalse("Adding case‑insensitive duplicate must return false", set.add("apple"));
        assertEquals(1, set.size());
        assertTrue(set.contains("APPLE"));

        // iterator must return the single element in sorted order (trivial)
        Iterator<String> it = set.iterator();
        assertTrue(it.hasNext());
        assertEquals("Apple", it.next());
        assertFalse(it.hasNext());
    }

    @Test
    public void builderInsertionOrderPreservesSequence() {
        CompactSet<Integer> set = CompactSet.<Integer>builder()
                .insertionOrder()
                .build();

        set.add(5);
        set.add(3);
        set.add(9);
        List<Integer> expected = Arrays.asList(5, 3, 9);
        List<Integer> actual = new ArrayList<>();
        for (Integer i : set) {
            actual.add(i);
        }
        assertEquals("Insertion order must be preserved", expected, actual);
    }

    @Test
    public void builderReverseOrderIteratesInReverse() {
        CompactSet<Integer> set = CompactSet.<Integer>builder()
                .reverseOrder()
                .build();

        set.add(1);
        set.add(3);
        set.add(2);
        // natural order would be 1,2,3 → reverse should be 3,2,1
        List<Integer> expected = Arrays.asList(3, 2, 1);
        List<Integer> actual = new ArrayList<>();
        for (Integer i : set) {
            actual.add(i);
        }
        assertEquals("Reverse order must be applied", expected, actual);
    }

    @Test
    public void builderNoOrderBehavesLikeHashSet() {
        CompactSet<String> set = CompactSet.<String>builder()
                .noOrder()
                .build();

        set.addAll(Arrays.asList("x", "y", "z"));
        assertEquals(3, set.size());
        assertTrue(set.containsAll(Arrays.asList("x", "y", "z")));
        // Order is unspecified – just ensure all elements are present
    }

    /* --------------------------------------------------------------
     *  Core Set operations
     * -------------------------------------------------------------- */

    @Test
    public void addRemoveClearWorkflow() {
        CompactSet<String> set = new CompactSet<>();
        assertTrue(set.add("one"));
        assertTrue(set.add("two"));
        assertFalse(set.add("one")); // duplicate

        assertEquals(2, set.size());
        assertTrue(set.contains("one"));
        assertTrue(set.remove("one"));
        assertFalse(set.contains("one"));
        assertEquals(1, set.size());

        set.clear();
        assertTrue(set.isEmpty());
    }

    @Test
    public void addAllReturnsTrueOnlyIfModified() {
        CompactSet<Integer> set = new CompactSet<>();
        List<Integer> first = Arrays.asList(1, 2, 3);
        assertTrue(set.addAll(first)); // modifies

        List<Integer> second = Arrays.asList(2, 3, 4);
        assertTrue(set.addAll(second)); // adds 4 only → true

        List<Integer> third = Arrays.asList(1, 2, 3, 4);
        assertFalse(set.addAll(third)); // no new element → false

        assertEquals(4, set.size());
        assertTrue(set.containsAll(Arrays.asList(1, 2, 3, 4)));
    }

    @Test
    public void retainAllKeepsOnlySpecifiedElements() {
        CompactSet<String> set = new CompactSet<>(Arrays.asList("a", "b", "c"));
        boolean changed = set.retainAll(Arrays.asList("b", "c", "d"));
        assertTrue(changed);
        assertEquals(2, set.size());
        assertTrue(set.containsAll(Arrays.asList("b", "c")));
        assertFalse(set.contains("a"));
    }

    @Test
    public void removeAllEliminatesGivenElements() {
        CompactSet<Integer> set = new CompactSet<>(Arrays.asList(1, 2, 3, 4));
        boolean changed = set.removeAll(Arrays.asList(2, 4, 6));
        assertTrue(changed);
        assertEquals(2, set.size());
        assertTrue(set.containsAll(Arrays.asList(1, 3)));
        assertFalse(set.contains(2));
        assertFalse(set.contains(4));
    }

    @Test
    public void containsAllDelegatesToKeySet() {
        CompactSet<String> set = new CompactSet<>(Arrays.asList("alpha", "beta"));
        assertTrue(set.containsAll(Arrays.asList("alpha", "beta")));
        assertFalse(set.containsAll(Arrays.asList("alpha", "gamma")));
    }

    @Test
    public void iteratorWorksAndSupportsRemoval() {
        CompactSet<String> set = new CompactSet<>(Arrays.asList("x", "y", "z"));
        Iterator<String> it = set.iterator();
        int count = 0;
        while (it.hasNext()) {
            String val = it.next();
            if ("y".equals(val)) {
                it.remove();
            }
            count++;
        }
        assertEquals(3, count);
        assertEquals(2, set.size());
        assertFalse(set.contains("y"));
    }

    /* --------------------------------------------------------------
     *  Array conversion tests
     * -------------------------------------------------------------- */

    @Test
    public void toArrayReturnsAllElements() {
        CompactSet<String> set = new CompactSet<>(Arrays.asList("one", "two"));
        Object[] arr = set.toArray();
        assertThat(Arrays.asList(arr), containsInAnyOrder("one", "two"));
    }

    @Test
    public void toArrayTypedReturnsCorrectRuntimeType() {
        CompactSet<Integer> set = new CompactSet<>(Arrays.asList(10, 20));
        Integer[] target = new Integer[0];
        Integer[] result = set.toArray(target);
        assertArrayEquals(new Integer[]{10, 20}, result);
        assertEquals(Integer[].class, result.getClass());
    }

    @Test
    public void toArrayTypedWithLargeArrayUsesSuppliedArray() {
        CompactSet<String> set = new CompactSet<>(Arrays.asList("a", "b"));
        String[] supplied = new String[5];
        supplied[2] = "placeholder";
        String[] result = set.toArray(supplied);
        // The API should fill the supplied array and set the element after the last to null
        assertEquals(2, set.size());
        assertNull(result[2]); // null terminator per java.util.Collection contract
        assertThat(Arrays.asList(result), hasItem("a"));
        assertThat(Arrays.asList(result), hasItem("b"));
    }

    /* --------------------------------------------------------------
     *  Object contract tests (equals, hashCode, toString)
     * -------------------------------------------------------------- */

    @Test
    public void equalsAndHashCodeAreConsistentWithUnderlyingKeySet() {
        CompactSet<String> set1 = new CompactSet<>(Arrays.asList("p", "q"));
        CompactSet<String> set2 = new CompactSet<>(Arrays.asList("q", "p"));
        assertTrue(set1.equals(set2));
        assertEquals(set1.hashCode(), set2.hashCode());

        // Different content → not equal
        CompactSet<String> set3 = new CompactSet<>(Arrays.asList("p"));
        assertFalse(set1.equals(set3));
    }

    @Test
    public void toStringMatchesKeySetRepresentation() {
        CompactSet<Integer> set = new CompactSet<>(Arrays.asList(3, 1, 2));
        // Order depends on default map (unordered). We only verify format.
        String s = set.toString();
        assertTrue("String must start with '[' and end with ']'", s.startsWith("[") && s.endsWith("]"));
        // Remove brackets and split
        String inner = s.substring(1, s.length() - 1).trim();
        if (!inner.isEmpty()) {
            List<String> parts = Arrays.asList(inner.split(",\\s*"));
            assertThat(parts, containsInAnyOrder("1", "2", "3"));
        }
    }

    /* --------------------------------------------------------------
     *  Null handling tests (behaviour depends on CompactMap implementation)
     * -------------------------------------------------------------- */

    @Test
    public void addNullIsSupportedAndTreatsAsSingleElement() {
        CompactSet<String> set = new CompactSet<>();
        assertTrue(set.add(null));
        assertFalse(set.add(null)); // duplicate
        assertEquals(1, set.size());
        assertTrue(set.contains(null));
        assertTrue(set.remove(null));
        assertFalse(set.contains(null));
    }

    @Test
    public void removeNonExistingElementReturnsFalse() {
        CompactSet<String> set = new CompactSet<>(Arrays.asList("a"));
        assertFalse(set.remove("nonexistent"));
        assertFalse(set.remove(null)); // null not present
    }

    /* --------------------------------------------------------------
     *  Additional edge‑case: builder with custom compactSize (valid)
     * -------------------------------------------------------------- */

    @Test
    public void builderWithValidCompactSizeCreatesSet() {
        CompactSet<String> set = CompactSet.<String>builder()
                .compactSize(5) // valid, >=2
                .build();
        set.add("x");
        assertTrue(set.contains("x"));
    }
}
