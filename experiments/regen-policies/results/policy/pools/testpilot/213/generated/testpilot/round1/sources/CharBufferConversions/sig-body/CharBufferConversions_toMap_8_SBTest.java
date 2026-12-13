package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharBufferConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.util.Map;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

public class CharBufferConversions_toMap_8_SBTest {

    @Test
    public void testToMap() {
        // Arrange
        Object source = new StringBuilder("sample");
        Converter converter = mock(Converter.class);
        // CharBufferConversions.toString likely delegates to converter.convert(..., String.class)
        when(converter.convert(eq(source), eq(String.class))).thenReturn("converted-string");

        // Act
        Map<?, ?> result = CharBufferConversions.toMap(source, converter);

        // Assert
        assertNotNull("Resulting map must not be null", result);
        assertThat("Map should contain exactly one entry", result.entrySet(), hasSize(1));
        assertTrue("Map must contain the expected key", result.containsKey(CharBufferConversions.VALUE));
        assertEquals("Map value must be the string returned by the converter",
                "converted-string", result.get(CharBufferConversions.VALUE));

        // Verify that the converter was invoked exactly once with the correct arguments
        verify(converter, times(1)).convert(eq(source), eq(String.class));
        verifyNoMoreInteractions(converter);
    }
}
