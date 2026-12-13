package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.sql.Date;

/**
 * Tests for {@link StringConversions#toSqlDate(Object, Converter)}.
 */
public class StringConversions_toSqlDate_25_STest {

    @Test
    public void testToSqlDate() {
        // --------------------------------------------------------------------
        // 1) Convert a java.util.Date – the result should be a java.sql.Date
        //    with the same millisecond value.
        // --------------------------------------------------------------------
        java.util.Date utilDate = new java.util.Date(0L); // epoch
        Date sqlFromUtil = StringConversions.toSqlDate(utilDate, null);
        assertNotNull("Conversion of java.util.Date returned null", sqlFromUtil);
        assertEquals("Epoch milliseconds differ after conversion", utilDate.getTime(), sqlFromUtil.getTime());

        // --------------------------------------------------------------------
        // 2) Convert a java.sql.Date – the same instance (or an equal one) should be returned.
        // --------------------------------------------------------------------
        Date originalSql = Date.valueOf("2023-01-15");
        Date sqlFromSql = StringConversions.toSqlDate(originalSql, null);
        assertNotNull("Conversion of java.sql.Date returned null", sqlFromSql);
        assertEquals("java.sql.Date conversion should be identity", originalSql, sqlFromSql);

        // --------------------------------------------------------------------
        // 3) Convert a String representation of a date using a custom Converter.
        //    The Converter will recognise String → java.sql.Date and perform the conversion.
        // --------------------------------------------------------------------
        Converter stringConverter = new Converter() {
            @Override
            @SuppressWarnings("unchecked")
            public <T> T convert(Object from, Class<T> toClass) {
                if (from instanceof String && toClass == Date.class) {
                    // java.sql.Date.valueOf expects the format yyyy-[m]m-[d]d
                    return (T) Date.valueOf((String) from);
                }
                return null;
            }
        };

        String dateString = "2023-05-20";
        Date sqlFromString = StringConversions.toSqlDate(dateString, stringConverter);
        assertNotNull("Conversion of String returned null", sqlFromString);
        assertEquals("String conversion did not produce expected java.sql.Date",
                     Date.valueOf(dateString), sqlFromString);

        // --------------------------------------------------------------------
        // 4) Convert an unsupported type – the method should return null rather than throw.
        // --------------------------------------------------------------------
        Object unsupported = new Object();
        Date sqlFromUnsupported = StringConversions.toSqlDate(unsupported, stringConverter);
        assertNull("Conversion of unsupported type should return null", sqlFromUnsupported);
    }
}
