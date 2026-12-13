package com.cedarsoftware.util;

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
        // of the entries.  We use a small helper to obtain a default instance for the source type.
        for (Map.Entry<Class<?>, Set<Class<?>>> entry : all.entrySet()) {
            Class<?> sourceClass = entry.getKey();
            Object sampleValue = sampleValue(sourceClass);

            // If we cannot obtain a sample value, skip this source – the conversion test would be meaningless.
            if (sampleValue == null && sourceClass.isPrimitive()) {
                // Primitive types cannot be represented by null; skip them.
                continue;
            }

            for (Class<?> targetClass : entry.getValue()) {
                try {
                    // We only care that the conversion does not throw; the actual result is not needed.
                    Convert.convert(targetClass, sampleValue);
                    // For primitive targets we expect a non‑null result (the conversion should have produced a value).
                    if (targetClass.isPrimitive()) {
                        Object result = Convert.convert(targetClass, sampleValue);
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

    /**
     * Very small helper that returns a reasonable sample value for a given source class.
     * If the class is not recognised, {@code null} is returned and the test will simply skip it.
     */
    private static Object sampleValue(Class<?> cls) {
        // Primitive types – use their wrapper equivalents
        if (cls == int.class) return 42;
        if (cls == long.class) return 42L;
        if (cls == double.class) return 3.14;
        if (cls == float.class) return 2.71f;
        if (cls == boolean.class) return true;
        if (cls == byte.class) return (byte) 1;
        if (cls == short.class) return (short) 2;
        if (cls == char.class) return 'c';

        // Common reference types
        if (cls == Integer.class) return 42;
        if (cls == Long.class) return 42L;
        if (cls == Double.class) return 3.14;
        if (cls == Float.class) return 2.71f;
        if (cls == Boolean.class) return true;
        if (cls == Byte.class) return (byte) 1;
        if (cls == Short.class) return (short) 2;
        if (cls == Character.class) return 'c';
        if (cls == String.class) return "123";
        if (cls == java.math.BigDecimal.class) return java.math.BigDecimal.valueOf(123);
        if (cls == java.math.BigInteger.class) return java.math.BigInteger.valueOf(123);
        if (cls == java.util.Date.class) return new java.util.Date();
        if (cls == java.sql.Timestamp.class) return new java.sql.Timestamp(System.currentTimeMillis());

        // Enum – use the first constant if any
        if (cls.isEnum()) {
            Object[] constants = cls.getEnumConstants();
            if (constants != null && constants.length > 0) {
                return constants[0];
            }
        }

        // Arrays – return an empty array of the appropriate component type
        if (cls.isArray()) {
            Class<?> comp = cls.getComponentType();
            return java.lang.reflect.Array.newInstance(comp, 0);
        }

        // Fallback – we don't know how to create a sample value
        return null;
    }
}
