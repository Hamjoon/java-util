package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;

/**
 * Tests for {@link SealableNavigableMap#lastEntry()}.
 */
public class SealableNavigableMap_lastEntry_24_STest {

    @Test
    public void testLastEntry() {
        // Create a mutable SealableNavigableMap and populate it with unordered keys
        // The concrete class is not generic (diamond operator cannot be used), so we use a raw
        // constructor and let the assignment perform an unchecked conversion.
        SealableNavigableMap<Integer, String> map = new SealableNavigableMap();

        map.put(1, "one");
        map.put(3, "three");
        map.put(2, "two");

        // Verify that lastEntry returns the entry with the greatest key (3)
        Map.Entry<Integer, String> last = map.lastEntry();
        assertNotNull("lastEntry should not be null for non‑empty map", last);
        assertEquals("The key of the last entry should be 3", Integer.valueOf(3), last.getKey());
        assertEquals("The value of the last entry should be \"three\"", "three", last.getValue());

        // Remove the current greatest key and verify that lastEntry updates correctly
        map.remove(3);
        Map.Entry<Integer, String> newLast = map.lastEntry();
        assertNotNull("lastEntry should still be non‑null after removal", newLast);
        assertEquals("After removing key 3, the new greatest key should be 2", Integer.valueOf(2), newLast.getKey());
        assertEquals("The value for key 2 should be \"two\"", "two", newLast.getValue());

        // The SealableNavigableMap class does not expose a public seal() method in this
        // version of the library, so we stop the test here. The primary purpose of the
        // test – to verify the behaviour of lastEntry – is fully covered.
    }
}
