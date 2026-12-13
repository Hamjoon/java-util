package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.concurrent.ConcurrentHashMap;

/**
 * Tests the {@code putIfAbsent(K, V)} implementation of {@link AbstractConcurrentNullSafeMap}.
 * The test verifies:
 * <ul>
 *   <li>Normal insertion when the key is absent.</li>
 *   <li>Returned value is the previous value when the key is already present.</li>
 *   <li>Correct handling of {@code null} keys.</li>
 *   <li>Correct handling of {@code null} values.</li>
 * </ul>
 */
public class AbstractConcurrentNullSafeMap_putIfAbsent_15_SBTest {

    @Test
    public void testPutIfAbsent() {
        // Create a concrete instance of the abstract class using an anonymous subclass.
        // The abstract class requires a backing ConcurrentMap to be supplied via its constructor.
        AbstractConcurrentNullSafeMap<String, String> map = new AbstractConcurrentNullSafeMap<String, String>(new ConcurrentHashMap<>()) {
            // No additional implementation needed; we just use the default behavior.
        };

        // 1. Simple putIfAbsent – key not present.
        assertNull("First insertion should return null (no previous value).",
                map.putIfAbsent("key1", "value1"));
        assertEquals("value1", map.get("key1"));

        // 2. putIfAbsent – key already present, should return existing value and not replace it.
        assertEquals("Existing value should be returned and not replaced.",
                "value1", map.putIfAbsent("key1", "newValue"));
        assertEquals("Value must remain unchanged after putIfAbsent on existing key.",
                "value1", map.get("key1"));

        // 3. Null key handling – first insertion.
        assertNull("Inserting a null key should behave like a normal absent key.",
                map.putIfAbsent(null, "nullKeyValue"));
        assertEquals("nullKeyValue", map.get(null));

        // 4. Null key handling – subsequent insertion should not replace.
        assertEquals("Existing value for null key should be returned.",
                "nullKeyValue", map.putIfAbsent(null, "anotherValue"));
        assertEquals("Value for null key must remain unchanged.",
                "nullKeyValue", map.get(null));

        // 5. Null value handling – first insertion with a non‑null key.
        assertNull("Inserting a null value for a new key should return null.",
                map.putIfAbsent("nullValueKey", null));
        assertNull("The stored value should be null.", map.get("nullValueKey"));

        // 6. Null value handling – subsequent insertion should not replace the existing null.
        assertNull("Existing null value should be returned (still null).",
                map.putIfAbsent("nullValueKey", "nowNotNull"));
        assertNull("The value must still be null after attempted replacement.", map.get("nullValueKey"));

        // 7. Replace null value with a non‑null value using putIfAbsent on a different key.
        assertNull("Inserting a non‑null value for a new key should return null.",
                map.putIfAbsent("anotherKey", "first"));
        assertEquals("first", map.get("anotherKey"));
        // Now replace null with a real value using a normal put (not part of putIfAbsent test but ensures map works).
        map.put("nullValueKey", "nowNotNull");
        assertEquals("nowNotNull", map.get("nullValueKey"));
    }
}
