package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import org.junit.Test;

import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class NumberConversions_toAtomicInteger_18_SBTest {

    @Test
    public void testToAtomicInteger() {
        // 1. Direct conversion from Integer (no converter needed)
        AtomicInteger aiFromInt = NumberConversions.toAtomicInteger(7, null);
        assertNotNull(aiFromInt);
        assertEquals(7, aiFromInt.get());

        // 2. Conversion from numeric String using a mocked Converter
        Converter mockConverter = mock(Converter.class);
        // String -> Integer conversion
        when(mockConverter.convert(eq("15"), eq(Integer.class))).thenReturn(15);
        // Custom object -> Integer conversion
        Object customObj = new Object(); // any non‑null object
        when(mockConverter.convert(eq(customObj), eq(Integer.class))).thenReturn(42);

        // String case
        AtomicInteger aiFromString = NumberConversions.toAtomicInteger("15", mockConverter);
        assertNotNull(aiFromString);
        assertEquals(15, aiFromString.get());

        // 3. Conversion using the same mocked Converter for a custom type
        AtomicInteger aiFromMock = NumberConversions.toAtomicInteger(customObj, mockConverter);
        assertNotNull(aiFromMock);
        assertEquals(42, aiFromMock.get());

        // Verify that the converter was invoked exactly once for each distinct input
        verify(mockConverter, times(1)).convert(eq("15"), eq(Integer.class));
        verify(mockConverter, times(1)).convert(eq(customObj), eq(Integer.class));
        verifyNoMoreInteractions(mockConverter);
    }
}
