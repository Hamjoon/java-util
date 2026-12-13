package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class CompactMap_get_5_SBTest {

    @Test
    public void testGet() {
        // ----- empty map -----
        CompactMap<String, Integer> empty = new CompactMap<>();
        assertNull("Empty map should return null for any key", empty.get("any"));

        // ----- single entry (size == 1) -----
        CompactMap<String, Integer> single = new CompactMap<>();
        single.put("one", 1);
        assertEquals("Single entry map should return the stored value", Integer.valueOf(1), single.get("one"));
        assertNull("Single entry map should return null for missing key", single.get("two"));

        // ----- array representation (size <= compactSize) -----
        CompactMap<String, Integer> arrayMap = new CompactMap<>();
        arrayMap.put("alpha", 10);
        arrayMap.put("beta", 20);
        // verify both present
        assertEquals(Integer.valueOf(10), arrayMap.get("alpha"));
        assertEquals(Integer.valueOf(20), arrayMap.get("beta"));
        // missing key
        assertNull(arrayMap.get("gamma"));

        // ----- map representation (size > compactSize) -----
        // The default compactSize in CompactMap is 8 (as per library source). Adding 10 entries forces the internal Map.
        CompactMap<String, Integer> bigMap = new CompactMap<>();
        for (int i = 0; i < 10; i++) {
            bigMap.put("k" + i, i);
        }
        // verify a few keys
        assertEquals(Integer.valueOf(0), bigMap.get("k0"));
        assertEquals(Integer.valueOf(5), bigMap.get("k5"));
        assertEquals(Integer.valueOf(9), bigMap.get("k9"));
        // missing key
        assertNull(bigMap.get("nonexistent"));
    }
}
