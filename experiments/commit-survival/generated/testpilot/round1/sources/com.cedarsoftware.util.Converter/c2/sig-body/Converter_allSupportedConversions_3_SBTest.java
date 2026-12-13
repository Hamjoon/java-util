package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import java.util.Map;
import java.util.Set;
import static org.junit.Assert.*;

public class Converter_allSupportedConversions_3_SBTest {

    @Test
    public void testAllSupportedConversions() {
        // Obtain the map of all supported conversions
        Map<Class<?>, Set<Class<?>>> conversions = Converter.allSupportedConversions();

        // Basic sanity checks
        assertNotNull("The conversions map must not be null", conversions);
        assertFalse("The conversions map must contain entries", conversions.isEmpty());

        // Verify that String can be converted to a few common target types
        Set<Class<?>> stringTargets = conversions.get(String.class);
        assertNotNull("String should have a set of target conversion classes", stringTargets);
        assertTrue("String should be convertible to Integer", stringTargets.contains(Integer.class));
        assertTrue("String should be convertible to Boolean", stringTargets.contains(Boolean.class));
        assertTrue("String should be convertible to Double", stringTargets.contains(Double.class));

        // Verify that Integer can be converted to a few common target types
        Set<Class<?>> integerTargets = conversions.get(Integer.class);
        assertNotNull("Integer should have a set of target conversion classes", integerTargets);
        assertTrue("Integer should be convertible to String", integerTargets.contains(String.class));
        assertTrue("Integer should be convertible to Long", integerTargets.contains(Long.class));
        assertTrue("Integer should be convertible to Double", integerTargets.contains(Double.class));

        // Verify that a known conversion pair exists: Boolean -> String
        Set<Class<?>> booleanTargets = conversions.get(Boolean.class);
        assertNotNull("Boolean should have a set of target conversion classes", booleanTargets);
        assertTrue("Boolean should be convertible to String", booleanTargets.contains(String.class));

        // Verify that a conversion that should not exist is indeed absent
        Set<Class<?>> dateTargets = conversions.get(java.util.Date.class);
        if (dateTargets != null) {
            assertFalse("Date should not be directly convertible to Integer by default",
                    dateTargets.contains(Integer.class));
        }
    }
}
