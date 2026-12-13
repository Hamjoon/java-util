package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import com.cedarsoftware.util.CaseInsensitiveString;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.*;

public class CaseInsensitiveMap_getWrappedMap_11_SDTest {

    @Test
    public void testGetWrappedMap() {
        // Create a CaseInsensitiveMap and populate it with a known entry
        CaseInsensitiveMap<String, Integer> ciMap = new CaseInsensitiveMap<>();
        ciMap.put("TeStKey", 42);

        // Retrieve the wrapped map
        Map<?, ?> wrapped = ciMap.getWrappedMap();

        // 1. The wrapped map must contain exactly one entry
        assertEquals("Wrapped map should contain one entry", 1, wrapped.size());

        // 2. The key stored inside the wrapped map must be a CaseInsensitiveString
        Object wrappedKey = wrapped.keySet().iterator().next();
        assertTrue("Key inside wrapped map should be a CaseInsensitiveString",
                wrappedKey instanceof CaseInsensitiveString);

        // 3. Accessing the value through a new CaseInsensitiveString (different case) works
        assertEquals("Value retrieved via CaseInsensitiveString key should match",
                Integer.valueOf(42), wrapped.get(new CaseInsensitiveString("testkey")));

        // 4. Modifying the wrapped map must be reflected in the outer CaseInsensitiveMap
        wrapped.put(new CaseInsensitiveString("ANOTHERkey"), 99);
        assertEquals("Modification of wrapped map should be visible through the outer map",
                Integer.valueOf(99), ciMap.get("anotherKEY"));

        // 5. Conversely, changes made through the outer map must be visible in the wrapped map
        ciMap.put("ThirdKey", 123);
        assertEquals("Value added via outer map should be visible in wrapped map",
                Integer.valueOf(123), wrapped.get(new CaseInsensitiveString("thirdkey")));
    }
}
