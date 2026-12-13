package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import java.util.concurrent.atomic.AtomicBoolean;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.mockito.Mockito.*;

public class MapConversions_toAtomicBoolean_17_STest {

    @Test
    public void testToAtomicBoolean() {
        // ----- scenario 1: conversion via Converter -----
        Converter mockConverter = mock(Converter.class);
        // mock conversion of a String to Boolean
        when(mockConverter.convert("true", Boolean.class)).thenReturn(Boolean.TRUE);
        when(mockConverter.convert("false", Boolean.class)).thenReturn(Boolean.FALSE);
        when(mockConverter.convert(null, Boolean.class)).thenReturn(null);

        // conversion of a true string
        AtomicBoolean resultTrue = MapConversions.toAtomicBoolean("true", mockConverter);
        assertNotNull("Result should not be null for \"true\" input", resultTrue);
        assertTrue("AtomicBoolean should hold true", resultTrue.get());

        // conversion of a false string
        AtomicBoolean resultFalse = MapConversions.toAtomicBoolean("false", mockConverter);
        assertNotNull("Result should not be null for \"false\" input", resultFalse);
        assertFalse("AtomicBoolean should hold false", resultFalse.get());

        // conversion of a null input – expected to be null (per MapConversions contract)
        AtomicBoolean resultNull = MapConversions.toAtomicBoolean(null, mockConverter);
        assertNull("Result should be null when input is null", resultNull);

        // ----- scenario 2: already an AtomicBoolean instance -----
        AtomicBoolean original = new AtomicBoolean(true);
        AtomicBoolean returned = MapConversions.toAtomicBoolean(original, mockConverter);
        // Should return the same instance without invoking the converter
        assertSame("When the source is already an AtomicBoolean, the same instance must be returned",
                original, returned);
        // Verify that the converter was never called for this path
        verifyNoMoreInteractions(mockConverter);
    }
}
