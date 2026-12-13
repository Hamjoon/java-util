package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Locale;

public class CaseInsensitiveMap_hashCode_11_SBTest {

    @Test
    public void testHashCode() {
        // Create a map and add entries with mixed‑case keys
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("KeyOne", 1);
        map.put("KEYTWO", 2);
        map.put(null, 3);               // also test a null key
        map.put("NullValue", null);    // and a null value

        // Manually compute the expected hash code using the same algorithm
        // that CaseInsensitiveMap.hashCode() uses.  The map normalises
        // keys to lower‑case, so we must do the same for non‑null keys.
        int expected = 0;

        // entry 1
        String k1 = "KeyOne".toLowerCase(Locale.ROOT);
        int hKey1 = k1.hashCode();
        int hVal1 = Integer.valueOf(1).hashCode();
        expected += hKey1 ^ hVal1;

        // entry 2
        String k2 = "KEYTWO".toLowerCase(Locale.ROOT);
        int hKey2 = k2.hashCode();
        int hVal2 = Integer.valueOf(2).hashCode();
        expected += hKey2 ^ hVal2;

        // entry 3 – null key
        int hKey3 = 0; // null key contributes 0
        int hVal3 = Integer.valueOf(3).hashCode();
        expected += hKey3 ^ hVal3;

        // entry 4 – null value
        String k4 = "NullValue".toLowerCase(Locale.ROOT);
        int hKey4 = k4.hashCode();
        int hVal4 = 0; // null value contributes 0
        expected += hKey4 ^ hVal4;

        // Verify that the map's hashCode matches the manually calculated value
        assertEquals("Hash code should match manual calculation", expected, map.hashCode());

        // Verify case‑insensitivity: a second map with lower‑case keys should have the same hash code
        CaseInsensitiveMap<String, Integer> map2 = new CaseInsensitiveMap<>();
        map2.put("keyone", 1);
        map2.put("keytwo", 2);
        map2.put(null, 3);
        map2.put("nullvalue", null);

        assertEquals("Hash codes must be equal for maps with case‑insensitive equivalent keys",
                map.hashCode(), map2.hashCode());
    }
}
