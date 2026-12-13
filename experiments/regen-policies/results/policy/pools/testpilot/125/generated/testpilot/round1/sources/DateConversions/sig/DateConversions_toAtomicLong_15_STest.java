package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DateConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.Date;
import java.util.concurrent.atomic.AtomicLong;

public class DateConversions_toAtomicLong_15_STest {

    @Test
    public void testToAtomicLong() {
        // Mock a Converter that can turn Numbers and Dates into Long values.
        Converter converter = Mockito.mock(Converter.class);
        Mockito.when(converter.convert(Mockito.any(), Mockito.eq(Long.class)))
               .thenAnswer(invocation -> {
                   Object src = invocation.getArgument(0);
                   if (src instanceof Number) {
                       return ((Number) src).longValue();
                   }
                   if (src instanceof Date) {
                       return ((Date) src).getTime();
                   }
                   return null;
               });

        // 1️⃣ Convert a java.util.Date – the AtomicLong should contain the epoch millis.
        Date date = new Date(123_456_789L);
        AtomicLong fromDate = DateConversions.toAtomicLong(date, converter);
        assertNotNull("Result must not be null for Date input", fromDate);
        assertEquals("AtomicLong value should match Date#getTime()", 123_456_789L, fromDate.get());

        // 2️⃣ Convert a Long – the value should be preserved.
        Long longValue = 987_654_321L;
        AtomicLong fromLong = DateConversions.toAtomicLong(longValue, converter);
        assertNotNull("Result must not be null for Long input", fromLong);
        assertEquals("AtomicLong value should match the original Long", 987_654_321L, fromLong.get());

        // 3️⃣ An unsupported type should cause an IllegalArgumentException.
        try {
            DateConversions.toAtomicLong(new Object(), converter);
            fail("Expected IllegalArgumentException for unsupported input type");
        } catch (IllegalArgumentException expected) {
            // Expected path – test passes.
        }
    }
}
