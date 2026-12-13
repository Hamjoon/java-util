package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;

import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.hasItem;

public class Converter_getSupportedConversions_6_SUTest {

    @Test
    public void testGetSupportedConversions() {
        // Obtain the map of supported conversions (source class -> set of target classes)
        Map<Class<?>, Set<Class<?>>> conversions = Converter.getSupportedConversions();

        // Basic sanity checks
        assertNotNull("The conversions map should not be null", conversions);
        assertFalse("The conversions map should not be empty", conversions.isEmpty());

        // Verify that String → Integer and String → Long are supported.
        Set<Class<?>> stringTargets = conversions.get(String.class);
        assertNotNull("Conversions for java.lang.String should be present", stringTargets);
        assertThat("java.lang.Integer should be a supported target for java.lang.String",
                stringTargets, hasItem(Integer.class));
        assertThat("java.lang.Long should be a supported target for java.lang.String",
                stringTargets, hasItem(Long.class));
    }
}
