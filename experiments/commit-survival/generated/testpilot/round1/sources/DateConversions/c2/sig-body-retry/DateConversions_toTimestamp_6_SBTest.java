package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DateConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.sql.Timestamp;
import java.util.Date;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class DateConversions_toTimestamp_6_SBTest {

    @Test
    public void testToTimestamp() {
        // Arrange – a mock Converter that pretends to convert any input to a known epoch millis value
        Converter mockConverter = mock(Converter.class);
        long expectedMillis = 1609459200000L; // 2021‑01‑01 00:00:00 UTC
        when(mockConverter.convert(any(), eq(Long.class))).thenReturn(expectedMillis);

        // Act – pass a java.util.Date (its getTime() is the same epoch millis)
        Date javaUtilDate = new Date(expectedMillis);
        Timestamp tsFromDate = DateConversions.toTimestamp(javaUtilDate, mockConverter);

        // Assert – the Timestamp should contain the expected millis
        assertEquals(expectedMillis, tsFromDate.getTime());

        // Act – pass a non‑Date object (e.g., a plain Object) that forces the method to use the Converter
        Object dummy = new Object();
        Timestamp tsFromObject = DateConversions.toTimestamp(dummy, mockConverter);

        // Assert – the Timestamp should again contain the expected millis
        assertEquals(expectedMillis, tsFromObject.getTime());

        // Verify – the mock Converter was invoked at least twice for Long conversion
        verify(mockConverter, atLeast(2)).convert(any(), eq(Long.class));
    }
}
