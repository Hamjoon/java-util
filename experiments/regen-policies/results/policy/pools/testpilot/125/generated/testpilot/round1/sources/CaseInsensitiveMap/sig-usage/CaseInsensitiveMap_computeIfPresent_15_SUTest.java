package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.function.BiFunction;

public class CaseInsensitiveMap_computeIfPresent_15_SUTest {

    @Test
    public void testComputeIfPresent() {
        // -----------------------------------------------------------------
        // 1. Normal update – key is present, function returns a new value
        // -----------------------------------------------------------------
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("Key", 10);

        // capture the arguments passed to the BiFunction
        final String[] receivedKey = new String[1];
        final Integer[] receivedValue = new Integer[1];

        BiFunction<String, Integer, Integer> addFive = (k, v) -> {
            receivedKey[0] = k;
            receivedValue[0] = v;
            return v + 5;
        };

        Integer result = map.computeIfPresent("key", addFive); // different case on purpose
        assertEquals(Integer.valueOf(15), result);
        assertEquals(Integer.valueOf(15), map.get("KEY")); // map should now hold the new value
        assertEquals("key", receivedKey[0]);                // BiFunction receives the key we passed
        assertEquals(Integer.valueOf(10), receivedValue[0]);

        // -----------------------------------------------------------------
        // 2. Removal – function returns null, entry must be removed
        // -----------------------------------------------------------------
        BiFunction<String, Integer, Integer> returnNull = (k, v) -> null;
        Integer removed = map.computeIfPresent("KEY", returnNull);
        assertNull(removed);
        assertFalse(map.containsKey("key")); // map should no longer contain the entry

        // -----------------------------------------------------------------
        // 3. Absent key – function must NOT be invoked and map stays unchanged
        // -----------------------------------------------------------------
        map.put("present", 42);
        final boolean[] functionCalled = {false};

        BiFunction<String, Integer, Integer> shouldNotRun = (k, v) -> {
            functionCalled[0] = true;
            return v;
        };

        Integer absentResult = map.computeIfPresent("missing", shouldNotRun);
        assertNull(absentResult);
        assertFalse("BiFunction must not be called for absent keys", functionCalled[0]);
        // map must still contain the original entry unchanged
        assertEquals(Integer.valueOf(42), map.get("PRESENT"));
        assertEquals(1, map.size());
    }
}
