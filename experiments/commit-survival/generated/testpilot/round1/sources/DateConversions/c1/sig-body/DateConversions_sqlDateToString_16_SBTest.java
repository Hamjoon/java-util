package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DateConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

import java.sql.Date;

/**
 * Tests for {@link DateConversions#sqlDateToString(Object, Converter)}.
 */
public class DateConversions_sqlDateToString_16_SBTest {

    @Test
    public void testSqlDateToString() {
        // Arrange – a known java.sql.Date value
        long epochMillis = 123_456_789L;
        Date sqlDate = new Date(epochMillis);

        // A simple Converter that returns a predictable string based on the Date it receives
        Converter stubConverter = new Converter() {
            @SuppressWarnings("unchecked")
            @Override
            public <T> T convert(Object from, Class<T> toClass) {
                // The DateConversions.sqlDateToString method will pass a java.util.Date
                // to this converter. We format the result as "converted:<millis>"
                java.util.Date utilDate = (java.util.Date) from;
                return (T) ("converted:" + utilDate.getTime());
            }
        };

        // Act – invoke the method under test
        String result = DateConversions.sqlDateToString(sqlDate, stubConverter);

        // Assert – the result should reflect the epoch time of the original sqlDate
        assertEquals("converted:" + epochMillis, result);

        // Additional negative test: passing an object that is not a java.sql.Date should
        // result in a ClassCastException (the method casts without checking).
        try {
            DateConversions.sqlDateToString("not a date", stubConverter);
            fail("Expected ClassCastException when passing a non‑java.sql.Date object");
        } catch (ClassCastException expected) {
            // expected path – nothing to do
        }
    }
}
