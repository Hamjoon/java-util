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
        //    The wrapper does **not** treat the null key as the smallest key for ordering,
        //    therefore firstKey() should return the smallest non‑null key.
        emptyMap.put(null, 100);
        emptyMap.put("beta", 200);
        emptyMap.put("alpha", 300);
        emptyMap.put("gamma", 400);

        // 3. The firstKey() should return the smallest non‑null key ("alpha").
        assertEquals("firstKey() should return the smallest non‑null key when a null key is present",
                     "alpha", emptyMap.firstKey());

        // 4. Verify that the map still contains the null key.
        assertTrue("Map should contain the null key", emptyMap.containsKey(null));
        assertEquals("Value for null key should be 100", Integer.valueOf(100), emptyMap.get(null));

        // 5. Remove the null key and verify that firstKey() still returns the smallest non‑null key.
        emptyMap.remove(null);
        assertEquals("firstKey() should still return the smallest non‑null key after null removal",
                     "alpha", emptyMap.firstKey());

        // 6. Add another key that is lexicographically smaller than the current first key.
        emptyMap.put("aardvark", 500);
        assertEquals("firstKey() should update to the new smallest key",
                     "aardvark", emptyMap.firstKey());
    }
}
