package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharacterConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.atomic.AtomicLong;
import org.mockito.Mockito;

/**
 * Tests for {@link CharacterConversions#toAtomicLong(Object, Converter)}.
 */
public class CharacterConversions_toAtomicLong_10_STest {

    @Test
    public void testToAtomicLong() {
        // Arrange – create a mock Converter that pretends to convert any input to the Long value 42L
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(Mockito.any(), Mockito.eq(Long.class))).thenReturn(42L);

        // Act – invoke the method under test with a non‑null source object (a Character, not a String)
        Character source = 'Z';
        AtomicLong atomicResult = CharacterConversions.toAtomicLong(source, mockConverter);

        // Assert – the result should be a non‑null AtomicLong containing the mocked value
        assertNotNull("Result should not be null for non‑null input", atomicResult);
        assertEquals("AtomicLong should contain the value returned by the mock converter",
                     42L, atomicResult.get());

        // Verify that the converter was called with the expected arguments
        Mockito.verify(mockConverter).convert(source, Long.class);

        // Act – invoke the method with a null source object
        AtomicLong nullResult = CharacterConversions.toAtomicLong(null, mockConverter);

        // Assert – the method should return null when the source is null
        assertNull("Result should be null when the source object is null", nullResult);
    }
}
