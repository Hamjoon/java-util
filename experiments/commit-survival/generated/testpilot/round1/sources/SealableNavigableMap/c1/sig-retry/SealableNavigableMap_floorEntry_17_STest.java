package com.cedarsoftware.util;

import org.junit.Test;

import java.lang.reflect.Method;
import java.util.Map;

import static org.junit.Assert.*;

public class SealableNavigableMap_floorEntry_17_STest {

    @SuppressWarnings("unchecked")
    @Test
    public void testFloorEntry() throws Exception {
        // create a mutable SealableNavigableMap and populate it
        SealableNavigableMap<Integer, String> map = new SealableNavigableMap();
        map.put(1, "a");
        map.put(3, "b");
        map.put(5, "c");

        // exact match – should return the entry with key 3
        Map.Entry<Integer, String> entry = map.floorEntry(3);
        assertNotNull("floorEntry(3) must not be null", entry);
        assertEquals(Integer.valueOf(3), entry.getKey());
        assertEquals("b", entry.getValue());

        // non‑existent key but lower key exists – should return entry with key 3
        entry = map.floorEntry(4);
        assertNotNull("floorEntry(4) must not be null", entry);
        assertEquals(Integer.valueOf(3), entry.getKey());
        assertEquals("b", entry.getValue());

        // key lower than any entry – should return null
        assertNull("floorEntry(0) must be null", map.floorEntry(0));

        // -----------------------------------------------------------------
        // Try to seal the map (the seal method may or may not be present in
        // the version of SealableNavigableMap that is on the class‑path).  If
        // the method exists we invoke it via reflection; otherwise we simply
        // skip the sealing part of the test.
        // -----------------------------------------------------------------
        Method sealMethod;
        try {
            sealMethod = map.getClass().getMethod("seal");
        } catch (NoSuchMethodException e) {
            sealMethod = null; // sealing not supported – nothing to test further
        }

        if (sealMethod != null) {
            // invoke seal()
            sealMethod.invoke(map);

            // after sealing, floorEntry must still work
            entry = map.floorEntry(5);
            assertNotNull("floorEntry(5) after seal must not be null", entry);
            assertEquals(Integer.valueOf(5), entry.getKey());
            assertEquals("c", entry.getValue());

            // after sealing, the returned entry must be immutable
            try {
                entry.setValue("z");
                fail("Expected UnsupportedOperationException when modifying entry of a sealed map");
            } catch (UnsupportedOperationException ignored) {
                // expected behaviour
            }
        }
    }
}
