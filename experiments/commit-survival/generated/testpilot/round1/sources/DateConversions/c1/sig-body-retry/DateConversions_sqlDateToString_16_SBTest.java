package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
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

        // Build a Converter that knows how to turn a java.util.Date into the expected String.
        ConverterOptions options = new ConverterOptions();
        // The conversion simply returns "converted:<millis>"
        options.addConversion(java.util.Date.class, String.class,
                (Object src) -> "converted:" + ((java.util.Date) src).getTime());

        Converter converter = new Converter(options);

        // Act – invoke the method under test
        String result = DateConversions.sqlDateToString(sqlDate, converter);

        // Assert – the result should reflect the epoch time of the original sqlDate
        assertEquals("converted:" + epochMillis, result);

        // Additional negative test: passing an object that is not a java.sql.Date should
        // result in a ClassCastException (the method casts without checking).
        try {
            DateConversions.sqlDateToString("not a date", converter);
            fail("Expected ClassCastException when passing a non‑java.sql.Date object");
        } catch (ClassCastException expected) {
            // expected path – nothing to do
        }
    }
}
