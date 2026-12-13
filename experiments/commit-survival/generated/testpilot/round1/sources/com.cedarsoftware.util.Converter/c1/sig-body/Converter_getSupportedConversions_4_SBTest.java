package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;

import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class Converter_getSupportedConversions_4_SBTest {

    @Test
    public void testGetSupportedConversions() {
        // Obtain the map of supported conversions
        Map<String, Set<String>> conversions = Converter.getSupportedConversions();

        // Basic sanity checks
        assertNotNull("The conversions map must not be null", conversions);
        assertFalse("The conversions map must contain at least one entry", conversions.isEmpty());

        // The library always supports converting from String to a number of target types.
        // Verify that the source type "java.lang.String" is present.
        String source = String.class.getName();
        assertTrue("The map should contain a key for java.lang.String", conversions.containsKey(source));

        // Verify that a few well‑known target types are listed for String conversions.
        Set<String> stringTargets = conversions.get(source);
        assertNotNull("Target set for java.lang.String must not be null", stringTargets);
        assertTrue("String → Integer conversion should be supported",
                stringTargets.contains(Integer.class.getName()));
        assertTrue("String → Long conversion should be supported",
                stringTargets.contains(Long.class.getName()));
        assertTrue("String → Double conversion should be supported",
                stringTargets.contains(Double.class.getName()));
        assertTrue("String → Boolean conversion should be supported",
                stringTargets.contains(Boolean.class.getName()));

        // Verify that a source type that is not expected to have conversions is absent.
        String unknownSource = "com.example.DoesNotExist";
        assertFalse("The map should not contain an entry for an unknown source type",
                conversions.containsKey(unknownSource));

        // Ensure the returned map is unmodifiable – attempts to modify should throw
        // an UnsupportedOperationException. This guards against accidental mutation.
        try {
            conversions.put("java.lang.Object", null);
            fail("The conversions map should be unmodifiable");
        } catch (UnsupportedOperationException ignored) {
            // expected
        }
    }
}
