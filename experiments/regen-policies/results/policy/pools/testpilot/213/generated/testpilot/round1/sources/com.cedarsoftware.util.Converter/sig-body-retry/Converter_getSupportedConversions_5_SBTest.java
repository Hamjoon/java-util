package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import java.util.Map;
import java.util.Set;
import static org.junit.Assert.*;

public class Converter_getSupportedConversions_5_SBTest {

    @Test
    public void testGetSupportedConversions() {
        // Obtain the supported conversion map
        Map<String, Set<String>> conversions = Converter.getSupportedConversions();

        // Basic sanity checks
        assertNotNull("Conversion map should not be null", conversions);
        assertFalse("Conversion map should contain entries", conversions.isEmpty());

        // The keys used by Converter are the simple class names (e.g., "String", "Integer")
        // Verify that String can be converted to Integer (a common conversion)
        Set<String> stringTargets = conversions.get("String");
        assertNotNull("String target set should be present", stringTargets);
        assertTrue("String should be convertible to Integer",
                stringTargets.contains("Integer"));

        // Verify that Integer can be converted to String (the reverse conversion)
        Set<String> integerTargets = conversions.get("Integer");
        assertNotNull("Integer target set should be present", integerTargets);
        assertTrue("Integer should be convertible to String",
                integerTargets.contains("String"));

        // Ensure that every entry in the map is well‑formed
        for (Map.Entry<String, Set<String>> entry : conversions.entrySet()) {
            assertNotNull("Source type name must not be null", entry.getKey());
            Set<String> targets = entry.getValue();
            assertNotNull("Target set for source type '" + entry.getKey() + "' must not be null", targets);
            assertFalse("Target set for source type '" + entry.getKey() + "' should not be empty", targets.isEmpty());
            for (String target : targets) {
                assertNotNull("Target type name must not be null", target);
            }
        }
    }
}
