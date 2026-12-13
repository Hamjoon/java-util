package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ZonedDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.LocalDate;
import java.time.ZonedDateTime;
import java.time.ZoneId;
import org.mockito.Mockito;

public class ZonedDateTimeConversions_toLocalDate_5_STest {

    @Test
    public void testToLocalDate() {
        // Arrange: a ZonedDateTime representing a known date
        ZonedDateTime zdt = ZonedDateTime.of(2023, 5, 17, 10, 30, 0, 0, ZoneId.of("UTC"));
        LocalDate expectedDate = LocalDate.of(2023, 5, 17);

        // A mock Converter – the conversion code queries Converter.getOptions().getZoneId()
        Converter mockConverter = Mockito.mock(Converter.class);
        ConverterOptions mockOptions = Mockito.mock(ConverterOptions.class);
        Mockito.when(mockOptions.getZoneId()).thenReturn(ZoneId.of("UTC"));
        Mockito.when(mockConverter.getOptions()).thenReturn(mockOptions);

        // Act: convert the ZonedDateTime to a LocalDate
        LocalDate resultFromZdt = ZonedDateTimeConversions.toLocalDate(zdt, mockConverter);

        // Assert: the conversion yields the correct LocalDate
        assertEquals("ZonedDateTime should be converted to its LocalDate component",
                     expectedDate, resultFromZdt);

        // Additional check: passing a LocalDate should return the same instance (or an equal one)
        LocalDate directDate = LocalDate.of(2022, 12, 31);
        LocalDate resultFromLocalDate = ZonedDateTimeConversions.toLocalDate(directDate, mockConverter);
        assertEquals("Passing a LocalDate should return the same LocalDate",
                     directDate, resultFromLocalDate);
    }
}
