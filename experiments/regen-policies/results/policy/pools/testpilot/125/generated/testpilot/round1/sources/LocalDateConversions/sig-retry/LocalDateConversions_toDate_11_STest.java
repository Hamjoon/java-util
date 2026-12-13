package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.Instant;
import java.util.Date;

public class LocalDateConversions_toDate_11_STest {

    @Test
    public void testToDate() {
        // Arrange – a real Converter instance and a LocalDate to convert
        ConverterOptions options = new ConverterOptions();          // default options
        Converter converter = new Converter(options);               // Converter now needs options
        LocalDate localDate = LocalDate.of(2023, 5, 17);

        // Act – convert the LocalDate to java.util.Date
        Date actualDate = LocalDateConversions.toDate(localDate, converter);

        // Assert – the conversion should yield the start‑of‑day instant in the default zone
        Instant expectedInstant = localDate.atStartOfDay(ZoneId.systemDefault()).toInstant();
        Date expectedDate = Date.from(expectedInstant);
        assertEquals("LocalDate should be converted to Date at start of day", expectedDate, actualDate);

        // Additional sanity check: passing a java.util.Date should return the same instance
        Date now = new Date();
        Date sameDate = LocalDateConversions.toDate(now, converter);
        assertSame("When a Date is supplied, the same instance should be returned", now, sameDate);
    }
}
