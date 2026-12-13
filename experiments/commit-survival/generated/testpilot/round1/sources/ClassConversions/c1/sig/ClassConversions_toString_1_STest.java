package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ClassConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import static org.mockito.Mockito.*;

public class ClassConversions_toString_1_STest {

    @Test
    public void testToString() {
        // Create a mock Converter
        Converter mockConverter = mock(Converter.class);

        // Stub the convert method to return a fixed string for any non‑String input
        when(mockConverter.convert(any(), eq(String.class))).thenReturn("converted");

        // ---------- Scenario 1: non‑String object ----------
        Integer nonStringInput = 42;
        String resultFromNonString = ClassConversions.toString(nonStringInput, mockConverter);
        assertEquals("converted", resultFromNonString);
        // Verify that the converter was invoked exactly once with the correct arguments
        verify(mockConverter, times(1)).convert(nonStringInput, String.class);
        reset(mockConverter); // reset interactions for the next scenario

        // ---------- Scenario 2: input already a String ----------
        String stringInput = "already a string";
        String resultFromString = ClassConversions.toString(stringInput, mockConverter);
        assertEquals(stringInput, resultFromString);
        // Converter should not be called when the input is already a String
        verifyZeroInteractions(mockConverter);
        reset(mockConverter);

        // ---------- Scenario 3: null input ----------
        String resultFromNull = ClassConversions.toString(null, mockConverter);
        assertNull(resultFromNull);
        // Converter should not be called for null input either
        verifyZeroInteractions(mockConverter);
    }
}
