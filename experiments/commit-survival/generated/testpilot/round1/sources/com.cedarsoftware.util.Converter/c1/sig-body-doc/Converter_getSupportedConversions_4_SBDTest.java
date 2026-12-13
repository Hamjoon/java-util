package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import java.util.Map;
import java.util.Set;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link Converter#getSupportedConversions()}.
 */
public class Converter_getSupportedConversions_4_SBDTest {

    @Test
    public void testGetSupportedConversions() {
        // Obtain the map of supported conversions
        Map<String, Set<String>> conversions = Converter.getSupportedConversions();

        // Basic sanity checks
        assertNotNull("The conversions map should not be null", conversions);
        assertFalse("The conversions map should not be empty", conversions.isEmpty());

        // Verify that a well‑known source type is present
        String stringClassName = String.class.getName(); // "java.lang.String"
        assertTrue("Conversions should contain entry for java.lang.String",
                conversions.containsKey(stringClassName));

        // Verify that the target set for java.lang.String contains several expected types
        Set<String> stringTargets = conversions.get(stringClassName);
        assertNotNull("Target set for java.lang.String should not be null", stringTargets);
        assertThat("java.lang.String should be convertible to java.lang.Integer",
                stringTargets, Matchers.hasItem(Integer.class.getName()));
        assertThat("java.lang.String should be convertible to java.lang.Boolean",
                stringTargets, Matchers.hasItem(Boolean.class.getName()));
        assertThat("java.lang.String should be convertible to java.math.BigDecimal",
                stringTargets, Matchers.hasItem("java.math.BigDecimal"));
        assertThat("java.lang.String should be convertible to java.util.Date",
                stringTargets, Matchers.hasItem("java.util.Date"));

        // Verify that a primitive wrapper source type is present and has at least one target
        String integerClassName = Integer.class.getName(); // "java.lang.Integer"
        assertTrue("Conversions should contain entry for java.lang.Integer",
                conversions.containsKey(integerClassName));

        Set<String> integerTargets = conversions.get(integerClassName);
        assertNotNull("Target set for java.lang.Integer should not be null", integerTargets);
        // Integer should be convertible to String and Long at a minimum
        assertThat("java.lang.Integer should be convertible to java.lang.String",
                integerTargets, Matchers.hasItem(stringClassName));
        assertThat("java.lang.Integer should be convertible to java.lang.Long",
                integerTargets, Matchers.hasItem(Long.class.getName()));

        // Verify that an unlikely conversion is NOT present (negative test)
        // For example, java.lang.Boolean should not be directly convertible to java.util.Date
        String booleanClassName = Boolean.class.getName();
        Set<String> booleanTargets = conversions.get(booleanClassName);
        if (booleanTargets != null) {
            assertThat("java.lang.Boolean should not be convertible to java.util.Date",
                    booleanTargets, Matchers.not(Matchers.hasItem("java.util.Date")));
        }
    }
}
