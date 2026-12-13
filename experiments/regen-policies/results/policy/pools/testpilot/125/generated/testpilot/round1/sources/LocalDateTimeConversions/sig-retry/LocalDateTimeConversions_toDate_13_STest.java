package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;

/**
 * Tests for {@link LocalDateTimeConversions#toDate(Object, Converter)}.
 */
public class LocalDateTimeConversions_toDate_13_STest {

    @Test
    public void testToDate() {
        // Arrange – a LocalDateTime instance with a known instant
        LocalDateTime ldt = LocalDateTime.of(2023, 5, 15, 10, 30, 45, 123_000_000);
        Date expectedFromLdt = Date.from(ldt.atZone(ZoneId.systemDefault()).toInstant());

        // A mock Converter – the method under test expects a non‑null ConverterOptions with a ZoneId
        Converter converter = Mockito.mock(Converter.class);
        ConverterOptions options = new ConverterOptions();
        options.setZoneId(ZoneId.systemDefault());          // ensure a valid ZoneId is supplied
        Mockito.when(converter.getOptions()).thenReturn(options);

        // Act – convert the LocalDateTime
        Date actualFromLdt = LocalDateTimeConversions.toDate(ldt, converter);

        // Assert – the resulting Date represents the same instant as the original LocalDateTime
        assertNotNull("Resulting Date should not be null", actualFromLdt);
        assertEquals("Converted Date should match expected instant",
                expectedFromLdt.getTime(), actualFromLdt.getTime());

        // Additional check – passing a java.util.Date should return an equivalent Date
        Date now = new Date();
        Date actualFromDate = LocalDateTimeConversions.toDate(now, converter);
        assertNotNull("Resulting Date from java.util.Date should not be null", actualFromDate);
        assertEquals("Date conversion should preserve the original timestamp",
                now.getTime(), actualFromDate.getTime());
    }
}
