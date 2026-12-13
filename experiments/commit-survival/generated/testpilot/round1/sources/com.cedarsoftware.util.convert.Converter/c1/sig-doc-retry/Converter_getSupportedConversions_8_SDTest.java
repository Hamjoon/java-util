package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.Map;
import java.util.Set;

/**
 * Tests the {@link Converter#getSupportedConversions()} method.
 */
public class Converter_getSupportedConversions_8_SDTest {

    @Test
    public void testGetSupportedConversions() {
        // Arrange – the Converter now requires a ConverterOptions instance.
        Converter converter = new Converter(new ConverterOptions());

        // Act
        Map<String, Set<String>> conversions = converter.getSupportedConversions();

        // Assert: map is not null and contains entries
        assertNotNull("The conversions map should not be null", conversions);
        assertFalse("The conversions map should contain at least one entry", conversions.isEmpty());

        // Verify that a known source type (java.lang.String) is present
        String sourceClass = String.class.getName();
        assertTrue("The map should contain the source class " + sourceClass,
                conversions.containsKey(sourceClass));

        // Verify that common target types for String are present
        Set<String> stringTargets = conversions.get(sourceClass);
        assertNotNull("Target set for String should not be null", stringTargets);
        assertThat("String should be convertible to Integer",
                stringTargets, hasItem(Integer.class.getName()));
        assertThat("String should be convertible to Boolean",
                stringTargets, hasItem(Boolean.class.getName()));
        assertThat("String should be convertible to java.util.Date",
                stringTargets, hasItem(java.util.Date.class.getName()));

        // Verify that a source type that is unlikely to have converters (e.g., Thread) is absent
        String unlikelySource = Thread.class.getName();
        assertFalse("Thread should not be a source class in the conversion map",
                conversions.containsKey(unlikelySource));
    }
}
