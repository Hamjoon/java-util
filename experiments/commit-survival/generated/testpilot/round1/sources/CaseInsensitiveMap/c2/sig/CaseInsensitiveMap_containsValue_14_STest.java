package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveMap_containsValue_14_STest {

    @Test
    public void testContainsValue() {
        // Create a case‑insensitive map and populate it with diverse entries
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();

        // Normal entry
        map.put("KeyOne", "ValueOne");

        // Entry with a different case key – should be treated as the same key space
        map.put("kEyTwo", "ValueTwo");

        // Null value entry
        map.put("KEYNULL", null);

        // Value object that is equal but not the same instance
        String valueThree = new String("ValueThree");
        map.put("KeyThree", valueThree);

        // Verify that containsValue finds existing values (case‑sensitive for values)
        assertTrue("Map should contain value \"ValueOne\"", map.containsValue("ValueOne"));
        assertTrue("Map should contain a new String equal to \"ValueOne\"",
                map.containsValue(new String("ValueOne")));
        assertTrue("Map should contain value \"ValueTwo\"", map.containsValue("ValueTwo"));
        assertTrue("Map should contain the exact object stored for KeyThree",
                map.containsValue(valueThree));

        // Verify that containsValue respects value case (values are compared with equals)
        assertFalse("Map should NOT contain value \"valueone\" (different case)",
                map.containsValue("valueone"));

        // Verify handling of null values
        assertTrue("Map should report containing a null value", map.containsValue(null));

        // Verify that a non‑present value returns false
        assertFalse("Map should not contain value \"MissingValue\"", map.containsValue("MissingValue"));
    }
}
