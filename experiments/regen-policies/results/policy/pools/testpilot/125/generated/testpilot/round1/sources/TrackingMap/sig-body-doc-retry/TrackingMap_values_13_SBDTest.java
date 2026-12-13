package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.Collection;
import java.util.HashMap;

/**
 * Tests the {@code values()} view of {@link TrackingMap}.
 */
public class TrackingMap_values_13_SBDTest {

    @Test
    public void testValues() {
        // Arrange: create a TrackingMap and populate it
        TrackingMap<String, Integer> map = new TrackingMap<>(new HashMap<>());
        map.put("alpha", 10);
        map.put("beta", 20);
        map.put("gamma", 30);

        // Act: obtain the values collection
        Collection<Integer> values = map.values();

        // Assert: the collection reflects the map's contents
        assertNotNull("values() should never return null", values);
        assertEquals("Collection size should match map size", 3, values.size());
        assertThat("Values collection should contain all map values",
                values, containsInAnyOrder(10, 20, 30));

        // Act: remove a value via the collection view
        boolean removed = values.remove(20);
        assertTrue("Removing an existing value should return true", removed);

        // Assert: the removal is reflected in the underlying map
        assertEquals("Map size should decrease after removal via values()", 2, map.size());
        assertFalse("Map should no longer contain the removed key", map.containsKey("beta"));
        assertThat("Values collection should no longer contain the removed value",
                values, not(hasItem(20)));
        assertThat("Values collection should now contain only the remaining values",
                values, containsInAnyOrder(10, 30));

        // Act: add a new entry to the map
        map.put("delta", 40);

        // Assert: the values view reflects the new entry automatically
        assertEquals("Map size should be 3 after adding a new entry", 3, map.size());
        assertThat("Values collection should contain the newly added value",
                values, hasItem(40));
        assertThat("Values collection should now contain all three values",
                values, containsInAnyOrder(10, 30, 40));
    }
}
