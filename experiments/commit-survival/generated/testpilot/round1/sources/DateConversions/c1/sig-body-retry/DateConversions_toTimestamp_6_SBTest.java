package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.sql.Timestamp;
import java.util.Date;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link DateConversions#toTimestamp(Object, Converter)}.
 */
public class DateConversions_toTimestamp_6_SBTest {

    @Test
    public void testToTimestamp() {
        // Arrange – create a mock Converter that will return a known Date instance
        Converter converter = Mockito.mock(Converter.class);
        String input = "2020-01-01T00:00:00Z";
        long expectedMillis = 1577836800000L; // 2020‑01‑01 00:00:00 UTC in epoch ms
        Date expectedDate = new Date(expectedMillis);

        // DateConversions.toTimestamp internally asks the Converter for a Date,
        // so we stub that call.
        Mockito.when(converter.convert(input, Date.class)).thenReturn(expectedDate);

        // Act – invoke the method under test
        Timestamp result = DateConversions.toTimestamp(input, converter);

        // Assert – the Timestamp should wrap the exact long value supplied by the mock
        assertNotNull("Timestamp should not be null", result);
        assertEquals("Timestamp should contain the expected epoch milliseconds",
                     expectedMillis, result.getTime());

        // Verify that the converter was used exactly once with the expected arguments
        Mockito.verify(converter, Mockito.times(1)).convert(input, Date.class);
    }
}
