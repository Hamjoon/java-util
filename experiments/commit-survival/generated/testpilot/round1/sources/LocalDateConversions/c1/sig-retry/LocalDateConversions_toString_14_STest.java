package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.time.LocalDate;

public class LocalDateConversions_toString_14_STest {

    @Test
    public void testToString() {
        // Arrange – a LocalDate instance and a mock Converter that should never be used
        LocalDate date = LocalDate.of(2023, 5, 17);
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act – convert the LocalDate to a String
        String isoString = LocalDateConversions.toString(date, mockConverter);

        // Assert – the result must be the ISO‑8601 representation and the converter must stay untouched
        assertEquals("2023-05-17", isoString);
        // Updated to the current Mockito API
        Mockito.verifyNoInteractions(mockConverter);

        // Additional edge‑case checks in the same test method

        // Null input should yield null
        assertNull(LocalDateConversions.toString(null, mockConverter));

        // A CharSequence (String) should be returned unchanged
        String input = "2022-12-31";
        String output = LocalDateConversions.toString(input, mockConverter);
        assertEquals(input, output);
    }
}
