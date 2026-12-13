package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link MapConversions#toLong(Object, Converter)}.
 */
public class MapConversions_toLong_5_SBTest {

    @Test
    public void testToLong() {
        // Arrange – a mock Converter that knows how to turn a numeric String into a Long
        Converter converter = Mockito.mock(Converter.class);
        Mockito.when(converter.convert("456", Long.class)).thenReturn(456L);

        // Act – convert a String representation of a number
        Long fromString = MapConversions.toLong("456", converter);

        // Assert – the mock was used and the correct Long value is returned
        assertEquals(Long.valueOf(456L), fromString);
        Mockito.verify(converter, Mockito.times(1)).convert("456", Long.class);

        // Reset the mock to verify the next scenario independently
        Mockito.reset(converter);

        // Act – convert an object that is already a Long
        Long alreadyLong = 789L;
        Long fromLong = MapConversions.toLong(alreadyLong, converter);

        // Assert – the same Long instance is returned and the converter is never invoked
        assertEquals(alreadyLong, fromLong);
        // Updated to the current Mockito API
        Mockito.verifyNoInteractions(converter);
    }
}
