package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.Map;
import java.util.Set;

/**
 * Tests for {@link Converter#allSupportedConversions()}.
 */
public class Converter_allSupportedConversions_8_STest {

    @Test
    public void testAllSupportedConversions() {
        // Obtain the map of all supported conversions
        Map<Class<?>, Set<Class<?>>> conversions = Converter.allSupportedConversions();

        // Basic sanity checks
        assertNotNull("The conversion map must not be null", conversions);
        assertFalse("The conversion map must contain at least one entry", conversions.isEmpty());

        // The map should contain a key for String.class (String is a common source type)
        assertTrue("The conversion map should contain String.class as a source type",
                conversions.containsKey(String.class));

        // Verify that a representative set of target types is present for String conversions
        Set<Class<?>> stringTargets = conversions.get(String.class);
        assertNotNull("Target set for String.class must not be null", stringTargets);
        assertThat("String should be convertible to a variety of primitive wrapper types and common classes",
                stringTargets,
                Matchers.hasItems(
                        Integer.class,
                        Long.class,
                        Short.class,
                        Byte.class,
                        Float.class,
                        Double.class,
                        Boolean.class,
                        Character.class,
                        BigDecimal.class,
                        BigInteger.class,
                        Date.class,
                        LocalDate.class,
                        LocalDateTime.class,
                        Instant.class,
                        String.class // identity conversion is also listed
                ));

        // Verify that a numeric source type (e.g., Integer) can be converted to String
        assertTrue("The conversion map should contain Integer.class as a source type",
                conversions.containsKey(Integer.class));
        Set<Class<?>> integerTargets = conversions.get(Integer.class);
        assertNotNull("Target set for Integer.class must not be null", integerTargets);
        assertThat("Integer should be convertible to String and other numeric types",
                integerTargets,
                Matchers.hasItems(String.class, Long.class, Short.class, Byte.class,
                        Float.class, Double.class, BigDecimal.class, BigInteger.class));

        // Ensure that a type with no known conversions (e.g., Void) is not present
        assertFalse("Void.class should not appear as a source type in the conversion map",
                conversions.containsKey(Void.class));

        // Verify that the map and its inner sets are unmodifiable (attempting to modify should throw)
        try {
            conversions.put(Object.class, null);
            fail("The conversion map should be unmodifiable");
        } catch (UnsupportedOperationException | IllegalArgumentException ignored) {
            // Expected – the map is immutable
        }

        try {
            stringTargets.add(Object.class);
            fail("The target set for a source type should be unmodifiable");
        } catch (UnsupportedOperationException ignored) {
            // Expected – the set is immutable
        }
    }
}
