package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import java.util.Map;
import java.util.Set;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class Converter_getSupportedConversions_6_SUTest {

    @Test
    public void testGetSupportedConversions() {
        // Obtain the map of supported conversions (class name -> set of target class names)
        Map<String, Set<String>> conversions = Converter.getSupportedConversions();

        // Basic sanity checks
        assertNotNull("The conversions map should not be null", conversions);
        assertFalse("The conversions map should not be empty", conversions.isEmpty());

        // According to the usage comments, String → Integer and String → Long are supported.
        // Verify that the map contains these entries.
        Set<String> stringTargets = conversions.get(String.class.getName());
        assertNotNull("Conversions for java.lang.String should be present", stringTargets);
        assertThat("java.lang.Integer should be a supported target for java.lang.String",
                stringTargets, Matchers.hasItem(Integer.class.getName()));
        assertThat("java.lang.Long should be a supported target for java.lang.String",
                stringTargets, Matchers.hasItem(Long.class.getName()));
    }
}
