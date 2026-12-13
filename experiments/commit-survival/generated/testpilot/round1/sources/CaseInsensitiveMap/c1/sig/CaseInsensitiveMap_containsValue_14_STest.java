package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveMap_containsValue_14_STest {

    @Test
    public void testContainsValue() {
        // Create a case‑insensitive map and populate it
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.put("KeyOne", "ValueOne");
        map.put("keyTwo", "ValueTwo");
        map.put("KEYTHREE", null);   // store a null value

        // Positive look‑ups – values that are present
        assertTrue("Map should contain value \"ValueOne\"", map.containsValue("ValueOne"));
        assertTrue("Map should contain value \"ValueTwo\"", map.containsValue("ValueTwo"));
        assertTrue("Map should contain a null value", map.containsValue(null));

        // Values are compared with normal equals (case‑sensitive)
        assertFalse("Value comparison should be case‑sensitive", map.containsValue("valueone"));

        // Negative look‑up – value that is not present
        assertFalse("Map should not contain value \"NonExisting\"", map.containsValue("NonExisting"));

        // Remove an entry and verify the value disappears
        map.remove("keyTwo");
        assertFalse("After removal, map should not contain \"ValueTwo\"", map.containsValue("ValueTwo"));

        // Empty map should never contain any value
        CaseInsensitiveMap<String, String> empty = new CaseInsensitiveMap<>();
        assertFalse("Empty map should not contain any value", empty.containsValue("Anything"));
    }
}
