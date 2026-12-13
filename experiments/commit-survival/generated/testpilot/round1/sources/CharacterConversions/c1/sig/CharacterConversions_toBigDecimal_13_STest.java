package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharacterConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigDecimal;
import org.mockito.Mockito;

public class CharacterConversions_toBigDecimal_13_STest {

    @Test
    public void testToBigDecimal() {
        // Arrange – create a mock Converter that knows how to handle Character and String inputs
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert('5', BigDecimal.class)).thenReturn(new BigDecimal("5"));
        Mockito.when(mockConverter.convert("123.45", BigDecimal.class)).thenReturn(new BigDecimal("123.45"));

        // Act & Assert – Character input should be delegated to the Converter
        BigDecimal fromChar = CharacterConversions.toBigDecimal('5', mockConverter);
        assertEquals(new BigDecimal("5"), fromChar);
        Mockito.verify(mockConverter).convert('5', BigDecimal.class);

        // Act & Assert – String input should also be delegated to the Converter
        BigDecimal fromString = CharacterConversions.toBigDecimal("123.45", mockConverter);
        assertEquals(new BigDecimal("123.45"), fromString);
        Mockito.verify(mockConverter).convert("123.45", BigDecimal.class);

        // Act & Assert – Numeric input (Integer) should be converted directly without using the Converter
        BigDecimal fromInteger = CharacterConversions.toBigDecimal(Integer.valueOf(10), mockConverter);
        assertEquals(new BigDecimal("10"), fromInteger);

        // Act & Assert – Null input should return null
        assertNull(CharacterConversions.toBigDecimal(null, mockConverter));
    }
}
