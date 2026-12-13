package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.OffsetDateTimeConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.OffsetDateTime;
import java.time.LocalDateTime;
import java.time.ZoneOffset;

/**
 * Tests for {@link OffsetDateTimeConversions#toLocalDateTime(Object, Converter)}.
 */
public class OffsetDateTimeConversions_toLocalDateTime_3_STest {

    @Test
    public void testToLocalDateTime() {
        // -----------------------------------------------------------------
        // 1. Direct conversion from an OffsetDateTime instance.
        // -----------------------------------------------------------------
        OffsetDateTime offsetDateTime = OffsetDateTime.of(
                2022, 5, 10,               // year, month, day
                15, 30, 45, 0,             // hour, minute, second, nano
                ZoneOffset.ofHours(-5));   // offset -05:00

        LocalDateTime expected = offsetDateTime.toLocalDateTime();

        // The method should return the same LocalDateTime as the one derived from the OffsetDateTime.
        LocalDateTime actual = OffsetDateTimeConversions.toLocalDateTime(offsetDateTime, null);
        assertEquals("Conversion from OffsetDateTime should yield its LocalDateTime part", expected, actual);

        // -----------------------------------------------------------------
        // 2. Conversion from a String representation using a mocked Converter.
        // -----------------------------------------------------------------
        String isoString = "2022-05-10T15:30:45-05:00";

        // Mock a Converter that knows how to turn the ISO string into the same OffsetDateTime.
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(OffsetDateTime.class, isoString))
               .thenReturn(offsetDateTime);

        LocalDateTime actualFromString = OffsetDateTimeConversions.toLocalDateTime(isoString, mockConverter);
        assertEquals("Conversion from String via Converter should yield the same LocalDateTime", expected, actualFromString);

        // Verify that the mock was invoked exactly once with the expected arguments.
        Mockito.verify(mockConverter, Mockito.times(1))
               .convert(OffsetDateTime.class, isoString);
    }
}
