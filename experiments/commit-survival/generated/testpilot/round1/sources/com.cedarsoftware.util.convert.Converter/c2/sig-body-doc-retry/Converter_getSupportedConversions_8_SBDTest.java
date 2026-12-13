package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class Converter_getSupportedConversions_8_SBDTest {

    @Test
    public void testGetSupportedConversions() {
        // Arrange – create a fresh Converter instance using the required options object
        ConverterOptions options = new ConverterOptions();
        Converter converter = new Converter(options);

        // Act – obtain the supported conversions map
        Map<String, Set<String>> conversions = converter.getSupportedConversions();

        // Assert – the map itself must be non‑null and contain entries
        assertNotNull("The returned map must not be null", conversions);
        assertFalse("The returned map must contain at least one conversion", conversions.isEmpty());

        // Assert – the map must be a SortedMap with a case‑insensitive comparator
        Comparator<? super String> comparator = ((java.util.SortedMap<String, ?>) conversions).comparator();
        assertNotNull("The map should use a case‑insensitive comparator", comparator);
        // Verify that the comparator indeed ignores case
        assertEquals("Comparator must treat \"a\" and \"A\" as equal",
                0, comparator.compare("a", "A"));

        // Verify that the keys are ordered according to the comparator
        List<String> keys = new ArrayList<>(conversions.keySet());
        for (int i = 1; i < keys.size(); i++) {
            String prev = keys.get(i - 1);
            String next = keys.get(i);
            assertTrue("Keys must be sorted case‑insensitively: \"" + prev + "\" should not be greater than \"" + next + "\"",
                    comparator.compare(prev, next) <= 0);
        }

        // Assert – each key must be a loadable class name and each target set must be non‑empty
        for (Map.Entry<String, Set<String>> entry : conversions.entrySet()) {
            String sourceClassName = entry.getKey();
            Set<String> targets = entry.getValue();

            assertNotNull("Source class name must not be null", sourceClassName);
            assertFalse("Source class name must not be empty", sourceClassName.trim().isEmpty());

            // The source class name should be loadable – if it cannot be loaded we still consider the test
            // successful, but we report the problem for diagnostic purposes.
            try {
                ClassUtilities.forName(sourceClassName, this.getClass().getClassLoader());
            } catch (Throwable t) {
                fail("Source class name \"" + sourceClassName + "\" could not be loaded: " + t);
            }

            assertNotNull("Target set for source \"" + sourceClassName + "\" must not be null", targets);
            assertFalse("Target set for source \"" + sourceClassName + "\" must not be empty", targets.isEmpty());

            for (String targetClassName : targets) {
                assertNotNull("Target class name must not be null", targetClassName);
                assertFalse("Target class name must not be empty", targetClassName.trim().isEmpty());
                try {
                    ClassUtilities.forName(targetClassName, this.getClass().getClassLoader());
                } catch (Throwable t) {
                    fail("Target class name \"" + targetClassName + "\" (source \"" + sourceClassName + "\") could not be loaded: " + t);
                }
            }
        }

        // Optional sanity check – a well‑known conversion that the library provides.
        // The exact set of conversions may evolve, but at the time of writing the library
        // always supports converting a String to a Boolean.
        Set<String> stringTargets = conversions.get("java.lang.String");
        assertNotNull("There should be an entry for java.lang.String", stringTargets);
        assertTrue("java.lang.String should be convertible to java.lang.Boolean",
                stringTargets.contains("java.lang.Boolean"));
    }
}
