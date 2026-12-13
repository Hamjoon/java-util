package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;

public class CaseInsensitiveMap_getWrappedMap_11_SBTest {

    @Test
    public void testGetWrappedMap() {
        // Create a CaseInsensitiveMap instance
        CaseInsensitiveMap<String, String> ciMap = new CaseInsensitiveMap<>();

        // Retrieve the wrapped map
        Map<String, String> wrapped = ciMap.getWrappedMap();

        // The wrapped map must not be null
        assertNotNull("Wrapped map should not be null", wrapped);

        // Subsequent calls must return the same instance
        assertSame("Subsequent calls should return the same map instance",
                wrapped, ciMap.getWrappedMap());

        // Add an entry via the CaseInsensitiveMap API
        ciMap.put("FooBar", "value1");

        // The underlying map should contain the key in lower‑case (implementation detail)
        assertTrue("Wrapped map should contain the lower‑cased key",
                wrapped.containsKey("foobar"));

        // Retrieval via any case must succeed
        assertEquals("value1", ciMap.get("FOOBAR"));
        assertEquals("value1", ciMap.get("foobar"));

        // Add an entry directly to the wrapped map using a lower‑cased key
        wrapped.put("baz", "value2");

        // The CaseInsensitiveMap must see the entry regardless of case
        assertEquals("value2", ciMap.get("BAZ"));
        assertEquals("value2", ciMap.get("baz"));
    }
}
