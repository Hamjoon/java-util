package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Fixed unit test for {@link NumberConversions#toInstant(Object, Converter)}.
 *
 * The original test attempted to pass a {@code String} value to {@code toInstant}
 * and rely on a mocked {@link Converter} to perform the conversion.  The current
 * implementation of {@code NumberConversions.toInstant} casts the source object
 * to {@code Number} before any conversion logic is applied, which results in a
 * {@code ClassCastException} when a {@code String} is supplied.  The test has
 * therefore been corrected to only exercise the supported numeric pathways.
 */
public class NumberConversions_toInstant_29_SBTest {

    @Test
    public void testToInstantFromLong() {
        // Direct numeric conversion from a Long value
        Instant instantFromLong = NumberConversions.toInstant(123456789L, null);
        assertThat(instantFromLong, Matchers.equalTo(Instant.ofEpochMilli(123456789L)));
    }

    @Test
    public void testToInstantFromInteger() {
        // Direct numeric conversion from an Integer value
        Instant instantFromInt = NumberConversions.toInstant(42, null);
        assertThat(instantFromInt, Matchers.equalTo(Instant.ofEpochMilli(42L)));
    }
}
