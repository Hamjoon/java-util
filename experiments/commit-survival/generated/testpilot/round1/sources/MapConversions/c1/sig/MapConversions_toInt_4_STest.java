package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import com.cedarsoftware.util.DateUtilities;
import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import static org.mockito.Mockito.*;

public class MapConversions_toInt_4_STest {

    @Test
    public void testToInt() {
        // Arrange – a mock Converter that will be consulted for non‑native conversions
        Converter converter = mock(Converter.class);
        // When the converter is asked to turn the String "123" into an Integer, return 123
        when(converter.convert("123", Integer.class)).thenReturn(123);

        // Act & Assert – String conversion via the Converter
        Integer fromString = MapConversions.toInt("123", converter);
        assertEquals(Integer.valueOf(123), fromString);
        verify(converter, times(1)).convert("123", Integer.class);

        // Act & Assert – direct Integer should be returned unchanged and must not invoke the Converter
        Integer direct = 7;
        Integer fromInteger = MapConversions.toInt(direct, converter);
        assertEquals(direct, fromInteger);
        // No further interactions with the mock after the first conversion
        verifyNoMoreInteractions(converter);

        // Act & Assert – null input should yield null without touching the Converter
        Integer fromNull = MapConversions.toInt(null, converter);
        assertNull(fromNull);
        // Still no additional interactions
        verifyNoMoreInteractions(converter);
    }
}
