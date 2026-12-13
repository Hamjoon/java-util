package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Map;
import java.util.Set;
import java.util.List;
import java.util.ArrayList;
import java.util.Collections;
import java.util.SortedMap;

/**
 * Tests for {@link Converter#getSupportedConversions()}.
 */
public class Converter_getSupportedConversions_9_SBDTest {

    @Test
    public void testGetSupportedConversions() {
        // Arrange – the Converter requires a ConverterOptions instance
        ConverterOptions options = new ConverterOptions();
        Converter converter = new Converter(options);

        // Act
        Map<String, Set<String>> conversions = converter.getSupportedConversions();

        // Assert – basic contract
        assertNotNull("The returned map must not be null", conversions);
        assertTrue("The map should be a SortedMap (TreeMap) to guarantee ordering",
                conversions instanceof SortedMap);
        assertFalse("The map should contain at least one conversion entry", conversions.isEmpty());

        // Assert – known conversion: String -> Integer
        Set<String> stringTargets = conversions.get("java.lang.String");
        assertNotNull("Conversions for java.lang.String should be present", stringTargets);
        assertThat("java.lang.String should be convertible to java.lang.Integer",
                stringTargets, Matchers.hasItem("java.lang.Integer"));

        // Assert – known reverse conversion: Integer -> String
        Set<String> integerTargets = conversions.get("java.lang.Integer");
        assertNotNull("Conversions for java.lang.Integer should be present", integerTargets);
        assertThat("java.lang.Integer should be convertible to java.lang.String",
                integerTargets, Matchers.hasItem("java.lang.String"));

        // Assert – key ordering (TreeMap natural ordering)
        List<String> keyList = new ArrayList<>(conversions.keySet());
        List<String> sortedKeyList = new ArrayList<>(keyList);
        Collections.sort(sortedKeyList);
        assertEquals("Keys must be sorted according to natural String order", sortedKeyList, keyList);
    }
}
