package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import com.cedarsoftware.util.convert.Convert;
import org.junit.Test;

import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class Converter_allSupportedConversions_3_STest {

    @Test
    public void testAllSupportedConversions() {
        // Obtain the map of all supported conversions
        Map<Class<?>, Set<Class<?>>> conversions = Converter.allSupportedConversions();

        // Basic sanity checks
        assertThat("The conversions map must not be null", conversions, notNullValue());
        assertFalse("The conversions map must contain at least one entry", conversions.isEmpty());

        // Verify that a well‑known source type is present (String) and that it can be converted
        // to a few typical target types.
        Set<Class<?>> stringTargets = conversions.get(String.class);
        assertThat("String.class should be a key in the map", stringTargets, notNullValue());
        assertThat("String should be convertible to Integer", stringTargets, hasItem(Integer.class));
        assertThat("String should be convertible to Long",    stringTargets, hasItem(Long.class));
        assertThat("String should be convertible to Double", stringTargets, hasItem(Double.class));
        assertThat("String should be convertible to Boolean",stringTargets, hasItem(Boolean.class));

        // Verify that a numeric source type (Integer) is present and can be converted to String
        Set<Class<?>> integerTargets = conversions.get(Integer.class);
        assertThat("Integer.class should be a key in the map", integerTargets, notNullValue());
        assertThat("Integer should be convertible to String", integerTargets, hasItem(String.class));

        // Cross‑check every reported conversion with the public Convert API.
        // The Convert class provides a static isSupported(source, target) method that should
        // agree with the data returned by allSupportedConversions().
        for (Map.Entry<Class<?>, Set<Class<?>>> entry : conversions.entrySet()) {
            Class<?> source = entry.getKey();
            for (Class<?> target : entry.getValue()) {
                assertTrue(
                    String.format("Convert.isSupported(%s, %s) should be true", source.getSimpleName(), target.getSimpleName()),
                    Convert.isSupported(source, target)
                );
            }
        }

        // The returned map must be immutable – attempts to modify it should throw
        // UnsupportedOperationException.
        try {
            conversions.put(Object.class, Set.of(String.class));
            fail("Modifying the map returned by allSupportedConversions() should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) {
            // expected
        }

        // Likewise, the target sets must be immutable.
        try {
            stringTargets.add(Object.class);
            fail("Modifying a target set should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) {
            // expected
        }
    }
}
