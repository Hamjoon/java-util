package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableMap;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;
import java.util.Map;

/**
 * Tests the {@code toString()} implementation of {@link SealableMap}.
 * The method should delegate to the underlying map's {@code toString()}.
 */
public class SealableMap_toString_3_SBTest {

    @Test
    public void testToString() {
        // Create a SealableMap and populate it with a few entries.
        SealableMap<String, Integer> sealable = new SealableMap<>();
        sealable.put("alpha", 1);
        sealable.put("beta", 2);
        sealable.put("gamma", 3);

        // Build an ordinary map with the same contents – this will be our reference.
        Map<String, Integer> reference = new HashMap<>();
        reference.put("alpha", 1);
        reference.put("beta", 2);
        reference.put("gamma", 3);

        // Verify that SealableMap's toString matches the reference map's toString.
        assertEquals("toString should reflect the underlying map contents",
                     reference.toString(),
                     sealable.toString());

        // Seal the map and verify that toString still reflects the same data.
        sealable.seal();
        assertEquals("toString should remain unchanged after sealing",
                     reference.toString(),
                     sealable.toString());
    }
}
