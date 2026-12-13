package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.Assert.*;

public class MapConversions_toAtomicInteger_15_STest {

    @Test
    public void testToAtomicInteger() {
        // Create a mock Converter – it should not be used for the simple cases.
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1. Convert from an Integer – expect a new AtomicInteger with the same int value.
        AtomicInteger fromInt = MapConversions.toAtomicInteger(7, mockConverter);
        assertNotNull("Result should not be null for Integer input", fromInt);
        assertEquals("AtomicInteger value should match Integer input", 7, fromInt.get());
        Mockito.verifyZeroInteractions(mockConverter);
        Mockito.reset(mockConverter);

        // 2. Convert from a numeric String – expect a new AtomicInteger with the parsed value.
        AtomicInteger fromString = MapConversions.toAtomicInteger("12", mockConverter);
        assertNotNull("Result should not be null for String input", fromString);
        assertEquals("AtomicInteger value should match parsed String", 12, fromString.get());
        Mockito.verifyZeroInteractions(mockConverter);
        Mockito.reset(mockConverter);

        // 3. Pass an existing AtomicInteger – the same instance should be returned.
        AtomicInteger original = new AtomicInteger(20);
        AtomicInteger fromAtomic = MapConversions.toAtomicInteger(original, mockConverter);
        assertSame("Should return the original AtomicInteger instance", original, fromAtomic);
        Mockito.verifyZeroInteractions(mockConverter);
        Mockito.reset(mockConverter);

        // 4. Null input – should return null.
        assertNull("Null input should produce null output", MapConversions.toAtomicInteger(null, mockConverter));
        Mockito.verifyZeroInteractions(mockConverter);
        Mockito.reset(mockConverter);

        // 5. An object that cannot be directly converted – the Converter should be invoked.
        Object customObject = new Object();
        AtomicInteger expected = new AtomicInteger(99);
        Mockito.when(mockConverter.convert(customObject, AtomicInteger.class)).thenReturn(expected);

        AtomicInteger fromCustom = MapConversions.toAtomicInteger(customObject, mockConverter);
        assertSame("Result should be the instance returned by the Converter", expected, fromCustom);
        Mockito.verify(mockConverter).convert(customObject, AtomicInteger.class);
    }
}
