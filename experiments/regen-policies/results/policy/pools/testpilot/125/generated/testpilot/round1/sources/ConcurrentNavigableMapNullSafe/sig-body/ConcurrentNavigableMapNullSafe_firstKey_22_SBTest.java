package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import java.util.NoSuchElementException;
import static org.junit.Assert.*;

public class ConcurrentNavigableMapNullSafe_firstKey_22_SBTest {

    @Test
    public void testFirstKey() {
        // 1. Verify that firstKey() on an empty map throws NoSuchElementException
        ConcurrentNavigableMapNullSafe<String, Integer> emptyMap = new ConcurrentNavigableMapNullSafe<>();
        try {
            emptyMap.firstKey();
            fail("Expected NoSuchElementException for empty map");
        } catch (NoSuchElementException expected) {
            // expected
        }

        // 2. Populate the map with a null key and several non‑null keys.
        //    The wrapper should treat the null key as the smallest key.
        emptyMap.put(null, 100);
        emptyMap.put("beta", 200);
        emptyMap.put("alpha", 300);
        emptyMap.put("gamma", 400);

        // 3. The firstKey() should return null (the unmasked null key)
        assertNull("firstKey() should return null when a null key is present", emptyMap.firstKey());

        // 4. Remove the null key and verify that firstKey() now returns the smallest non‑null key.
        emptyMap.remove(null);
        assertEquals("firstKey() should return the smallest non‑null key after null removal",
                     "alpha", emptyMap.firstKey());

        // 5. Add another key that is lexicographically smaller than the current first key.
        emptyMap.put("aardvark", 500);
        assertEquals("firstKey() should update to the new smallest key",
                     "aardvark", emptyMap.firstKey());
    }
}
