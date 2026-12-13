package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import com.cedarsoftware.util.CaseInsensitiveString;
import org.junit.Test;

import java.util.Map;
import java.util.Iterator;

import static org.junit.Assert.*;

public class CaseInsensitiveMap_getWrappedMap_11_SBDUTest {

    @Test
    public void testGetWrappedMap() {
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
        assertTrue("Underlying key should be a CaseInsensitiveString",
                firstKey instanceof CaseInsensitiveString);

        // Mutate the wrapped map directly and ensure the change is visible through the CI map
        wrapped.put(new CaseInsensitiveString("Baz"), 30);
        assertEquals("Value added via wrapped map should be retrievable via CI map (case‑insensitive)",
                Integer.valueOf(30), ciMap.get("baz"));
    }
}
