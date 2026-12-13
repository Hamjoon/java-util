package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import org.junit.Test;
import java.sql.Timestamp;
import java.util.Date;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;
import static org.mockito.Mockito.*;

public class NumberConversions_toTimestamp_31_SBTest {

    @Test
    public void testToTimestamp() {
        // -----------------------------------------------------------------
        // 1) Conversion of a String using a mocked Converter
        // -----------------------------------------------------------------
        Converter mockConverter = mock(Converter.class);
        // the NumberConversions implementation will ask the converter to
        // convert the String to a Long (or long).  We stub that call.
        when(mockConverter.convert(eq("12345"), eq(Long.class))).thenReturn(12345L);

        Timestamp tsFromString = NumberConversions.toTimestamp("12345", mockConverter);
        assertNotNull(tsFromString);
        assertEquals(12345L, tsFromString.getTime());

        // Verify that the converter was indeed used for the String case
        verify(mockConverter, times(1)).convert(eq("12345"), eq(Long.class));

        // -----------------------------------------------------------------
        // 2) Conversion of a Long (already a Number) – converter should NOT be used
        // -----------------------------------------------------------------
        reset(mockConverter); // clear previous interactions
        Timestamp tsFromLong = NumberConversions.toTimestamp(9876L, mockConverter);
        assertNotNull(tsFromLong);
        assertEquals(9876L, tsFromLong.getTime());

        // No interaction with the converter for a direct Number
        verifyZeroInteractions(mockConverter);

        // -----------------------------------------------------------------
        // 3) Conversion of a java.util.Date – should produce a Timestamp with the same epoch millis
        // -----------------------------------------------------------------
        reset(mockConverter);
        Date date = new Date(5555L);
        Timestamp tsFromDate = NumberConversions.toTimestamp(date, mockConverter);
        assertNotNull(tsFromDate);
        assertEquals(date.getTime(), tsFromDate.getTime());

        // Converter should not be called for Date either
        verifyZeroInteractions(mockConverter);
    }
}
