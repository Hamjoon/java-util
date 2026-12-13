package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.Date;

/**
 * Tests for {@link MapConversions#toDate(Object, Converter)}.
 */
public class MapConversions_toDate_21_STest {

    @Test
    public void testToDate() {
        // Arrange – a mock Converter that knows how to turn a Long (epoch ms) into a Date
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(Mockito.anyLong(), Mockito.eq(Date.class)))
               .thenAnswer(invocation -> new Date(invocation.getArgument(0)));

        // 1. When the source object is already a java.util.Date, the method should return the same instance.
        Date now = new Date();
        Date resultFromDate = MapConversions.toDate(now, mockConverter);
        assertSame("toDate should return the same Date instance when given a Date", now, resultFromDate);

        // 2. When the source object is a Long representing epoch milliseconds, the method should use the Converter
        //    to produce a Date with the same epoch value.
        long epoch = 1_617_283_945_123L; // arbitrary epoch millis
        Date expected = new Date(epoch);
        Date resultFromLong = MapConversions.toDate(epoch, mockConverter);
        assertEquals("toDate should convert a Long epoch value to the correct Date", expected, resultFromLong);
    }
}
