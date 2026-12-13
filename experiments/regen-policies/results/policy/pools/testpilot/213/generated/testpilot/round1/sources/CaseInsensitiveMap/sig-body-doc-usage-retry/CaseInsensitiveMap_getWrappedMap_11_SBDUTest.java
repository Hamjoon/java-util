package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;

import java.util.Iterator;
import java.util.Map;

import static org.junit.Assert.*;

public class CaseInsensitiveMap_getWrappedMap_11_SBDUTest {

    @Test
    public void testGetWrappedMap() throws Exception {
        // Create a CaseInsensitiveMap and populate it with a couple of entries
        CaseInsensitiveMap<String, Integer> ciMap = new CaseInsensitiveMap<>();
        ciMap.put("Foo", 10);
        ciMap.put("Bar", 20);

        // Retrieve the underlying wrapped map
        Map<String, Integer> wrapped = ciMap.getWrappedMap();

        // Basic sanity checks
        assertNotNull("Wrapped map should not be null", wrapped);
        assertEquals("Wrapped map should contain the same number of entries as the CI map", 2, wrapped.size());

        // Verify that the underlying keys are stored as CaseInsensitiveString instances
        Iterator<String> keyIter = wrapped.keySet().iterator();
        assertTrue("Wrapped map should contain at least one key", keyIter.hasNext());
        Object firstKey = keyIter.next();
        // The concrete class is package‑private, so we check its name instead of the type directly
        assertTrue("Underlying key should be a CaseInsensitiveString",
                firstKey.getClass().getSimpleName().contains("CaseInsensitiveString"));

        // Mutate the wrapped map directly and ensure the change is visible through the CI map
        // Use reflection to create an instance of the package‑private CaseInsensitiveString class
        Class<?> cisClass = Class.forName("com.cedarsoftware.util.CaseInsensitiveString");
        Object cisKey = cisClass.getConstructor(String.class).newInstance("Baz");

        // The wrapped map is declared with generic type <String, V>, but it actually accepts the
        // internal CaseInsensitiveString as a key. Use a raw map to avoid compile‑time type checks.
        @SuppressWarnings("unchecked")
        Map rawWrapped = (Map) wrapped;
        rawWrapped.put(cisKey, 30);

        assertEquals("Value added via wrapped map should be retrievable via CI map (case‑insensitive)",
                Integer.valueOf(30), ciMap.get("baz"));
    }
}
