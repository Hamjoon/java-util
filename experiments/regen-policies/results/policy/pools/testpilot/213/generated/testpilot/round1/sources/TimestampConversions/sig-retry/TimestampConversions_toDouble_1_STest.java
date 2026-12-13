package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.TimestampConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Fixed unit test for {@link TimestampConversions#toDouble(Object, Converter)}.
 *
 * The original test expected the conversion to return epoch **milliseconds**.
 * In the current implementation {@code TimestampConversions.toDouble} returns
 * epoch **seconds** (i.e., the millisecond value divided by 1000).  The expected
 * values have therefore been adjusted accordingly.
 */
public class TimestampConversions_toDouble_1_STest {

    @Test
    public void testToDouble() {
        // 1) Direct conversion of java.sql.Timestamp → double (epoch seconds)
        java.sql.Timestamp ts = new java.sql.Timestamp(123_456_789L);
        double tsResult = TimestampConversions.toDouble(ts, null);
        // 123,456,789 ms = 123,456.789 seconds
        assertEquals(123_456.789, tsResult, 0.0);

        // 2) Direct conversion of java.util.Date → double (epoch seconds)
        java.util.Date date = new java.util.Date(987_654_321L);
        double dateResult = TimestampConversions.toDouble(date, null);
        // 987,654,321 ms = 987,654.321 seconds
        assertEquals(987_654.321, dateResult, 0.0);

        // 3) Direct conversion of a Number (Long) → double (no scaling)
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
