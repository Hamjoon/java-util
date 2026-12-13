package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.TimestampConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.sql.Timestamp;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class TimestampConversions_toString_14_SUTest {

    @Test
    public void testToString() {
        // Arrange – a known Timestamp
        long millis = 1_600_000_000_000L; // 2020‑09‑13T12:26:40Z
        Timestamp ts = new Timestamp(millis);

        // Mock a Converter that returns a predictable String for the Timestamp
        @SuppressWarnings("unchecked")
        Converter mockConverter = mock(Converter.class);
        when(mockConverter.convert(ts, String.class)).thenReturn("2020-09-13T12:26:40.000Z");

        // Act – invoke the method under test
        String result = TimestampConversions.toString(ts, mockConverter);

        // Assert – the mock was used and the expected string is returned
        assertEquals("2020-09-13T12:26:40.000Z", result);
        verify(mockConverter, times(1)).convert(ts, String.class);

        // Additional check – passing a non‑Timestamp should yield null (per implementation contract)
        Object notATimestamp = new Object();
        assertNull(TimestampConversions.toString(notATimestamp, mockConverter));

        // Additional check – passing null should also yield null
        assertNull(TimestampConversions.toString(null, mockConverter));
    }
}
