package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;

import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class Converter_getSupportedConversions_4_SBTest {

    /**
     * Helper that checks whether a target collection contains the expected conversion target.
     * The collection may hold either {@link Class} objects or fully‑qualified class name {@link String}s.
     */
    private static boolean containsTarget(Set<?> set, Class<?> target) {
        if (set == null) {
            return false;
        }
        // direct Class instance
        if (set.contains(target)) {
            return true;
        }
        // fully‑qualified name as String
        return set.contains(target.getName());
    }

    @Test
    public void testGetSupportedConversions() {
        // Obtain the map of supported conversions – the concrete type used by the library
        // may be Map<String,Set<String>> or Map<Class<?>,Set<Class<?>>>.
        Map<?, ?> conversions = Converter.getSupportedConversions();

        // Basic sanity checks
        assertNotNull("The conversions map must not be null", conversions);
        assertFalse("The conversions map must contain at least one entry", conversions.isEmpty());

        // Determine how the library stores the source type key for java.lang.String
        Object stringKey;
        if (conversions.containsKey(String.class.getName())) {
            stringKey = String.class.getName();               // key is a String
        } else if (conversions.containsKey(String.class)) {
            stringKey = String.class;                         // key is a Class
        } else {
            fail("The map should contain a key for java.lang.String (as String or Class)");
            return; // unreachable, but keeps the compiler happy
        }

        // Retrieve the target set for the discovered key
        @SuppressWarnings("unchecked")
        Set<?> stringTargets = (Set<?>) conversions.get(stringKey);
        assertNotNull("Target set for java.lang.String must not be null", stringTargets);
        assertFalse("Target set for java.lang.String must not be empty", stringTargets.isEmpty());

        // Verify a few well‑known target types are listed for String conversions.
        assertTrue("String → Integer conversion should be supported",
                containsTarget(stringTargets, Integer.class));
        assertTrue("String → Long conversion should be supported",
                containsTarget(stringTargets, Long.class));
        assertTrue("String → Double conversion should be supported",
                containsTarget(stringTargets, Double.class));
        assertTrue("String → Boolean conversion should be supported",
                containsTarget(stringTargets, Boolean.class));

        // Verify that a source type that is not expected to have conversions is absent.
        String unknownSource = "com.example.DoesNotExist";
        assertFalse("The map should not contain an entry for an unknown source type (String key)",
                conversions.containsKey(unknownSource));
        assertFalse("The map should not contain an entry for an unknown source type (Class key)",
                conversions.containsKey(unknownSource.getClass()));

        // Ensure the returned map is unmodifiable – attempts to modify should throw
        // an UnsupportedOperationException. This guards against accidental mutation.
        try {
            if (stringKey instanceof String) {
                // map expects String keys
                @SuppressWarnings("unchecked")
                Map<String, Set<String>> modifiable = (Map<String, Set<String>>) conversions;
                modifiable.put("java.lang.Object", null);
            } else {
                // map expects Class keys
                @SuppressWarnings("unchecked")
                Map<Class<?>, Set<Class<?>>> modifiable = (Map<Class<?>, Set<Class<?>>>) conversions;
                modifiable.put(Object.class, null);
            }
            fail("The conversions map should be unmodifiable");
        } catch (UnsupportedOperationException ignored) {
            // expected – the map is immutable
        }
    }
}
