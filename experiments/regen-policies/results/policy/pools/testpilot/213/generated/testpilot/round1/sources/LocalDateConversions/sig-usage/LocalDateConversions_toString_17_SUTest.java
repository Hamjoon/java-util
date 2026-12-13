package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.time.LocalDate;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class LocalDateConversions_toString_17_SUTest {

    @Test
    public void testToString() {
        // ----- Scenario 1: converting a LocalDate via the supplied Converter -----
        Converter dateConverter = mock(Converter.class);
        LocalDate date = LocalDate.of(2023, 1, 15);
        when(dateConverter.convert(date, String.class)).thenReturn("2023-01-15");

        String dateResult = LocalDateConversions.toString(date, dateConverter);
        assertEquals("2023-01-15", dateResult);
        verify(dateConverter, times(1)).convert(date, String.class);

        // ----- Scenario 2: input is already a String – should be returned unchanged -----
        Converter stringConverter = mock(Converter.class);
        String alreadyString = "already a string";

        String stringResult = LocalDateConversions.toString(alreadyString, stringConverter);
        assertSame("The original String instance should be returned unchanged", alreadyString, stringResult);
        // No interaction with the converter is expected when the source is a String
        verifyZeroInteractions(stringConverter);

        // ----- Scenario 3: null input – should return null without invoking the converter -----
        Converter nullConverter = mock(Converter.class);
        assertNull("Null input should produce null output", LocalDateConversions.toString(null, nullConverter));
        verifyZeroInteractions(nullConverter);
    }
}
