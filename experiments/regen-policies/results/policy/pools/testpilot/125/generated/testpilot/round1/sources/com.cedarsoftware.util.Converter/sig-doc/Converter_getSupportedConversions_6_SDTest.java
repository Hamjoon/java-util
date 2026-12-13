package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import com.cedarsoftware.util.convert.CommonValues;
import com.cedarsoftware.util.convert.Convert;
import com.cedarsoftware.util.convert.DefaultConverterOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Collections;
import java.util.Map;
import java.util.Set;

/**
 * Tests for {@link Converter#getSupportedConversions()}.
 */
public class Converter_getSupportedConversions_6_SDTest {

    @Test
    public void testGetSupportedConversions() {
        // Obtain the map of supported conversions.
        Map<String, Set<String>> conversions = Converter.getSupportedConversions();

        // Basic sanity checks.
        assertNotNull("The conversions map must not be null", conversions);
        assertFalse("The conversions map should contain at least one entry", conversions.isEmpty());

        // Verify that a well‑known source type is present.
        String stringClassName = "java.lang.String";
        assertTrue("Conversions should contain the key for java.lang.String",
                conversions.containsKey(stringClassName));

        // Verify that the target set for String includes a typical conversion (e.g., to Integer).
        Set<String> stringTargets = conversions.get(stringClassName);
        assertNotNull("Target set for java.lang.String must not be null", stringTargets);
        assertThat("java.lang.String should be convertible to java.lang.Integer",
                stringTargets, Matchers.hasItem("java.lang.Integer"));

        // Ensure every key and every target entry is a non‑null, non‑empty string.
        for (Map.Entry<String, Set<String>> entry : conversions.entrySet()) {
            String source = entry.getKey();
            Set<String> targets = entry.getValue();

            assertNotNull("Source class name must not be null", source);
            assertFalse("Source class name must not be empty", source.isEmpty());
            assertNotNull("Target set for source " + source + " must not be null", targets);
            assertFalse("Target set for source " + source + " must not be empty", targets.isEmpty());

            for (String target : targets) {
                assertNotNull("Target class name must not be null (source: " + source + ")", target);
                assertFalse("Target class name must not be empty (source: " + source + ")", target.isEmpty());
            }
        }

        // The returned map should be unmodifiable – attempts to modify it must throw.
        try {
            conversions.put("com.example.Foo", Collections.singleton("com.example.Bar"));
            fail("The supported conversions map should be unmodifiable");
        } catch (UnsupportedOperationException expected) {
            // Expected behaviour.
        }
    }
}
