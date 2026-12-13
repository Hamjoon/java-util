package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ByteArrayConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.nio.CharBuffer;
import java.nio.charset.StandardCharsets;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class ByteArrayConversions_toCharBuffer_3_STest {

    @Test
    public void testToCharBuffer() {
        // ----- Scenario 1: conversion from a byte[] using a mocked Converter -----
        byte[] sourceBytes = "hello world".getBytes(StandardCharsets.UTF_8);
        Converter mockConverter = Mockito.mock(Converter.class);
        CharBuffer expectedBuffer = CharBuffer.wrap("hello world");

        // Define the mock behavior: when the converter is asked to convert the exact byte[]
        // array to a CharBuffer, it returns the prepared CharBuffer.
        Mockito.when(mockConverter.convert(Mockito.eq(sourceBytes), Mockito.eq(CharBuffer.class)))
               .thenReturn(expectedBuffer);

        // Invoke the method under test.
        CharBuffer actualBuffer = ByteArrayConversions.toCharBuffer(sourceBytes, mockConverter);

        // Verify that the returned CharBuffer is exactly the one supplied by the mock.
        assertSame("The CharBuffer returned should be the one provided by the Converter mock",
                   expectedBuffer, actualBuffer);

        // ----- Scenario 2: the input is already a CharBuffer (no conversion needed) -----
        CharBuffer preExisting = CharBuffer.wrap("already a CharBuffer");
        CharBuffer resultBuffer = ByteArrayConversions.toCharBuffer(preExisting, mockConverter);

        // The method should return the same instance without invoking the converter.
        assertSame("When the source is already a CharBuffer, the same instance must be returned",
                   preExisting, resultBuffer);
        // Ensure the mock converter was not called for the CharBuffer case.
        Mockito.verifyNoMoreInteractions(mockConverter);
    }
}
