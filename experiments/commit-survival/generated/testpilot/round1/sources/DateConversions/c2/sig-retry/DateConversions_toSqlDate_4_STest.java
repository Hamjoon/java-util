package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DateConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

import java.util.Date;
import java.time.LocalDate;

/**
 * Tests for {@link DateConversions#toSqlDate(Object, Converter)}.
 */
public class DateConversions_toSqlDate_4_STest {

    @Test
    public void testToSqlDate() {
        // Arrange – a mock Converter that should never be invoked for the supported types
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1) java.util.Date → java.sql.Date
        Date utilDate = new Date(1672531200000L); // 2023‑01‑01 00:00:00 UTC
        java.sql.Date sqlFromUtil = DateConversions.toSqlDate(utilDate, mockConverter);
        assertThat(sqlFromUtil, is(equalTo(new java.sql.Date(utilDate.getTime()))));

        // 2) java.time.LocalDate → java.sql.Date
        LocalDate localDate = LocalDate.of(2023, 1, 2);
        java.sql.Date sqlFromLocal = DateConversions.toSqlDate(localDate, mockConverter);
        assertThat(sqlFromLocal, is(equalTo(java.sql.Date.valueOf(localDate))));

        // 3) String (ISO‑8601) → java.sql.Date
        String isoString = "2023-01-03";
        java.sql.Date sqlFromString = DateConversions.toSqlDate(isoString, mockConverter);
        assertThat(sqlFromString, is(equalTo(java.sql.Date.valueOf(isoString))));

        // 4) null input should return null
        assertNull(DateConversions.toSqlDate(null, mockConverter));

        // Verify that the mock Converter was never used – the method should handle the above types directly
        Mockito.verifyZeroInteractions(mockConverter);
    }
}
