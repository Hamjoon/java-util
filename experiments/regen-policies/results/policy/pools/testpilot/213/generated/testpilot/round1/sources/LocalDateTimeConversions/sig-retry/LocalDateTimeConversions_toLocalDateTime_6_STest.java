package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.LocalDateTime;

import static org.junit.Assert.*;

public class LocalDateTimeConversions_toLocalDateTime_6_STest {

    @Test
    public void testToLocalDateTime() {
        // 1️⃣ Direct conversion when the input is already a LocalDateTime (no custom Converter)
        LocalDateTime expected = LocalDateTime.of(2022, 3, 4, 10, 20, 30);
        LocalDateTime actual = LocalDateTimeConversions.toLocalDateTime(expected, null);
        assertEquals("When the input is already a LocalDateTime, the same instance should be returned",
                     expected, actual);

        // 2️⃣ When a Converter is supplied, the method should delegate to it.
        //    We mock a Converter that pretends to convert any input to a fixed LocalDateTime.
        Converter mockConverter = Mockito.mock(Converter.class);
        LocalDateTime delegatedResult = LocalDateTime.of(2021, 5, 20, 12, 34, 56);
        Mockito.when(mockConverter.convert(Mockito.any(), Mockito.eq(LocalDateTime.class)))
               .thenReturn(delegatedResult);

        // The actual input value is irrelevant because the mock always returns the same result.
        Object dummyInput = new Object();
        LocalDateTime actualFromConverter = LocalDateTimeConversions.toLocalDateTime(dummyInput, mockConverter);
        assertEquals("When a Converter is provided, toLocalDateTime should return the Converter's result",
                     delegatedResult, actualFromConverter);

        // Verify that the mock was indeed invoked with the correct target class.
        Mockito.verify(mockConverter).convert(dummyInput, LocalDateTime.class);
    }
}
