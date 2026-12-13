package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;

public class Converter_getSupportedConversions_9_SBDTest {

    @Test
    public void testGetSupportedConversions() {
        // Obtain the map of supported conversions
        Map<String, Set<String>> conversions = Converter.getSupportedConversions();

        // Basic sanity checks
        assertNotNull("The conversion map must not be null", conversions);
        assertFalse("The conversion map must contain at least one entry", conversions.isEmpty());

        // Verify that the map is sorted by its keys (TreeMap with String::compareTo)
        List<String> keyList = new ArrayList<>(conversions.keySet());
        List<String> sortedKeyList = new ArrayList<>(keyList);
        Collections.sort(sortedKeyList);
        assertEquals("The conversion map keys should be sorted alphabetically", sortedKeyList, keyList);

        // Verify that a known conversion exists: String -> Integer
        Set<String> stringTargets = conversions.get("java.lang.String");
        assertNotNull("There should be a target set for java.lang.String", stringTargets);
        assertTrue("java.lang.String should be convertible to java.lang.Integer",
                stringTargets.contains("java.lang.Integer"));

        // Verify the reverse conversion exists: Integer -> String
        Set<String> integerTargets = conversions.get("java.lang.Integer");
        assertNotNull("There should be a target set for java.lang.Integer", integerTargets);
        assertTrue("java.lang.Integer should be convertible to java.lang.String",
                integerTargets.contains("java.lang.String"));
    }
}
