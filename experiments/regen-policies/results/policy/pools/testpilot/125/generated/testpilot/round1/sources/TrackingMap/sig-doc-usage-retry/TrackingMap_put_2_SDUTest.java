package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link TrackingMap#put(Object, Object)}.
 */
public class TrackingMap_put_2_SDUTest {

    @Test
    public void testPut() {
        // Create an empty TrackingMap
        TrackingMap<String, Integer> map = new TrackingMap<String, Integer>();

        // 1. Inserting a new key should return null (no previous mapping)
        assertNull("First insertion of a key must return null", map.put("alpha", 10));

        // Verify the map now contains the entry
        assertThat("Map should contain the newly inserted value", map.get("alpha"), Matchers.equalTo(10));
        assertEquals("Map size should be 1 after first insertion", 1, map.size());

        // 2. Inserting a second distinct key should also return null
        assertNull("Insertion of a second distinct key must return null", map.put("beta", 20));
        assertThat("Second key should be retrievable", map.get("beta"), Matchers.equalTo(20));
        assertEquals("Map size should be 2 after two insertions", 2, map.size());

        // 3. Overwriting an existing key must return the previous value
        Integer previous = map.put("alpha", 30);
        assertThat("Overwriting should return the previous value", previous, Matchers.equalTo(10));
        assertThat("Value for 'alpha' should be updated", map.get("alpha"), Matchers.equalTo(30));
        assertEquals("Map size must remain unchanged after overwrite", 2, map.size());

        // 4. Storing a null value is allowed and should behave like a normal put
        assertNull("Putting a null value for a new key returns null", map.put("gamma", null));
        assertTrue("Map should contain the key even if the value is null", map.containsKey("gamma"));
        assertNull("Retrieving a null value should return null", map.get("gamma"));
        assertEquals("Map size should increase after adding a null value", 3, map.size());

        // 5. Overwriting a key that currently maps to null should return null
        assertNull("Overwriting a null-mapped key should return null", map.put("gamma", 40));
        assertThat("Value for 'gamma' should be updated to non‑null", map.get("gamma"), Matchers.equalTo(40));
        assertEquals("Map size must stay the same after overwriting null value", 3, map.size());

        // 6. Null key handling (if supported) – TrackingMap follows standard Map contract,
        //    so a null key is allowed unless the implementation forbids it.
        //    The test guards against UnsupportedOperationException.
        try {
            Integer prevNullKey = map.put(null, 99);
            assertNull("First insertion of a null key should return null", prevNullKey);
            assertThat("Null key should retrieve the associated value", map.get(null), Matchers.equalTo(99));
            assertEquals("Map size should reflect the null key entry", 4, map.size());
        } catch (UnsupportedOperationException e) {
            // If the implementation does not support null keys, the test passes as long as
            // the exception is thrown consistently.
            // Verify that the map size has not changed due to the failed insertion.
            assertEquals("Map size must remain unchanged when null keys are unsupported", 3, map.size());
        }
    }
}
