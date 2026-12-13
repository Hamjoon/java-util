package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CalendarConversions;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Calendar;

import static org.junit.Assert.assertEquals;

/**
 * Tests the {@code CalendarConversions.toString(Object, Converter)} method.
 *
 * The method should delegate to {@code DateConversions.toString(Date, Converter)}.
 * By mocking the {@code Converter} we can verify that the returned value is exactly
 * what the mocked {@code Converter} supplies, proving the delegation works.
 */
public class CalendarConversions_toString_16_SBUTest {

    @Test
    public void testToString() {
        // Arrange – create a known Calendar instance
        Calendar cal = Calendar.getInstance();
        cal.set(2020, Calendar.JANUARY, 1, 12, 34, 56);
        cal.set(Calendar.MILLISECOND, 0);

        // Mock the Converter that CalendarConversions will forward to DateConversions
        Converter mockConverter = Mockito.mock(Converter.class);
        // Whatever DateConversions asks the converter to convert to a String,
        // we return a deterministic marker value.
        Mockito.when(mockConverter.convert(Mockito.any(), Mockito.eq(String.class)))
               .thenReturn("EXPECTED_STRING");

        // Act – invoke the method under test
        String result = CalendarConversions.toString(cal, mockConverter);

        // Assert – the result must be exactly what the mocked Converter returned
        assertEquals("EXPECTED_STRING", result);
    }
}
