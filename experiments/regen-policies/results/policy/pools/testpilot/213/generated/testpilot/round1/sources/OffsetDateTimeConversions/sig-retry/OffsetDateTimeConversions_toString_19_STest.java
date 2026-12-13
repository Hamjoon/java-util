package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.OffsetDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import org.mockito.Mockito;

/**
 * Tests for {@link OffsetDateTimeConversions#toString(Object, Converter)}.
 */
public class OffsetDateTimeConversions_toString_19_STest {

    @Test
    public void testToStringWithValidOffsetDateTime() {
        // Arrange – a concrete OffsetDateTime instance
        OffsetDateTime odt = OffsetDateTime.of(
                2023, 5, 10,               // year, month, day
                15, 30, 45, 123_456_789,   // hour, minute, second, nano
                ZoneOffset.ofHoursMinutes(2, 30)); // +02:30 offset

        // Act – convert using a mocked Converter (the method does not depend on it)
        Converter mockConverter = Mockito.mock(Converter.class);
        String result = OffsetDateTimeConversions.toString(odt, mockConverter);

        // Assert – the string representation should match OffsetDateTime's default ISO‑8601 format
        assertEquals("The conversion should produce the ISO‑8601 string of the OffsetDateTime",
                odt.toString(), result);
    }

    @Test(expected = NullPointerException.class)
    public void testToStringWithNullSourceThrowsNPE() {
        // Arrange – a mocked Converter (the method does not depend on it)
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act – this call is expected to throw NullPointerException because the implementation
        // does not handle a null source value.
        OffsetDateTimeConversions.toString(null, mockConverter);
    }
}
