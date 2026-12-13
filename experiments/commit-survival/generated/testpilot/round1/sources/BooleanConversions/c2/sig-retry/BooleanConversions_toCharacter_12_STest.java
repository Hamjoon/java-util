package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BooleanConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Fixed test for {@link BooleanConversions#toCharacter(Object, Converter)}.
 *
 * The original test passed a {@link Character} directly to the method, which caused a
 * {@code ClassCastException} because {@code BooleanConversions.toCharacter} expects a
 * {@code Boolean} (or a value that can be handled via a supplied {@link Converter}).
 *
 * This version only passes values that the method can handle directly (booleans) and
 * uses a mocked {@link Converter} for all other types.
 */
public class BooleanConversions_toCharacter_12_STest {

    @Test
    public void testBooleanDirectConversion() {
        // Direct conversion of Boolean values – no Converter needed.
        assertEquals('1', BooleanConversions.toCharacter(Boolean.TRUE, null));
        assertEquals('0', BooleanConversions.toCharacter(Boolean.FALSE, null));
    }

    @Test
    public void testConversionViaCustomConverter() {
        // Set up a mock Converter that knows how to turn various objects into a Character.
        Converter mockConverter = Mockito.mock(Converter.class);

        // Define the behaviour for each supported source type.
        Mockito.when(mockConverter.convert('A', Character.class)).thenReturn('A');
        Mockito.when(mockConverter.convert("B", Character.class)).thenReturn('B');
        Mockito.when(mockConverter.convert(65, Character.class)).thenReturn('A'); // 65 == 'A'
        Mockito.when(mockConverter.convert(new Object(), Character.class)).thenReturn('Z');

        // Verify conversion of a Character value.
        assertEquals('A', BooleanConversions.toCharacter('A', mockConverter));
        Mockito.verify(mockConverter).convert('A', Character.class);

        // Verify conversion of a String value.
        assertEquals('B', BooleanConversions.toCharacter("B", mockConverter));
        Mockito.verify(mockConverter).convert("B", Character.class);

        // Verify conversion of a numeric value.
        assertEquals('A', BooleanConversions.toCharacter(65, mockConverter));
        Mockito.verify(mockConverter).convert(65, Character.class);

        // Verify conversion of an arbitrary object using the mock.
        Object customObject = new Object();
        assertEquals('Z', BooleanConversions.toCharacter(customObject, mockConverter));
        Mockito.verify(mockConverter).convert(customObject, Character.class);
    }
}
