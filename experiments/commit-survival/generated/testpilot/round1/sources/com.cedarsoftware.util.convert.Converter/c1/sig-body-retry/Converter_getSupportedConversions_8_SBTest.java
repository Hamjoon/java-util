package com.cedarsoftware.util.convert;

import org.junit.Test;

import java.util.Comparator;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

import static org.junit.Assert.*;

public class Converter_getSupportedConversions_8_SBTest {

    @Test
    public void testGetSupportedConversions() {
        // Arrange – the Converter now requires a ConverterOptions instance.
        Converter converter = new Converter(new ConverterOptions());

        // Act
        Map<String, Set<String>> conversions = converter.getSupportedConversions();

        // Assert: map is not null
        assertNotNull("The returned map must not be null", conversions);

        // Assert: map is a SortedMap (TreeMap) with a case‑insensitive comparator
        assertTrue("The returned map should be a TreeMap", conversions instanceof TreeMap);
        @SuppressWarnings("unchecked")
        TreeMap<String, Set<String>> treeMap = (TreeMap<String, Set<String>>) conversions;
        Comparator<? super String> comparator = treeMap.comparator();
        assertNotNull("Comparator must be present for case‑insensitive ordering", comparator);
        // The comparator should treat strings that differ only by case as equal
        assertEquals("Comparator must ignore case", 0, comparator.compare("String", "string"));
        assertEquals("Comparator must ignore case", 0, comparator.compare("ABC", "abc"));
        assertTrue("Comparator must order case‑insensitively (a < b)", comparator.compare("a", "b") < 0);
        assertTrue("Comparator must order case‑insensitively (b > a)", comparator.compare("b", "a") > 0);

        // Assert: map contains at least one conversion entry
        assertFalse("The map should contain at least one conversion", conversions.isEmpty());

        // Assert: each entry's value set is non‑null and non‑empty
        for (Map.Entry<String, Set<String>> entry : conversions.entrySet()) {
            String fromType = entry.getKey();
            Set<String> toTypes = entry.getValue();

            assertNotNull("From‑type key must not be null", fromType);
            assertNotNull("Target type set for '" + fromType + "' must not be null", toTypes);
            assertFalse("Target type set for '" + fromType + "' must not be empty", toTypes.isEmpty());
        }

        // Assert: calling the method again yields an equal but distinct map instance
        Map<String, Set<String>> secondCall = converter.getSupportedConversions();
        assertEquals("Two calls should produce equal maps", conversions, secondCall);
        assertNotSame("Two calls should produce distinct map instances", conversions, secondCall);
    }
}
