package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DateConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Date;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.Assert.*;

public class DateConversions_toAtomicLong_15_STest {

    @Test
    public void testToAtomicLong() {
        // -----------------------------------------------------------------
        // 1) Direct conversion of a java.util.Date – the method should ignore
        //    the supplied Converter and return an AtomicLong containing the
        //    date's epoch millisecond value.
        // -----------------------------------------------------------------
        Converter mockConverter = Mockito.mock(Converter.class);
        Date date = new Date(1_620_000_000_000L); // a fixed epoch time
        AtomicLong fromDate = DateConversions.toAtomicLong(date, mockConverter);
        assertNotNull("Result must not be null for Date input", fromDate);
        assertEquals("AtomicLong should contain the Date's time value",
                date.getTime(), fromDate.get());

        // -----------------------------------------------------------------
        // 2) Conversion of a String that represents a number – the method
        //    should delegate to the supplied Converter to obtain a Long,
        //    then wrap that Long in an AtomicLong.
        // -----------------------------------------------------------------
        String numericString = "1234567890";
        Long expectedLong = 1_234_567_890L;
        Mockito.when(mockConverter.convert(numericString, Long.class)).thenReturn(expectedLong);

        AtomicLong fromString = DateConversions.toAtomicLong(numericString, mockConverter);
        assertNotNull("Result must not be null for String input", fromString);
        assertEquals("AtomicLong should contain the converted Long value",
                expectedLong.longValue(), fromString.get());

        // Verify that the mock Converter was actually invoked for the String case.
        Mockito.verify(mockConverter).convert(numericString, Long.class);
    }
}
