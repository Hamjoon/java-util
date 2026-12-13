package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.NavigableMap;
import java.util.TreeMap;
import java.util.Map;

/**
 * Tests for {@link ConcurrentNavigableMapNullSafe#floorEntry(Object)}.
 */
public class ConcurrentNavigableMapNullSafe_floorEntry_12_STest {

    @Test
    public void testFloorEntry() {
        // Set up a simple NavigableMap with a few entries.
        NavigableMap<Integer, String> base = new TreeMap<>();
        base.put(1, "one");
        base.put(3, "three");
        base.put(5, "five");

        // Wrap it with the null‑safe implementation.
        // Explicit type arguments are required for the constructor to avoid inference errors.
        ConcurrentNavigableMapNullSafe<Integer, String> safe =
                new ConcurrentNavigableMapNullSafe<Integer, String>(base);

        // 1️⃣ Normal case – key lies between two existing keys.
        Map.Entry<Integer, String> entry = safe.floorEntry(4);
        assertNotNull("floorEntry(4) should return a non‑null entry", entry);
        assertEquals("The key of the floor entry for 4 should be 3",
                Integer.valueOf(3), entry.getKey());
        assertEquals("The value of the floor entry for 4 should be \"three\"",
                "three", entry.getValue());

        // 2️⃣ Key lower than any entry – should return null.
        assertNull("floorEntry(0) should return null because no key ≤ 0 exists",
                safe.floorEntry(0));

        // 3️⃣ Null key – the implementation is null‑safe, so it must return null rather than throw NPE.
        assertNull("floorEntry(null) should return null (null‑safe behavior)",
                safe.floorEntry(null));
    }
}
