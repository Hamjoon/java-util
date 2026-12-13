package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.Year;
import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.*;

public class LocalDateTimeConversions_toYear_16_SBTest {

    @Test
    public void testToYear() {
        // Arrange: create a LocalDateTime representing a known year
        LocalDateTime ldt = LocalDateTime.of(2023, 5, 15, 10, 30);

        // Mock the Converter with deep stubs so we can stub the nested getOptions().getZoneId() call
        Converter converter = mock(Converter.class, RETURNS_DEEP_STUBS);
        when(converter.getOptions().getZoneId()).thenReturn(ZoneId.of("UTC"));

        // Act: invoke the method under test
        Year result = LocalDateTimeConversions.toYear(ldt, converter);

        // Assert: the Year extracted should match the year of the LocalDateTime
        assertEquals(Year.of(2023), result);
    }
}
