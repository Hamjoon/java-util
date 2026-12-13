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
        // 2) Direct conversion from java.util.Date
        // --------------------------------------------------------------------
        java.util.Date utilDate = new java.util.Date(9_876_543_210L);
        Date sqlFromUtilDate = InstantConversions.toSqlDate(utilDate, null);
        assertNotNull(sqlFromUtilDate);
        assertEquals(utilDate.getTime(), sqlFromUtilDate.getTime());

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
        Converter mockConverter = Mockito.mock(Converter.class);
        String dateString = "2023-01-01";
        Date expectedFromString = Date.valueOf(dateString);
        // configure mock to return the expected Date when asked to convert the string
        Mockito.when(mockConverter.convert(dateString, Date.class)).thenReturn(expectedFromString);

        Date sqlFromString = InstantConversions.toSqlDate(dateString, mockConverter);
        assertNotNull(sqlFromString);
        assertEquals(expectedFromString, sqlFromString);
        // verify that the mock converter was indeed invoked once with the correct arguments
        Mockito.verify(mockConverter, Mockito.times(1)).convert(dateString, Date.class);
    }
}
