package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Collection;
import java.util.Iterator;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Tests the {@code values()} view of {@link AbstractConcurrentNullSafeMap}.
 */
public class AbstractConcurrentNullSafeMap_values_22_SBTest {

    /** Simple concrete implementation used only for testing. */
    private static class TestMap extends AbstractConcurrentNullSafeMap<String, String> {
        TestMap() {
            super(new ConcurrentHashMap<>());
        }
    }

    @Test
    public void testValues() {
        // --------------------------------------------------------------------
        // 1. Populate the map with a mix of normal and null values.
        // --------------------------------------------------------------------
        AbstractConcurrentNullSafeMap<String, String> map = new TestMap();
        map.put("a", "1");
        map.put("b", null);
        map.put("c", "3");

        // --------------------------------------------------------------------
        // 2. Obtain the values collection and verify its basic contract.
        // --------------------------------------------------------------------
        Collection<String> values = map.values();

        assertEquals("Collection size should match map size", 3, values.size());
        assertTrue("Collection must contain the non‑null value \"1\"", values.contains("1"));
        assertTrue("Collection must contain the non‑null value \"3\"", values.contains("3"));
        assertTrue("Collection must contain the null value", values.contains(null));

        // --------------------------------------------------------------------
        // 3. Verify iterator semantics (order is unspecified, so use any‑order matcher).
        // --------------------------------------------------------------------
        List<String> iterated = new ArrayList<>();
        for (String v : values) {
            iterated.add(v);
        }
        assertThat("Iterator should expose all values", iterated,
                Matchers.containsInAnyOrder("1", "3", null));

        // --------------------------------------------------------------------
        // 4. Test removal via the iterator.
        // --------------------------------------------------------------------
        Iterator<String> it = values.iterator();
        while (it.hasNext()) {
            String v = it.next();
            if ("1".equals(v)) {
                it.remove();          // remove the entry whose value is "1"
                break;
            }
        }
        assertEquals("Map size should decrease after iterator removal", 2, map.size());
        assertFalse("Map must no longer contain the removed value", map.containsValue("1"));
        assertTrue("Remaining values must still be present", values.contains("3"));
        assertTrue("Remaining values must still contain null", values.contains(null));

        // --------------------------------------------------------------------
        // 5. Test clear() on the collection view.
        // --------------------------------------------------------------------
        values.clear();
        assertTrue("Map must be empty after clear()", map.isEmpty());
        assertEquals("Collection must report size 0 after clear()", 0, values.size());
    }
}
