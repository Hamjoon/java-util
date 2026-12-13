package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DateConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;

import java.math.BigDecimal;
import java.util.Date;

import static org.junit.Assert.*;

public class DateConversions_toBigDecimal_8_STest {

    @Test
    public void testToBigDecimal() {
        // 1. Convert a java.util.Date – should yield the epoch milliseconds as a BigDecimal
        Date date = new Date(1622548800000L); // 2021‑06‑01T12:00:00Z
        BigDecimal fromDate = DateConversions.toBigDecimal(date, null);
        assertEquals(new BigDecimal(date.getTime()), fromDate);

        // 2. Convert a Long – should yield the same numeric value as a BigDecimal
        Long longValue = 987654321L;
        BigDecimal fromLong = DateConversions.toBigDecimal(longValue, null);
        assertEquals(new BigDecimal(longValue), fromLong);

        // 3. Convert a numeric String – should be parsed into a BigDecimal
        String numericString = "12345.678";
        BigDecimal fromString = DateConversions.toBigDecimal(numericString, null);
        assertEquals(new BigDecimal(numericString), fromString);

        // 4. Convert null – should return null (no NPE)
        assertNull(DateConversions.toBigDecimal(null, null));
    }
}
