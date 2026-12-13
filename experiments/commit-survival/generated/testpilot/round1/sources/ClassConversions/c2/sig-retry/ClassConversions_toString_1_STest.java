package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ClassConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class ClassConversions_toString_1_STest {

    @Test
    public void testToString() {
        // ----- Case 1: non‑String object, converter should be used -----
        Converter mockConverter1 = Mockito.mock(Converter.class);
        Object nonString = new Object();
        // The Converter API is convert(Object source, Class<T> targetClass)
        Mockito.when(mockConverter1.convert(nonString, String.class)).thenReturn("converted");

        String result = ClassConversions.toString(nonString, mockConverter1);
        assertEquals("converted", result);
        Mockito.verify(mockConverter1, Mockito.times(1)).convert(nonString, String.class);

        // ----- Case 2: already a String, converter must NOT be invoked -----
        Converter mockConverter2 = Mockito.mock(Converter.class);
        String original = "alreadyString";

        String result2 = ClassConversions.toString(original, mockConverter2);
        assertSame("The original String instance should be returned unchanged", original, result2);
        // No interaction with the converter is expected
        Mockito.verifyNoInteractions(mockConverter2);
    }
}
