package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.time.LocalDate;

public class LocalDateConversions_toString_14_STest {

    @Test
    public void testToString() {
        // Arrange: a LocalDate instance and a mock Converter
        LocalDate date = LocalDate.of(2023, 5, 17);
        Converter converter = Mockito.mock(Converter.class);

        // Act: convert the LocalDate to a String
        String result = LocalDateConversions.toString(date, converter);

        // Assert: the ISO‑8601 representation is returned and the converter is never used
        assertEquals("2023-05-17", result);
        Mockito.verifyNoInteractions(converter);

        // Additional scenario: when the input is already a CharSequence the same instance should be returned
        String alreadyString = "2024-01-01";
        String result2 = LocalDateConversions.toString(alreadyString, converter);
        assertSame(alreadyString, result2);
        // The mock converter should still have no interactions
        Mockito.verifyNoInteractions(converter);
    }
}
