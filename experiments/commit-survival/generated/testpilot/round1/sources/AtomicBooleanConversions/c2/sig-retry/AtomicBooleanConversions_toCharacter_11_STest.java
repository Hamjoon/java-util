package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.AtomicBooleanConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import java.util.concurrent.atomic.AtomicBoolean;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Fixed test for {@link AtomicBooleanConversions#toCharacter(Object, Converter)}.
 *
 * The original test failed with a {@code NullPointerException} because the
 * {@code Converter} mock did not provide a non‑null {@code ConverterOptions}
 * instance.  The conversion logic reads {@code options.trueChar()} and
 * {@code options.falseChar()}, so we must stub those calls.
 */
public class AtomicBooleanConversions_toCharacter_11_STest {

    @Test
    public void testToCharacter() {
        // Arrange – create a mock Converter that returns a mock ConverterOptions
        Converter mockConverter = Mockito.mock(Converter.class);
        ConverterOptions mockOptions = Mockito.mock(ConverterOptions.class);
        Mockito.when(mockConverter.getOptions()).thenReturn(mockOptions);
        // Define the characters that the conversion logic expects
        Mockito.when(mockOptions.trueChar()).thenReturn('T');
        Mockito.when(mockOptions.falseChar()).thenReturn('F');

        AtomicBoolean trueAtomic = new AtomicBoolean(true);
        AtomicBoolean falseAtomic = new AtomicBoolean(false);

        // Act – invoke the conversion method with various inputs
        Character resultTrueAtomic = AtomicBooleanConversions.toCharacter(trueAtomic, mockConverter);
        Character resultFalseAtomic = AtomicBooleanConversions.toCharacter(falseAtomic, mockConverter);
        Character resultTrueBoolean = AtomicBooleanConversions.toCharacter(Boolean.TRUE, mockConverter);
        Character resultFalseBoolean = AtomicBooleanConversions.toCharacter(Boolean.FALSE, mockConverter);
        Character resultNull = AtomicBooleanConversions.toCharacter(null, mockConverter);

        // Assert – verify the expected characters (or null) are returned
        assertEquals(Character.valueOf('T'), resultTrueAtomic);
        assertEquals(Character.valueOf('F'), resultFalseAtomic);
        assertEquals(Character.valueOf('T'), resultTrueBoolean);
        assertEquals(Character.valueOf('F'), resultFalseBoolean);
        assertNull(resultNull);
    }
}
