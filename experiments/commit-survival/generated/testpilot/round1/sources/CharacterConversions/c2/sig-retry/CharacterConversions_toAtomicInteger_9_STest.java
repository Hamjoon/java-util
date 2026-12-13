package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharacterConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.concurrent.atomic.AtomicInteger;

public class CharacterConversions_toAtomicInteger_9_STest {

    @Test
    public void testToAtomicInteger() {
        // Create a mock Converter – it will be used for the fallback cases (String and unknown object).
        Converter mockConverter = Mockito.mock(Converter.class);

        // Stub for String input – the method does not handle String directly, so it should delegate to the Converter.
        AtomicInteger stringResult = new AtomicInteger(123);
        Mockito.when(mockConverter.convert("123", AtomicInteger.class)).thenReturn(stringResult);

        // Stub for an arbitrary fallback object.
        Object fallbackObject = new Object();
        AtomicInteger fallbackResult = new AtomicInteger(999);
        Mockito.when(mockConverter.convert(fallbackObject, AtomicInteger.class)).thenReturn(fallbackResult);

        // 1. String input – should be delegated to the mock Converter.
        AtomicInteger fromString = CharacterConversions.toAtomicInteger("123", mockConverter);
        assertNotNull("String conversion should not return null", fromString);
        assertSame("String conversion should be delegated to the Converter", stringResult, fromString);
        Mockito.verify(mockConverter, Mockito.times(1))
                .convert("123", AtomicInteger.class);

        // 2. Number input (Integer) – handled directly by the method.
        AtomicInteger fromInteger = CharacterConversions.toAtomicInteger(Integer.valueOf(45), mockConverter);
        assertNotNull("Integer conversion should not return null", fromInteger);
        assertEquals("Integer 45 should convert to AtomicInteger with value 45", 45, fromInteger.get());

        // 3. Character input (numeric character) – handled directly by the method.
        AtomicInteger fromChar = CharacterConversions.toAtomicInteger('7', mockConverter);
        assertNotNull("Character conversion should not return null", fromChar);
        assertEquals("Character '7' should convert to AtomicInteger with value 7", 7, fromChar.get());

        // 4. Null input – should return null without invoking the converter.
        AtomicInteger fromNull = CharacterConversions.toAtomicInteger(null, mockConverter);
        assertNull("Null input should result in null output", fromNull);
        Mockito.verify(mockConverter, Mockito.never()).convert(Mockito.isNull(), Mockito.any());

        // 5. Fallback case – an object that the method cannot handle directly.
        AtomicInteger fromFallback = CharacterConversions.toAtomicInteger(fallbackObject, mockConverter);
        assertSame("Fallback conversion should delegate to the Converter and return its result",
                fallbackResult, fromFallback);
        Mockito.verify(mockConverter, Mockito.times(1))
                .convert(fallbackObject, AtomicInteger.class);
    }
}
