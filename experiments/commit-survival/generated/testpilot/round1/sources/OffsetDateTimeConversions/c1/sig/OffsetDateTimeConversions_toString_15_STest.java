package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.OffsetDateTimeConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;

/**
 * Tests for {@link OffsetDateTimeConversions#toString(Object, Converter)}.
 */
public class OffsetDateTimeConversions_toString_15_STest {

    @Test
    public void testToString() {
        // Arrange – a known OffsetDateTime instance
        OffsetDateTime odt = OffsetDateTime.of(
                2022, 5, 15,               // year, month, day
                10, 20, 30, 0,             // hour, minute, second, nano
                ZoneOffset.ofHours(-4));   // offset -04:00

        // Act – convert the OffsetDateTime to a String
        String result = OffsetDateTimeConversions.toString(odt, null);

        // Assert – the conversion should produce the ISO‑8601 representation
        assertEquals("The string representation should match OffsetDateTime.toString()", odt.toString(), result);

        // Additional check – a null source should yield null (no NPE)
        assertNull("Converting a null value should return null", OffsetDateTimeConversions.toString(null, null));
    }
}
