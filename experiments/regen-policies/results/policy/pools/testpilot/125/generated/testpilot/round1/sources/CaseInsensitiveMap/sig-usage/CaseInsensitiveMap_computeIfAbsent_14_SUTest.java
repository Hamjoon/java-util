package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.function.Function;
import java.util.concurrent.atomic.AtomicBoolean;

public class CaseInsensitiveMap_computeIfAbsent_14_SUTest {

    @Test
    public void testComputeIfAbsent() {
        // -----------------------------------------------------------------
        // 1. When the key is absent the mapping function is invoked and the
        //    returned value is stored and returned (case‑insensitive lookup).
        // -----------------------------------------------------------------
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        AtomicBoolean invoked = new AtomicBoolean(false);
        Function<String, Integer> mapper = k -> {
            invoked.set(true);
            return 42;
        };

        Integer result = map.computeIfAbsent("missingKey", mapper);
        assertTrue("Mapping function should have been invoked for absent key", invoked.get());
        assertEquals(Integer.valueOf(42), result);
        // The value must be reachable with any case variation of the key.
        assertEquals(Integer.valueOf(42), map.get("MISSINGKEY"));
        assertEquals(Integer.valueOf(42), map.get("MissingKey"));

        // -----------------------------------------------------------------
        // 2. When the key (ignoring case) is already present the mapping
        //    function must NOT be invoked and the existing value is returned.
        // -----------------------------------------------------------------
        invoked.set(false);
        map.put("ExistingKey", 5);
        Integer existingResult = map.computeIfAbsent("eXistingkEy", k -> {
            invoked.set(true);
            return 99;
        });
        assertFalse("Mapping function must NOT be invoked for present key", invoked.get());
        assertEquals(Integer.valueOf(5), existingResult);
        // Verify the stored value is still the original one.
        assertEquals(Integer.valueOf(5), map.get("existingkey"));

        // -----------------------------------------------------------------
        // 3. A null mapping function must throw NullPointerException (as per
        //    Map.computeIfAbsent contract).
        // -----------------------------------------------------------------
        try {
            map.computeIfAbsent("anyKey", null);
            fail("Expected NullPointerException when mappingFunction is null");
        } catch (NullPointerException expected) {
            // expected
        }

        // -----------------------------------------------------------------
        // 4. If the mapping function returns null, the map must not create an
        //    entry and the method returns null.
        // -----------------------------------------------------------------
        Function<String, Integer> nullReturningMapper = k -> null;
        Integer nullResult = map.computeIfAbsent("nullValueKey", nullReturningMapper);
        assertNull("Result should be null when mapping function returns null", nullResult);
        assertFalse("Map must not contain the key when mapping function returns null",
                map.containsKey("nullValueKey"));
    }
}
