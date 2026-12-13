package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import org.mockito.Mockito;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.time.ZoneId;

import static org.junit.Assert.*;

public class LocalDateTimeConversions_toTimestamp_10_SBTest {

    @Test
    public void testToTimestamp() {
        // Arrange – a known LocalDateTime and a specific ZoneId
        LocalDateTime ldt = LocalDateTime.of(2022, 12, 31, 23, 0, 0, 0);
        ZoneId testZone = ZoneId.of("America/New_York");

        // Mock the ConverterOptions to return the test ZoneId
        ConverterOptions mockOptions = Mockito.mock(ConverterOptions.class);
        Mockito.when(mockOptions.getZoneId()).thenReturn(testZone);

        // Mock the Converter to return the mocked options
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.getOptions()).thenReturn(mockOptions);

        // Act – invoke the method under test
        Timestamp actual = LocalDateTimeConversions.toTimestamp(ldt, mockConverter);

        // Compute the expected Timestamp using the same logic the method uses
        Timestamp expected = Timestamp.from(ldt.atZone(testZone).toInstant());

        // Assert – the timestamps must be equal
        assertEquals("Timestamp produced by toTimestamp should match expected value", expected, actual);

        // Verify that the converter's getOptions() method was indeed called
        Mockito.verify(mockConverter).getOptions();
        // Verify that the options' getZoneId() method was called
        Mockito.verify(mockOptions).getZoneId();
    }
}
