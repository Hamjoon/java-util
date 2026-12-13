package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import java.util.function.BiFunction;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class CaseInsensitiveMap_computeIfPresent_15_SDTest {

    @Test
    public void testComputeIfPresent() {
        // Create a case‑insensitive map and put an entry with mixed‑case key.
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.put("KeyOne", "value1");

        // 1️⃣  Verify that computeIfPresent is invoked for an existing key,
        //    that the remapping function receives the original key (preserving case),
        //    and that the returned value replaces the old one.
        BiFunction<String, String, String> remap = (k, v) -> {
            assertEquals("keyone", k);          // original key passed unchanged
            assertEquals("value1", v);          // current value
            return "newValue";
        };
        String result = map.computeIfPresent("keyone", remap);
        assertEquals("newValue", result);
        assertEquals("newValue", map.get("KeyOne"));
        assertEquals("newValue", map.get("KEYONE"));
        assertEquals("newValue", map.get("keyone"));

        // 2️⃣  If the remapping function returns null, the entry must be removed.
        BiFunction<String, String, String> removeRemap = (k, v) -> null;
        String removedResult = map.computeIfPresent("KEYONE", removeRemap);
        assertNull(removedResult);
        assertFalse(map.containsKey("KeyOne"));
        assertTrue(map.isEmpty());

        // 3️⃣  When the key is absent, the remapping function must not be called.
        @SuppressWarnings("unchecked")
        BiFunction<String, String, String> mockFunc = Mockito.mock(BiFunction.class);
        String absentResult = map.computeIfPresent("nonexistent", mockFunc);
        assertNull(absentResult);
        Mockito.verifyNoInteractions(mockFunc);
    }
}
