package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.ZoneOffset;
import org.mockito.Mockito;

public class StringConversions_toZoneOffset_35_STest {

    @Test
    public void testToZoneOffset() {
        // Arrange – a mock Converter (not used by the implementation but required by the signature)
        Converter converter = Mockito.mock(Converter.class);

        // Act & Assert – valid string representations
        ZoneOffset offsetFromString = StringConversions.toZoneOffset("+02:00", converter);
        assertEquals(ZoneOffset.ofHours(2), offsetFromString);

        ZoneOffset utcOffset = StringConversions.toZoneOffset("Z", converter);
        assertEquals(ZoneOffset.UTC, utcOffset);

        // Act & Assert – already a ZoneOffset instance should be returned unchanged
        ZoneOffset original = ZoneOffset.ofHoursMinutes(-5, -30);
        ZoneOffset offsetFromZoneOffset = StringConversions.toZoneOffset(original, converter);
        assertSame("When the source object is already a ZoneOffset it should be returned as‑is",
                original, offsetFromZoneOffset);

        // Act & Assert – null input should yield null output
        assertNull("Null input must produce null output", StringConversions.toZoneOffset(null, converter));

        // Act & Assert – invalid string should throw IllegalArgumentException
        try {
            StringConversions.toZoneOffset("invalid‑offset", converter);
            fail("Expected IllegalArgumentException for an unparsable offset string");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }
    }
}
