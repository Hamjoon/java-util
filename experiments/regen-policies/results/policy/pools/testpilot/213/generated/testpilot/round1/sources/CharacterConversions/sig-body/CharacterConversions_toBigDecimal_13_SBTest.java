package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharacterConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigDecimal;
import org.mockito.Mockito;

public class CharacterConversions_toBigDecimal_13_SBTest {

    @Test
    public void testToBigDecimal() {
        // Arrange
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act & Assert – regular character conversion
        BigDecimal resultA = CharacterConversions.toBigDecimal('A', mockConverter);
        assertEquals(BigDecimal.valueOf((int) 'A'), resultA);

        // Act & Assert – numeric character conversion
        BigDecimal result5 = CharacterConversions.toBigDecimal('5', mockConverter);
        assertEquals(BigDecimal.valueOf((int) '5'), result5);

        // Verify that the Converter argument is not used by the method
        Mockito.verifyZeroInteractions(mockConverter);

        // Act & Assert – null input should throw NullPointerException
        try {
            CharacterConversions.toBigDecimal(null, mockConverter);
            fail("Expected NullPointerException when input is null");
        } catch (NullPointerException expected) {
            // expected exception
        }
    }
}
