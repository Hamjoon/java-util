package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import com.cedarsoftware.util.CaseInsensitiveString;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.*;

public class CaseInsensitiveMap_getWrappedMap_11_SBDTest {

    @Test
    public void testGetWrappedMap() {
        // Create a CaseInsensitiveMap and populate it
        CaseInsensitiveMap<String, Integer> ciMap = new CaseInsensitiveMap<>();
        ciMap.put("FirstKey", 10);
        ciMap.put("SECONDKEY", 20);

        // Retrieve the wrapped map
        Map<String, Integer> wrapped = ciMap.getWrappedMap();

        // The wrapped map must not be null and must contain the same number of entries
        assertNotNull("Wrapped map should not be null", wrapped);
        assertEquals("Wrapped map should have same size as the CI map", ciMap.size(), wrapped.size());

        // The underlying map stores keys as CaseInsensitiveString, but the public view
        // should still allow lookup with the original String keys.
        // Verify that the values are accessible via the original keys.
        assertEquals(Integer.valueOf(10), wrapped.get("FirstKey"));
        assertEquals(Integer.valueOf(20), wrapped.get("secondkey")); // different case

        // Verify that the wrapped map also contains the CaseInsensitiveString instances
        // (this checks the internal representation without breaking encapsulation)
        assertTrue("Wrapped map should contain a CaseInsensitiveString key for 'FirstKey'",
                wrapped.containsKey(new CaseInsensitiveString("FirstKey")));
        assertTrue("Wrapped map should contain a CaseInsensitiveString key for 'SECONDKEY'",
                wrapped.containsKey(new CaseInsensitiveString("SECONDKEY")));

        // Mutate the wrapped map and ensure the changes are reflected in the CI map
        wrapped.put("ThirdKey", 30);
        assertEquals(Integer.valueOf(30), ciMap.get("thirdkey")); // case‑insensitive lookup

        // Remove an entry via the wrapped map and verify removal from the CI map
        wrapped.remove("FirstKey");
        assertNull("Entry removed via wrapped map should disappear from CI map",
                ciMap.get("firstkey"));
        assertEquals("CI map size should reflect removal", 2, ciMap.size());
    }
}
