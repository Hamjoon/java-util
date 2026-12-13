package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.AtomicBooleanConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Tests for {@link AtomicBooleanConversions#toCharacter(Object, Converter)}.
 */
public class AtomicBooleanConversions_toCharacter_11_SBTest {

    @Test
    public void testToCharacter() {
        // Arrange – mock the Converter and its options
        Converter mockConverter = Mockito.mock(Converter.class);
        ConverterOptions mockOptions = Mockito.mock(ConverterOptions.class);
        Mockito.when(mockConverter.getOptions()).thenReturn(mockOptions);
        Mockito.when(mockOptions.trueChar()).thenReturn('Y');
        Mockito.when(mockOptions.falseChar()).thenReturn('N');

        // Act & Assert – true value should map to trueChar
        Character trueResult = AtomicBooleanConversions.toCharacter(new AtomicBoolean(true), mockConverter);
        assertEquals(Character.valueOf('Y'), trueResult);

        // Act & Assert – false value should map to falseChar
        Character falseResult = AtomicBooleanConversions.toCharacter(new AtomicBoolean(false), mockConverter);
        assertEquals(Character.valueOf('N'), falseResult);
    }
}
