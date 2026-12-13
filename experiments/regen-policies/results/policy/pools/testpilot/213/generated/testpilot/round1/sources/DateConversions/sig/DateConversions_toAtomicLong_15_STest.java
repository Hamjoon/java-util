package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DateConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Date;
import java.util.concurrent.atomic.AtomicLong;
import org.mockito.Mockito;

public class DateConversions_toAtomicLong_15_STest {

    @Test
    public void testToAtomicLong() {
        // ----- Scenario 1: direct conversion from java.util.Date -----
        Date date = new Date(1622548800000L); // 2021‑06‑01T12:00:00Z
        AtomicLong fromDate = DateConversions.toAtomicLong(date, null);
        assertNotNull("Result should not be null for Date input", fromDate);
        assertEquals("AtomicLong value should match Date#getTime()", date.getTime(), fromDate.get());

        // ----- Scenario 2: fallback to provided Converter for an unsupported type -----
        Converter mockConverter = Mockito.mock(Converter.class);
        AtomicLong expected = new AtomicLong(555L);
        // The converter is expected to be asked to convert the unknown object to AtomicLong
        Mockito.when(mockConverter.convert(Mockito.any(), Mockito.eq(AtomicLong.class))).thenReturn(expected);

        Object unknown = new Object(); // type not directly handled by DateConversions
        AtomicLong fromConverter = DateConversions.toAtomicLong(unknown, mockConverter);

        assertSame("Result should be the exact instance returned by the mock Converter", expected, fromConverter);
        Mockito.verify(mockConverter).convert(unknown, AtomicLong.class);
    }
}
