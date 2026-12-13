package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.Set;
import java.util.SortedMap;
import java.util.Comparator;

/**
 * Tests the {@link Converter#getSupportedConversions()} method.
 */
public class Converter_getSupportedConversions_8_SBTest {

    @Test
    public void testGetSupportedConversions() {
        // Arrange – create a Converter with default options
        ConverterOptions options = new ConverterOptions();   // default configuration
        Converter converter = new Converter(options);

        // Act
        Map<String, Set<String>> result = converter.getSupportedConversions();

        // Assert – basic contract
        assertNotNull("The returned map must not be null", result);
        assertTrue("The returned map should be a SortedMap", result instanceof SortedMap);

        // Verify the comparator is case‑insensitive (as the implementation uses String::compareToIgnoreCase)
        SortedMap<String, Set<String>> sorted = (SortedMap<String, Set<String>>) result;
        Comparator<? super String> cmp = sorted.comparator();
        assertNotNull("Comparator must be present", cmp);
        assertEquals("Comparator must ignore case", 0, cmp.compare("AbC", "aBc"));

        // Verify that the map contains at least the two expected conversion‑type keys.
        // The exact literal values of the constants are not part of the public API,
        // therefore we only check that there are at least two distinct keys.
        assertTrue("There should be at least two conversion categories", result.keySet().size() >= 2);

        // Verify each entry maps to a non‑null Set of Strings.
        for (Map.Entry<String, Set<String>> entry : result.entrySet()) {
            assertNotNull("Key must not be null", entry.getKey());
            assertNotNull("Value Set for key '" + entry.getKey() + "' must not be null", entry.getValue());
        }
    }
}
