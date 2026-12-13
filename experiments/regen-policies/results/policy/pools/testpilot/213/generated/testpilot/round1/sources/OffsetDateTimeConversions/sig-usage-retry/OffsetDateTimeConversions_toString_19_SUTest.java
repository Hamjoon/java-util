package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.OffsetDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;

/**
 * Tests for {@link OffsetDateTimeConversions#toString(Object, Converter)}.
 */
public class OffsetDateTimeConversions_toString_19_SUTest {

    @Test
    public void testToString() {
        // Arrange – a concrete OffsetDateTime instance
        OffsetDateTime odt = OffsetDateTime.of(
                2023, 5, 10,               // year, month, day
                15, 30, 45, 123_456_789,   // hour, minute, second, nano
                ZoneOffset.ofHoursMinutes(2, 30)); // +02:30 offset

        // A mock Converter – we expect it NOT to be used for a proper OffsetDateTime
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act – convert the OffsetDateTime to a String
        String result = OffsetDateTimeConversions.toString(odt, mockConverter);

        // Assert – the result must be the standard ISO‑8601 representation
        assertEquals("OffsetDateTime should be rendered using its own toString()", odt.toString(), result);
        // Verify that the Converter was never consulted
        Mockito.verifyNoInteractions(mockConverter);
    }

    @Test
    public void testToStringWithNullSourceThrowsNPE() {
        // Arrange – a mock Converter (won't be used)
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act & Assert – passing a null source currently throws NPE
        assertThrows("Converting a null value should throw NullPointerException",
                NullPointerException.class,
                () -> OffsetDateTimeConversions.toString(null, mockConverter));

        // No interactions with the mock should have occurred
        Mockito.verifyNoInteractions(mockConverter);
    }
}
