package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharArrayConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;
import java.nio.CharBuffer;

public class CharArrayConversions_toStringBuilder_5_SBTest {

    @Test
    public void testToStringBuilder() {
        // ----- Scenario 1: direct conversion of a char[] (no Converter needed) -----
        char[] input = new char[]{'h', 'e', 'l', 'l', 'o'};
        StringBuilder sb = CharArrayConversions.toStringBuilder(input, null);
        assertNotNull("Resulting StringBuilder should not be null", sb);
        assertEquals("StringBuilder content should match the input char array", "hello", sb.toString());

        // ----- Scenario 2: conversion of an arbitrary object via a mocked Converter -----
        Object dummy = new Object();
        Converter mockConverter = Mockito.mock(Converter.class);
        CharBuffer expectedBuffer = CharBuffer.wrap(new char[]{'a', 'b', 'c'});

        // Stub the converter to return the prepared CharBuffer when asked for a CharBuffer conversion
        Mockito.when(mockConverter.convert(dummy, CharBuffer.class)).thenReturn(expectedBuffer);

        StringBuilder sbFromMock = CharArrayConversions.toStringBuilder(dummy, mockConverter);
        assertNotNull("Resulting StringBuilder from mock should not be null", sbFromMock);
        assertEquals("StringBuilder should contain the characters supplied by the mock converter",
                     "abc", sbFromMock.toString());

        // Verify that the converter was invoked exactly once with the expected arguments
        Mockito.verify(mockConverter, Mockito.times(1)).convert(dummy, CharBuffer.class);
    }
}
