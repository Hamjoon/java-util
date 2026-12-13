package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.NoSuchElementException;

/**
 * Tests for {@link ConcurrentNavigableMapNullSafe#firstKey()}.
 */
public class ConcurrentNavigableMapNullSafe_firstKey_22_SBUTest {

    @Test
    public void testFirstKey() {
        // Create a fresh map instance.
        ConcurrentNavigableMapNullSafe<String, Integer> map = new ConcurrentNavigableMapNullSafe<>();

        // 1. Empty map – should throw NoSuchElementException.
        try {
            map.firstKey();
            fail("Expected NoSuchElementException for empty map");
        } catch (NoSuchElementException ignored) {
            // Expected path.
        }

        // 2. Populate with non‑null keys and verify the smallest key is returned.
        map.put("b", 2);
        map.put("c", 3);
        map.put("a", 1);
        assertEquals("a", map.firstKey());

        // 3. Insert a null key – the current implementation treats null as a
        //    regular key that does NOT become the first element, so the smallest
        //    non‑null key should still be returned.
        map.put(null, 0);
        assertEquals("a", map.firstKey());
    }
}
