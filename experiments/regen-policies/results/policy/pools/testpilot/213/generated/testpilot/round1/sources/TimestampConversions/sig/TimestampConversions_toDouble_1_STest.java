package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.TimestampConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class TimestampConversions_toDouble_1_STest {

    @Test
    public void testToDouble() {
        // 1) Direct conversion of java.sql.Timestamp → double (epoch milliseconds)
        java.sql.Timestamp ts = new java.sql.Timestamp(123_456_789L);
        double tsResult = TimestampConversions.toDouble(ts, null);
        assertEquals(123_456_789.0, tsResult, 0.0);

        // 2) Direct conversion of java.util.Date → double (epoch milliseconds)
        java.util.Date date = new java.util.Date(987_654_321L);
        double dateResult = TimestampConversions.toDouble(date, null);
        assertEquals(987_654_321.0, dateResult, 0.0);

        // 3) Direct conversion of a Number (Long) → double
        Long longVal = 555L;
        double longResult = TimestampConversions.toDouble(longVal, null);
        assertEquals(555.0, longResult, 0.0);

        // 4) Fallback to a provided Converter when the type is not a known timestamp type
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert("foo", Double.class)).thenReturn(42.0);
        double convResult = TimestampConversions.toDouble("foo", mockConverter);
        assertEquals(42.0, convResult, 0.0);
        Mockito.verify(mockConverter, Mockito.times(1)).convert("foo", Double.class);
    }
}
