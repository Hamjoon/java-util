package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import com.cedarsoftware.util.convert.CommonValues;
import com.cedarsoftware.util.convert.Convert;
import org.junit.Test;

import java.util.Collections;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class Converter_allSupportedConversions_5_SDTest {

    @Test
    public void testAllSupportedConversions() {
        // Obtain the map of all supported conversions
        Map<Class<?>, Set<Class<?>>> all = Converter.allSupportedConversions();

        // Basic sanity checks
        assertNotNull("The conversion map must not be null", all);
        assertFalse("The conversion map must contain at least one entry", all.isEmpty());

        // The map returned by the API is expected to be immutable
        try {
            all.put(Object.class, Collections.emptySet());
            fail("The conversion map should be immutable – put() must throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // Each value Set should also be immutable
        for (Set<Class<?>> targets : all.values()) {
            try {
                targets.add(Object.class);
                fail("Each target set should be immutable – add() must throw UnsupportedOperationException");
            } catch (UnsupportedOperationException expected) {
                // expected
            }
        }

        // Spot‑check a well‑known conversion (String → Integer) – this conversion is part of the library
        Set<Class<?>> stringTargets = all.get(String.class);
        assertNotNull("String should be a source class in the map", stringTargets);
        assertTrue("String should be convertible to Integer", stringTargets.contains(Integer.class));

        // Verify that the library can actually perform a conversion for a representative sample
        // of the entries.  We use CommonValues to obtain a default instance for the source type.
        for (Map.Entry<Class<?>, Set<Class<?>>> entry : all.entrySet()) {
            Class<?> sourceClass = entry.getKey();
            Object sampleValue = CommonValues.getDefaultValue(sourceClass);

            // If we cannot obtain a sample value, skip this source – the conversion test would be meaningless.
            if (sampleValue == null && sourceClass.isPrimitive()) {
                // Primitive types cannot be represented by null; skip them.
                continue;
            }

            for (Class<?> targetClass : entry.getValue()) {
                try {
                    Object result = Convert.convert(targetClass, sampleValue);
                    // The conversion should never throw; a null result is acceptable for null input,
                    // but for primitive targets we expect a non‑null result.
                    if (targetClass.isPrimitive()) {
                        assertNotNull("Conversion to primitive " + targetClass.getName()
                                + " should not produce null", result);
                    }
                } catch (Exception e) {
                    fail("Conversion from " + sourceClass.getName() + " to "
                            + targetClass.getName() + " threw an exception: " + e);
                }
            }
        }
    }
}
