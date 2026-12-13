package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import org.junit.Test;
import static org.junit.Assert.*;

import java.sql.Date;
import java.time.LocalDate;

/**
 * Tests for {@link StringConversions#toSqlDate(Object, Converter)}.
 */
public class StringConversions_toSqlDate_25_STest {

    @Test
    public void testToSqlDate() {
        // 1. Convert a String representing the epoch date to java.sql.Date
        String epochString = "1970-01-01";
        Date sqlFromEpochString = StringConversions.toSqlDate(epochString, null);
        assertNotNull("Conversion from epoch string should not be null", sqlFromEpochString);
        assertEquals("SQL Date from epoch string should match", new Date(0L), sqlFromEpochString);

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
