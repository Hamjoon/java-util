package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;

public class Converter_getSupportedConversions_9_SBDTest {

    @Test
    public void testGetSupportedConversions() {
        // Obtain the map of supported conversions
        Map<Class<?>, Set<Class<?>>> conversions = Converter.getSupportedConversions();

        // Basic sanity checks
        assertNotNull("The conversion map must not be null", conversions);
        assertFalse("The conversion map must contain at least one entry", conversions.isEmpty());

        // Verify that the map is sorted by its keys (TreeMap with Comparator.comparing(Class::getName))
        List<Class<?>> keyList = new ArrayList<>(conversions.keySet());
        List<Class<?>> sortedKeyList = new ArrayList<>(keyList);
        sortedKeyList.sort(Comparator.comparing(Class::getName));
        assertEquals("The conversion map keys should be sorted alphabetically by class name",
                sortedKeyList, keyList);

        // Verify that a known conversion exists: String -> Integer
        Set<Class<?>> stringTargets = conversions.get(String.class);
        assertNotNull("There should be a target set for java.lang.String", stringTargets);
        assertTrue("java.lang.String should be convertible to java.lang.Integer",
                stringTargets.contains(Integer.class));

        // Verify the reverse conversion exists: Integer -> String
        Set<Class<?>> integerTargets = conversions.get(Integer.class);
        assertNotNull("There should be a target set for java.lang.Integer", integerTargets);
        assertTrue("java.lang.Integer should be convertible to java.lang.String",
                integerTargets.contains(String.class));
    }
}
