package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DoubleConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.Calendar;

/**
 * Tests for {@link DoubleConversions#toCalendar(Object, Converter)}.
 */
public class DoubleConversions_toCalendar_4_STest {

    @Test
    public void testToCalendar() {
        // 1. Direct Double value – epoch start (0 ms)
        Double epochZero = 0.0;
        Calendar calZero = DoubleConversions.toCalendar(epochZero, null);
        assertNotNull("Calendar should not be null for a valid Double", calZero);
        assertEquals("Calendar time should be epoch (0 ms)", 0L, calZero.getTimeInMillis());

        // 2. Direct Double value – a known timestamp (June 1, 2021 00:00:00 UTC)
        Double knownMillis = 1622548800000.0; // 2021-06-01T00:00:00Z
        Calendar calKnown = DoubleConversions.toCalendar(knownMillis, null);
        assertNotNull("Calendar should not be null for a valid Double", calKnown);
        assertEquals("Calendar time should match the supplied milliseconds",
                1622548800000L, calKnown.getTimeInMillis());

        // 3. Indirect conversion via a Converter mock.
        //    The mock will convert a String to a Double, which the method will then turn into a Calendar.
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(Mockito.eq("12345"), Mockito.eq(Double.class)))
               .thenReturn(12345.0);

        Calendar calFromString = DoubleConversions.toCalendar("12345", mockConverter);
        assertNotNull("Calendar should not be null when conversion is delegated to a Converter", calFromString);
        assertEquals("Calendar time should reflect the Double produced by the mock Converter",
                12345L, calFromString.getTimeInMillis());

        // Verify that the mock was used exactly once with the expected arguments.
        Mockito.verify(mockConverter, Mockito.times(1))
               .convert(Mockito.eq("12345"), Mockito.eq(Double.class));
    }
}
