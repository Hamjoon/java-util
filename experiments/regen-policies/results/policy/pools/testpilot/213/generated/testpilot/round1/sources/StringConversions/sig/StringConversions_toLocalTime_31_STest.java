package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import java.time.LocalTime;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link StringConversions#toLocalTime(Object, Converter)}.
 */
public class StringConversions_toLocalTime_31_STest {

    @Test
    public void testToLocalTime() {
        // 1. Direct conversion from a well‑formed ISO‑8601 time string.
        LocalTime fromString = StringConversions.toLocalTime("23:15:30", null);
        assertEquals("String should be parsed to the correct LocalTime", LocalTime.of(23, 15, 30), fromString);

        // 2. When the source object is not a String the supplied Converter must be used.
        Converter mockConverter = Mockito.mock(Converter.class);
        Object nonStringInput = new Object();                     // any non‑String value
        LocalTime expected = LocalTime.of(1, 2, 3);               // value the mock will return

        // Configure the mock to return the expected LocalTime for the given input.
        Mockito.when(mockConverter.convert(nonStringInput, LocalTime.class)).thenReturn(expected);

        LocalTime fromObject = StringConversions.toLocalTime(nonStringInput, mockConverter);
        assertSame("Converter's result should be returned unchanged", expected, fromObject);

        // Verify that the converter was actually invoked with the correct arguments.
        Mockito.verify(mockConverter).convert(nonStringInput, LocalTime.class);
    }
}
