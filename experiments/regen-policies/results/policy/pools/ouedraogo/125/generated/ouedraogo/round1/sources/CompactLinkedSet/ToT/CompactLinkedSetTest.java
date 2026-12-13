package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.Arrays;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.ArrayList;

/**
 * Comprehensive JUnit‑4 test suite for {@link CompactLinkedSet}.
 *
 * The tests cover:
 * <ul>
 *   <li>Construction (default and collection‑based)</li>
 *   <li>Core {@link Set} contract methods (add, remove, contains, size, clear, etc.)</li>
 *   <li>Insertion‑order preservation (iterator order)</li>
 *   <li>Deprecated behaviours ( {@code isCaseInsensitive()}, {@code getNewSet()} )</li>
 *   <li>Edge cases such as duplicate elements and null collection arguments</li>
 * </ul>
 *
 * No mocking frameworks are used; all objects are created via the public API
 * supplied in the source snippet.
 */
public class CompactLinkedSetTest {

    /*--------------------------------------------------------------
     *  Construction tests
     *--------------------------------------------------------------*/

    @Test
    public void defaultConstructorCreatesEmptySet() {
        CompactLinkedSet<String> set = new CompactLinkedSet<>();
        assertTrue("New set should be empty", set.isEmpty());
        assertEquals("Size of new set must be 0", 0, set.size());
        assertTrue("isCaseInsensitive() must return true", set.isCaseInsensitive());
    }

    @Test
    public void collectionConstructorCopiesElements() {
        Collection<String> source = Arrays.asList("one", "two", "three");
        CompactLinkedSet<String> set = new CompactLinkedSet<>(source);

        assertEquals("All elements must be copied", source.size(), set.size());
        for (String s : source) {
            assertTrue("Set must contain element '" + s + "'", set.contains(s));
        }
    }

    @Test(expected = NullPointerException.class)
    public void collectionConstructorRejectsNull() {
        new CompactLinkedSet<String>(null);
    }

    /*--------------------------------------------------------------
     *  Core Set contract tests
     *--------------------------------------------------------------*/

    @Test
    public void addIncreasesSizeAndAllowsContain() {
        CompactLinkedSet<Integer> set = new CompactLinkedSet<>();
        assertTrue(set.add(10));
        assertEquals(1, set.size());
        assertTrue(set.contains(10));
    }

    @Test
    public void addDuplicateReturnsFalseAndDoesNotChangeSize() {
        CompactLinkedSet<String> set = new CompactLinkedSet<>();
        assertTrue(set.add("dup"));
        assertFalse("Adding duplicate should return false", set.add("dup"));
        assertEquals("Size must stay 1 after duplicate add", 1, set.size());
    }

    @Test
    public void removeDeletesElementAndUpdatesSize() {
        CompactLinkedSet<String> set = new CompactLinkedSet<>();
        set.add("removeMe");
        assertTrue(set.remove("removeMe"));
        assertFalse(set.contains("removeMe"));
        assertEquals(0, set.size());
    }

    @Test
    public void clearEmptiesTheSet() {
        CompactLinkedSet<String> set = new CompactLinkedSet<>(Arrays.asList("a", "b", "c"));
        assertFalse(set.isEmpty());
        set.clear();
        assertTrue(set.isEmpty());
        assertEquals(0, set.size());
    }

    @Test
    public void containsAllWorks() {
        CompactLinkedSet<String> set = new CompactLinkedSet<>(Arrays.asList("x", "y", "z"));
        assertTrue(set.containsAll(Arrays.asList("x", "z")));
        assertFalse(set.containsAll(Arrays.asList("x", "unknown")));
    }

    @Test
    public void addAllAddsAllElementsAndIgnoresDuplicates() {
        CompactLinkedSet<String> set = new CompactLinkedSet<>();
        Collection<String> toAdd = Arrays.asList("a", "b", "a", "c");
        assertTrue(set.addAll(toAdd));
        assertEquals(3, set.size());
        assertTrue(set.containsAll(Arrays.asList("a", "b", "c")));
    }

    @Test
    public void retainAllKeepsOnlySpecifiedElements() {
        CompactLinkedSet<String> set = new CompactLinkedSet<>(Arrays.asList("keep1", "keep2", "discard"));
        assertTrue(set.retainAll(Arrays.asList("keep1", "keep2")));
        assertEquals(2, set.size());
        assertTrue(set.containsAll(Arrays.asList("keep1", "keep2")));
        assertFalse(set.contains("discard"));
    }

    @Test
    public void removeAllDeletesSpecifiedElements() {
        CompactLinkedSet<String> set = new CompactLinkedSet<>(Arrays.asList("a", "b", "c", "d"));
        assertTrue(set.removeAll(Arrays.asList("b", "d", "nonexistent")));
        assertEquals(2, set.size());
        assertFalse(set.contains("b"));
        assertFalse(set.contains("d"));
        assertTrue(set.containsAll(Arrays.asList("a", "c")));
    }

    /*--------------------------------------------------------------
     *  Iterator order (insertion order) tests
     *--------------------------------------------------------------*/

    @Test
    public void iteratorPreservesInsertionOrder() {
        CompactLinkedSet<String> set = new CompactLinkedSet<>();
        List<String> inserted = Arrays.asList("first", "second", "third", "fourth");
        for (String s : inserted) {
            set.add(s);
        }

        List<String> iterated = new ArrayList<>();
        for (Iterator<String> it = set.iterator(); it.hasNext(); ) {
            iterated.add(it.next());
        }

        assertEquals("Iterator must follow insertion order", inserted, iterated);
    }

    /*--------------------------------------------------------------
     *  Deprecated / special behaviour tests
     *--------------------------------------------------------------*/

    @Test
    public void isCaseInsensitiveAlwaysTrue() {
        CompactLinkedSet<String> set = new CompactLinkedSet<>();
        assertTrue("isCaseInsensitive() must return true", set.isCaseInsensitive());
    }

    @Test
    public void getNewSetReturnsNull() {
        CompactLinkedSet<String> set = new CompactLinkedSet<>();
        // The method is protected; use reflection to invoke it.
        try {
            java.lang.reflect.Method m = CompactSet.class.getDeclaredMethod("getNewSet");
            m.setAccessible(true);
            Object result = m.invoke(set);
            assertNull("Deprecated getNewSet() should return null", result);
        } catch (Exception e) {
            fail("Reflection on getNewSet failed: " + e);
        }
    }

    /*--------------------------------------------------------------
     *  Equality and hashCode sanity checks
     *--------------------------------------------------------------*/

    @Test
    public void equalsAndHashCodeBehaveConsistently() {
        CompactLinkedSet<String> set1 = new CompactLinkedSet<>(Arrays.asList("a", "b"));
        CompactLinkedSet<String> set2 = new CompactLinkedSet<>(Arrays.asList("b", "a"));
        CompactLinkedSet<String> set3 = new CompactLinkedSet<>(Arrays.asList("a"));

        assertTrue("Sets with same elements must be equal", set1.equals(set2));
        assertEquals("Equal sets must have same hashCode", set1.hashCode(), set2.hashCode());

        assertFalse("Sets with different elements must not be equal", set1.equals(set3));
    }

    /*--------------------------------------------------------------
     *  toString sanity check
     *--------------------------------------------------------------*/

    @Test
    public void toStringContainsAllElements() {
        CompactLinkedSet<String> set = new CompactLinkedSet<>(Arrays.asList("one", "two"));
        String s = set.toString();
        assertThat(s, both(containsString("one")).and(containsString("two")));
    }
}
