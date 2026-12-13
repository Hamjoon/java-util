package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;

import java.util.Collections;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class Converter_getSupportedConversions_4_SBTest {

    @Test
    @SuppressWarnings("unchecked")
    public void testGetSupportedConversions() {
        // Obtain the supported conversions map – the exact generic types used by
        // Converter are not guaranteed (it may use Class keys, String keys,
        // or a mixture), so we treat it as a raw map.
        Map<?, Set<?>> conversions = Converter.getSupportedConversions();

        // Basic sanity checks
        assertNotNull("The conversions map should not be null", conversions);
        assertFalse("The conversions map should contain at least one entry", conversions.isEmpty());

        // Try to locate the entry for String – it may be keyed by the class object
        // or by the fully‑qualified class name.
        Set<?> stringTargets = (Set<?>) conversions.get(String.class);
        if (stringTargets == null) {
            stringTargets = (Set<?>) conversions.get("java.lang.String");
        }
        assertNotNull("There should be a conversion entry for java.lang.String (or String.class)", stringTargets);
        assertFalse("The target set for java.lang.String should not be empty", stringTargets.isEmpty());

        // At least one of the common target types should be present for String.
        // The target set may contain Class objects or their fully‑qualified names.
        boolean hasCommonTarget =
                stringTargets.contains(Boolean.class) ||
                stringTargets.contains(Integer.class) ||
                stringTargets.contains(java.util.Date.class) ||
                stringTargets.contains("java.lang.Boolean") ||
                stringTargets.contains("java.lang.Integer") ||
                stringTargets.contains("java.util.Date");

        assertTrue("java.lang.String should be convertible to a common type (Boolean, Integer, or Date)",
                hasCommonTarget);

        // The returned map should be unmodifiable – attempts to modify must throw
        try {
            conversions.put("com.example.Foo", Collections.emptySet());
            fail("The conversions map should be unmodifiable (put should throw)");
        } catch (UnsupportedOperationException expected) {
            // expected behaviour
        }

        // Likewise, each target set should be unmodifiable
        try {
            stringTargets.add("com.example.Bar");
            fail("The target set should be unmodifiable (add should throw)");
        } catch (UnsupportedOperationException expected) {
            // expected behaviour
        }
    }
}
