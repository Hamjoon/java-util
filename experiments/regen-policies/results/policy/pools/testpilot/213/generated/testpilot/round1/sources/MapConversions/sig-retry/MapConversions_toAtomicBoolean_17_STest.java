package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class MapConversions_toAtomicBoolean_17_STest {

    @Test
    public void testToAtomicBoolean_fromMap() {
        // ----- scenario 1: conversion via Converter using a Map -----
        Converter mockConverter = mock(Converter.class);
        // mock conversion of a String to Boolean
        when(mockConverter.convert("true", Boolean.class)).thenReturn(Boolean.TRUE);
        when(mockConverter.convert("false", Boolean.class)).thenReturn(Boolean.FALSE);
        when(mockConverter.convert(null, Boolean.class)).thenReturn(null);

        // map that contains a true string
        Map<String, Object> mapTrue = new HashMap<>();
        mapTrue.put("value", "true");
        AtomicBoolean resultTrue = MapConversions.toAtomicBoolean(mapTrue, mockConverter);
        assertNotNull("Result should not be null for \"true\" input", resultTrue);
        assertTrue("AtomicBoolean should hold true", resultTrue.get());

        // map that contains a false string
        Map<String, Object> mapFalse = new HashMap<>();
        mapFalse.put("value", "false");
        AtomicBoolean resultFalse = MapConversions.toAtomicBoolean(mapFalse, mockConverter);
        assertNotNull("Result should not be null for \"false\" input", resultFalse);
        assertFalse("AtomicBoolean should hold false", resultFalse.get());

        // map with a null value – expected to be null (per MapConversions contract)
        Map<String, Object> mapNull = new HashMap<>();
        mapNull.put("value", null);
        AtomicBoolean resultNull = MapConversions.toAtomicBoolean(mapNull, mockConverter);
        assertNull("Result should be null when map value is null", resultNull);

        // ----- scenario 2: source is already an AtomicBoolean (no map) -----
        AtomicBoolean original = new AtomicBoolean(true);
        AtomicBoolean returned = MapConversions.toAtomicBoolean(original, mockConverter);
        assertSame("When the source is already an AtomicBoolean, the same instance must be returned",
                original, returned);

        // Verify that the converter was only used for the three map look‑ups above
        verify(mockConverter, times(3)).convert(anyString(), eq(Boolean.class));
        verifyNoMoreInteractions(mockConverter);
    }
}
