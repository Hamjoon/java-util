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

        // 1) Timestamp: 0 ms epoch + 500,000,000 nanoseconds (i.e. 0.5 seconds = 500 ms)
        Timestamp ts = new Timestamp(0L);
        ts.setNanos(500_000_000);               // 500 ms expressed in nanoseconds
        double tsResult = TimestampConversions.toDouble(ts, converter);
        // Expected: milliseconds as a double, including the fractional part from nanos
        assertEquals(500.0, tsResult, 1e-6);

        // 2) java.util.Date: simple millisecond value, no nanos component
        Date date = new Date(1_234_567L);        // 1,234,567 ms after epoch
        double dateResult = TimestampConversions.toDouble(date, converter);
        assertEquals(1_234_567.0, dateResult, 0.0);
    }
}
