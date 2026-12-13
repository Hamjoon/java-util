package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import org.junit.Test;
import static org.junit.Assert.*;

import java.sql.Date;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.time.LocalDate;

/**
 * Tests for {@link StringConversions#toSqlDate(Object, Converter)}.
 */
public class StringConversions_toSqlDate_25_STest {

    @Test
    public void testToSqlDate() {
        // 1. Convert a java.util.Date (epoch) to java.sql.Date
        Calendar cal = new GregorianCalendar(1970, Calendar.JANUARY, 1, 0, 0, 0);
        cal.set(Calendar.MILLISECOND, 0);
        java.util.Date utilDate = cal.getTime();
        Date sqlFromUtil = StringConversions.toSqlDate(utilDate, null);
        assertNotNull("Conversion from java.util.Date should not be null", sqlFromUtil);
        assertEquals("SQL Date from epoch util date should match", new Date(0L), sqlFromUtil);

        // 2. Convert a java.sql.Date directly (should return the same value)
        Date originalSql = Date.valueOf("2023-03-05");
        Date sqlFromSql = StringConversions.toSqlDate(originalSql, null);
        assertNotNull("Conversion from java.sql.Date should not be null", sqlFromSql);
        assertEquals("SQL Date from sql date should be equal to original", originalSql, sqlFromSql);

        // 3. Convert a String representing a date
        String dateString = "2023-03-05";
        Date sqlFromString = StringConversions.toSqlDate(dateString, null);
        assertNotNull("Conversion from String should not be null", sqlFromString);
        assertEquals("SQL Date from string should match expected", Date.valueOf(dateString), sqlFromString);

        // 4. Convert a java.time.LocalDate
        LocalDate localDate = LocalDate.of(2022, 12, 31);
        Date sqlFromLocal = StringConversions.toSqlDate(localDate, null);
        assertNotNull("Conversion from LocalDate should not be null", sqlFromLocal);
        assertEquals("SQL Date from LocalDate should match expected", Date.valueOf(localDate), sqlFromLocal);

        // 5. Convert null (should return null)
        assertNull("Conversion of null should return null", StringConversions.toSqlDate(null, null));
    }
}
