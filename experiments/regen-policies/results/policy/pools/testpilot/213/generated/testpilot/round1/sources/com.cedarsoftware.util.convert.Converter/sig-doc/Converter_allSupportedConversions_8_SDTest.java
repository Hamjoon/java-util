package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import java.util.Map;
import java.util.Set;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_allSupportedConversions_8_SDTest {

    @Test
    public void testAllSupportedConversions() {
        // Obtain the map of all supported conversions
        Map<Class<?>, Set<Class<?>>> conversions = Converter.allSupportedConversions();

        // The map itself must never be null
        assertNotNull("The conversions map should not be null", conversions);

        // It should contain at least one entry (the library registers many defaults)
        assertTrue("The conversions map should contain entries", conversions.size() > 0);

        // Verify that a well‑known source type (Integer) is present
        assertTrue("Integer should be a source type", conversions.containsKey(Integer.class));

        // Verify that Integer can be converted to a few expected target types
        Set<Class<?>> intTargets = conversions.get(Integer.class);
        assertNotNull("Target set for Integer should not be null", intTargets);
        assertTrue("Integer should be convertible to String", intTargets.contains(String.class));
        assertTrue("Integer should be convertible to Long", intTargets.contains(Long.class));
        assertTrue("Integer should be convertible to Double", intTargets.contains(Double.class));

        // Verify that a well‑known source type (String) is present
        assertTrue("String should be a source type", conversions.containsKey(String.class));

        // Verify that String can be converted to a few expected target types
        Set<Class<?>> stringTargets = conversions.get(String.class);
        assertNotNull("Target set for String should not be null", stringTargets);
        assertTrue("String should be convertible to Integer", stringTargets.contains(Integer.class));
        assertTrue("String should be convertible to Boolean", stringTargets.contains(Boolean.class));
        assertTrue("String should be convertible to java.util.Date", stringTargets.contains(java.util.Date.class));
    }
}
