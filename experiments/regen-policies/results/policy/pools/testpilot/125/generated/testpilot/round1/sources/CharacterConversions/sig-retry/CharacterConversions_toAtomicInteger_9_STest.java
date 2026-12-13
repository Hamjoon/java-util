package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharacterConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.concurrent.atomic.AtomicInteger;

public class CharacterConversions_toAtomicInteger_9_STest {

    @Test
    public void testToAtomicInteger() {
        // String input – should be handled directly by the method
        AtomicInteger aiString = CharacterConversions.toAtomicInteger("123", null);
        assertNotNull(aiString);
        assertEquals(123, aiString.get());

        // Character digit input – should be handled directly by the method
        AtomicInteger aiChar = CharacterConversions.toAtomicInteger('5', null);
        assertNotNull(aiChar);
        assertEquals(5, aiChar.get());

        // Null input – should return null
        AtomicInteger aiNull = CharacterConversions.toAtomicInteger(null, null);
        assertNull(aiNull);

        // Unsupported types (e.g., Integer, Boolean) should be delegated to the provided Converter
        Converter mockConverter = Mockito.mock(Converter.class);

        // Integer delegation
        AtomicInteger expectedFromInt = new AtomicInteger(42);
        Mockito.when(mockConverter.convert(Mockito.eq(Integer.valueOf(42)), Mockito.eq(AtomicInteger.class)))
               .thenReturn(expectedFromInt);
        AtomicInteger aiFromInt = CharacterConversions.toAtomicInteger(Integer.valueOf(42), mockConverter);
        assertSame(expectedFromInt, aiFromInt);
        Mockito.verify(mockConverter).convert(Integer.valueOf(42), AtomicInteger.class);

        // Boolean delegation
        AtomicInteger expectedFromBool = new AtomicInteger(7);
        Mockito.when(mockConverter.convert(Mockito.eq(Boolean.TRUE), Mockito.eq(AtomicInteger.class)))
               .thenReturn(expectedFromBool);
        AtomicInteger aiFromBool = CharacterConversions.toAtomicInteger(Boolean.TRUE, mockConverter);
        assertSame(expectedFromBool, aiFromBool);
        Mockito.verify(mockConverter).convert(Boolean.TRUE, AtomicInteger.class);
    }
}
