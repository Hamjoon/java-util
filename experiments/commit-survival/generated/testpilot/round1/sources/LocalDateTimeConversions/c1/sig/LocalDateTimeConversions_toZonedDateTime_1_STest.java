package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateTimeConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;
import java.time.*;

public class LocalDateTimeConversions_toZonedDateTime_1_STest {

    @Test
    public void testToZonedDateTime() {
        // Arrange – a LocalDateTime that needs a ZoneId supplied by the Converter
        LocalDateTime ldt = LocalDateTime.of(2023, Month.MAY, 10, 15, 30, 45);
        Converter mockConverter = Mockito.mock(Converter.class);
        ZoneId expectedZone = ZoneId.of("America/New_York");

        // The conversion logic inside LocalDateTimeConversions asks the Converter for a ZoneId.
        // We stub that call to return our expected zone.
        Mockito.when(mockConverter.convert(Mockito.any(), Mockito.eq(ZoneId.class)))
               .thenReturn(expectedZone);

        // Act – invoke the method under test
        ZonedDateTime result = LocalDateTimeConversions.toZonedDateTime(ldt, mockConverter);

        // Assert – the result should have the same local date‑time and the zone supplied by the mock
        assertNotNull("Resulting ZonedDateTime must not be null", result);
        assertEquals("ZoneId should be the one provided by the Converter", expectedZone, result.getZone());
        assertEquals("LocalDateTime part must be unchanged", ldt, result.toLocalDateTime());

        // Verify that the Converter was asked exactly once for a ZoneId
        Mockito.verify(mockConverter, Mockito.times(1))
               .convert(Mockito.any(), Mockito.eq(ZoneId.class));
    }
}
