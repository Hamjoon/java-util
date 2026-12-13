package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveMap_containsValue_14_SBTest {

    @Test
    public void testContainsValue() {
        // Create a case‑insensitive map and populate it with a few entries.
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.put("KeyOne", "ValueOne");
        map.put("keyTwo", "ValueTwo");
        map.put("KEYTHREE", null);   // test handling of null values

        // Positive checks – the exact values that were put in should be found.
        assertTrue("Map should contain the value \"ValueOne\".", map.containsValue("ValueOne"));
        assertTrue("Map should contain the value \"ValueTwo\".", map.containsValue("ValueTwo"));
        assertTrue("Map should contain a null value.", map.containsValue(null));

        // Negative checks – values that differ in case or are not present should not be found.
        assertFalse("Map should not treat values case‑insensitively.", map.containsValue("valueone"));
        assertFalse("Map should not contain a value that was never added.", map.containsValue("Nonexistent"));

        // Removing an entry should also remove its value from the containsValue view.
        map.remove("keyTwo");
        assertFalse("After removal, the map should no longer contain \"ValueTwo\".", map.containsValue("ValueTwo"));
    }
}
