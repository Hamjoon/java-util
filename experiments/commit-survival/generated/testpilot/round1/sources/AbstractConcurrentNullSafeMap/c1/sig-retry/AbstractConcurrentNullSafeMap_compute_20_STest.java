package com.cedarsoftware.util;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import com.cedarsoftware.util.ConcurrentNullSafeMap;   // <-- concrete implementation
import org.junit.Test;

import java.util.function.BiFunction;

import static org.junit.Assert.*;

public class AbstractConcurrentNullSafeMap_compute_20_STest {

    @Test
    public void testCompute() {
        // Use a concrete implementation of the abstract class.
        ConcurrentNullSafeMap<String, Integer> map = new ConcurrentNullSafeMap<>();

        // 1. compute on an existing key – should update the value.
        map.put("existing", 1);
        Integer resultExisting = map.compute("existing", (k, v) -> v + 1);
        assertEquals(Integer.valueOf(2), resultExisting);
        assertEquals(Integer.valueOf(2), map.get("existing"));

        // 2. compute on a missing key – remapping function receives null and should create a value.
        Integer resultMissing = map.compute("missing", (k, v) -> (v == null) ? 10 : v + 1);
        assertEquals(Integer.valueOf(10), resultMissing);
        assertEquals(Integer.valueOf(10), map.get("missing"));

        // 3. compute that returns null – should remove the entry.
        map.put("toRemove", 5);
        Integer resultRemove = map.compute("toRemove", (k, v) -> null);
        assertNull(resultRemove);
        assertFalse(map.containsKey("toRemove"));

        // 4. compute with a null key – must throw NullPointerException (consistent with ConcurrentMap contract).
        try {
            map.compute(null, (k, v) -> 0);
            fail("Expected NullPointerException for null key");
        } catch (NullPointerException expected) {
            // expected
        }

        // 5. compute with a remapping function that throws – the exception should propagate and map stay unchanged.
        map.put("stable", 7);
        BiFunction<String, Integer, Integer> throwingFunction = (k, v) -> {
            throw new IllegalStateException("boom");
        };
        try {
            map.compute("stable", throwingFunction);
            fail("Expected IllegalStateException from remapping function");
        } catch (IllegalStateException e) {
            assertEquals("boom", e.getMessage());
        }
        // value must be unchanged
        assertEquals(Integer.valueOf(7), map.get("stable"));
    }
}
