package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.lang.reflect.Method;
import java.util.*;

public class CompactLinkedSetTest {

    /** Helper to obtain the protected compactSize() value via reflection. */
    private int getCompactSize(CompactLinkedSet<?> set) {
        try {
            Method m = CompactSet.class.getDeclaredMethod("compactSize");
            m.setAccessible(true);
            return (Integer) m.invoke(set);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    public void testEmptySet() {
        CompactLinkedSet<String> set = new CompactLinkedSet<>();
        assertEquals("New set should have size 0", 0, set.size());
        assertTrue("New set should be empty", set.isEmpty());
    }

    @Test
    public void testAddAndContains() {
        CompactLinkedSet<Integer> set = new CompactLinkedSet<>();
        assertTrue("First add should succeed", set.add(1));
        assertTrue("Set should contain added element", set.contains(1));
        assertEquals("Size should be 1 after one add", 1, set.size());

        assertTrue("Adding a second distinct element should succeed", set.add(2));
        assertTrue("Set should contain second element", set.contains(2));
        assertEquals("Size should be 2 after two adds", 2, set.size());
    }

    @Test
    public void testAddDuplicate() {
        CompactLinkedSet<String> set = new CompactLinkedSet<>();
        assertTrue(set.add("a"));
        assertFalse("Adding duplicate should return false", set.add("a"));
        assertEquals("Size should remain 1 after duplicate add", 1, set.size());
    }

    @Test
    public void testRemove() {
        CompactLinkedSet<String> set = new CompactLinkedSet<>();
        set.add("x");
        set.add("y");

        assertTrue("Removing existing element should return true", set.remove("x"));
        assertFalse("Set should no longer contain removed element", set.contains("x"));
        assertEquals("Size should decrement after removal", 1, set.size());

        assertFalse("Removing non‑existent element should return false", set.remove("z"));
        assertEquals("Size should stay unchanged after failed removal", 1, set.size());
    }

    @Test
    public void testClear() {
        CompactLinkedSet<Integer> set = new CompactLinkedSet<>();
        set.add(10);
        set.add(20);
        set.clear();
        assertTrue("Set should be empty after clear", set.isEmpty());
        assertEquals("Size should be 0 after clear", 0, set.size());
    }

    @Test
    public void testConstructorFromCollection() {
        List<String> source = Arrays.asList("one", "two", "three");
        CompactLinkedSet<String> set = new CompactLinkedSet<>(source);
        assertEquals("Set should contain all elements from collection", source.size(), set.size());
        for (String s : source) {
            assertTrue("Set should contain element '" + s + "'", set.contains(s));
        }
    }

    @Test(expected = NullPointerException.class)
    public void testConstructorFromNullCollectionThrowsNPE() {
        new CompactLinkedSet<>(null);
    }

    @Test
    public void testAddNullElement() {
        CompactLinkedSet<String> set = new CompactLinkedSet<>();
        // CompactSet does not document null handling; this test verifies the actual behaviour.
        // If a NPE is thrown the test will fail, which is acceptable as it highlights a contract issue.
        assertTrue("Adding null should be allowed (or at least not throw)", set.add(null));
        assertTrue("Set should contain null after adding", set.contains(null));
        assertEquals("Size should be 1 after adding null", 1, set.size());
    }

    @Test
    public void testOrderPreservationBeyondCompactSize() {
        CompactLinkedSet<Integer> set = new CompactLinkedSet<>();
        int compactSize = getCompactSize(set);
        // Add compactSize + 2 elements to force transition to LinkedHashSet.
        int total = compactSize + 2;
        List<Integer> expectedOrder = new ArrayList<>();
        for (int i = 0; i < total; i++) {
            set.add(i);
            expectedOrder.add(i);
        }
        assertEquals("Size after bulk add", total, set.size());

        // Verify iterator respects insertion order.
        List<Integer> actualOrder = new ArrayList<>();
        for (Integer i : set) {
            actualOrder.add(i);
        }
        assertThat("Iteration order should match insertion order after exceeding compactSize",
                actualOrder, is(expectedOrder));
    }

    @Test
    public void testIteratorAfterRemovalsAndReadds() {
        CompactLinkedSet<String> set = new CompactLinkedSet<>();
        int compactSize = getCompactSize(set);
        // Fill beyond compactSize to use LinkedHashSet.
        for (int i = 0; i < compactSize + 3; i++) {
            set.add("val" + i);
        }

        // Remove a middle element and re‑add it.
        assertTrue(set.remove("val2"));
        assertTrue(set.add("val2"));

        // Expected order: original order, but "val2" should now appear at the end.
        List<String> expected = new ArrayList<>();
        for (int i = 0; i < compactSize + 3; i++) {
            if (i != 2) {
                expected.add("val" + i);
            }
        }
        expected.add("val2"); // re‑added at end

        List<String> actual = new ArrayList<>();
        for (String s : set) {
            actual.add(s);
        }

        assertThat("Iterator order should reflect removal and re‑addition", actual, is(expected));
    }
}
