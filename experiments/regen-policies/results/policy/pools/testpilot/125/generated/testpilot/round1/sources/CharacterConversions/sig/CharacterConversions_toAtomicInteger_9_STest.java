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
        // Integer input
        AtomicInteger ai1 = CharacterConversions.toAtomicInteger(Integer.valueOf(42), null);
        assertNotNull(ai1);
        assertEquals(42, ai1.get());

        // String input
        AtomicInteger ai2 = CharacterConversions.toAtomicInteger("123", null);
        assertNotNull(ai2);
        assertEquals(123, ai2.get());

        // Character digit input
        AtomicInteger ai3 = CharacterConversions.toAtomicInteger('5', null);
        assertNotNull(ai3);
        assertEquals(5, ai3.get());

        // Null input
        AtomicInteger ai4 = CharacterConversions.toAtomicInteger(null, null);
        assertNull(ai4);

        // Unsupported type should delegate to the provided Converter
        Converter mockConverter = Mockito.mock(Converter.class);
        AtomicInteger expected = new AtomicInteger(7);
        Mockito.when(mockConverter.convert(Mockito.eq(Boolean.TRUE), Mockito.eq(AtomicInteger.class)))
               .thenReturn(expected);

        AtomicInteger ai5 = CharacterConversions.toAtomicInteger(Boolean.TRUE, mockConverter);
        assertSame(expected, ai5);
        Mockito.verify(mockConverter).convert(Boolean.TRUE, AtomicInteger.class);
    }
}
