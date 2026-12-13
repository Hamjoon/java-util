package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;

import java.util.function.Function;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.Assert.*;

public class CaseInsensitiveMap_computeIfAbsent_14_SBUTest {

    @Test
    public void testComputeIfAbsent() {
        // Create a case‑insensitive map and pre‑populate it with a key in mixed case.
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("KeyOne", 5);

        // 1. Verify that computeIfAbsent does NOT invoke the mapping function
        //    when the key (in a different case) is already present.
        AtomicInteger callCountExisting = new AtomicInteger(0);
        Function<String, Integer> existingFn = k -> {
            callCountExisting.incrementAndGet();
            return 99;
        };

        Integer resultExisting = map.computeIfAbsent("kEyOnE", existingFn);
        assertEquals("Existing value should be returned unchanged", Integer.valueOf(5), resultExisting);
        assertEquals("Mapping function must not be called for existing key", 0, callCountExisting.get());

        // 2. Verify that computeIfAbsent inserts a new entry when the key is absent,
        //    that the mapping function receives the original key string (preserving case),
        //    and that the function is called exactly once.
        AtomicInteger callCountNew = new AtomicInteger(0);
        final String[] capturedKey = new String[1];
        Function<String, Integer> newFn = k -> {
            callCountNew.incrementAndGet();
            capturedKey[0] = k;          // capture the key argument
            return 42;                   // value to be stored
        };

        Integer resultNew = map.computeIfAbsent("NeWkEy", newFn);
        assertEquals("Returned value must be the one produced by the mapping function", Integer.valueOf(42), resultNew);
        assertEquals("Mapping function must be called exactly once for a missing key", 1, callCountNew.get());
        assertEquals("Mapping function must receive the original key (case preserved)", "NeWkEy", capturedKey[0]);

        // The map should now contain the new entry and be case‑insensitive.
        assertEquals("Map must return the newly inserted value for the same key in a different case",
                Integer.valueOf(42), map.get("newkey"));
        assertEquals("Map size should be 2 after inserting a new entry", 2, map.size());
    }
}
