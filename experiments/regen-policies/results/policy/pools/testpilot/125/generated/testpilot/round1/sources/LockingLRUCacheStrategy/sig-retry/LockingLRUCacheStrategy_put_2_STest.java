package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.ConcurrentHashMapNullSafe;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class LockingLRUCacheStrategy_put_2_STest {

    @Test
    public void testPut() throws Exception {
        // The strategy requires a maximum size – use a small value for the test.
        // The generic types are supplied explicitly to avoid diamond‑operator inference issues.
        LockingLRUCacheStrategy<String, Integer> cache = new LockingLRUCacheStrategy<String, Integer>(100);

        // 1️⃣ First insertion – should return null because the key was not present
        Integer previous = cache.put("alpha", 1);
        assertNull("First put should return null for a new key", previous);

        // 2️⃣ Second insertion with the same key – should return the previous value (1)
        previous = cache.put("alpha", 2);
        assertEquals("Second put should return the previous value", Integer.valueOf(1), previous);

        // 3️⃣ Verify that the internal map now holds the new value (2) for the key
        // The internal map is a ConcurrentHashMapNullSafe named "map" inside the strategy.
        Field mapField = LockingLRUCacheStrategy.class.getDeclaredField("map");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        ConcurrentHashMapNullSafe<String, Integer> internalMap =
                (ConcurrentHashMapNullSafe<String, Integer>) mapField.get(cache);

        assertNotNull("Internal map should not be null", internalMap);
        assertEquals("Internal map should contain the updated value", Integer.valueOf(2), internalMap.get("alpha"));
        assertEquals("Internal map should contain exactly one entry", 1, internalMap.size());

        // 4️⃣ Add a second distinct key – should return null (new entry)
        previous = cache.put("beta", 10);
        assertNull("Putting a new distinct key should return null", previous);
        assertEquals("Internal map should now contain two entries", 2, internalMap.size());
        assertEquals("Second key should map to its value", Integer.valueOf(10), internalMap.get("beta"));
    }
}
