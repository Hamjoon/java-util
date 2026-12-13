package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharacterConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.math.BigDecimal;

public class CharacterConversions_toBigDecimal_13_STest {

    @Test
    public void testToBigDecimal() {
        // null input – delegate to a Converter that returns null
        Converter nullConverter = Mockito.mock(Converter.class);
        Mockito.when(nullConverter.convert(null, BigDecimal.class)).thenReturn(null);
        assertNull(CharacterConversions.toBigDecimal(null, nullConverter));

        // Character conversion – numeric value of the character
        BigDecimal fromChar = CharacterConversions.toBigDecimal('5', null);
        assertEquals(new BigDecimal("5"), fromChar);

        // String conversion – parses the string as a decimal
        BigDecimal fromString = CharacterConversions.toBigDecimal("123.45", null);
        assertEquals(new BigDecimal("123.45"), fromString);

        // Integer conversion – uses the integer's string representation
        BigDecimal fromInt = CharacterConversions.toBigDecimal(Integer.valueOf(10), null);
        assertEquals(new BigDecimal("10"), fromInt);

        // Already a BigDecimal – should be returned unchanged
        BigDecimal original = new BigDecimal("7.89");
        BigDecimal fromBigDecimal = CharacterConversions.toBigDecimal(original, null);
        assertEquals(original, fromBigDecimal);
        assertSame(original, fromBigDecimal);

        // Unsupported type – should delegate to the provided Converter
        class Foo {}
        Foo foo = new Foo();
        Converter mockConverter = Mockito.mock(Converter.class);
        BigDecimal expected = new BigDecimal("99.99");
        Mockito.when(mockConverter.convert(foo, BigDecimal.class)).thenReturn(expected);

        BigDecimal fromFoo = CharacterConversions.toBigDecimal(foo, mockConverter);
        assertSame(expected, fromFoo);
        Mockito.verify(mockConverter).convert(foo, BigDecimal.class);
    }
}
