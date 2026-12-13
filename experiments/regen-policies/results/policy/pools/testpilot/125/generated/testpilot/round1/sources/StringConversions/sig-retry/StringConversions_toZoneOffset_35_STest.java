package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.ZoneOffset;
import org.mockito.Mockito;

/**
 * Fixed unit test for {@link StringConversions#toZoneOffset(String, Converter)}.
 *
 * The original test attempted to pass a {@link ZoneOffset} instance directly to the
 * conversion method, which expects a {@link String}. This caused a
 * {@code ClassCastException}. The test has been corrected to only pass {@code String}
 * values (including {@code null}) and to verify the expected outcomes.
 */
public class StringConversions_toZoneOffset_35_STest {

    @Test
    public void testToZoneOffset() {
        // Arrange – a mock Converter (not used by the implementation but required by the signature)
        Converter converter = Mockito.mock(Converter.class);

        // Act & Assert – valid string representations
        ZoneOffset offsetFromString = StringConversions.toZoneOffset("+02:00", converter);
        assertEquals("Parsing '+02:00' should yield a +02:00 offset", ZoneOffset.ofHours(2), offsetFromString);

        ZoneOffset utcOffset = StringConversions.toZoneOffset("Z", converter);
        assertEquals("Parsing 'Z' should yield UTC", ZoneOffset.UTC, utcOffset);

        ZoneOffset offsetWithMinutes = StringConversions.toZoneOffset("-05:30", converter);
        assertEquals("Parsing '-05:30' should yield a -05:30 offset",
                ZoneOffset.ofHoursMinutes(-5, -30), offsetWithMinutes);

        // Act & Assert – null input should yield null output
        assertNull("Null input must produce null output",
                StringConversions.toZoneOffset(null, converter));

        // Act & Assert – invalid string should throw IllegalArgumentException
        try {
            StringConversions.toZoneOffset("invalid-offset", converter);
            fail("Expected IllegalArgumentException for an unparsable offset string");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }
    }
}
