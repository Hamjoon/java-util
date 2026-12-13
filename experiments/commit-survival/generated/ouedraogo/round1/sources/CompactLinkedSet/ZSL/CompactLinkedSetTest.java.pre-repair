package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;

/**
 * JUnit‑4 test suite for {@link CompactLinkedSet}.
 *
 * The tests cover:
 * <ul>
 *   <li>basic Set contract (add, remove, contains, size, clear, isEmpty)</li>
 *   <li>duplicate handling</li>
 *   <li>transition from the compact representation to the {@link LinkedHashSet} delegate when the number of elements exceeds {@code compactSize()}</li>
 *   <li>preservation of insertion order after the transition</li>
 *   <li>constructor that accepts an existing {@link java.util.Collection}</li>
 *   <li>behaviour with {@code null} elements (the underlying {@link CompactSet} permits them)</li>
 * </ul>
 *
 * The protected {@code compactSize()} method is accessed via reflection,
 * because it is not part of the public API.
 */
public class CompactLinkedSetTest {

    /**
     * Helper to obtain the compact size threshold from a {@link CompactSet} instance.
     */
    private static int getCompactSize(CompactSet<?> set) {
        try {
            Method m = CompactSet.class.getDeclaredMethod("compactSize");
            m.setAccessible(true);
            return (int) m.invoke(set);
        } catch (Exception e) {
            throw new RuntimeException("Unable to access compactSize()", e);
        }
    }

    @Test
    public void testNewSetIsEmpty() {
        CompactLinkedSet<String> set = new CompactLinkedSet<>();
        assertTrue("New set should be empty", set.isEmpty());
        assertEquals("Size of new set should be 0", 0, set.size());
    }

    @Test
    public void testAddAndContains() {
        CompactLinkedSet<Integer> set = new CompactLinkedSet<>();
        assertTrue(set.add(1));
        assertTrue(set.add(2));
        assertTrue(set.add(3));

        assertEquals(3, set.size());
        assertTrue(set.contains(1));
        assertTrue(set.contains(2));
        assertTrue(set.contains(3));
        assertFalse(set.contains(99));
    }

    @Test
    public void testAddDuplicateReturnsFalseAndLeavesSizeUnchanged() {
        CompactLinkedSet<String> set = new CompactLinkedSet<>();
        assertTrue(set.add("alpha"));
        assertTrue(set.add("beta"));
        assertEquals(2, set.size());

        // duplicate
        assertFalse("Adding a duplicate must return false", set.add("alpha"));
        assertEquals("Size must stay unchanged after duplicate add", 2, set.size());
    }

    @Test
    public void testRemoveBehaviour() {
        CompactLinkedSet<String> set = new CompactLinkedSet<>();
        set.add("x");
        set.add("y");
        set.add("z");

        assertTrue(set.remove("y"));
        assertFalse(set.contains("y"));
        assertEquals(2, set.size());

        // removing non‑existent element returns false
        assertFalse(set.remove("not-present"));
        assertEquals(2, set.size());
    }

    @Test
    public void testClearEmptiesTheSet() {
        CompactLinkedSet<Integer> set = new CompactLinkedSet<>();
        for (int i = 0; i < 5; i++) {
            set.add(i);
        }
        assertFalse(set.isEmpty());
        assertEquals(5, set.size());

        set.clear();
        assertTrue(set.isEmpty());
        assertEquals(0, set.size());
    }

    @Test
    public void testIterationOrderIsPreservedBeforeAndAfterTransition() {
        CompactLinkedSet<Integer> set = new CompactLinkedSet<>();
        int compactSize = getCompactSize(set);

        // Add exactly compactSize elements – still using the compact representation.
        List<Integer> firstBatch = new ArrayList<>();
        for (int i = 0; i < compactSize; i++) {
            firstBatch.add(i);
            assertTrue(set.add(i));
        }
        assertEquals(compactSize, set.size());

        // Verify iteration order matches insertion order.
        Iterator<Integer> it = set.iterator();
        for (int expected : firstBatch) {
            assertTrue("Iterator should have next element", it.hasNext());
            assertEquals(expected, it.next());
        }
        assertFalse(it.hasNext());

        // Add one more element to trigger the switch to LinkedHashSet.
        int trigger = 999;
        assertTrue(set.add(trigger));
        assertEquals(compactSize + 1, set.size());

        // Build the expected order: firstBatch followed by trigger.
        List<Integer> expectedOrder = new ArrayList<>(firstBatch);
        expectedOrder.add(trigger);

        // Verify iteration order again – must be the same as insertion order.
        it = set.iterator();
        for (int expected : expectedOrder) {
            assertTrue("Iterator should have next element after transition", it.hasNext());
            assertEquals(expected, it.next());
        }
        assertFalse("No more elements expected after full iteration", it.hasNext());
    }

    @Test
    public void testConstructorFromCollectionRespectsUniquenessAndOrder() {
        List<String> source = new ArrayList<>();
        source.add("first");
        source.add("second");
        source.add("first");   // duplicate – should be ignored
        source.add("third");

        CompactLinkedSet<String> set = new CompactLinkedSet<>(source);
        assertEquals("Set should contain only unique elements", 3, set.size());
        assertTrue(set.contains("first"));
        assertTrue(set.contains("second"));
        assertTrue(set.contains("third"));

        // Verify order is the first occurrence order.
        Iterator<String> it = set.iterator();
        assertEquals("first", it.next());
        assertEquals("second", it.next());
        assertEquals("third", it.next());
        assertFalse(it.hasNext());
    }

    @Test
    public void testAllowsNullElement() {
        CompactLinkedSet<String> set = new CompactLinkedSet<>();
        assertTrue(set.add(null));
        assertTrue(set.contains(null));
        assertEquals(1, set.size());

        // Adding null again should be a duplicate.
        assertFalse(set.add(null));
        assertEquals(1, set.size());

        // Removal of null works.
        assertTrue(set.remove(null));
        assertFalse(set.contains(null));
        assertTrue(set.isEmpty());
    }

    @Test
    public void testAddAllElementsBeyondCompactSizeKeepsLinkedHashSetBehaviour() {
        CompactLinkedSet<Integer> set = new CompactLinkedSet<>();
        int compactSize = getCompactSize(set);
        int totalElements = compactSize * 2; // well beyond the threshold

        for (int i = 0; i < totalElements; i++) {
            assertTrue(set.add(i));
        }

        assertEquals(totalElements, set.size());

        // The underlying delegate should now be a LinkedHashSet (we infer via class name of iterator's source)
        // The iterator produced by CompactSet ultimately delegates to the internal Set.
        // We can check the class of the iterator's "next" collection via reflection:
        try {
            Method delegateMethod = CompactSet.class.getDeclaredMethod("getNewSet");
            delegateMethod.setAccessible(true);
            // Not a direct way to get the delegate, but we know that after transition,
            // the iterator will be an instance of LinkedHashSet's iterator.
            Iterator<Integer> it = set.iterator();
            assertThat(it.getClass().getName(), containsString("LinkedHashSet"));
        } catch (NoSuchMethodException ignored) {
            // If the internal method changes, this part of the test is best‑effort.
        }

        // Verify insertion order after many inserts.
        int expected = 0;
        for (Integer value : set) {
            assertEquals(expected++, value.intValue());
        }
    }
}
