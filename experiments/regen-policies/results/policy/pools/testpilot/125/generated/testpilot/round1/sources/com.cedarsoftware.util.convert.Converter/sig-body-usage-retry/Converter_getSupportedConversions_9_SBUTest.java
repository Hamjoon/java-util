package com.cedarsoftware.util.convert;

import org.junit.Test;

import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class Converter_getSupportedConversions_9_SBUTest {

    @Test
    public void testGetSupportedConversions() {
        // Create a Converter instance (the method is non‑static)
        Converter converter = new Converter();

        // Obtain the supported conversion map (String class name -> Set of target class names)
        Map<String, Set<String>> conversions = converter.getSupportedConversions();

        // The map itself must never be null
        assertNotNull("The conversion map should not be null", conversions);

        // The map should contain at least one entry (the library ships with many built‑in conversions)
        assertFalse("The conversion map should contain entries", conversions.isEmpty());

        // Verify that a well‑known conversion (String → Integer) is present
        String source = String.class.getName();
        String target = Integer.class.getName();

        Set<String> targets = conversions.get(source);
        assertNotNull("There should be a target set for java.lang.String", targets);
        assertTrue("java.lang.String should be convertible to java.lang.Integer", targets.contains(target));

        // Verify another common conversion (String → Long) to increase confidence
        assertTrue("java.lang.String should be convertible to java.lang.Long",
                targets.contains(Long.class.getName()));

        // Ensure that the target set for the source class is not empty
        assertFalse("The target set for java.lang.String should not be empty", targets.isEmpty());

        // Spot‑check that a primitive wrapper conversion (Integer → String) is also present
        Set<String> intTargets = conversions.get(Integer.class.getName());
        assertNotNull("There should be a target set for java.lang.Integer", intTargets);
        assertTrue("java.lang.Integer should be convertible to java.lang.String",
                intTargets.contains(String.class.getName()));
    }
}
