package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import java.nio.CharBuffer;
import java.nio.charset.StandardCharsets;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Fixed test for {@link ByteArrayConversions#toCharBuffer(Object, Converter)}.
 *
 * The original test failed with a NPE because the mocked {@link Converter}
 * returned {@code null} for {@code getOptions()}, and the implementation
 * accesses {@code getOptions().getCharset()}.  This version supplies a
 * non‑null {@link ConverterOptions} with a UTF‑8 charset and also
 * isolates the two scenarios so that interactions from the first scenario
 * do not affect the verification of the second.
 */
public class ByteArrayConversions_toCharBuffer_3_STest {

    @Test
    public void testToCharBuffer() {
        // ----- Scenario 1: conversion from a byte[] using a mocked Converter -----
        byte[] sourceBytes = "hello world".getBytes(StandardCharsets.UTF_8);
        Converter mockConverter = Mockito.mock(Converter.class);

        // Provide a non‑null ConverterOptions with a charset to avoid NPE.
        ConverterOptions options = new ConverterOptions();
        options.setCharset(StandardCharsets.UTF_8);
        Mockito.when(mockConverter.getOptions()).thenReturn(options);

        CharBuffer expectedBuffer = CharBuffer.wrap("hello world");
        // Mock the conversion of the exact byte[] to CharBuffer.
        Mockito.when(mockConverter.convert(Mockito.eq(sourceBytes), Mockito.eq(CharBuffer.class)))
               .thenReturn(expectedBuffer);

        // Invoke the method under test.
        CharBuffer actualBuffer = ByteArrayConversions.toCharBuffer(sourceBytes, mockConverter);

        // Verify that the returned CharBuffer is exactly the one supplied by the mock.
        assertSame("The CharBuffer returned should be the one provided by the Converter mock",
                   expectedBuffer, actualBuffer);

        // Verify that the mock was used exactly once for this scenario.
        Mockito.verify(mockConverter, Mockito.times(1))
               .convert(Mockito.eq(sourceBytes), Mockito.eq(CharBuffer.class));

        // Reset interactions so the next scenario can be verified independently.
        Mockito.reset(mockConverter);
        // Re‑stub getOptions() after reset (reset clears all stubbings).
        Mockito.when(mockConverter.getOptions()).thenReturn(options);

        // ----- Scenario 2: the input is already a CharBuffer (no conversion needed) -----
        CharBuffer preExisting = CharBuffer.wrap("already a CharBuffer");
        CharBuffer resultBuffer = ByteArrayConversions.toCharBuffer(preExisting, mockConverter);

        // The method should return the same instance without invoking the converter.
        assertSame("When the source is already a CharBuffer, the same instance must be returned",
                   preExisting, resultBuffer);

        // Ensure the mock converter was not called for the CharBuffer case.
        Mockito.verifyNoInteractions(mockConverter);
    }
}
