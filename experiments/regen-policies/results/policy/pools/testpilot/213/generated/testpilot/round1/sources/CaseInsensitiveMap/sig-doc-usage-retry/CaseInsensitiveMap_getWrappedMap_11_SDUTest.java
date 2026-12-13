package com.cedarsoftware.util;

import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.*;

public class CaseInsensitiveMap_getWrappedMap_11_SDUTest {

    @Test
    public void testGetWrappedMap() throws Exception {
        // Create a CaseInsensitiveMap and add entries with different casings
        CaseInsensitiveMap<String, Integer> ciMap = new CaseInsensitiveMap<>();
        ciMap.put("KeyOne", 1);
        ciMap.put("keyTwo", 2);

        // Retrieve the underlying wrapped map
        Map<String, Integer> wrapped = ciMap.getWrappedMap();

        // The wrapped map should contain exactly the same number of entries
        assertEquals("Wrapped map should have 2 entries", 2, wrapped.size());

        // The internal CaseInsensitiveString class is a static inner class of CaseInsensitiveMap
        Class<?> ciStringClass = Class.forName("com.cedarsoftware.util.CaseInsensitiveMap$CaseInsensitiveString");
        // All keys in the wrapped map must be instances of that class
        for (Object key : wrapped.keySet()) {
            assertTrue("Key should be a CaseInsensitiveString",
                    ciStringClass.isInstance(key));
        }

        // Helper to create a CaseInsensitiveString instance via reflection
        java.lang.reflect.Constructor<?> ctor = ciStringClass.getConstructor(String.class);

        // Access values via the internal CaseInsensitiveString keys
        Object keyOne = ctor.newInstance("KEYONE");
        assertEquals(Integer.valueOf(1), wrapped.get(keyOne));

        Object keyTwo = ctor.newInstance("KEYtwo");
        assertEquals(Integer.valueOf(2), wrapped.get(keyTwo));

        // Modifying the wrapped map should be reflected in the outer map
        Object keyThree = ctor.newInstance("KeYtHrEe");
        wrapped.put(keyThree, 3);
        assertEquals(Integer.valueOf(3), ciMap.get("keythree"));
        assertEquals(3, ciMap.size());
    }
}
