package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BooleanConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class BooleanConversions_toCharacter_12_SBTest {

    @Test
    public void testToCharacter() {
        // Arrange: mock the Converter and its options
        Converter converter = Mockito.mock(Converter.class);
        ConverterOptions options = Mockito.mock(ConverterOptions.class);
        Mockito.when(converter.getOptions()).thenReturn(options);
        Mockito.when(options.trueChar()).thenReturn('Y');
        Mockito.when(options.falseChar()).thenReturn('N');

        // Act & Assert: true Boolean returns the trueChar
        char trueResult = BooleanConversions.toCharacter(Boolean.TRUE, converter);
        assertEquals('Y', trueResult);

        // Act & Assert: false Boolean returns the falseChar
        char falseResult = BooleanConversions.toCharacter(Boolean.FALSE, converter);
        assertEquals('N', falseResult);

        // Act & Assert: non‑Boolean input should cause a ClassCastException
        try {
            BooleanConversions.toCharacter("not a boolean", converter);
            fail("Expected ClassCastException for non‑Boolean input");
        } catch (ClassCastException expected) {
            // expected exception
        }
    }
}
