package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Collections;
import java.util.Map;
import java.util.Set;

/**
 * Tests for {@link Converter#allSupportedConversions()}.
 */
public class Converter_allSupportedConversions_5_SBTest {

    @Test
    public void testAllSupportedConversions() {
        // Obtain the conversion map
        Map<Class<?>, Set<Class<?>>> conversions = Converter.allSupportedConversions();

        // Basic sanity checks
        assertNotNull("Conversion map must not be null", conversions);
        assertFalse("Conversion map must contain entries", conversions.isEmpty());

        // Verify that a known source type (Integer) has expected target types
        Set<Class<?>> intTargets = conversions.get(Integer.class);
        assertNotNull("Integer source type should be present", intTargets);
        assertThat("Integer should be convertible to String", intTargets, Matchers.hasItem(String.class));
        assertThat("Integer should be convertible to Long", intTargets, Matchers.hasItem(Long.class));

        // Verify that a known source type (String) can be converted to a primitive wrapper (Integer)
        Set<Class<?>> stringTargets = conversions.get(String.class);
        assertNotNull("String source type should be present", stringTargets);
        assertThat("String should be convertible to Integer", stringTargets, Matchers.hasItem(Integer.class));

        // Ensure the returned map is unmodifiable
        try {
            conversions.put(Double.class, Collections.emptySet());
            fail("Conversion map should be unmodifiable and throw UnsupportedOperationException on put");
        } catch (UnsupportedOperationException expected) {
            // expected path
        }

        // Ensure the target set for a key is also unmodifiable
        try {
            intTargets.add(Float.class);
            fail("Target set should be unmodifiable and throw UnsupportedOperationException on add");
        } catch (UnsupportedOperationException expected) {
            // expected path
        }
    }
}
