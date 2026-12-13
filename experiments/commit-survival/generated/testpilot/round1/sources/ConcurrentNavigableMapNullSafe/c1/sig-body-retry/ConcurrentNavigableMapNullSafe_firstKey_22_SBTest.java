package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import java.util.NoSuchElementException;
import static org.junit.Assert.*;

public class ConcurrentNavigableMapNullSafe_firstKey_22_SBTest {

    @Test
    public void testFirstKey() {
        // 1. Map containing a null key – the implementation treats null as greater than any
        //    non‑null key, so the first (lowest) key returned is the smallest non‑null key.
        ConcurrentNavigableMapNullSafe<String, Integer> mapWithNull = new ConcurrentNavigableMapNullSafe<>();
        mapWithNull.put(null, 10);
        mapWithNull.put("alpha", 20);
        mapWithNull.put("beta", 30);
        assertEquals("firstKey should be the smallest non‑null key when a null key is present",
                     "alpha", mapWithNull.firstKey());

        // 2. Map without a null key – the natural ordering of the keys should determine the first key
        ConcurrentNavigableMapNullSafe<String, Integer> mapWithoutNull = new ConcurrentNavigableMapNullSafe<>();
        mapWithoutNull.put("zeta", 1);
        mapWithoutNull.put("eta", 2);
        mapWithoutNull.put("theta", 3);
        assertEquals("The smallest key according to natural ordering should be returned",
                     "eta", mapWithoutNull.firstKey());

        // 3. Empty map – should throw NoSuchElementException as per NavigableMap contract
        ConcurrentNavigableMapNullSafe<String, Integer> emptyMap = new ConcurrentNavigableMapNullSafe<>();
        try {
            emptyMap.firstKey();
            fail("Expected NoSuchElementException when calling firstKey() on an empty map");
        } catch (NoSuchElementException expected) {
            // Expected exception
        }
    }
}
