package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link MapConversions#toDouble(Object, Converter)}.
 *
 * NOTE: The current implementation of {@code MapConversions.toDouble} throws a
 * {@link NullPointerException} when the input value is {@code null}.  This test
 * therefore does not include a null‑input assertion – it focuses on the
 * supported non‑null conversion paths.
 */
public class MapConversions_toDouble_7_STest {

    @Test
    public void testToDouble() {
        // Arrange – a mock Converter that should never be invoked for the simple cases we test
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act & Assert – Integer is converted to its double representation
        Double fromInt = MapConversions.toDouble(Integer.valueOf(10), mockConverter);
        assertEquals("Integer 10 should become Double 10.0", Double.valueOf(10.0), fromInt);

        // Act & Assert – Double is returned unchanged (but as a Double object)
        Double fromDouble = MapConversions.toDouble(Double.valueOf(3.14), mockConverter);
        assertEquals("Double 3.14 should be unchanged", Double.valueOf(3.14), fromDouble);

        // Act & Assert – numeric String is parsed to Double
        Double fromString = MapConversions.toDouble("2.718", mockConverter);
        assertEquals("String \"2.718\" should be parsed to Double 2.718", Double.valueOf(2.718), fromString);

        // Verify that the mock Converter was never used – the method should handle these cases itself
        Mockito.verifyNoInteractions(mockConverter);
    }
}
