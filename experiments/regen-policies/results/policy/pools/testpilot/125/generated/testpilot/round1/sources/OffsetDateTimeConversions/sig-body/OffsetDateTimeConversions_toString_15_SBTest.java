package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.OffsetDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class OffsetDateTimeConversions_toString_15_SBTest {

    @Test
    public void testToString() {
        // Arrange: a known OffsetDateTime instance
        OffsetDateTime odt = OffsetDateTime.of(
                2023, 5, 10,               // year, month, day
                15, 30, 45, 123_456_789,   // hour, minute, second, nano
                ZoneOffset.ofHoursMinutes(2, 30)); // +02:30 offset

        String expected = odt.format(DateTimeFormatter.ISO_OFFSET_DATE_TIME);

        // Act & Assert: converter argument is ignored (null)
        String resultNull = OffsetDateTimeConversions.toString(odt, null);
        assertEquals("String conversion with null converter should match ISO format", expected, resultNull);

        // Act & Assert: converter argument is ignored (mock)
        Converter mockConverter = Mockito.mock(Converter.class);
        String resultMock = OffsetDateTimeConversions.toString(odt, mockConverter);
        assertEquals("String conversion with mock converter should match ISO format", expected, resultMock);
        // Verify that the mock converter was never used
        Mockito.verifyNoInteractions(mockConverter);

        // Act & Assert: passing an incompatible type should throw ClassCastException
        try {
            OffsetDateTimeConversions.toString("not an OffsetDateTime", null);
            fail("Expected ClassCastException when passing a non‑OffsetDateTime object");
        } catch (ClassCastException e) {
            // expected exception
        }
    }
}
