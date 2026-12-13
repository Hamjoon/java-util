package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import com.cedarsoftware.util.CaseInsensitiveString;
import org.junit.Test;

import java.util.Iterator;
import java.util.Map;

import static org.junit.Assert.*;

public class CaseInsensitiveMap_getWrappedMap_11_SBDTest {

    @Test
    public void testGetWrappedMap() {
        // Create a CaseInsensitiveMap and add a single entry
        CaseInsensitiveMap<String, Integer> ciMap = new CaseInsensitiveMap<>();
        ciMap.put("Key", 42);

        // Retrieve the underlying wrapped map
        Map<?, Integer> wrapped = ciMap.getWrappedMap();

        // The wrapped map must contain exactly one entry
        assertEquals("Wrapped map should contain one entry", 1, wrapped.size());

        // The key stored in the wrapped map must be a CaseInsensitiveString
        Iterator<?> it = wrapped.keySet().iterator();
        assertTrue("Wrapped map should have a key", it.hasNext());
        Object wrappedKey = it.next();
        assertTrue("Key in wrapped map should be a CaseInsensitiveString",
                wrappedKey instanceof CaseInsensitiveString);

        // The value associated with the wrapped key must be the same as the original value
        assertEquals("Value in wrapped map must match the original value",
                Integer.valueOf(42), wrapped.get(wrappedKey));

        // Verify that the original map still works case‑insensitively
        assertEquals("Original map should retrieve value regardless of case",
                Integer.valueOf(42), ciMap.get("key"));
        assertEquals("Original map should retrieve value regardless of case",
                Integer.valueOf(42), ciMap.get("KEY"));

        // Mutate the wrapped map directly and ensure the change is reflected in the outer map
        CaseInsensitiveString newKey = new CaseInsensitiveString("Another");
        wrapped.put(newKey, 99);
        assertEquals("Mutation of wrapped map must be visible through the outer map",
                Integer.valueOf(99), ciMap.get("another"));
    }
}
