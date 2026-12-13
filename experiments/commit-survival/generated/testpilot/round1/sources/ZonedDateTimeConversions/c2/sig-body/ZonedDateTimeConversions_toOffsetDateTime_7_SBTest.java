package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ZonedDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.ZonedDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;

/**
 * Tests for {@link ZonedDateTimeConversions#toOffsetDateTime(Object, Converter)}.
 */
public class ZonedDateTimeConversions_toOffsetDateTime_7_SBTest {

    @Test
    public void testToOffsetDateTime() {
        // Arrange – a valid ZonedDateTime and a mock Converter (not used by the method)
        ZonedDateTime zdt = ZonedDateTime.of(2023, 5, 10, 15, 30, 45, 0, ZoneId.of("Europe/Paris"));
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act – convert the ZonedDateTime to OffsetDateTime
        OffsetDateTime result = ZonedDateTimeConversions.toOffsetDateTime(zdt, mockConverter);

        // Assert – the result must be equal to the standard conversion
        assertEquals("The converted OffsetDateTime should match ZonedDateTime.toOffsetDateTime()", 
                     zdt.toOffsetDateTime(), result);

        // Additional check – passing an incompatible type should throw a ClassCastException
        Object badInput = "not a ZonedDateTime";
        try {
            ZonedDateTimeConversions.toOffsetDateTime(badInput, mockConverter);
            fail("Expected ClassCastException when input is not a ZonedDateTime");
        } catch (ClassCastException expected) {
            // Expected path – nothing to do
        }
    }
}
