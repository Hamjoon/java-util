package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;

import java.math.BigDecimal;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class Converter_getSupportedConversions_9_SUTest {

    @Test
    public void testGetSupportedConversions() {
        // Obtain the map of supported conversions (Class based)
        Map<Class<?>, Set<Class<?>>> conversions = Converter.getSupportedConversions();

        // Basic sanity checks
        assertNotNull("The returned map must not be null", conversions);
        assertFalse("The map of supported conversions should not be empty", conversions.isEmpty());

        // Verify that a well‑known source type is present (String)
        assertTrue("Conversions for java.lang.String should be present", conversions.containsKey(String.class));

        Set<Class<?>> stringTargets = conversions.get(String.class);
        assertNotNull("Target set for java.lang.String must not be null", stringTargets);
        assertTrue("Target set for java.lang.String should contain java.lang.Integer",
                stringTargets.contains(Integer.class));
        assertTrue("Target set for java.lang.String should contain java.lang.Long",
                stringTargets.contains(Long.class));
        assertTrue("Target set for java.lang.String should contain java.lang.Boolean",
                stringTargets.contains(Boolean.class));
        assertTrue("Target set for java.lang.String should contain java.math.BigDecimal",
                stringTargets.contains(BigDecimal.class));

        // Verify that a type that is not expected to be convertible is absent
        assertFalse("Conversions for java.lang.Object should not be present", conversions.containsKey(Object.class));

        // Verify immutability of the returned map – attempts to modify should throw
        try {
            conversions.put(com.example.Fake.class, Set.of(String.class));
            fail("The returned map should be unmodifiable and throw UnsupportedOperationException on put");
        } catch (UnsupportedOperationException ignored) {
            // expected
        }

        // Verify immutability of the inner sets as well
        try {
            stringTargets.add(com.example.Fake.class);
            fail("The target set should be unmodifiable and throw UnsupportedOperationException on add");
        } catch (UnsupportedOperationException ignored) {
            // expected
        }
    }
}
