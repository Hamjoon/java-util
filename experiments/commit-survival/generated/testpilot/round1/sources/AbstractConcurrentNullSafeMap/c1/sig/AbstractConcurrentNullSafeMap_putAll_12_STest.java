package com.cedarsoftware.util;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import com.cedarsoftware.util.ConcurrentNullSafeMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link AbstractConcurrentNullSafeMap#putAll(Map)}.
 * The test verifies that:
 * <ul>
 *   <li>All non‑null entries from the source map are copied into the target map.</li>
 *   <li>A {@link NullPointerException} is thrown if the source map contains a null key or a null value.</li>
 *   <li>The target map remains unchanged when the operation fails because of a null entry.</li>
 * </ul>
 */
public class AbstractConcurrentNullSafeMap_putAll_12_STest {

    @Test
    public void testPutAll() {
        // -----------------------------------------------------------------
        // 1. Normal operation – all entries are transferred correctly.
        // -----------------------------------------------------------------
        ConcurrentNullSafeMap<String, Integer> target = new ConcurrentNullSafeMap<>();

        Map<String, Integer> source = new HashMap<>();
        source.put("one", 1);
        source.put("two", 2);
        source.put("three", 3);

        target.putAll(source);

        assertEquals("Target map should contain three entries after putAll", 3, target.size());
        assertEquals(Integer.valueOf(1), target.get("one"));
        assertEquals(Integer.valueOf(2), target.get("two"));
        assertEquals(Integer.valueOf(3), target.get("three"));

        // -----------------------------------------------------------------
        // 2. Null‑key handling – putAll must reject a map that contains a null key.
        // -----------------------------------------------------------------
        Map<String, Integer> sourceWithNullKey = new HashMap<>();
        sourceWithNullKey.put(null, 99);
        sourceWithNullKey.put("valid", 42);

        try {
            target.putAll(sourceWithNullKey);
            fail("Expected NullPointerException when source map contains a null key");
        } catch (NullPointerException expected) {
            // expected – nothing to do
        }

        // Verify that the target map has not been altered by the failed call.
        assertEquals("Target map size must remain unchanged after failed putAll", 3, target.size());
        assertNull("Null key must not have been added", target.get(null));
        assertNull("Entry with key \"valid\" must not have been added", target.get("valid"));

        // -----------------------------------------------------------------
        // 3. Null‑value handling – putAll must reject a map that contains a null value.
        // -----------------------------------------------------------------
        Map<String, Integer> sourceWithNullValue = new HashMap<>();
        sourceWithNullValue.put("alpha", 1);
        sourceWithNullValue.put("beta", null);   // illegal value

        try {
            target.putAll(sourceWithNullValue);
            fail("Expected NullPointerException when source map contains a null value");
        } catch (NullPointerException expected) {
            // expected – nothing to do
        }

        // Verify that the target map is still unchanged.
        assertEquals("Target map size must remain unchanged after failed putAll", 3, target.size());
        assertNull("Key \"beta\" must not have been added", target.get("beta"));
        assertEquals(Integer.valueOf(1), target.get("one")); // sanity check existing data
    }
}
