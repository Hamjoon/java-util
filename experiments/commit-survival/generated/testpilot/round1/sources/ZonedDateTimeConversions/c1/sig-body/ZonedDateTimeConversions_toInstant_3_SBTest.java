package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ZonedDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.ZonedDateTime;
import java.time.ZoneId;
import java.time.Instant;
import org.mockito.Mockito;

public class ZonedDateTimeConversions_toInstant_3_SBTest {

    @Test
    public void testToInstant() {
        // Arrange: a known ZonedDateTime in UTC
        ZonedDateTime zdt = ZonedDateTime.of(
                2023, 5, 10,               // year, month, day
                12, 30, 45, 123_456_789,   // hour, minute, second, nano
                ZoneId.of("UTC"));
        Instant expected = zdt.toInstant();

        // Mock a Converter (not used by the method but required by signature)
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: invoke the method under test
        Instant actual = ZonedDateTimeConversions.toInstant(zdt, mockConverter);

        // Assert: the returned Instant matches the expected value
        assertEquals("Instant should match the ZonedDateTime's instant", expected, actual);

        // Additional negative test: passing a non‑ZonedDateTime should throw ClassCastException
        Object notZoned = new Object();
        try {
            ZonedDateTimeConversions.toInstant(notZoned, mockConverter);
            fail("Expected ClassCastException when passing a non‑ZonedDateTime object");
        } catch (ClassCastException e) {
            // Expected path – optionally verify the message contains the class name
            assertTrue(e.getMessage().contains("java.time.ZonedDateTime"));
        }
    }
}
