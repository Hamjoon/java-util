package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharacterConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

/**
 * Tests for {@link CharacterConversions#toDouble(Object, Converter)}.
 */
public class CharacterConversions_toDouble_8_STest {

    @Test
    public void testToDouble_withStringThrowsClassCastException() {
        // The current implementation of CharacterConversions.toDouble expects a Character or Number.
        // Supplying a String results in a ClassCastException, which we verify here.
        Object stringNumber = "123.456";
        assertThrows(ClassCastException.class,
                () -> CharacterConversions.toDouble(stringNumber, null));
    }

    @Test
    public void testToDouble_withNumber() {
        // Direct conversion of a Number instance (Integer) without a custom Converter
        Object intNumber = Integer.valueOf(42);
        double resultFromInt = CharacterConversions.toDouble(intNumber, null);
        assertEquals(42.0, resultFromInt, 0.0);
    }

    @Test
    public void testToDouble_withCharacterDigit() {
        // Direct conversion of a Character that represents a digit
        Object charDigit = Character.valueOf('7');
        double resultFromChar = CharacterConversions.toDouble(charDigit, null);
        // Expected: the numeric value of the digit, not the Unicode code point
        assertEquals(7.0, resultFromChar, 0.0);
    }

    @Test
    public void testToDouble_withCustomConverter() {
        // When a custom Converter is supplied it should be used for conversion
        Converter mockConverter = Mockito.mock(Converter.class);
        // Simulate that the converter always returns 99.99 for any input when asked for Double
        Mockito.when(mockConverter.convert(Mockito.any(), Mockito.eq(Double.class)))
               .thenReturn(99.99);

        Object anyObject = new Object();
        double resultFromMock = CharacterConversions.toDouble(anyObject, mockConverter);
        assertEquals(99.99, resultFromMock, 0.0);

        // Verify that the mock was indeed invoked
        Mockito.verify(mockConverter, Mockito.atLeastOnce())
               .convert(Mockito.eq(anyObject), Mockito.eq(Double.class));
    }
}
