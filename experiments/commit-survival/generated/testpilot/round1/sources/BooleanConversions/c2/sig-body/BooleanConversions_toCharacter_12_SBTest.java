package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BooleanConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class BooleanConversions_toCharacter_12_SBTest {

    @Test
    public void testToCharacter() {
        // Arrange – mock the Converter and its options
        Converter converter = Mockito.mock(Converter.class);
        ConverterOptions options = Mockito.mock(ConverterOptions.class);
        Mockito.when(converter.getOptions()).thenReturn(options);
        Mockito.when(options.trueChar()).thenReturn('Y');
        Mockito.when(options.falseChar()).thenReturn('N');

        // Act & Assert – true value
        char trueResult = BooleanConversions.toCharacter(Boolean.TRUE, converter);
        assertEquals('Y', trueResult);

        // Act & Assert – false value
        char falseResult = BooleanConversions.toCharacter(Boolean.FALSE, converter);
        assertEquals('N', falseResult);

        // Act & Assert – non‑Boolean input should cause a ClassCastException
        try {
            BooleanConversions.toCharacter("not a boolean", converter);
            fail("Expected ClassCastException when converting a non‑Boolean value");
        } catch (ClassCastException expected) {
            // expected exception
        }
    }
}
