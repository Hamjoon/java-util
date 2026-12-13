package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.function.BiFunction;
import java.util.concurrent.atomic.AtomicBoolean;

public class CaseInsensitiveMap_computeIfPresent_15_SUTest {

    @Test
    public void testComputeIfPresent() {
        // Create a case‑insensitive map and populate it
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("Foo", 1);
        map.put("Baz", 5);

        // Flag to verify that the remapping function is invoked
        AtomicBoolean invoked = new AtomicBoolean(false);

        // Normal remapping: add 10 to the existing value
        BiFunction<String, Integer, Integer> addTen = (k, v) -> {
            invoked.set(true);
            return v + 10;
        };

        // 1. Key present (different case) – function should be called and value updated
        Integer resultFoo = map.computeIfPresent("foo", addTen);
        assertTrue("Remapping function should be invoked for existing key", invoked.get());
        assertEquals("Result should be the new value", Integer.valueOf(11), resultFoo);
        assertEquals("Map should contain the updated value (case‑insensitive lookup)", Integer.valueOf(11), map.get("FOO"));

        // Reset flag for next scenario
        invoked.set(false);

        // 2. Key absent – function must NOT be called and null should be returned
        Integer resultBar = map.computeIfPresent("bar", addTen);
        assertFalse("Remapping function must not be invoked for missing key", invoked.get());
        assertNull("Result should be null when key is absent", resultBar);
        assertNull("Map must not contain the absent key", map.get("bar"));

        // 3. Remapping function returns null – entry should be removed
        BiFunction<String, Integer, Integer> returnNull = (k, v) -> null;
        Integer resultBaz = map.computeIfPresent("BAZ", returnNull);
        assertNull("Result should be null when remapping function returns null", resultBaz);
        assertNull("Entry must be removed from the map when remapping returns null", map.get("baz"));
    }
}
