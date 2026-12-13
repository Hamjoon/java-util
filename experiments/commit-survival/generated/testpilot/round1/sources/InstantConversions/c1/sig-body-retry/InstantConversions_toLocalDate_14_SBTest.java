package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import com.cedarsoftware.util.convert.InstantConversions;
import org.junit.Test;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;

import static org.junit.Assert.*;

public class InstantConversions_toLocalDate_14_SBTest {

    @Test
    public void testToLocalDate() {
        // Arrange – create a deterministic instant and a real Converter instance
        Instant instant = Instant.parse("2023-01-15T10:15:30Z");
        Date date = Date.from(instant);
        Converter converter = new Converter(new ConverterOptions());

        // Act – convert both the Instant and the Date to LocalDate
        LocalDate fromInstant = InstantConversions.toLocalDate(instant, converter);
        LocalDate fromDate    = InstantConversions.toLocalDate(date, converter);

        // Expected – the same conversion performed manually using the system default zone
        ZoneId systemZone = ZoneId.systemDefault();
        LocalDate expected = instant.atZone(systemZone).toLocalDate();

        // Assert – both results match the expected LocalDate
        assertEquals("Conversion from Instant should yield the correct LocalDate", expected, fromInstant);
        assertEquals("Conversion from Date should yield the same LocalDate as Instant", expected, fromDate);
    }
}
