package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Map;
import java.util.Set;

/**
 * Tests for {@link Converter#getSupportedConversions()}.
 */
public class Converter_getSupportedConversions_9_STest {

    @Test
    public void testGetSupportedConversions() {
        // Arrange – create a Converter with default options (the only public constructor)
        ConverterOptions options = new ConverterOptions();
        Converter converter = new Converter(options);

        // Act
        Map<String, Set<String>> conversions = converter.getSupportedConversions();

        // Assert – basic contract
        assertNotNull("The returned map must not be null", conversions);
        assertFalse("The map should contain at least one entry", conversions.isEmpty());

        // The map keys are fully‑qualified class names
        String stringClassName = "java.lang.String";
        assertTrue("The map should contain a key for java.lang.String",
                conversions.containsKey(stringClassName));

        Set<String> stringTargets = conversions.get(stringClassName);
        assertNotNull("Target set for java.lang.String must not be null", stringTargets);
        assertFalse("Target set for java.lang.String must not be empty", stringTargets.isEmpty());

        // Verify a few expected conversions
        assertThat("String should be convertible to Integer",
                stringTargets, Matchers.hasItem("java.lang.Integer"));
        assertThat("String should be convertible to Double",
                stringTargets, Matchers.hasItem("java.lang.Double"));
        assertThat("String should be convertible to itself",
                stringTargets, Matchers.hasItem(stringClassName));

        // Also verify the reverse direction (Integer → String) exists
        String integerClassName = "java.lang.Integer";
        assertTrue("The map should contain a key for java.lang.Integer",
                conversions.containsKey(integerClassName));

        Set<String> integerTargets = conversions.get(integerClassName);
        assertNotNull("Target set for java.lang.Integer must not be null", integerTargets);
        assertThat("Integer should be convertible to String",
                integerTargets, Matchers.hasItem(stringClassName));

        // Verify the map is unmodifiable – attempting to put a new entry should fail
        try {
            conversions.put("com.example.Fake", null);
            fail("The returned map should be unmodifiable");
        } catch (UnsupportedOperationException expected) {
            // expected behaviour
        }
    }
}
