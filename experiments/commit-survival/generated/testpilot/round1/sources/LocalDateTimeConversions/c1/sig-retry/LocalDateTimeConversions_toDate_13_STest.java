package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;
import org.mockito.Mockito;

/**
 * Tests for {@link LocalDateTimeConversions#toDate(Object, Converter)}.
 */
public class LocalDateTimeConversions_toDate_13_STest {

    @Test
    public void testToDate() {
        // Arrange – a mock Converter that returns a non‑null ConverterOptions with a ZoneId
        Converter mockConverter = Mockito.mock(Converter.class);
        ConverterOptions mockOptions = Mockito.mock(ConverterOptions.class);
        Mockito.when(mockConverter.getOptions()).thenReturn(mockOptions);
        Mockito.when(mockOptions.getZoneId()).thenReturn(ZoneId.systemDefault());

        // 1) Convert a LocalDateTime to Date
        LocalDateTime ldt = LocalDateTime.of(2023, 5, 10, 15, 30, 45, 123_000_000); // 123 ms
        Date expectedDate = Date.from(ldt.atZone(ZoneId.systemDefault()).toInstant());

        Date actualDate = LocalDateTimeConversions.toDate(ldt, mockConverter);
        assertNotNull("Conversion of LocalDateTime should not return null", actualDate);
        assertEquals("Converted Date does not match expected value", expectedDate, actualDate);

        // 2) Pass an already‑java.util.Date – should be returned unchanged
        Date now = new Date();
        Date same = LocalDateTimeConversions.toDate(now, mockConverter);
        assertSame("When a Date is supplied it should be returned unchanged", now, same);

        // 3) Null input should yield null output
        assertNull("Null input must produce null output",
                LocalDateTimeConversions.toDate(null, mockConverter));
    }
}
