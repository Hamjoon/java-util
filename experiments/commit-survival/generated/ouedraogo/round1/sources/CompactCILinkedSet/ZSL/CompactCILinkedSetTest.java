package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;

/**
 * Comprehensive JUnit‑4 test suite for {@link CompactCILinkedSet}.
 * The tests verify:
 * <ul>
 *   <li>basic Set contract (size, isEmpty, add, remove, clear, iterator, contains)</li>
 *   <li>case‑insensitive behavior introduced by {@code isCaseInsensitive()}</li>
 *   <li>preservation of insertion order once the internal delegate switches to a linked set
 *       (i.e. after {@code size() > compactSize()})</li>
 *   <li>construction from an existing {@link Collection}</li>
 * </ul>
 *
 * The {@code compactSize()} method is {@code protected} in {@link CompactSet};
 * we obtain its value via reflection so the tests stay robust even if the
 * default threshold changes in future library versions.
 */
public class CompactCILinkedSetTest {

    /** Helper to retrieve the protected {@code compactSize()} value via reflection. */
    private static int getCompactSize(CompactCILinkedSet<?> set) throws Exception {
        Method m = CompactSet.class.getDeclaredMethod("compactSize");
        m.setAccessible(true);
        return (Integer) m.invoke(set);
    }

    @Test
    public void testEmptySet() {
        CompactCILinkedSet<String> set = new CompactCILinkedSet<>();
        assertTrue("New set should be empty", set.isEmpty());
        assertEquals("Size should be 0", 0, set.size());
        assertFalse("Contains should be false for any element", set.contains("anything"));
    }

    @Test
    public void testAddAndContains() {
        CompactCILinkedSet<String> set = new CompactCILinkedSet<>();
        assertTrue("First add must succeed", set.add("Alpha"));
        assertEquals(1, set.size());
        assertTrue(set.contains("Alpha"));
        assertFalse(set.contains("alpha")); // case‑sensitivity is overridden only after switch; still case‑sensitive now

        // Adding duplicate (same case) must return false and not change size
        assertFalse("Adding duplicate should return false", set.add("Alpha"));
        assertEquals(1, set.size());

        // Adding a different element
        assertTrue(set.add("Beta"));
        assertEquals(2, set.size());
        assertTrue(set.contains("Beta"));
    }

    @Test
    public void testRemoveAndClear() {
        CompactCILinkedSet<String> set = new CompactCILinkedSet<>();
        set.add("One");
        set.add("Two");
        set.add("Three");
        assertEquals(3, set.size());

        // Remove existing element
        assertTrue("Remove should succeed for existing element", set.remove("Two"));
        assertEquals(2, set.size());
        assertFalse(set.contains("Two"));

        // Remove non‑existing element
        assertFalse("Remove should fail for missing element", set.remove("Four"));
        assertEquals(2, set.size());

        // Clear the set
        set.clear();
        assertTrue(set.isEmpty());
        assertEquals(0, set.size());
    }

    @Test
    public void testCaseInsensitiveBehavior() throws Exception {
        CompactCILinkedSet<String> set = new CompactCILinkedSet<>();

        // Add an element in mixed case
        assertTrue(set.add("Hello"));
        assertEquals(1, set.size());

        // The set is case‑insensitive **only after** it switches to the linked delegate.
        // Force the switch by adding enough elements.
        int threshold = getCompactSize(set);
        for (int i = 0; i <= threshold; i++) {
            set.add("Item" + i);
        }

        // Now the internal delegate is a CaseInsensitiveSet; adding a different case
        // version of an existing element must be considered a duplicate.
        assertFalse("Adding 'hello' (different case) should be duplicate", set.add("hello"));
        assertEquals("Size must not increase after duplicate add", threshold + 2, set.size());

        // contains must be case‑insensitive as well
        assertTrue("Set should contain 'HELLO' (case‑insensitive)", set.contains("HELLO"));
        assertTrue("Set should contain original 'Hello'", set.contains("Hello"));
    }

    @Test
    public void testInsertionOrderPreservedAfterSwitch() throws Exception {
        CompactCILinkedSet<String> set = new CompactCILinkedSet<>();

        int threshold = getCompactSize(set);
        // Insert elements up to (threshold + 1) to trigger the switch.
        List<String> inserted = new ArrayList<>();
        for (int i = 0; i <= threshold + 1; i++) {
            String value = "elem" + i;
            inserted.add(value);
            set.add(value);
        }
        assertEquals("Size must match number inserted", threshold + 2, set.size());

        // Verify iterator returns elements in insertion order.
        List<String> iterated = new ArrayList<>();
        for (Iterator<String> it = set.iterator(); it.hasNext(); ) {
            iterated.add(it.next());
        }
        assertThat("Iteration order must equal insertion order", iterated, contains(inserted.toArray()));
    }

    @Test
    public void testConstructorFromCollection() throws Exception {
        // Prepare a collection with duplicates and mixed case strings.
        Collection<String> source = new ArrayList<>();
        source.add("Apple");
        source.add("Banana");
        source.add("apple");   // duplicate when case‑insensitive
        source.add("Cherry");
        source.add("BANANA");  // duplicate when case‑insensitive

        CompactCILinkedSet<String> set = new CompactCILinkedSet<>(source);

        // After construction the set must have eliminated case‑insensitive duplicates.
        // The exact number depends on whether the internal delegate switched during construction.
        // We can compute the expected size using the known case‑insensitive behavior.
        assertEquals("Set must contain 3 unique case‑insensitive elements", 3, set.size());

        // Verify that each logical element is present, regardless of case.
        assertTrue(set.contains("APPLE"));
        assertTrue(set.contains("banana"));
        assertTrue(set.contains("CHERRY"));
    }

    @Test
    public void testIteratorRemove() throws Exception {
        CompactCILinkedSet<String> set = new CompactCILinkedSet<>();
        set.add("x");
        set.add("y");
        set.add("z");

        Iterator<String> it = set.iterator();
        while (it.hasNext()) {
            String val = it.next();
            if ("y".equalsIgnoreCase(val)) {
                it.remove(); // remove via iterator
            }
        }

        assertEquals(2, set.size());
        assertFalse(set.contains("y"));
        assertTrue(set.contains("x"));
        assertTrue(set.contains("z"));
    }
}
