package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;

import java.util.Collections;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class Converter_getSupportedConversions_4_SDTest {

    @Test
    public void testGetSupportedConversions() throws Exception {
        // Obtain the supported conversions map
        Map<String, Set<String>> conversions = Converter.getSupportedConversions();

        // Basic sanity checks
        assertNotNull("The conversions map must not be null", conversions);
        assertFalse("The conversions map must contain at least one entry", conversions.isEmpty());

        // Verify that each key and each target class name can be loaded as a Class
        for (Map.Entry<String, Set<String>> entry : conversions.entrySet()) {
            String sourceClassName = entry.getKey();
            assertNotNull("Source class name must not be null", sourceClassName);
            // The source class name should be a loadable class
            Class<?> sourceClass = Class.forName(sourceClassName);
            assertNotNull("Source class must be loadable: " + sourceClassName, sourceClass);

            Set<String> targetClassNames = entry.getValue();
            assertNotNull("Target set for source " + sourceClassName + " must not be null", targetClassNames);
            assertFalse("Target set for source " + sourceClassName + " must not be empty", targetClassNames.isEmpty());

            for (String targetClassName : targetClassNames) {
                assertNotNull("Target class name must not be null", targetClassName);
                // Each target class name should be a loadable class
                Class<?> targetClass = Class.forName(targetClassName);
                assertNotNull("Target class must be loadable: " + targetClassName, targetClass);
            }
        }

        // The returned map should be immutable – attempts to modify must throw UnsupportedOperationException
        try {
            conversions.put("java.lang.String", Collections.emptySet());
            fail("The conversions map should be immutable (put should throw)");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // The target sets inside the map should also be immutable
        String anySource = conversions.keySet().iterator().next();
        Set<String> anyTargetSet = conversions.get(anySource);
        try {
            anyTargetSet.add("java.lang.String");
            fail("The target set should be immutable (add should throw)");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
    }
}
