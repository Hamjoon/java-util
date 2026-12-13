package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveMap_hashCode_11_STest {

    @Test
    public void testHashCode() {
        // Empty maps should have identical hash codes
        CaseInsensitiveMap<String, String> empty1 = new CaseInsensitiveMap<>();
        CaseInsensitiveMap<String, String> empty2 = new CaseInsensitiveMap<>();
        assertEquals("Empty maps must be equal", empty1, empty2);
        assertEquals("Hash codes of empty maps must match", empty1.hashCode(), empty2.hashCode());

        // Maps with the same entries but different key cases must be equal and have the same hash code
        CaseInsensitiveMap<String, String> mapA = new CaseInsensitiveMap<>();
        mapA.put("KeyOne", "value1");
        mapA.put("KeyTwo", "value2");

        CaseInsensitiveMap<String, String> mapB = new CaseInsensitiveMap<>();
        mapB.put("keyone", "value1");   // different case
        mapB.put("KEYTWO", "value2");   // different case

        assertEquals("Maps with case‑insensitive equivalent keys must be equal", mapA, mapB);
        assertEquals("Hash codes must be equal for case‑insensitive equivalent maps", mapA.hashCode(), mapB.hashCode());

        // Changing one map should change its hash code and break equality
        mapA.put("Additional", "value3");
        assertNotEquals("Maps should no longer be equal after mutation", mapA, mapB);
        assertNotEquals("Hash codes must differ after mutation", mapA.hashCode(), mapB.hashCode());

        // Ensure that hashCode is consistent across multiple invocations on the same map state
        int firstHash = mapB.hashCode();
        int secondHash = mapB.hashCode();
        assertEquals("hashCode must be consistent across invocations", firstHash, secondHash);
    }
}
