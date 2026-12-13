package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import java.util.Map;
import java.util.Set;
import static org.junit.Assert.*;

public class Converter_getSupportedConversions_5_STest {

    @Test
    public void testGetSupportedConversions() {
        // Obtain the supported conversions map
        Map<String, Set<String>> conversions = Converter.getSupportedConversions();

        // Basic sanity checks
        assertNotNull("The conversions map should not be null", conversions);
        assertFalse("The conversions map should not be empty", conversions.isEmpty());

        // The library is expected to support String as a source type
        assertTrue("Conversions should contain a key for java.lang.String",
                conversions.containsKey("java.lang.String"));

        Set<String> stringTargets = conversions.get("java.lang.String");
        assertNotNull("Target set for java.lang.String should not be null", stringTargets);
        assertFalse("Target set for java.lang.String should not be empty", stringTargets.isEmpty());

        // At least one common target conversion should be present (e.g., Integer, Boolean, etc.)
        boolean hasCommonTarget = stringTargets.contains("java.lang.Integer") ||
                                  stringTargets.contains("java.lang.Boolean") ||
                                  stringTargets.contains("java.math.BigDecimal") ||
                                  stringTargets.contains("java.util.Date");
        assertTrue("java.lang.String should be convertible to at least one common type", hasCommonTarget);

        // Verify that every key and every target value is a non‑blank class name
        for (Map.Entry<String, Set<String>> entry : conversions.entrySet()) {
            String source = entry.getKey();
            assertNotNull("Source type name must not be null", source);
            assertFalse("Source type name must not be blank", source.trim().isEmpty());

            Set<String> targets = entry.getValue();
            assertNotNull("Target set must not be null for source: " + source, targets);
            assertFalse("Target set must not be empty for source: " + source, targets.isEmpty());

            for (String target : targets) {
                assertNotNull("Target type name must not be null (source: " + source + ")", target);
                assertFalse("Target type name must not be blank (source: " + source + ")", target.trim().isEmpty());
            }
        }

        // The returned map should be unmodifiable – attempting to modify it must throw
        try {
            conversions.put("com.example.Foo", java.util.Collections.emptySet());
            fail("Expected UnsupportedOperationException when modifying the conversions map");
        } catch (UnsupportedOperationException expected) {
            // Expected behaviour
        }
    }
}
