package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharacterConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigDecimal;
import org.mockito.Mockito;

/**
 * Tests for {@link CharacterConversions#toBigDecimal(Object, Converter)}.
 */
public class CharacterConversions_toBigDecimal_13_STest {

    @Test
    public void testToBigDecimal() {
        // Simple character conversion – the character '9' is converted to its Unicode code point (57)
        BigDecimal fromChar = CharacterConversions.toBigDecimal('9', null);
        assertEquals(new BigDecimal("57"), fromChar);

        // String conversion – a numeric string should be parsed correctly
        BigDecimal fromString = CharacterConversions.toBigDecimal("12.34", null);
        assertEquals(new BigDecimal("12.34"), fromString);

        // Number conversion – an Integer should be turned into a matching BigDecimal
        BigDecimal fromInteger = CharacterConversions.toBigDecimal(Integer.valueOf(7), null);
        assertEquals(new BigDecimal("7"), fromInteger);

        // Null handling – a null source should result in a null return value
        assertNull(CharacterConversions.toBigDecimal(null, null));

        // Delegation to a Converter for an unsupported type.
        // Create a dummy type that CharacterConversions does not handle directly.
        class UnsupportedType { }

        // Mock a Converter that will be asked to perform the conversion.
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(Mockito.any(), Mockito.eq(BigDecimal.class)))
               .thenReturn(new BigDecimal("99"));

        BigDecimal fromUnsupported = CharacterConversions.toBigDecimal(new UnsupportedType(), mockConverter);
        assertEquals(new BigDecimal("99"), fromUnsupported);

        // Verify that the mock Converter was indeed invoked.
        Mockito.verify(mockConverter).convert(Mockito.any(), Mockito.eq(BigDecimal.class));
    }
}
