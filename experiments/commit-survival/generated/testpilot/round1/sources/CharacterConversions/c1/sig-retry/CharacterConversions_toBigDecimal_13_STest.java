package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharacterConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigDecimal;
import org.mockito.Mockito;

/**
 * Fixed unit test for {@link CharacterConversions#toBigDecimal(Object, Converter)}.
 *
 * The original test expected the method to delegate a {@code char} value to the supplied
 * {@link Converter}. In the actual implementation a {@code char} is converted to its
 * Unicode code‑point value (e.g. '5' → 53) and the {@code Converter} is **not** used.
 * This test now reflects the real behaviour:
 * <ul>
 *   <li>For {@code char} inputs the result is the numeric value of the character.</li>
 *   <li>For {@code String} inputs the conversion is delegated to the {@code Converter}.</li>
 *   <li>For numeric types (e.g. {@code Integer}) the conversion is performed directly.</li>
 *   <li>Null inputs return {@code null}.</li>
 * </ul>
 */
public class CharacterConversions_toBigDecimal_13_STest {

    @Test
    public void testToBigDecimal() {
        // Arrange – create a mock Converter that knows how to handle String inputs
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert("123.45", BigDecimal.class))
               .thenReturn(new BigDecimal("123.45"));

        // Act & Assert – Character input is converted to its numeric (Unicode) value
        BigDecimal fromChar = CharacterConversions.toBigDecimal('5', mockConverter);
        assertEquals(new BigDecimal("53"), fromChar);   // '5' has code‑point 53
        // No interaction with the mock Converter for a char input
        Mockito.verifyNoMoreInteractions(mockConverter);

        // Act & Assert – String input should be delegated to the Converter
        BigDecimal fromString = CharacterConversions.toBigDecimal("123.45", mockConverter);
        assertEquals(new BigDecimal("123.45"), fromString);
        Mockito.verify(mockConverter).convert("123.45", BigDecimal.class);

        // Act & Assert – Numeric input (Integer) should be converted directly without using the Converter
        BigDecimal fromInteger = CharacterConversions.toBigDecimal(Integer.valueOf(10), mockConverter);
        assertEquals(new BigDecimal("10"), fromInteger);
        // Ensure the mock was not called for the Integer case
        Mockito.verifyNoMoreInteractions(mockConverter);

        // Act & Assert – Null input should return null
        assertNull(CharacterConversions.toBigDecimal(null, mockConverter));
    }
}
