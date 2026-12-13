package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharacterConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.math.BigDecimal;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

public class CharacterConversions_toBigDecimal_13_STest {

    @Test
    public void testToBigDecimal() {
        // Arrange
        Converter mockConverter = Mockito.mock(Converter.class);

        // Mock behavior for non‑Character inputs
        BigDecimal stringResult = new BigDecimal("123.45");
        BigDecimal intResult = new BigDecimal("10");
        Mockito.when(mockConverter.convert("123.45", BigDecimal.class)).thenReturn(stringResult);
        Mockito.when(mockConverter.convert(10, BigDecimal.class)).thenReturn(intResult);

        // Act & Assert

        // 1. Character conversion – the implementation returns the character's code point
        BigDecimal fromChar = CharacterConversions.toBigDecimal('5', mockConverter);
        assertThat(fromChar, is(equalTo(BigDecimal.valueOf('5')))); // '5' == 53

        // Verify that the converter was NOT used for the character case
        Mockito.verify(mockConverter, Mockito.never())
               .convert(Mockito.eq('5'), Mockito.any(Class.class));

        // 2. String conversion – should delegate to the supplied Converter
        BigDecimal fromString = CharacterConversions.toBigDecimal("123.45", mockConverter);
        assertThat(fromString, is(sameInstance(stringResult)));

        // 3. Integer conversion – should delegate to the supplied Converter
        BigDecimal fromInt = CharacterConversions.toBigDecimal(10, mockConverter);
        assertThat(fromInt, is(sameInstance(intResult)));

        // 4. Null input – should return null without invoking the converter
        assertNull(CharacterConversions.toBigDecimal(null, mockConverter));
        // Verify that the converter was never called for the null case
        Mockito.verify(mockConverter, Mockito.never())
               .convert(Mockito.isNull(), Mockito.any(Class.class));
    }
}
