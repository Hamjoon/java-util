package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.OffsetDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;

import static org.junit.Assert.*;

public class OffsetDateTimeConversions_toString_15_STest {

    @Test
    public void testToString() {
        // Arrange – a concrete OffsetDateTime instance and a mock Converter (not used by the method)
        OffsetDateTime odt = OffsetDateTime.of(
                2023, 5, 15,               // year, month, day
                13, 45, 30, 123_456_789,   // hour, minute, second, nanosecond
                ZoneOffset.ofHoursMinutes(2, 30)); // +02:30 offset

        Converter mockConverter = Mockito.mock(Converter.class);

        // Act – convert the OffsetDateTime to a String
        String result = OffsetDateTimeConversions.toString(odt, mockConverter);

        // Assert – the result must match the standard ISO‑8601 representation
        assertEquals("2023-05-15T13:45:30.123456789+02:30", result);

        // The Converter should not have been interacted with (the method formats directly)
        // In newer Mockito versions the method is verifyNoInteractions
        Mockito.verifyNoInteractions(mockConverter);

        // Also verify that a null source yields a null result
        assertNull(OffsetDateTimeConversions.toString(null, mockConverter));
    }
}
