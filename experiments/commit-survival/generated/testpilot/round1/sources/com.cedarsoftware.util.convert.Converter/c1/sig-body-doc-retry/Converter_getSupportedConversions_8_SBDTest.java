package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Comparator;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

import static org.junit.Assert.*;

public class Converter_getSupportedConversions_8_SBDTest {

    @Test
    public void testGetSupportedConversions() throws Exception {
        // Arrange – the Converter now requires a ConverterOptions instance
        ConverterOptions options = new ConverterOptions();   // default options
        Converter converter = new Converter(options);

        // Act
        Map<String, Set<String>> conversions = converter.getSupportedConversions();

        // Assert – map is not null and not empty
        assertNotNull("The returned map must not be null", conversions);
        assertFalse("The returned map must contain at least one conversion", conversions.isEmpty());

        // Assert – map implementation is a TreeMap with case‑insensitive ordering
        assertTrue("The map should be a TreeMap", conversions instanceof TreeMap);
        // The comparator is stored in a private field called "comparator" inside TreeMap
        Field comparatorField = TreeMap.class.getDeclaredField("comparator");
        comparatorField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Comparator<String> comparator = (Comparator<String>) comparatorField.get(conversions);
        assertNotNull("TreeMap should have a comparator (case‑insensitive)", comparator);
        // Verify case‑insensitive behaviour
        assertEquals("Comparator must ignore case", 0, comparator.compare("java.lang.String", "JAVA.LANG.STRING"));

        // Assert – known source class is present and has at least one target conversion
        String knownSource = "java.lang.String";
        assertTrue("Map should contain conversions for java.lang.String", conversions.containsKey(knownSource));
        Set<String> targets = conversions.get(knownSource);
        assertNotNull("Target set for java.lang.String must not be null", targets);
        assertFalse("Target set for java.lang.String must contain at least one entry", targets.isEmpty());

        // Additional sanity check – all keys and values are non‑null strings
        for (Map.Entry<String, Set<String>> entry : conversions.entrySet()) {
            assertNotNull("Source class name must not be null", entry.getKey());
            for (String target : entry.getValue()) {
                assertNotNull("Target class name must not be null", target);
            }
        }
    }
}
