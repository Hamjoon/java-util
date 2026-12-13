package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DateConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Date;
import java.util.concurrent.atomic.AtomicLong;
import org.mockito.Mockito;

/**
 * Tests for {@link DateConversions#toAtomicLong(Object, Converter)}.
 */
public class DateConversions_toAtomicLong_15_STest {

    @Test
    public void testToAtomicLong() {
        // --------------------------------------------------------------------
        // Arrange – a mock Converter that will be used only for the fallback case
        // --------------------------------------------------------------------
        Converter mockConverter = Mockito.mock(Converter.class);

        // --------------------------------------------------------------------
        // 1️⃣  Convert a java.util.Date – should produce an AtomicLong with the
        //     same epoch‑millis value and must NOT invoke the Converter.
        // --------------------------------------------------------------------
        Date date = new Date(123_456_789L);
        AtomicLong fromDate = DateConversions.toAtomicLong(date, mockConverter);
        assertNotNull("Conversion from Date returned null", fromDate);
        assertEquals("AtomicLong value does not match Date.getTime()", 123_456_789L, fromDate.get());
        Mockito.verifyZeroInteractions(mockConverter);

        // --------------------------------------------------------------------
        // 2️⃣  Convert a numeric String – should be parsed to a long and wrapped
        //     in an AtomicLong without delegating to the Converter.
        // --------------------------------------------------------------------
        String numericString = "987654321";
        AtomicLong fromString = DateConversions.toAtomicLong(numericString, mockConverter);
        assertNotNull("Conversion from numeric String returned null", fromString);
        assertEquals("AtomicLong value does not match parsed long", 987_654_321L, fromString.get());
        Mockito.verifyZeroInteractions(mockConverter);

        // --------------------------------------------------------------------
        // 3️⃣  Convert an unsupported type – the method must fall back to the
        //     supplied Converter.  We stub the mock to return a known AtomicLong
        //     and verify that the stub is used.
        // --------------------------------------------------------------------
        Object unknown = new Object();
        AtomicLong fallbackResult = new AtomicLong(555L);
        Mockito.when(mockConverter.convert(unknown, AtomicLong.class)).thenReturn(fallbackResult);

        AtomicLong fromUnknown = DateConversions.toAtomicLong(unknown, mockConverter);
        assertSame("Fallback conversion did not return the mock's result", fallbackResult, fromUnknown);
        Mockito.verify(mockConverter, Mockito.times(1)).convert(unknown, AtomicLong.class);
    }
}
