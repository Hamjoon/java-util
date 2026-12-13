package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Tests the {@link SealableMap#toString()} implementation.
 * The test verifies that the string representation of a SealableMap
 * is exactly the same as the string representation of the underlying map,
 * both before and after the map is sealed (if the seal operation is supported).
 */
public class SealableMap_toString_3_SBTest {

    @Test
    public void testToString() throws Exception {
        // Use a LinkedHashMap to guarantee iteration order for a deterministic toString()
        Map<String, Integer> reference = new LinkedHashMap<>();
        reference.put("alpha", 10);
        reference.put("beta", 20);
        reference.put("gamma", 30);

        // Create a SealableMap and populate it with the same entries
        SealableMap<String, Integer> sealable = new SealableMap<String, Integer>();
        sealable.putAll(reference);

        // Verify toString() matches the underlying map's toString() before sealing
        assertEquals("toString before seal should match underlying map",
                     reference.toString(),
                     sealable.toString());

        // Seal the map (if the seal method exists) and verify the representation is unchanged
        try {
            java.lang.reflect.Method sealMethod = sealable.getClass().getMethod("seal");
            sealMethod.invoke(sealable);
        } catch (NoSuchMethodException ignored) {
            // The seal method is not present in this version of SealableMap; continue without sealing.
        }

        // Verify toString() still matches after the (attempted) seal
        assertEquals("toString after seal should still match underlying map",
                     reference.toString(),
                     sealable.toString());
    }
}
