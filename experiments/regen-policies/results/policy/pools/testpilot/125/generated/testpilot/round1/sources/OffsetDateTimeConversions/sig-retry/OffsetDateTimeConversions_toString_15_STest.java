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
    public void testToStringWithValidOffsetDateTime() {
        // Arrange – a concrete OffsetDateTime instance
        OffsetDateTime odt = OffsetDateTime.of(
                2023, 5, 10,               // year, month, day
                15, 30, 45, 123_456_789,   // hour, minute, second, nano
                ZoneOffset.ofHoursMinutes(2, 30)); // +02:30 offset

        // Act – convert the OffsetDateTime to a String using the static method.
        // The Converter argument is not used by the implementation, so we can pass null.
        String result = OffsetDateTimeConversions.toString(odt, null);

        // Assert – the result must be the standard ISO‑8601 representation.
        assertEquals("The string representation should match OffsetDateTime.toString()", odt.toString(), result);
    }

    @Test(expected = NullPointerException.class)
    public void testToStringWithNullSourceThrowsNPE() {
        // The implementation does not guard against a null source, so a NullPointerException is expected.
        OffsetDateTimeConversions.toString(null, null);
    }
}
