package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactCIHashSet;
import com.cedarsoftware.util.CompactSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;

/**
 * Unit tests for {@link CompactCIHashSet}. The tests verify:
 * <ul>
 *   <li>Case‑insensitive behaviour for {@code add}, {@code contains} and {@code remove}.</li>
 *   <li>Correct handling of the transition from the compact internal storage to the
 *       delegate {@code CaseInsensitiveSet} when the number of elements exceeds {@code compactSize()}.</li>
 *   <li>Constructor that accepts a {@code Collection} correctly deduplicates case‑insensitively.</li>
 *   <li>Standard {@code Set} contract methods such as {@code clear}, {@code isEmpty} and {@code iterator}.</li>
 * </ul>
 *
 * The test class resides in the same package as the class under test, therefore it can
 * access protected members (e.g., {@code compactSize()}, {@code isCaseInsensitive()}, etc.).
 */
public class CompactCIHashSetTest {

    /** Helper to create a collection of distinct strings with a predictable pattern. */
    private Collection<String> createStringCollection(int count, String prefix) {
        Collection<String> col = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            col.add(prefix + i);
        }
        return col;
    }

    @Test
    public void testCaseInsensitiveAddAndContains() {
        CompactCIHashSet<String> set = new CompactCIHashSet<>();

        // Adding lower‑case string
        assertTrue(set.add("foo"));
        // Same value with different case should be considered duplicate
        assertFalse(set.add("FOO"));
        // Size must be 1 because the second add is a duplicate (case‑insensitive)
        assertEquals(1, set.size());

        // contains must succeed irrespective of case
        assertTrue(set.contains("foo"));
        assertTrue(set.contains("FOO"));
        assertTrue(set.contains("FoO"));
        // Non‑present value
        assertFalse(set.contains("bar"));
    }

    @Test
    public void testCaseInsensitiveRemove() {
        CompactCIHashSet<String> set = new CompactCIHashSet<>();
        set.add("Hello");
        // Remove using different case
        assertTrue(set.remove("hello"));
        // Set should now be empty
        assertTrue(set.isEmpty());
        // Removing again should return false
        assertFalse(set.remove("HELLO"));
    }

    @Test
    public void testNullElementHandling() {
        CompactCIHashSet<String> set = new CompactCIHashSet<>();
        // Null is a valid element for a Set (CompactSet follows java.util.Set semantics)
        assertTrue(set.add(null));
        assertTrue(set.contains(null));
        // Adding null again should be a duplicate
        assertFalse(set.add(null));
        assertEquals(1, set.size());
        // Removing null
        assertTrue(set.remove(null));
        assertFalse(set.contains(null));
        assertTrue(set.isEmpty());
    }

    @Test
    public void testClearAndIsEmpty() {
        CompactCIHashSet<String> set = new CompactCIHashSet<>();
        set.add("a");
        set.add("b");
        set.add("c");
        assertFalse(set.isEmpty());
        set.clear();
        assertTrue(set.isEmpty());
        assertEquals(0, set.size());
    }

    @Test
    public void testIteratorOrderAndContents() {
        CompactCIHashSet<String> set = new CompactCIHashSet<>();
        set.add("one");
        set.add("two");
        set.add("three");

        // Collect iterator results
        Collection<String> iterated = new ArrayList<>();
        for (String s : set) {
            iterated.add(s);
        }

        // Because the set is case‑insensitive, we expect exactly the three distinct values
        assertEquals(3, iterated.size());
        assertTrue(iterated.contains("one"));
        assertTrue(iterated.contains("two"));
        assertTrue(iterated.contains("three"));
    }

    @Test
    public void testConstructorWithCollectionDeduplicatesCaseInsensitive() {
        Collection<String> source = new ArrayList<>();
        source.add("Alpha");
        source.add("beta");
        source.add("ALPHA");   // duplicate of "Alpha" ignoring case
        source.add("Beta");    // duplicate of "beta" ignoring case
        source.add("Gamma");

        CompactCIHashSet<String> set = new CompactCIHashSet<>(source);
        // Expected distinct case‑insensitive values: Alpha, beta, Gamma => size 3
        assertEquals(3, set.size());
        assertTrue(set.contains("alpha"));
        assertTrue(set.contains("BETA"));
        assertTrue(set.contains("gamma"));
    }

    @Test
    public void testTransitionFromCompactToDelegateSet() {
        CompactCIHashSet<String> set = new CompactCIHashSet<>();

        // The compact threshold is defined by the protected method compactSize()
        int compactThreshold = set.compactSize();
        assertTrue("compactSize() must be > 0 for this test", compactThreshold > 0);

        // Fill the set up to the compact threshold with distinct values
        for (int i = 0; i < compactThreshold; i++) {
            assertTrue(set.add("item" + i));
        }
        // At this point the internal representation should still be the compact one
        assertEquals(compactThreshold, set.size());
        // Verify that case‑insensitivity works before the transition
        assertTrue(set.contains("ITEM0"));
        assertTrue(set.contains("Item" + (compactThreshold - 1)));

        // Add one more element to trigger the transition to the delegate CaseInsensitiveSet
        assertTrue(set.add("trigger"));
        assertEquals(compactThreshold + 1, set.size());

        // After transition, all previously added elements must still be present
        for (int i = 0; i < compactThreshold; i++) {
            assertTrue("Missing element after transition: item" + i, set.contains("ITEM" + i));
        }
        // The newly added element must be present as well
        assertTrue(set.contains("TRIGGER"));

        // Adding a duplicate (different case) after transition must not increase size
        assertFalse(set.add("TRIGGER"));  // duplicate
        assertEquals(compactThreshold + 1, set.size());

        // Verify removal works after transition
        assertTrue(set.remove("ITEM0"));
        assertFalse(set.contains("item0"));
        assertEquals(compactThreshold, set.size());
    }

    @Test
    public void testProtectedBehaviourExposure() {
        CompactCIHashSet<String> set = new CompactCIHashSet<>();
        // Verify that the set reports itself as case‑insensitive via the protected method
        assertTrue(set.isCaseInsensitive());

        // Verify that compactSize() returns a positive integer (the contract of CompactSet)
        int cs = set.compactSize();
        assertTrue("compactSize() should be positive", cs > 0);
    }
}
