package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.concurrent.ConcurrentNavigableMap;

public class ConcurrentNavigableMapNullSafe_higherEntry_16_SBUTest {

    @Test
    public void testHigherEntry() {
        // Create a null‑safe concurrent navigable map and populate it
        ConcurrentNavigableMap<Integer, String> map = new ConcurrentNavigableMapNullSafe<>();
        map.put(1, "one");
        map.put(3, "three");
        map.put(5, "five");

        // 1. Normal case – key 2 has a higher entry (key 3)
        Map.Entry<Integer, String> higher = map.higherEntry(2);
        assertNotNull("higherEntry(2) should not be null", higher);
        assertEquals("higherEntry(2) should have key 3", Integer.valueOf(3), higher.getKey());
        assertEquals("higherEntry(2) should have value \"three\"", "three", higher.getValue());

        // 2. Edge case – key equal to the greatest key returns null
        assertNull("higherEntry(5) should be null because 5 is the greatest key", map.higherEntry(5));

        // 3. Null key – the wrapper masks null, so higherEntry(null) should return the first entry
        Map.Entry<Integer, String> nullHigher = map.higherEntry(null);
        assertNotNull("higherEntry(null) should not be null", nullHigher);
        assertEquals("higherEntry(null) should have the smallest key 1", Integer.valueOf(1), nullHigher.getKey());
        assertEquals("higherEntry(null) should have value \"one\"", "one", nullHigher.getValue());

        // 4. Verify that the returned entry is mutable and updates the underlying map
        nullHigher.setValue("ONE");
        assertEquals("Map should reflect the updated value for key 1", "ONE", map.get(1));
    }
}
