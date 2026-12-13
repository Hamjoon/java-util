package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Map;
import java.util.Set;

/**
 * Tests for {@link Converter#getSupportedConversions()}.
 */
public class Converter_getSupportedConversions_9_SDTest {

    @Test
    public void testGetSupportedConversions() {
        // Arrange – create a Converter with default options
        Converter converter = new Converter(new ConverterOptions());

        // Act
        Map<String, Set<String>> conversions = converter.getSupportedConversions();

        // Assert – basic contract
        assertNotNull("The returned map must not be null", conversions);
        assertFalse("The map should contain at least one entry", conversions.isEmpty());

        // Assert – known conversion from String to Integer exists
        String source = String.class.getName(); // "java.lang.String"
        assertTrue("Map must contain a key for java.lang.String", conversions.containsKey(source));

        Set<String> targets = conversions.get(source);
        assertNotNull("Target set for java.lang.String must not be null", targets);
        assertThat("java.lang.String should be convertible to java.lang.Integer",
                targets, Matchers.hasItem(Integer.class.getName()));

        // Assert – known conversion from String to Boolean exists
        assertThat("java.lang.String should be convertible to java.lang.Boolean",
                targets, Matchers.hasItem(Boolean.class.getName()));

        // Assert – the map is unmodifiable (optional but useful)
        try {
            conversions.put("dummy.Source", Set.of("dummy.Target"));
            fail("The returned map should be unmodifiable and throw UnsupportedOperationException on put");
        } catch (UnsupportedOperationException ignored) {
            // expected
        }
    }
}
