package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.TimeZoneConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.TimeZone;

/**
 * Fixed test class for {@link TimeZoneConversions#toString(Object, Converter)}.
 *
 * The original test attempted to pass a {@code String} to the method, which
 * results in a {@code ClassCastException} because the implementation expects a
 * {@code java.util.TimeZone} instance.  This version reflects the actual
 * contract of the method:
 * <ul>
 *   <li>When given a {@code TimeZone}, it returns the zone ID.</li>
 *   <li>When given {@code null}, it returns {@code null}.</li>
 *   <li>When given an object of an unexpected type, it throws {@code ClassCastException}.</li>
 * </ul>
 */
public class TimeZoneConversions_toString_1_STest {

    @Test
    public void testToStringWithTimeZone() {
        // Create a mock Converter – the implementation of toString does not use it,
        // but the method signature requires it.
        Converter mockConverter = Mockito.mock(Converter.class);

        // Convert a java.util.TimeZone instance to its ID string.
        TimeZone utc = TimeZone.getTimeZone("UTC");
        String utcString = TimeZoneConversions.toString(utc, mockConverter);
        assertEquals("UTC", utcString);
    }

    @Test
    public void testToStringWithNull() {
        Converter mockConverter = Mockito.mock(Converter.class);
        assertNull(TimeZoneConversions.toString(null, mockConverter));
    }

    @Test
    public void testToStringWithInvalidTypeThrowsClassCastException() {
        Converter mockConverter = Mockito.mock(Converter.class);
        String zoneId = "America/New_York";

        try {
            TimeZoneConversions.toString(zoneId, mockConverter);
            fail("Expected ClassCastException when passing a non‑TimeZone object");
        } catch (ClassCastException expected) {
            // Expected exception – test passes.
        }
    }
}
