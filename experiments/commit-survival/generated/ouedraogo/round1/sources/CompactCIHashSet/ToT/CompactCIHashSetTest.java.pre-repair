package com.cedarsoftware.util;

import org.junit.Test;
import java.util.Set;
import java.util.Iterator;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class CompactCIHashSetTest {

    /** Helper to create a string with a numeric suffix */
    private static String make(String base, int i) {
        return base + i;
    }

    @Test
    public void testAddAndSize() {
        CompactCIHashSet<String> set = new CompactCIHashSet<>();

        // initially empty
        assertTrue(set.isEmpty());
        assertEquals(0, set.size());

        // add a first element
        assertTrue(set.add("first"));
        assertFalse(set.isEmpty());
        assertEquals(1, set.size());

        // add duplicate – should return false and size unchanged
        assertFalse(set.add("first"));
        assertEquals(1, set.size());

        // add a second distinct element
        assertTrue(set.add("second"));
        assertEquals(2, set.size());

        // add null – CompactSet permits null (behaviour defined in parent)
        assertTrue(set.add(null));
        assertEquals(3, set.size());
        assertTrue(set.contains(null));
    }

    @Test
    public void testContainsCaseInsensitive() {
        CompactCIHashSet<String> set = new CompactCIHashSet<>();

        // add with mixed case
        assertTrue(set.add("HelloWorld"));
        assertTrue(set.add("Java"));

        // contains should be case‑insensitive
        assertTrue(set.contains("helloworld"));
        assertTrue(set.contains("HELLOWORLD"));
        assertTrue(set.contains("JaVa"));

        // negative checks
        assertFalse(set.contains("Python"));
        assertFalse(set.contains(""));
    }

    @Test
    public void testRemoveAndClear() {
        CompactCIHashSet<String> set = new CompactCIHashSet<>();
        set.add("alpha");
        set.add("beta");
        set.add("gamma");

        // remove existing element
        assertTrue(set.remove("beta"));
        assertEquals(2, set.size());
        assertFalse(set.contains("beta"));

        // remove non‑existing element
        assertFalse(set.remove("delta"));
        assertEquals(2, set.size());

        // clear the set
        set.clear();
        assertTrue(set.isEmpty());
        assertEquals(0, set.size());
    }

    @Test
    public void testIteratorOrderAndFunctionality() {
        CompactCIHashSet<String> set = new CompactCIHashSet<>();
        set.add("one");
        set.add("two");
        set.add("three");

        Iterator<String> it = set.iterator();
        assertNotNull(it);
        int count = 0;
        while (it.hasNext()) {
            String val = it.next();
            assertNotNull(val);
            assertTrue(set.contains(val));
            count++;
        }
        assertEquals(3, count);
    }

    @Test
    public void testIsCaseInsensitive() {
        CompactCIHashSet<String> set = new CompactCIHashSet<>();
        // protected method is accessible because test is in same package
        assertTrue(set.isCaseInsensitive());
    }

    @Test
    public void testGetNewSetReturnsCaseInsensitiveSet() throws Exception {
        CompactCIHashSet<String> set = new CompactCIHashSet<>();

        // Use reflection to invoke the protected getNewSet()
        java.lang.reflect.Method m = CompactSet.class.getDeclaredMethod("getNewSet");
        m.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<String> newSet = (Set<String>) m.invoke(set);

        assertNotNull(newSet);
        // The concrete class should be CaseInsensitiveSet (or a subclass thereof)
        assertThat(newSet.getClass().getSimpleName(), containsString("CaseInsensitiveSet"));
        assertTrue(newSet.isEmpty());

        // Verify that the returned set behaves case‑insensitively
        newSet.add("Test");
        assertTrue(newSet.contains("test"));
        assertTrue(newSet.contains("TEST"));
    }

    @Test
    public void testTransitionBeyondCompactSize() {
        CompactCIHashSet<String> set = new CompactCIHashSet<>();

        // Determine the compact size threshold from the protected method
        int compactThreshold = set.compactSize();

        // Fill the set up to the compact threshold
        for (int i = 0; i < compactThreshold; i++) {
            assertTrue(set.add(make("elem", i)));
        }
        assertEquals(compactThreshold, set.size());

        // Verify case‑insensitive behavior before transition
        assertTrue(set.contains("ELEM0"));
        assertTrue(set.contains("elem" + (compactThreshold - 1)));

        // Add one more element to trigger the internal switch to the delegate HashSet
        assertTrue(set.add("extra"));
        assertEquals(compactThreshold + 1, set.size());

        // After transition, case‑insensitivity must still hold
        assertTrue(set.contains("EXTRA"));
        assertTrue(set.contains("Elem0"));
        assertTrue(set.contains(make("elem", compactThreshold - 1).toUpperCase()));
    }

    @Test
    public void testAddDuplicateAfterTransition() {
        CompactCIHashSet<String> set = new CompactCIHashSet<>();

        int compactThreshold = set.compactSize();

        // Fill to just before transition
        for (int i = 0; i < compactThreshold; i++) {
            set.add(make("item", i));
        }

        // Trigger transition
        set.add("trigger");

        // Adding a duplicate (different case) after transition should return false
        assertFalse(set.add("TRIGGER"));
        assertEquals(compactThreshold + 1, set.size());
    }
}
