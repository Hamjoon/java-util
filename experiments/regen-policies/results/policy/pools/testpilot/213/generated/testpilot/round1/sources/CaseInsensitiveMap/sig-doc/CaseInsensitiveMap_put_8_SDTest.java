package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveMap_put_8_SDTest {

    @Test
    public void testPut() {
        // Create a fresh map
        CaseInsensitiveMap<Object, Object> map = new CaseInsensitiveMap<>();

        // 1️⃣ Put a string key with a value – should return null (no previous mapping)
        Object prev1 = map.put("Key", 1);
        assertNull("First put should return null", prev1);

        // 2️⃣ Put the same logical key using a different case – should return the previous value
        Object prev2 = map.put("key", 2);
        assertEquals("Second put should return the previous value (1)", Integer.valueOf(1), prev2);

        // 3️⃣ Retrieval must be case‑insensitive and reflect the latest value
        assertEquals("Value should be updated to 2", Integer.valueOf(2), map.get("KEY"));

        // 4️⃣ The map must still contain only one entry for the case‑insensitive key
        assertEquals("Map should contain a single entry for the string key", 1, map.size());

        // 5️⃣ Non‑string keys are stored normally (case‑sensitivity does not apply)
        Object prev3 = map.put(42, "answer");
        assertNull("First put for a non‑string key should return null", prev3);

        Object prev4 = map.put(42, "new answer");
        assertEquals("Second put for the same non‑string key should return previous value",
                     "answer", prev4);

        // 6️⃣ Retrieval for the non‑string key must reflect the latest value
        assertEquals("Value for integer key should be updated", "new answer", map.get(42));

        // 7️⃣ Total size should now be two entries (one case‑insensitive string key + one integer key)
        assertEquals("Map should contain two entries total", 2, map.size());
    }
}
