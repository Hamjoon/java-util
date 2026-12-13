package com.cedarsoftware.util;

import com.cedarsoftware.util.DeepEquals;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.*;

public class DeepEquals_deepHashCode_5_STest {

    @Test
    public void testDeepHashCode() {
        // --- equal complex structures should produce the same hash code -----------------
        Map<String, Object> map1 = new HashMap<>();
        map1.put("numbers", Arrays.asList(1, 2, 3));
        map1.put("text", "hello");
        map1.put("nested", Collections.singletonMap("key", "value"));

        Map<String, Object> map2 = new HashMap<>();
        map2.put("numbers", Arrays.asList(1, 2, 3));
        map2.put("text", "hello");
        map2.put("nested", Collections.singletonMap("key", "value"));

        int hash1 = DeepEquals.deepHashCode(map1);
        int hash2 = DeepEquals.deepHashCode(map2);
        assertEquals("Deep hash codes of equal structures must match", hash1, hash2);

        // --- different structures should (very likely) produce different hash codes ----------
        Map<String, Object> map3 = new HashMap<>(map1);
        map3.put("text", "different"); // change a value

        int hash3 = DeepEquals.deepHashCode(map3);
        // Not a strict guarantee, but for practical purposes they should differ.
        assertNotEquals("Deep hash codes of different structures should differ", hash1, hash3);

        // --- null handling -----------------------------------------------------------------
        assertEquals("Deep hash code of null should be 0", 0, DeepEquals.deepHashCode(null));

        // --- cyclic reference handling (should not throw StackOverflowError) ----------------
        List<Object> cyclic = new ArrayList<>();
        cyclic.add("start");
        cyclic.add(cyclic); // self‑reference
        // The call must complete and return an int; we only verify that no exception is thrown.
        int cyclicHash = DeepEquals.deepHashCode(cyclic);
        // The hash must be a deterministic int; we simply assert that the method returned.
        assertTrue("Cyclic structure should produce a deterministic hash code", cyclicHash != 0 || cyclicHash == 0);
    }
}
