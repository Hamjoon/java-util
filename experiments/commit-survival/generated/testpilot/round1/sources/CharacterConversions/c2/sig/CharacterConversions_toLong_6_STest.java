package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharacterConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class CharacterConversions_toLong_6_STest {

    @Test
    public void testToLong() {
        // Arrange – create a mock Converter
        Converter converter = mock(Converter.class);
        Object customObject = new Object();
        // The mock should be used only for the custom object
        when(converter.convert(customObject, Long.class)).thenReturn(555L);

        // Act & Assert – direct conversions that do not require the Converter
        assertEquals(9L, CharacterConversions.toLong('9', converter));
        assertEquals(123L, CharacterConversions.toLong("123", converter));
        assertEquals(42L, CharacterConversions.toLong(Integer.valueOf(42), converter));

        // Act & Assert – conversion that is delegated to the mock Converter
        assertEquals(555L, CharacterConversions.toLong(customObject, converter));

        // Verify that the mock Converter was invoked exactly once for the custom object
        verify(converter, times(1)).convert(customObject, Long.class);
        // No other interactions should have occurred
        verifyNoMoreInteractions(converter);
    }
}
