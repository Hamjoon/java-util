package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.Date;
import java.util.TimeZone;

import static org.junit.Assert.assertEquals;

public class LocalDateConversions_toDouble_6_SBTest {

    @Test
    public void testToDouble() {
        // Preserve the original default time zone and force UTC for deterministic results
        TimeZone originalTZ = TimeZone.getDefault();
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
        try {
            // The Converter class now requires a ConverterOptions instance
            Converter converter = new Converter(new ConverterOptions());

            // ---- Test conversion from java.time.LocalDate ----
            LocalDate localDate = LocalDate.of(2020, 1, 2); // 2020‑01‑02
            double expectedFromLocalDate = localDate
                    .atStartOfDay(ZoneOffset.UTC)
                    .toInstant()
                    .toEpochMilli() / 1000d;

            double actualFromLocalDate = LocalDateConversions.toDouble(localDate, converter);
            assertEquals("LocalDate should be converted to epoch seconds at start of day (UTC)",
                    expectedFromLocalDate, actualFromLocalDate, 0.000001);

            // ---- Test conversion from java.util.Date ----
            // Create a Date representing 2020‑01‑02T15:30:45Z
            long epochMilli = 1577975445000L; // exact milliseconds since epoch
            Date date = new Date(epochMilli);
            double expectedFromDate = epochMilli / 1000d;

            double actualFromDate = LocalDateConversions.toDouble(date, converter);
            assertEquals("Date should be converted to epoch seconds (UTC)",
                    expectedFromDate, actualFromDate, 0.000001);
        } finally {
            // Restore the original default time zone
            TimeZone.setDefault(originalTZ);
        }
    }
}
