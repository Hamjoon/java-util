package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DateConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Date;
import java.util.concurrent.atomic.AtomicLong;
import org.mockito.Mockito;

public class DateConversions_toAtomicLong_15_SBTest {

    @Test
    public void testToAtomicLong() {
        // 1. Convert a Long value
        AtomicLong fromLong = DateConversions.toAtomicLong(Long.valueOf(123L), null);
        assertEquals(123L, fromLong.get());

        // 2. Convert a numeric String
        AtomicLong fromString = DateConversions.toAtomicLong("456", null);
        assertEquals(456L, fromString.get());

        // 3. Convert a java.util.Date (epoch milliseconds)
        Date date = new Date(789L);
        AtomicLong fromDate = DateConversions.toAtomicLong(date, null);
        assertEquals(789L, fromDate.get());

        // 4. Convert using a custom Converter (mocked)
        Converter mockConverter = Mockito.mock(Converter.class);
        Object customObject = new Object();
        Mockito.when(mockConverter.convert(customObject, Long.class)).thenReturn(999L);

        AtomicLong fromCustom = DateConversions.toAtomicLong(customObject, mockConverter);
        assertEquals(999L, fromCustom.get());

        // Verify that the mock Converter was actually invoked
        Mockito.verify(mockConverter).convert(customObject, Long.class);
    }
}
