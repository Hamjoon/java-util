package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.TimestampConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.sql.Timestamp;
import java.util.Date;

/**
 * Tests for {@link TimestampConversions#toDouble(Object, Converter)}.
 */
public class TimestampConversions_toDouble_1_STest {

    @Test
    public void testToDouble() {
        // Arrange – a mock Converter (the implementation does not use it for Timestamp/Date)
        Converter converter = Mockito.mock(Converter.class);

        // 1) Timestamp: 0 ms epoch + 500,000,000 nanoseconds (i.e. 0.5 seconds)
        Timestamp ts = new Timestamp(0L);
        ts.setNanos(500_000_000);               // 0.5 seconds expressed in nanoseconds
        double tsResult = TimestampConversions.toDouble(ts, converter);
        // Expected: seconds as a double, including the fractional part from nanos
        assertEquals(0.5, tsResult, 1e-6);

        // 2) java.util.Date: simple millisecond value, no nanos component
        Date date = new Date(1_234_567L);        // 1,234,567 ms after epoch
        double dateResult = TimestampConversions.toDouble(date, converter);
        // Expected: seconds as a double (1,234,567 ms = 1,234.567 seconds)
        assertEquals(1_234.567, dateResult, 1e-6);
    }
}
