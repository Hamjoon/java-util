package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.sql.Date;
import java.time.LocalDate;
import java.time.ZoneId;

/**
 * Tests for {@link DoubleConversions#toSqlDate(Object, Converter)}.
 */
public class DoubleConversions_toSqlDate_3_SBTest {

    @Test
    public void testToSqlDate() {
        // Mock a Converter and its Options so that the ZoneId returned is UTC.
        Converter converter = Mockito.mock(Converter.class);
        Options options = Mockito.mock(Options.class);
        Mockito.when(converter.getOptions()).thenReturn(options);
        Mockito.when(options.getZoneId()).thenReturn(ZoneId.of("UTC"));

        // 0 seconds since the epoch → 1970‑01‑01
        Double epochSeconds = 0.0;
        Date epochDate = DoubleConversions.toSqlDate(epochSeconds, converter);
        assertEquals(Date.valueOf(LocalDate.of(1970, 1, 1)), epochDate);

        // 86 400 seconds (one day) since the epoch → 1970‑01‑02
        Double oneDaySeconds = 86_400.0;
        Date oneDayDate = DoubleConversions.toSqlDate(oneDaySeconds, converter);
        assertEquals(Date.valueOf(LocalDate.of(1970, 1, 2)), oneDayDate);
    }
}
