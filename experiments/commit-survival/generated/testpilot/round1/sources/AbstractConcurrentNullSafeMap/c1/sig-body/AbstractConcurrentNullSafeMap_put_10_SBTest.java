package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Tests the {@code put(K,V)} implementation of {@link AbstractConcurrentNullSafeMap}.
 * The test verifies that:
 * <ul>
 *   <li>Putting a new entry returns {@code null} and stores the value.</li>
 *   <li>Putting a {@code null} key or value is handled safely (no NPE) and the previous
 *       value is correctly returned after un‑masking.</li>
 *   <li>Subsequent {@code get} calls return the expected (possibly {@code null}) values.</li>
 * </ul>
 */
public class AbstractConcurrentNullSafeMap_put_10_SBTest {

    /**
     * Concrete implementation of {@link AbstractConcurrentNullSafeMap} that uses a
     * {@link ConcurrentHashMap} as the backing store. This allows us to exercise the
     * {@code put} method without needing the full library implementation.
     */
    private static class TestMap extends AbstractConcurrentNullSafeMap<String, String> {
        TestMap() {
            // The abstract class expects a mutable map; we provide a simple concurrent hash map.
            this.internalMap = new ConcurrentHashMap<>();
        }
    }

    @Test
    public void testPut() {
        TestMap map = new TestMap();

        // 1. Put a non‑null key/value pair.
        String prev1 = map.put("key1", "value1");
        assertNull("First insertion should return null", prev1);
        assertEquals("value1", map.get("key1"));

        // 2. Put a null key with a non‑null value.
        String prev2 = map.put(null, "nullKeyValue");
        assertNull("Inserting a null key for the first time should return null", prev2);
        assertEquals("nullKeyValue", map.get(null));

        // 3. Replace the value for a non‑null key with null.
        String prev3 = map.put("key1", null);
        assertEquals("Previous value for key1 should be 'value1'", "value1", prev3);
        assertNull("After putting null, the value for key1 should be null", map.get("key1"));

        // 4. Replace the value for a null key with null.
        String prev4 = map.put(null, null);
        assertEquals("Previous value for null key should be 'nullKeyValue'", "nullKeyValue", prev4);
        assertNull("After putting null, the value for null key should be null", map.get(null));
    }
}
