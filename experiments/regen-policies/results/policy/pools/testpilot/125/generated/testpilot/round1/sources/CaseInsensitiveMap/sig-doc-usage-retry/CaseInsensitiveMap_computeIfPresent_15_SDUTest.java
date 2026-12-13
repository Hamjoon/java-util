package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.atomic.AtomicBoolean;

public class CaseInsensitiveMap_computeIfPresent_15_SDUTest {

    @Test
    public void testComputeIfPresent() {
        // Prepare a case‑insensitive map with a known entry
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.put("Key", "value1");

        // Verify that computeIfPresent is invoked with a key that is case‑insensitively equal
        // to the original key (the implementation may normalise the key before passing it
        // to the remapping function). We therefore only assert case‑insensitive equality.
        AtomicBoolean functionInvoked = new AtomicBoolean(false);
        String newValue = map.computeIfPresent("kEy", (k, v) -> {
            functionInvoked.set(true);
            // The key supplied to the remapping function must be case‑insensitively equal
            // to the original key, not necessarily the exact same case.
            assertTrue("Key supplied to remapping function should be case‑insensitively equal to \"Key\"",
                       k.equalsIgnoreCase("Key"));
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
