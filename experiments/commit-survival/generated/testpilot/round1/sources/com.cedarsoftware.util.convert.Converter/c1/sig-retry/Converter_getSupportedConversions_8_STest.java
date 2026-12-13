package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Map;
import java.util.Set;

/**
 * Tests for {@link Converter#getSupportedConversions()}.
 */
public class Converter_getSupportedConversions_8_STest {

    @Test
    public void testGetSupportedConversions() {
        // Arrange – the Converter now requires a ConverterOptions instance
        ConverterOptions options = new ConverterOptions();
        Converter converter = new Converter(options);

        // Act
        Map<String, Set<String>> conversions = converter.getSupportedConversions();

        // Assert – map must be non‑null and contain at least one entry
        assertNotNull("The conversion map must not be null", conversions);
        assertFalse("The conversion map must contain at least one conversion", conversions.isEmpty());

        // Assert – each key and each target type name must be a loadable class name
        for (Map.Entry<String, Set<String>> entry : conversions.entrySet()) {
            String sourceName = entry.getKey();
            Set<String> targetNames = entry.getValue();

            // source class name checks
            assertNotNull("Source class name must not be null", sourceName);
            assertFalse("Source class name must not be empty", sourceName.trim().isEmpty());
            Class<?> sourceClass = ClassUtilities.forName(sourceName, null);
            assertNotNull("Source class name '" + sourceName + "' must be loadable", sourceClass);

            // target set checks
            assertNotNull("Target set for source '" + sourceName + "' must not be null", targetNames);
            assertFalse("Target set for source '" + sourceName + "' must not be empty", targetNames.isEmpty());

            for (String targetName : targetNames) {
                assertNotNull("Target class name must not be null (source: " + sourceName + ")", targetName);
                assertFalse("Target class name must not be empty (source: " + sourceName + ")", targetName.trim().isEmpty());
                Class<?> targetClass = ClassUtilities.forName(targetName, null);
                assertNotNull("Target class name '" + targetName + "' (source: " + sourceName + ") must be loadable", targetClass);
            }
        }

        // Assert – the returned map must be unmodifiable (attempting to modify should throw)
        try {
            conversions.put("com.example.FakeSource", Set.of("com.example.FakeTarget"));
            fail("Expected UnsupportedOperationException when modifying the conversion map");
        } catch (UnsupportedOperationException ignored) {
            // expected
        }

        // Also verify that the target sets themselves are unmodifiable
        for (Set<String> targetSet : conversions.values()) {
            try {
                targetSet.add("com.example.FakeTarget");
                fail("Expected UnsupportedOperationException when modifying a target set");
            } catch (UnsupportedOperationException ignored) {
                // expected
            }
        }

        // Additional sanity check using Hamcrest – ensure at least one known conversion exists
        // (String → Integer is a common conversion; if present, the test is more explicit)
        boolean hasStringToInteger = conversions.getOrDefault("java.lang.String", Set.of())
                .contains("java.lang.Integer");
        assertThat("Conversion map should contain String → Integer conversion (if supported)",
                hasStringToInteger, Matchers.is(true));
    }
}
