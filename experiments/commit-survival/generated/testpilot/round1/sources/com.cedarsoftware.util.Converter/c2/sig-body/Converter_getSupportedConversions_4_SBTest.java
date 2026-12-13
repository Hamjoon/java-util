package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import java.util.Collections;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class Converter_getSupportedConversions_4_SBTest {

    @Test
    public void testGetSupportedConversions() {
        // Obtain the supported conversions map
        Map<String, Set<String>> conversions = Converter.getSupportedConversions();

        // Basic sanity checks
        assertNotNull("The conversions map should not be null", conversions);
        assertFalse("The conversions map should contain at least one entry", conversions.isEmpty());

        // Verify that a well‑known source type is present (String)
        Set<String> stringTargets = conversions.get("java.lang.String");
        assertNotNull("There should be a conversion entry for java.lang.String", stringTargets);
        assertFalse("The target set for java.lang.String should not be empty", stringTargets.isEmpty());

        // At least one of the common target types should be present for String
        boolean hasCommonTarget = stringTargets.contains("java.lang.Boolean") ||
                                  stringTargets.contains("java.lang.Integer") ||
                                  stringTargets.contains("java.util.Date");
        assertTrue("java.lang.String should be convertible to a common type (Boolean, Integer, or Date)",
                   hasCommonTarget);

        // The returned map should be unmodifiable – attempts to modify must throw
        try {
            conversions.put("com.example.Foo", Collections.emptySet());
            fail("The conversions map should be unmodifiable (put should throw)");
        } catch (UnsupportedOperationException expected) {
            // expected behaviour
        }

        // Likewise, each target set should be unmodifiable
        try {
            stringTargets.add("com.example.Bar");
            fail("The target set should be unmodifiable (add should throw)");
        } catch (UnsupportedOperationException expected) {
            // expected behaviour
        }
    }
}
