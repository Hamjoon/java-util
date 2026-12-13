package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Map;
import java.util.Set;

/**
 * Tests for {@link Converter#getSupportedConversions()}.
 */
public class Converter_getSupportedConversions_5_SBDUTest {

    @Test
    public void testGetSupportedConversions() {
        // Retrieve the map of supported conversions (class‑name based)
        Map<String, Set<String>> conversions = Converter.getSupportedConversions();

        // Basic sanity checks
        assertNotNull("The returned map must not be null", conversions);
        assertFalse("The map should contain at least one entry", conversions.isEmpty());

        // Verify that the source type java.lang.String is present
        String source = "java.lang.String";
        assertTrue("Map should contain key for java.lang.String", conversions.containsKey(source));

        // Verify that known target types are listed for java.lang.String
        Set<String> targets = conversions.get(source);
        assertNotNull("Target set for java.lang.String must not be null", targets);
        assertThat("Target set should contain java.lang.Integer",
                targets, Matchers.hasItem("java.lang.Integer"));
        assertThat("Target set should contain java.lang.Long",
                targets, Matchers.hasItem("java.lang.Long"));
        assertThat("Target set should contain java.util.Date",
                targets, Matchers.hasItem("java.util.Date"));
    }
}
