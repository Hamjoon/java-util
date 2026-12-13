package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Collection;
import java.util.Iterator;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Tests the {@code values()} view returned by {@link AbstractConcurrentNullSafeMap}.
 */
public class AbstractConcurrentNullSafeMap_values_22_SBTest {

    /**
     * Verifies that the collection returned by {@code values()} correctly reflects the
     * underlying map – size, iteration order (unspecified), {@code contains},
     * removal via iterator, and {@code clear()} semantics – including proper handling
     * of {@code null} values which are masked/unmasked by the map implementation.
     */
    @Test
    public void testValues() {
        // Create a concrete instance of the abstract class.
        AbstractConcurrentNullSafeMap<String, String> map = new AbstractConcurrentNullSafeMap<String, String>() {
            {
                // initialise the protected internalMap field (the abstract class uses it)
                this.internalMap = new ConcurrentHashMap<>();
            }
        };

        // Populate the map with a normal entry and a null value.
        map.put("one", "1");
        map.put("nullVal", null);

        // Obtain the values collection.
        Collection<String> values = map.values();

        // ---- size & basic contains checks ----
        assertEquals("Collection size should match map size", 2, values.size());
        assertTrue("Collection should contain the non‑null value", values.contains("1"));
        assertTrue("Collection should contain the null value", values.contains(null));
        assertFalse("Collection should not contain an absent value", values.contains("absent"));

        // ---- iterator semantics (including remove) ----
        Iterator<String> it = values.iterator();
        assertTrue("Iterator should have at least one element", it.hasNext());

        // Capture the first element to later remove it.
        String first = it.next();
        it.remove(); // remove via iterator

        // After removal the map must reflect the change.
        assertEquals("Map size should decrease after iterator.remove()", 1, map.size());
        assertEquals("Values collection size should decrease after iterator.remove()", 1, values.size());
        assertFalse("Removed value should no longer be present", values.contains(first));
        // The remaining element must be the one we did not remove.
        assertTrue("Remaining collection must still contain the other value",
                values.contains(first.equals("1") ? null : "1"));

        // ---- clear operation on the values view ----
        values.clear();
        assertTrue("Map should be empty after clearing the values view", map.isEmpty());
        assertTrue("Values collection should be empty after clear()", values.isEmpty());
    }
}
