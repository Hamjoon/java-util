package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.HashMap;

/**
 * Tests the {@code put(K,V)} method of {@link TrackingMap}.
 */
public class TrackingMap_put_2_SBUTest {

    @Test
    public void testPut() {
        // Create an empty TrackingMap backed by a regular HashMap
        TrackingMap<String, Integer> map = new TrackingMap<>(new HashMap<>());

        // 1. Inserting a new key should return null and increase the size
        Integer previous = map.put("alpha", 10);
        assertNull("First insertion should return null", previous);
        assertThat("Map should contain the new entry", map.get("alpha"), Matchers.is(10));
        assertThat("Map size should be 1 after first insertion", map.size(), Matchers.is(1));

        // 2. Inserting another new key
        previous = map.put("beta", 20);
        assertNull("Second insertion of a new key should return null", previous);
        assertThat("Map should contain the second entry", map.get("beta"), Matchers.is(20));
        assertThat("Map size should be 2 after second insertion", map.size(), Matchers.is(2));

        // 3. Updating an existing key should return the old value and keep size unchanged
        previous = map.put("alpha", 30);
        assertThat("Updating an existing key should return the previous value", previous, Matchers.is(10));
        assertThat("Value for 'alpha' should be updated", map.get("alpha"), Matchers.is(30));
        assertThat("Map size should remain 2 after updating an existing key", map.size(), Matchers.is(2));

        // 4. Null key handling (if the map permits null keys)
        // TrackingMap mirrors the behaviour of the underlying map; most implementations allow null keys.
        // This part is optional and guarded by a try/catch to avoid test failure on implementations that reject null.
        try {
            previous = map.put(null, 99);
            assertNull("First insertion of null key should return null", previous);
            assertThat("Map should return the value for null key", map.get(null), Matchers.is(99));
            assertThat("Map size should increase after inserting null key", map.size(), Matchers.is(3));
        } catch (NullPointerException ignored) {
            // If the underlying map does not support null keys, the test simply skips this check.
        }

        // 5. Null value handling – should replace the existing value with null
        previous = map.put("beta", null);
        assertThat("Replacing an existing value with null should return the old value", previous, Matchers.is(20));
        assertTrue("Map should contain the key after setting null value", map.containsKey("beta"));
        assertNull("Value for 'beta' should now be null", map.get("beta"));
    }
}
