package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.AtomicBooleanConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import java.util.concurrent.atomic.AtomicBoolean;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class AtomicBooleanConversions_toCharacter_11_SBTest {

    @Test
    public void testToCharacter() {
        // Arrange: mock ConverterOptions to return specific true/false characters
        ConverterOptions options = mock(ConverterOptions.class);
        when(options.trueChar()).thenReturn('Y');
        when(options.falseChar()).thenReturn('N');

        // Arrange: mock Converter to return the mocked options
        Converter converter = mock(Converter.class);
        when(converter.getOptions()).thenReturn(options);

        // Act: convert true and false AtomicBooleans
        AtomicBoolean trueAtomic = new AtomicBoolean(true);
        AtomicBoolean falseAtomic = new AtomicBoolean(false);

        Character trueResult = AtomicBooleanConversions.toCharacter(trueAtomic, converter);
        Character falseResult = AtomicBooleanConversions.toCharacter(falseAtomic, converter);

        // Assert: verify the correct characters are returned
        assertEquals(Character.valueOf('Y'), trueResult);
        assertEquals(Character.valueOf('N'), falseResult);
    }
}
