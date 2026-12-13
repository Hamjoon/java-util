package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class StringConversions_toString_44_SUTest {

    @Test
    public void testToString() {
        // Case 1: the input is already a String – the converter must not be invoked.
        Converter mockConverterForString = Mockito.mock(Converter.class);
        String alreadyString = "alreadyString";
        String resultString = StringConversions.toString(alreadyString, mockConverterForString);
        assertEquals("alreadyString", resultString);
        // No interaction with the mock because the value is already a String.
        Mockito.verifyZeroInteractions(mockConverterForString);

        // Case 2: the input is not a String – the converter should be used to produce a String.
        Converter mockConverterForObject = Mockito.mock(Converter.class);
        Integer input = 123;
        Mockito.when(mockConverterForObject.convert(Mockito.eq(input), Mockito.eq(String.class)))
               .thenReturn("converted-123");

        String resultObject = StringConversions.toString(input, mockConverterForObject);
        assertEquals("converted-123", resultObject);
        // Verify that the converter was called exactly once with the expected arguments.
        Mockito.verify(mockConverterForObject, Mockito.times(1))
               .convert(input, String.class);
    }
}
