package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.sql.Timestamp;
import java.util.Date;

public class NumberConversions_toTimestamp_31_SBTest {

    @Test
    public void testToTimestamp() {
        // 1. Direct conversion from a Long (no Converter needed)
        Timestamp tsFromLong = NumberConversions.toTimestamp(1000L, null);
        assertEquals(1000L, tsFromLong.getTime());

        // 2. Conversion from a String using a mocked Converter
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert("2000", Long.class)).thenReturn(2000L);
        Timestamp tsFromString = NumberConversions.toTimestamp("2000", mockConverter);
        assertEquals(2000L, tsFromString.getTime());

        // 3. Conversion from a java.util.Date using the same mocked Converter
        Date date = new Date(3000L);
        Mockito.when(mockConverter.convert(date, Long.class)).thenReturn(3000L);
        Timestamp tsFromDate = NumberConversions.toTimestamp(date, mockConverter);
        assertEquals(3000L, tsFromDate.getTime());

        // Verify that the mock was invoked as expected
        Mockito.verify(mockConverter).convert("2000", Long.class);
        Mockito.verify(mockConverter).convert(date, Long.class);
    }
}
