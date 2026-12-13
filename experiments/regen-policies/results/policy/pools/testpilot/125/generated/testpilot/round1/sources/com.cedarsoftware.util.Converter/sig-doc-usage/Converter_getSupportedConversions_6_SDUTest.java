package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Map;
import java.util.Set;

/**
 * Tests for {@link Converter#getSupportedConversions()}.
 */
public class Converter_getSupportedConversions_6_SDUTest {

    @Test
    public void testGetSupportedConversions() {
        // Act: retrieve the map of supported conversions (class name -> set of target class names)
        Map<String, Set<String>> conversions = Converter.getSupportedConversions();

        // Assert: the map itself is not null and contains entries
        assertNotNull("The conversions map must not be null", conversions);
        assertFalse("The conversions map must contain at least one entry", conversions.isEmpty());

        // Assert: there is a known source type – java.lang.String – present
        String stringClassName = String.class.getName();
        assertTrue("Conversions should contain a key for java.lang.String", conversions.containsKey(stringClassName));

        // Retrieve the target set for String and verify expected conversions are listed
        Set<String> stringTargets = conversions.get(stringClassName);
        assertNotNull("Target set for java.lang.String must not be null", stringTargets);
        assertThat("java.lang.String should be convertible to java.lang.Integer",
                stringTargets, Matchers.hasItem(Integer.class.getName()));
        // Additional sanity check – ensure at least one other conversion exists for String
        assertTrue("java.lang.String should have at least one conversion target",
                !stringTargets.isEmpty());

        // Assert: another common source type – java.lang.Integer – is present
        String integerClassName = Integer.class.getName();
        assertTrue("Conversions should contain a key for java.lang.Integer", conversions.containsKey(integerClassName));

        // Verify that Integer can be converted to String (a typical round‑trip conversion)
        Set<String> integerTargets = conversions.get(integerClassName);
        assertNotNull("Target set for java.lang.Integer must not be null", integerTargets);
        assertThat("java.lang.Integer should be convertible to java.lang.String",
                integerTargets, Matchers.hasItem(String.class.getName()));
    }
}
