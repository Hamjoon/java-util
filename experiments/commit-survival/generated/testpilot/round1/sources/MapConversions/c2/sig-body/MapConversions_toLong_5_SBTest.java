package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link MapConversions#toLong(Object, Converter)}.
 */
public class MapConversions_toLong_5_SBTest {

    @Test
    public void testToLong() {
        // ------------------------------------------------------------
        // 1) Convert a String that can be parsed as a Long using a mock Converter.
        // ------------------------------------------------------------
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert("123", Long.class)).thenReturn(123L);

        Long fromString = MapConversions.toLong("123", mockConverter);
        assertEquals(Long.valueOf(123L), fromString);
        Mockito.verify(mockConverter).convert("123", Long.class);

        // ------------------------------------------------------------
        // 2) Pass a Long directly – the method should return it unchanged and
        //    must not invoke the Converter.
        // ------------------------------------------------------------
        Mockito.reset(mockConverter); // clear previous interactions

        Long directLong = 456L;
        Long fromLong = MapConversions.toLong(directLong, mockConverter);
        assertEquals(Long.valueOf(456L), fromLong);
        Mockito.verifyZeroInteractions(mockConverter);

        // ------------------------------------------------------------
        // 3) Null input should yield null without touching the Converter.
        // ------------------------------------------------------------
        Mockito.reset(mockConverter);
        assertNull(MapConversions.toLong(null, mockConverter));
        Mockito.verifyZeroInteractions(mockConverter);
    }
}
