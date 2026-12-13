package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveMap_containsValue_14_SBTest {

    @Test
    public void testContainsValue() {
        // Create a case‑insensitive map and populate it
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.put("KeyOne", "ValueOne");
        map.put("KEYTWO", "ValueTwo");
        map.put("keyThree", null); // test null handling

        // Positive checks – the exact value objects should be found
        assertTrue("Map should contain the value \"ValueOne\"", map.containsValue("ValueOne"));
        assertTrue("Map should contain the value \"ValueTwo\"", map.containsValue("ValueTwo"));

        // Negative checks – containsValue is case‑sensitive for values
        assertFalse("Map should NOT contain the value \"valueone\" (different case)", map.containsValue("valueone"));
        assertFalse("Map should NOT contain a value that was never added", map.containsValue("NonExistent"));

        // Null handling – map contains a null value
        assertTrue("Map should contain a null value", map.containsValue(null));

        // Removing an entry should also remove its value from the search space
        map.remove("KeyOne");
        assertFalse("After removal, map should no longer contain \"ValueOne\"", map.containsValue("ValueOne"));
    }
}
