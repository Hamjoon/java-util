package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DateConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.LocalTime;

import static org.junit.Assert.*;

public class DateConversions_toLocalTime_13_STest {

    @Test
    public void testToLocalTime() {
        // -----------------------------------------------------------------
        // 1) Verify that a well‑formed time string is parsed correctly.
        //    The Converter should not be consulted for this case.
        // -----------------------------------------------------------------
        Converter stringConverter = Mockito.mock(Converter.class);
        LocalTime fromString = DateConversions.toLocalTime("08:20:15", stringConverter);
        assertEquals(LocalTime.of(8, 20, 15), fromString);
        // No interaction with the mock – the method should handle the String itself.
        Mockito.verifyZeroInteractions(stringConverter);

        // -----------------------------------------------------------------
        // 2) Verify the fallback path: when the source object type is not
        //    recognised, DateConversions should delegate to the supplied
        //    Converter. We mock the Converter to return a known LocalTime.
        // -----------------------------------------------------------------
        Converter mockConverter = Mockito.mock(Converter.class);
        class UnrecognisedType {}
        UnrecognisedType unknown = new UnrecognisedType();

        LocalTime expected = LocalTime.of(23, 59, 59);
        // The real Converter API in Cedar‑Software is: <T> T convert(Object source, Class<T> target)
        Mockito.when(mockConverter.convert(unknown, LocalTime.class)).thenReturn(expected);

        LocalTime fromUnknown = DateConversions.toLocalTime(unknown, mockConverter);
        assertEquals(expected, fromUnknown);
        // Verify that the converter was indeed called once with the expected arguments.
        Mockito.verify(mockConverter).convert(unknown, LocalTime.class);
    }
}
