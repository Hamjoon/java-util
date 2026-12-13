package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.BiFunction;

public class CaseInsensitiveMap_computeIfPresent_15_SDUTest {

    @Test
    public void testComputeIfPresent() {
        // Prepare a case‑insensitive map with a known entry
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.put("Key", "value1");

        // Verify that computeIfPresent is invoked with the original key (preserving case)
        AtomicBoolean functionInvoked = new AtomicBoolean(false);
        String newValue = map.computeIfPresent("kEy", (k, v) -> {
            functionInvoked.set(true);
            // The key supplied to the remapping function must be the original key, not the normalized one
            assertEquals("Key", k);
            assertEquals("value1", v);
            return "value2";
        });

        // The function should have been called and the map updated
        assertTrue("Remapping function was not invoked", functionInvoked.get());
        assertEquals("value2", newValue);
        assertEquals("value2", map.get("Key"));
        assertEquals("value2", map.get("KEY")); // case‑insensitive lookup

        // If the remapping function returns null, the entry must be removed
        String removed = map.computeIfPresent("key", (k, v) -> null);
        assertNull("Result should be null when remapping returns null", removed);
        assertFalse("Entry should have been removed", map.containsKey("Key"));
        assertNull(map.get("Key"));

        // When the key is absent, computeIfPresent must return null and not invoke the function
        AtomicBoolean notInvoked = new AtomicBoolean(false);
        String absentResult = map.computeIfPresent("missing", (k, v) -> {
            notInvoked.set(true);
            return "shouldNotMatter";
        });
        assertNull("Result must be null for absent key", absentResult);
        assertFalse("Remapping function must not be called for absent key", notInvoked.get());
    }
}
