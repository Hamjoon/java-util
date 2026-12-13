package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ZonedDateTimeConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;

/**
 * Tests for {@link ZonedDateTimeConversions#toLocalDate(Object, Converter)}.
 */
public class ZonedDateTimeConversions_toLocalDate_5_SBTest {

    @Test
    public void testToLocalDate() {
        // Arrange – a known ZonedDateTime and the expected LocalDate
        ZonedDateTime zonedDateTime = ZonedDateTime.of(
                2023, 5, 10,          // year, month, day
                15, 30, 0, 0,         // hour, minute, second, nano
                ZoneId.of("UTC"));    // zone
        LocalDate expectedLocalDate = zonedDateTime.toLocalDate();

        // Mock a Converter that will return the prepared ZonedDateTime
        Converter converter = Mockito.mock(Converter.class);
        Mockito.when(converter.convert(Mockito.any(), Mockito.eq(ZonedDateTime.class)))
               .thenReturn(zonedDateTime);

        // Act – normal conversion
        LocalDate actual = ZonedDateTimeConversions.toLocalDate("any input", converter);

        // Assert – the conversion yields the expected LocalDate
        assertEquals("The LocalDate should match the date part of the ZonedDateTime",
                     expectedLocalDate, actual);

        // Act – null input should safely return null (no conversion attempted)
        LocalDate nullResult = ZonedDateTimeConversions.toLocalDate(null, converter);

        // Assert – null handling
        assertNull("A null source object should result in a null LocalDate", nullResult);
    }
}
