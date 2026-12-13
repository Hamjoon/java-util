package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;

import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class Converter_getSupportedConversions_9_SUTest {

    @Test
    public void testGetSupportedConversions() {
        // Obtain the map of supported conversions (String based)
        Map<String, Set<String>> conversions = Converter.getSupportedConversions();

        // Basic sanity checks
        assertNotNull("The returned map must not be null", conversions);
        assertFalse("The map of supported conversions should not be empty", conversions.isEmpty());

        // Verify that a well‑known source type is present (String)
        String stringClassName = String.class.getName();
        assertTrue("Conversions for java.lang.String should be present", conversions.containsKey(stringClassName));

        Set<String> stringTargets = conversions.get(stringClassName);
        assertNotNull("Target set for java.lang.String must not be null", stringTargets);
        assertTrue("Target set for java.lang.String should contain java.lang.Integer",
                stringTargets.contains(Integer.class.getName()));
        assertTrue("Target set for java.lang.String should contain java.lang.Long",
                stringTargets.contains(Long.class.getName()));
        assertTrue("Target set for java.lang.String should contain java.lang.Boolean",
                stringTargets.contains(Boolean.class.getName()));
        assertTrue("Target set for java.lang.String should contain java.math.BigDecimal",
                stringTargets.contains(java.math.BigDecimal.class.getName()));

        // Verify that a type that is not expected to be convertible is absent
        String objectClassName = Object.class.getName();
        assertFalse("Conversions for java.lang.Object should not be present", conversions.containsKey(objectClassName));

        // Verify immutability of the returned map – attempts to modify should throw
        try {
            conversions.put("com.example.Fake", Set.of("java.lang.String"));
            fail("The returned map should be unmodifiable and throw UnsupportedOperationException on put");
        } catch (UnsupportedOperationException ignored) {
            // expected
        }

        // Verify immutability of the inner sets as well
        try {
            stringTargets.add("com.example.Fake");
            fail("The target set should be unmodifiable and throw UnsupportedOperationException on add");
        } catch (UnsupportedOperationException ignored) {
            // expected
        }
    }
}
