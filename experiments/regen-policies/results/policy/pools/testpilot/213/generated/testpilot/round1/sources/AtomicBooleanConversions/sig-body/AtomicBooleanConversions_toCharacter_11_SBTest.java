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
        Mockito.when(mockOptions.trueChar()).thenReturn('T');
        Mockito.when(mockOptions.falseChar()).thenReturn('F');

        // Act – true value
        AtomicBoolean trueAb = new AtomicBoolean(true);
        Character trueResult = AtomicBooleanConversions.toCharacter(trueAb, mockConverter);

        // Assert – true maps to trueChar
        assertEquals(Character.valueOf('T'), trueResult);

        // Act – false value
        AtomicBoolean falseAb = new AtomicBoolean(false);
        Character falseResult = AtomicBooleanConversions.toCharacter(falseAb, mockConverter);

        // Assert – false maps to falseChar
        assertEquals(Character.valueOf('F'), falseResult);
    }
}
