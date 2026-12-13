package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharacterConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.util.concurrent.atomic.AtomicInteger;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class CharacterConversions_toAtomicInteger_9_STest {

    @Test
    public void testToAtomicInteger() {
        // ----- Scenario 1: conversion delegated to a custom Converter -----------------
        // Create a mock Converter that knows how to turn a String into an AtomicInteger
        Converter mockConverter = mock(Converter.class);
        when(mockConverter.convert("42", AtomicInteger.class)).thenReturn(new AtomicInteger(42));

        // Call the method under test
        AtomicInteger fromString = CharacterConversions.toAtomicInteger("42", mockConverter);

        // Verify the result is the expected AtomicInteger
        assertNotNull("Result should not be null", fromString);
        assertEquals("AtomicInteger value should match converted value", 42, fromString.get());

        // Verify that the mock Converter was actually used
        verify(mockConverter, times(1)).convert("42", AtomicInteger.class);

        // ----- Scenario 2: direct conversion of a numeric type without using the Converter -----
        // When the source object is already a Number, the method should create an AtomicInteger
        // directly and should not invoke the Converter.
        reset(mockConverter); // clear previous interactions

        Integer sourceInt = 7;
        AtomicInteger fromInteger = CharacterConversions.toAtomicInteger(sourceInt, mockConverter);

        assertNotNull("Result should not be null for Integer source", fromInteger);
        assertEquals("AtomicInteger value should equal the Integer source value", 7, fromInteger.get());

        // The converter should not be called for a direct numeric conversion
        verifyNoInteractions(mockConverter);
    }
}
