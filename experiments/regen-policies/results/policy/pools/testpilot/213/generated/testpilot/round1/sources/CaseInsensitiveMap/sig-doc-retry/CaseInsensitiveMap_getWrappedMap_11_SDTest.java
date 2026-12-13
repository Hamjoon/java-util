package com.cedarsoftware.util;

import org.junit.Test;

import java.lang.reflect.Constructor;
import java.util.Map;

import static org.junit.Assert.*;

public class CaseInsensitiveMap_getWrappedMap_11_SDTest {

    /**
     * Helper that creates an instance of the internal {@code CaseInsensitiveString}
     * class via reflection. This avoids a compile‑time dependency on a class that
     * is package‑private in the library.
     */
    private static Object newCaseInsensitiveString(String value) {
        try {
            Class<?> cisClass = Class.forName("com.cedarsoftware.util.CaseInsensitiveString");
            Constructor<?> ctor = cisClass.getDeclaredConstructor(String.class);
            ctor.setAccessible(true);
            return ctor.newInstance(value);
        } catch (Exception e) {
            throw new RuntimeException("Unable to instantiate CaseInsensitiveString via reflection", e);
        }
    }

    @Test
    public void testGetWrappedMap() {
        // 1. Create a CaseInsensitiveMap and populate it with a known entry
        CaseInsensitiveMap<String, Integer> ciMap = new CaseInsensitiveMap<>();
        ciMap.put("TeStKey", 42);

        // 2. Retrieve the wrapped map
        Map<?, ?> wrapped = ciMap.getWrappedMap();

        // 3. The wrapped map must contain exactly one entry
        assertEquals("Wrapped map should contain one entry", 1, wrapped.size());

        // 4. The key stored inside the wrapped map must be a CaseInsensitiveString
        Object wrappedKey = wrapped.keySet().iterator().next();
        assertNotNull("Wrapped map key should not be null", wrappedKey);
        assertTrue("Key inside wrapped map should be a CaseInsensitiveString",
                wrappedKey.getClass().getSimpleName().equals("CaseInsensitiveString")
                        || wrappedKey.getClass().getName().endsWith(".CaseInsensitiveString"));

        // 5. Accessing the value through a new CaseInsensitiveString (different case) works
        Object cisKey = newCaseInsensitiveString("testkey");
        assertEquals("Value retrieved via CaseInsensitiveString key should match",
                Integer.valueOf(42), wrapped.get(cisKey));

        // 6. Modifying the wrapped map must be reflected in the outer CaseInsensitiveMap
        Object anotherCisKey = newCaseInsensitiveString("ANOTHERkey");
        wrapped.put(anotherCisKey, 99);
        assertEquals("Modification of wrapped map should be visible through the outer map",
                Integer.valueOf(99), ciMap.get("anotherKEY"));

        // 7. Conversely, changes made through the outer map must be visible in the wrapped map
        ciMap.put("ThirdKey", 123);
        Object thirdCisKey = newCaseInsensitiveString("thirdkey");
        assertEquals("Value added via outer map should be visible in wrapped map",
                Integer.valueOf(123), wrapped.get(thirdCisKey));
    }
}
