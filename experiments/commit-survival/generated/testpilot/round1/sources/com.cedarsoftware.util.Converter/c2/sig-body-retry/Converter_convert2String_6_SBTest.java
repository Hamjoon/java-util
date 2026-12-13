package com.cedarsoftware.util;

import com.cedarsoftware.util.convert.Convert;
import org.junit.Test;
import org.mockito.Mockito;
import org.mockito.ArgumentMatchers;

import java.lang.reflect.Field;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.eq;

public class Converter_convert2String_6_SBTest {

    @Test
    public void testConvert2String() throws Exception {
        // Save the original static instance so we can restore it after the test
        Field instanceField = Converter.class.getDeclaredField("instance");
        instanceField.setAccessible(true);
        Object originalInstance = instanceField.get(null);

        // Create a mock Convert that will be used by Converter.convert2String
        Convert mockConvert = Mockito.mock(Convert.class);
        // Use an explicit generic type for the Class matcher to avoid inference problems
        Mockito.when(mockConvert.convert(eq("hello"),
                ArgumentMatchers.<Class<String>>eq(String.class)))
                .thenReturn("mockedString");

        // Replace the static instance with our mock
        instanceField.set(null, mockConvert);
        try {
            // 1. Null input should return an empty string and must NOT invoke the mock
            String nullResult = Converter.convert2String(null);
            assertEquals("Null input should yield empty string", "", nullResult);
            Mockito.verify(mockConvert, Mockito.never())
                   .convert(Mockito.any(), Mockito.any());

            // 2. Non‑null input should be delegated to the mock and return its value
            String nonNullResult = Converter.convert2String("hello");
            assertEquals("Non‑null input should be delegated to Convert.convert",
                         "mockedString", nonNullResult);
            Mockito.verify(mockConvert, Mockito.times(1))
                   .convert(eq("hello"),
                            ArgumentMatchers.<Class<String>>eq(String.class));
        } finally {
            // Restore the original static instance to avoid side‑effects for other tests
            instanceField.set(null, originalInstance);
        }
    }
}
