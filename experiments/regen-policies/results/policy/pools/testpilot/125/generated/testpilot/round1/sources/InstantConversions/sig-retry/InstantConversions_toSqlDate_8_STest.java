package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.InstantConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.sql.Date;

/**
 * Tests for {@link InstantConversions#toSqlDate(Object, Converter)}.
 */
public class InstantConversions_toSqlDate_8_STest {

    @Test
    public void testToSqlDate() {
        // --------------------------------------------------------------------
        // 1) Direct conversion from java.time.Instant
        // --------------------------------------------------------------------
        Instant instant = Instant.ofEpochMilli(1_234_567_890L);
        Date sqlFromInstant = InstantConversions.toSqlDate(instant, null);
        assertNotNull(sqlFromInstant);
        assertEquals(instant.toEpochMilli(), sqlFromInstant.getTime());

        // --------------------------------------------------------------------
        // 2) Conversion from java.util.Date via a supplied Converter
        // --------------------------------------------------------------------
        java.util.Date utilDate = new java.util.Date(9_876_543_210L);
        Converter mockConverter = Mockito.mock(Converter.class);
        Date expectedFromUtilDate = new Date(utilDate.getTime());
        Mockito.when(mockConverter.convert(utilDate, Date.class)).thenReturn(expectedFromUtilDate);

        Date sqlFromUtilDate = InstantConversions.toSqlDate(utilDate, mockConverter);
        assertNotNull(sqlFromUtilDate);
        assertEquals(expectedFromUtilDate, sqlFromUtilDate);
        Mockito.verify(mockConverter, Mockito.times(1)).convert(utilDate, Date.class);

        // --------------------------------------------------------------------
        // 3) Direct conversion from java.time.LocalDate (interpreted as start of day UTC)
        // --------------------------------------------------------------------
        LocalDate localDate = LocalDate.of(2023, 3, 15);
        Date expectedSqlDate = new Date(localDate.atStartOfDay(ZoneId.of("UTC")).toInstant().toEpochMilli());
        Date sqlFromLocalDate = InstantConversions.toSqlDate(localDate, null);
        assertNotNull(sqlFromLocalDate);
        assertEquals(expectedSqlDate, sqlFromLocalDate);

        // --------------------------------------------------------------------
        // 4) Fallback conversion via supplied Converter (e.g., a String)
        // --------------------------------------------------------------------
        String dateString = "2023-01-01";
        Date expectedFromString = Date.valueOf(dateString);
        Mockito.when(mockConverter.convert(dateString, Date.class)).thenReturn(expectedFromString);

        Date sqlFromString = InstantConversions.toSqlDate(dateString, mockConverter);
        assertNotNull(sqlFromString);
        assertEquals(expectedFromString, sqlFromString);
        Mockito.verify(mockConverter, Mockito.times(1)).convert(dateString, Date.class);
    }
}
