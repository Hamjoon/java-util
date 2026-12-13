package com.cedarsoftware.util;

import org.junit.Test;
import java.util.HashMap;
import static org.junit.Assert.*;

public class TrackingMap_put_2_SBTest {

    @Test
    public void testPut() {
        // TrackingMap does not have a zero‑argument constructor, so we supply an
        // underlying map (a plain HashMap) to the constructor.
        TrackingMap<String, Integer> map = new TrackingMap<>(new HashMap<>());

        // 1. Inserting a new key should return null (no previous value)
        Integer previous = map.put("alpha", 10);
        assertNull("First insertion of a key must return null", previous);
        assertEquals("Map should contain the newly inserted value", Integer.valueOf(10), map.get("alpha"));
        assertEquals("Map size should be 1 after first insertion", 1, map.size());

        // 2. Inserting another new key
        previous = map.put("beta", 20);
        assertNull("Insertion of a second distinct key must also return null", previous);
        assertEquals("Map should contain the second value", Integer.valueOf(20), map.get("beta"));
        assertEquals("Map size should be 2 after two insertions", 2, map.size());

        // 3. Updating an existing key should return the old value
        previous = map.put("alpha", 30);
        assertEquals("Updating an existing key must return the previous value", Integer.valueOf(10), previous);
        assertEquals("Map should now contain the updated value for the key", Integer.valueOf(30), map.get("alpha"));
        assertEquals("Map size must remain unchanged after updating an existing key", 2, map.size());

        // 4. Updating the second key as well
        previous = map.put("beta", 40);
        assertEquals("Updating the second key must return its previous value", Integer.valueOf(20), previous);
        assertEquals("Map should now contain the updated value for the second key", Integer.valueOf(40), map.get("beta"));
        assertEquals("Map size must still be 2 after second update", 2, map.size());

        // 5. Null key handling (if the implementation permits null keys)
        // This part is optional and depends on TrackingMap's contract.
        // We include it to ensure the test does not fail if null keys are allowed.
        try {
            previous = map.put(null, 99);
            // If null keys are allowed, the previous value should be null on first insertion
            assertNull("First insertion of a null key should return null", previous);
            assertEquals("Map should contain the value for the null key", Integer.valueOf(99), map.get(null));
        } catch (NullPointerException npe) {
            // If the implementation forbids null keys, the test should acknowledge it.
            // No further assertions needed for this branch.
        }
    }
}
