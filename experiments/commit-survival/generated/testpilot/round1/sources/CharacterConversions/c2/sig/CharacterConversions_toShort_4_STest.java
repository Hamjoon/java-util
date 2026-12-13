package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharacterConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link CharacterConversions#toShort(Object, Converter)}.
 */
public class CharacterConversions_toShort_4_STest {

    @Test
    public void testToShort() {
        // Create a mock Converter – it will be used only for the delegation case.
        Converter converter = Mockito.mock(Converter.class);

        // --------------------------------------------------------------------
        // Direct conversion cases – the method should handle these without
        // delegating to the supplied Converter.
        // --------------------------------------------------------------------
        // Character → short (Unicode value of 'A' is 65)
        assertEquals((short) 65, CharacterConversions.toShort('A', converter));

        // Short (already the target type) → short
        assertEquals((short) 123, CharacterConversions.toShort((short) 123, converter));

        // Integer → short (value fits in short range)
        assertEquals((short) 200, CharacterConversions.toShort(Integer.valueOf(200), converter));

        // String containing a numeric value → short
        assertEquals((short) 456, CharacterConversions.toShort("456", converter));

        // --------------------------------------------------------------------
        // Delegation case – an object type that CharacterConversions does not
        // handle directly should be passed to the supplied Converter.
        // --------------------------------------------------------------------
        // Arrange the mock to return a specific short when asked to convert Boolean.TRUE.
        Mockito.when(converter.convert(Boolean.TRUE, Short.class)).thenReturn((short) 1);

        // Invoke the method; it should delegate to the mock Converter.
        short result = CharacterConversions.toShort(Boolean.TRUE, converter);
        assertEquals((short) 1, result);

        // Verify that the mock Converter was indeed called with the expected arguments.
        Mockito.verify(converter).convert(Boolean.TRUE, Short.class);
    }
}
