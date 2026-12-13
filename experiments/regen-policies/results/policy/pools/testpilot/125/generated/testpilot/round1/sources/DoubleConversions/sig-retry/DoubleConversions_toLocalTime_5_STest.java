package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DoubleConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.LocalTime;

import static org.junit.Assert.*;

public class DoubleConversions_toLocalTime_5_STest {

    @Test
    public void testToLocalTime() {
        // Arrange
        Converter mockConverter = Mockito.mock(Converter.class);

        // -----------------------------------------------------------------
        // 1️⃣ Convert a Double representing seconds since midnight to LocalTime
        // -----------------------------------------------------------------
        Double secondsSinceMidnight = 3661.0; // 1 hour, 1 minute, 1 second
        LocalTime expectedFromDouble = LocalTime.of(1, 1, 1);
        LocalTime actualFromDouble = DoubleConversions.toLocalTime(secondsSinceMidnight, mockConverter);
        assertEquals("Double should be converted to the correct LocalTime",
                     expectedFromDouble, actualFromDouble);

        // -----------------------------------------------------------------
        // 2️⃣ Convert a non‑Double value (String) via the supplied Converter
        // -----------------------------------------------------------------
        String timeString = "12:30:45";
        LocalTime expectedFromString = LocalTime.of(12, 30, 45);
        // Configure the mock to return the expected LocalTime when asked to convert the String
        Mockito.when(mockConverter.convert(timeString, LocalTime.class)).thenReturn(expectedFromString);

        LocalTime actualFromString = DoubleConversions.toLocalTime(timeString, mockConverter);
        assertEquals("Converter should be used for non‑Double inputs",
                     expectedFromString, actualFromString);
        // Verify that the mock was indeed called
        Mockito.verify(mockConverter).convert(timeString, LocalTime.class);

        // -----------------------------------------------------------------
        // 3️⃣ Null input should safely return null (no NPE)
        // -----------------------------------------------------------------
        assertNull("Null input must result in null output",
                   DoubleConversions.toLocalTime(null, mockConverter));
    }
}
