package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BooleanConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link BooleanConversions#toCharacter(Object, Converter)}.
 */
public class BooleanConversions_toCharacter_12_SBTest {

    @Test
    public void testToCharacter() {
        // Arrange: mock the Converter and its options
        Converter converter = Mockito.mock(Converter.class);
        ConverterOptions options = Mockito.mock(ConverterOptions.class);
        Mockito.when(converter.getOptions()).thenReturn(options);
        Mockito.when(options.trueChar()).thenReturn('Y');
        Mockito.when(options.falseChar()).thenReturn('N');

        // Act & Assert: true value should map to trueChar
        char trueResult = BooleanConversions.toCharacter(Boolean.TRUE, converter);
        assertEquals('Y', trueResult);
        // false value should map to falseChar
        char falseResult = BooleanConversions.toCharacter(Boolean.FALSE, converter);
        assertEquals('N', falseResult);

        // Verify that the correct option methods were consulted
        Mockito.verify(options).trueChar();
        Mockito.verify(options).falseChar();
    }
}
