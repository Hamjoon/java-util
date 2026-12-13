package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import com.cedarsoftware.util.ConcurrentNullSafeHashMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractConcurrentNullSafeMap_putIfAbsent_15_STest {

    @Test
    public void testPutIfAbsent() {
        // Use a concrete implementation of the abstract class.
        AbstractConcurrentNullSafeMap<String, Integer> map = new ConcurrentNullSafeHashMap<>();

        // 1. Key is absent – putIfAbsent should store the value and return null.
        Integer previous = map.putIfAbsent("alpha", 1);
        assertNull("When the key is absent, putIfAbsent must return null", previous);
        assertEquals("The value must be stored after a successful putIfAbsent", Integer.valueOf(1), map.get("alpha"));

        // 2. Key is present – putIfAbsent must not replace the existing value and must return the current value.
        previous = map.putIfAbsent("alpha", 99);
        assertEquals("When the key already exists, putIfAbsent must return the existing value", Integer.valueOf(1), previous);
        assertEquals("The original value must remain unchanged after a failed putIfAbsent", Integer.valueOf(1), map.get("alpha"));

        // 3. Null key – the map is null‑safe for values but not for keys; a NullPointerException is expected.
        try {
            map.putIfAbsent(null, 5);
            fail("Expected NullPointerException when a null key is supplied");
        } catch (NullPointerException ignored) {
            // expected behaviour
        }

        // 4. Null value – null values are allowed; the method should treat it like any other value.
        previous = map.putIfAbsent("beta", null);
        assertNull("First insertion of a null value should return null", previous);
        assertTrue("The map must contain the key after inserting a null value", map.containsKey("beta"));
        assertNull("The stored value for the key must be null", map.get("beta"));
    }
}
