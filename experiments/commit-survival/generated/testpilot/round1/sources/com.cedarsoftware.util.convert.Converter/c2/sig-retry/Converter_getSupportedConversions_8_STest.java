package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import java.util.Map;
import java.util.Set;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class Converter_getSupportedConversions_8_STest {

    @Test
    public void testGetSupportedConversions() {
        // Arrange
        Converter converter = new Converter(new ConverterOptions());

        // Act
        Map<String, Set<String>> conversions = converter.getSupportedConversions();

        // Assert
        assertNotNull("The conversions map should not be null", conversions);

        // Verify that String conversions are present
        assertTrue("Conversions should contain a key for java.lang.String",
                conversions.containsKey("java.lang.String"));
        Set<String> stringTargets = conversions.get("java.lang.String");
        assertNotNull("Target set for java.lang.String should not be null", stringTargets);
        assertThat("String should be convertible to Integer",
                stringTargets, Matchers.hasItem("java.lang.Integer"));
        assertThat("String should be convertible to Boolean",
                stringTargets, Matchers.hasItem("java.lang.Boolean"));

        // Verify that Integer conversions are present
        assertTrue("Conversions should contain a key for java.lang.Integer",
                conversions.containsKey("java.lang.Integer"));
        Set<String> integerTargets = conversions.get("java.lang.Integer");
        assertNotNull("Target set for java.lang.Integer should not be null", integerTargets);
        assertThat("Integer should be convertible to String",
                integerTargets, Matchers.hasItem("java.lang.String"));
    }
}
