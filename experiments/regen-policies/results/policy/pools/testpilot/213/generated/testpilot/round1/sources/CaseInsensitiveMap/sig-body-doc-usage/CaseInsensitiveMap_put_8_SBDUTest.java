package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class CaseInsensitiveMap_put_8_SBDUTest {

    @Test
    public void testPut() {
        // Create a fresh map
        CaseInsensitiveMap<Object, String> map = new CaseInsensitiveMap<>();

        // 1. Put a String key – should be stored case‑insensitively
        String previous = map.put("Name", "John");
        assertNull("First insertion should return null", previous);
        assertEquals("John", map.get("Name"));
        assertEquals("John", map.get("name"));
        assertEquals("John", map.get("NAME"));

        // 2. Overwrite using a different case – put should return the old value
        previous = map.put("nAmE", "Jane");
        assertEquals("John", previous);
        assertEquals("Jane", map.get("NAME"));
        assertEquals("Jane", map.get("name"));
        assertEquals("Jane", map.get("NaMe"));

        // 3. Insert a non‑String key – should behave like a normal map
        Integer intKey = 123;
        previous = map.put(intKey, "Number");
        assertNull("First insertion for non‑String key should return null", previous);
        assertEquals("Number", map.get(123));
        assertEquals("Number", map.get(intKey));

        // 4. Overwrite the non‑String key – ensure normal semantics
        previous = map.put(123, "Digit");
        assertEquals("Number", previous);
        assertEquals("Digit", map.get(123));

        // 5. Verify map size reflects unique logical keys (case‑insensitive for strings)
        // Expected keys: "name" (case‑insensitive) and 123 (integer) => size 2
        assertEquals("Map should contain exactly two logical entries", 2, map.size());

        // 6. Ensure that putting a null key behaves as per underlying map (should be allowed)
        previous = map.put(null, "NullValue");
        assertNull("First insertion of null key should return null", previous);
        assertEquals("NullValue", map.get(null));
        // Overwrite null key
        previous = map.put(null, "NewNull");
        assertEquals("NullValue", previous);
        assertEquals("NewNull", map.get(null));
    }
}
