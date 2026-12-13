package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.util.Map;
import java.util.Set;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@link Converter#getSupportedConversions()} method.
 */
public class Converter_getSupportedConversions_9_SUTest {

    @Test
    public void testGetSupportedConversions() {
        // Arrange: create a Converter instance
        Converter converter = new Converter();

        // Act: obtain the map of supported conversions
        Map<String, Set<String>> conversions = converter.getSupportedConversions();

        // Assert: the map itself is not null and contains entries
        assertNotNull("The conversions map should not be null", conversions);
        assertFalse("The conversions map should contain at least one entry", conversions.isEmpty());

        // Assert: there is a known source type (String) with at least one target type
        String stringKey = String.class.getName();
        assertTrue("Conversions should contain an entry for String.class", conversions.containsKey(stringKey));

        Set<String> stringTargets = conversions.get(stringKey);
        assertNotNull("Conversions for String.class should be present", stringTargets);
        assertFalse("String.class should have at least one target conversion", stringTargets.isEmpty());

        // Verify that a typical conversion (String → Integer) is supported
        assertThat("String should be convertible to Integer",
                stringTargets, hasItem(Integer.class.getName()));

        // Verify that a typical conversion (String → Long) is also supported
        assertThat("String should be convertible to Long",
                stringTargets, hasItem(Long.class.getName()));

        // Negative check: a class that is unlikely to have conversions (e.g., Thread) should return null
        assertNull("Thread.class should not have any registered conversions",
                conversions.get(Thread.class.getName()));
    }
}
