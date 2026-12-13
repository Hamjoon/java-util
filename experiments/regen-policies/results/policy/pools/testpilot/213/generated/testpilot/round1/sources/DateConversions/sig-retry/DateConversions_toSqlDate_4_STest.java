package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.util.Map;

import static org.junit.Assert.*;

/**
 * Tests for {@link DateConversions#toSqlDate(Object, Converter)}.
 */
public class DateConversions_toSqlDate_4_STest {

    @Test
    public void testToSqlDate() {
        // -----------------------------------------------------------------
        // Create a mock Converter that safely handles the getOptions() call.
        // The mock is reused for all test cases to avoid NPEs inside the
        // implementation under test.
        // -----------------------------------------------------------------
        Converter mockConverter = Mockito.mock(Converter.class);
        // getOptions() is called inside DateConversions; returning an empty map is sufficient.
        Mockito.when(mockConverter.getOptions()).thenReturn(Mockito.mock(Map.class));

        // -----------------------------------------------------------------
        // 1. Direct conversion from java.util.Date – should return a java.sql.Date
        //    with the same epoch ms.
        // -----------------------------------------------------------------
        Date epochDate = new Date(0L); // 1970‑01‑01T00:00:00Z
        java.sql.Date sqlFromUtil = DateConversions.toSqlDate(epochDate, mockConverter);
        assertNotNull(sqlFromUtil);
        assertEquals(epochDate.getTime(), sqlFromUtil.getTime());

        // -----------------------------------------------------------------
        // 2. Conversion from java.time.LocalDate – should be converted to the
        //    start‑of‑day in the default zone.
        // -----------------------------------------------------------------
        LocalDate local = LocalDate.of(1970, 1, 2); // one day after epoch
        long expectedMs = local.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli();
        java.sql.Date sqlFromLocal = DateConversions.toSqlDate(local, mockConverter);
        assertNotNull(sqlFromLocal);
        assertEquals(expectedMs, sqlFromLocal.getTime());

        // -----------------------------------------------------------------
        // 3. Conversion of an unsupported type using a supplied Converter.
        //    The mock Converter will turn the String into a java.util.Date,
        //    which the method then wraps.
        // -----------------------------------------------------------------
        String dateString = "2020-01-01";
        Date convertedUtilDate = Date.from(
                LocalDate.of(2020, 1, 1).atStartOfDay(ZoneId.systemDefault()).toInstant()
        );
        // Stub the convert(...) call for the specific String → Date conversion.
        Mockito.when(mockConverter.convert(dateString, Date.class)).thenReturn(convertedUtilDate);

        java.sql.Date sqlFromString = DateConversions.toSqlDate(dateString, mockConverter);
        assertNotNull(sqlFromString);
        assertEquals(convertedUtilDate.getTime(), sqlFromString.getTime());
        Mockito.verify(mockConverter).convert(dateString, Date.class);

        // -----------------------------------------------------------------
        // 4. Null input should yield null (regardless of the converter).
        // -----------------------------------------------------------------
        assertNull(DateConversions.toSqlDate(null, mockConverter));
    }
}
