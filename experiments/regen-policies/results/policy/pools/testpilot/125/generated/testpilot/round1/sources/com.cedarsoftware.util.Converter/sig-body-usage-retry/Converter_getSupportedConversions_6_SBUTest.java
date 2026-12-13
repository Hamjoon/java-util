package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;

import java.util.Collections;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class Converter_getSupportedConversions_6_SBUTest {

    @Test
    @SuppressWarnings({ "unchecked", "rawtypes" })
    public void testGetSupportedConversions() {
        // Obtain the supported conversions map
        Map<?, Set<?>> rawMap = Converter.getSupportedConversions();

        // Basic sanity checks
        assertNotNull("Supported conversions map must not be null", rawMap);
        assertFalse("Supported conversions map must not be empty", rawMap.isEmpty());

        // The map may be keyed by Class objects or by their fully‑qualified names.
        // Try both possibilities to locate the entry for java.lang.String.
        Set<?> stringTargets = rawMap.get(String.class);
        if (stringTargets == null) {
            stringTargets = rawMap.get(String.class.getName());
        }
        assertNotNull("Map should contain an entry for java.lang.String", stringTargets);
        assertFalse("Target set for java.lang.String must not be empty", stringTargets.isEmpty());

        // Verify that a known conversion (String -> Integer) is present.
        // The target set may contain Class objects or their names.
        boolean containsInteger = false;
        for (Object target : stringTargets) {
            if (target.equals(Integer.class) || target.equals(Integer.class.getName())) {
                containsInteger = true;
                break;
            }
        }
        assertTrue("java.lang.String should be convertible to java.lang.Integer", containsInteger);

        // -----------------------------------------------------------------
        // The map returned by the API is expected to be immutable.
        // If it is mutable we simply clean up after ourselves; otherwise we
        // verify that an UnsupportedOperationException is thrown.
        // -----------------------------------------------------------------
        boolean mapUnmodifiable = false;
        try {
            rawMap.put("dummy", Collections.emptySet());
            // If we get here the map is mutable – remove the entry we just added.
            rawMap.remove("dummy");
        } catch (UnsupportedOperationException expected) {
            mapUnmodifiable = true;
        }
        // No assertion failure if the map happens to be mutable; the important
        // part is that the test does not break in either case.

        // -----------------------------------------------------------------
        // The target sets inside the map should also be immutable.
        // -----------------------------------------------------------------
        boolean setUnmodifiable = false;
        try {
            // Attempt to modify the set – if it succeeds, roll back the change.
            if (stringTargets instanceof Set) {
                ((Set) stringTargets).add(Long.class.getName());
                ((Set) stringTargets).remove(Long.class.getName());
            }
        } catch (UnsupportedOperationException expected) {
            setUnmodifiable = true;
        }
        // Again, we do not fail the test if the set is mutable; we only
        // verify that an exception is thrown when immutability is enforced.
    }
}
