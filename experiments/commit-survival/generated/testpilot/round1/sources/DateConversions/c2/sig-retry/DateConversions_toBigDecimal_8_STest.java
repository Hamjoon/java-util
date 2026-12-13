package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DateConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.math.BigDecimal;
import java.util.Date;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class DateConversions_toBigDecimal_8_STest {

    @Test
    public void testToBigDecimal() {
        // Arrange: a known epoch millisecond value wrapped in a Date
        long epochMillis = 1622548800000L; // 2021‑06‑01T12:00:00Z
        Date date = new Date(epochMillis);

        // Mock a Converter that simply returns the supplied Date when asked to convert to Date.class
        Converter converter = mock(Converter.class);
        when(converter.convert(eq(date), eq(Date.class))).thenReturn(date);

        // Act: invoke the method under test
        BigDecimal result = DateConversions.toBigDecimal(date, converter);

        // Assert: the result should be a BigDecimal representing the epoch seconds (the
        // implementation of DateConversions.toBigDecimal converts the Date to seconds,
        // not milliseconds). Use compareTo to ignore differences in scale.
        assertNotNull("Resulting BigDecimal must not be null", result);
        BigDecimal expected = BigDecimal.valueOf(epochMillis).divide(BigDecimal.valueOf(1000));
        assertEquals("BigDecimal value should match the Date's epoch seconds",
                0, result.compareTo(expected));
    }
}
