package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableMap;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link SealableMap#hashCode()}.
 */
public class SealableMap_hashCode_2_SBTest {

    @Test
    public void testHashCode() {
        // Create a SealableMap and populate it
        SealableMap<String, Integer> sealableMap = new SealableMap<>();
        sealableMap.put("one", 1);
        sealableMap.put("two", 2);
        sealableMap.put("three", 3);

        // Build a regular HashMap with the same entries
        Map<String, Integer> referenceMap = new HashMap<>();
        referenceMap.put("one", 1);
        referenceMap.put("two", 2);
        referenceMap.put("three", 3);

        // The hashCode of SealableMap should delegate to the internal map's hashCode
        assertEquals("Hash code should match that of an equivalent HashMap",
                referenceMap.hashCode(), sealableMap.hashCode());

        // Create a second SealableMap with identical contents and verify hash codes are equal
        SealableMap<String, Integer> anotherSealableMap = new SealableMap<>();
        anotherSealableMap.putAll(referenceMap);
        assertEquals("Two SealableMaps with identical entries must have equal hash codes",
                sealableMap.hashCode(), anotherSealableMap.hashCode());

        // Modify a third map so that its contents differ and ensure hash codes differ
        SealableMap<String, Integer> differentSealableMap = new SealableMap<>();
        differentSealableMap.put("one", 1);
        differentSealableMap.put("two", 2);
        // Note: different entry set -> hash codes should not be equal (very high probability)
        assertNotEquals("Sealables with different entries should not have the same hash code",
                sealableMap.hashCode(), differentSealableMap.hashCode());
    }
}
