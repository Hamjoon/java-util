package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DoubleConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.time.LocalDate;
import java.time.ZonedDateTime;
import java.time.ZoneId;

/**
 * Tests for {@link DoubleConversions#toLocalDate(Object, Converter)}.
 */
public class DoubleConversions_toLocalDate_6_SBTest {

    @Test
    public void testToLocalDate() {
        // -----------------------------------------------------------------
        // 1) Direct conversion when the source object is already a ZonedDateTime.
        // -----------------------------------------------------------------
        ZonedDateTime sourceZdt = ZonedDateTime.of(2023, 5, 10, 12, 30, 0, 0, ZoneId.of("UTC"));
        LocalDate expectedFromZdt = LocalDate.of(2023, 5, 10);

        // The converter is not needed for this path – we can safely pass null.
        LocalDate actualFromZdt = DoubleConversions.toLocalDate(sourceZdt, null);
        assertEquals("LocalDate should be extracted from the supplied ZonedDateTime",
                     expectedFromZdt, actualFromZdt);

        // -----------------------------------------------------------------
        // 2) Conversion when the source object is a String and a Converter is required.
        // -----------------------------------------------------------------
        // Mock a Converter that knows how to turn the String into a ZonedDateTime.
        Converter mockConverter = Mockito.mock(Converter.class);
        String dateString = "2023-06-15";
        ZonedDateTime convertedZdt = ZonedDateTime.of(2023, 6, 15, 0, 0, 0, 0, ZoneId.of("UTC"));
        LocalDate expectedFromString = LocalDate.of(2023, 6, 15);

        // Stub the mock: when asked to convert the String to ZonedDateTime, return the prepared value.
        Mockito.when(mockConverter.convert(dateString, ZonedDateTime.class))
               .thenReturn(convertedZdt);

        // Perform the conversion via DoubleConversions.
        LocalDate actualFromString = DoubleConversions.toLocalDate(dateString, mockConverter);
        assertEquals("LocalDate should be derived from the ZonedDateTime produced by the Converter",
                     expectedFromString, actualFromString);

        // Verify that the mock Converter was invoked exactly once with the expected arguments.
        Mockito.verify(mockConverter, Mockito.times(1))
               .convert(dateString, ZonedDateTime.class);
    }
}
