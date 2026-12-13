package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.OffsetDateTimeConversions;
import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;

/**
 * Tests for {@link OffsetDateTimeConversions#toString(Object, Converter)}.
 */
public class OffsetDateTimeConversions_toString_15_STest {

    @Test
    public void testToString() {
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

        // Also verify that a null source yields a null result.
        assertNull("Converting a null value should return null", OffsetDateTimeConversions.toString(null, null));
    }
}
