package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Map;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class MapConversions_toLong_5_SBTest {

    @Test
    public void testToLong() {
        // ----- Arrange -------------------------------------------------------
        // Mock a Converter that knows how to turn a String into a Long
        Converter converter = Mockito.mock(Converter.class);
        Mockito.when(converter.convert("123", Long.class)).thenReturn(123L);

        // A map that the MapConversions logic will inspect.
        Map<String, Object> map = new CompactLinkedMap<>();
        map.put("value", "123");

        // ----- Act -----------------------------------------------------------
        Long fromMap = MapConversions.toLong(map, converter);
        Long fromLong = MapConversions.toLong(456L, converter);
        Long fromNull = MapConversions.toLong(null, converter);

        // ----- Assert --------------------------------------------------------
        // The map case should have been delegated to the mock Converter
        assertEquals(Long.valueOf(123L), fromMap);
        // Direct Long values should be returned unchanged (no conversion)
        assertEquals(Long.valueOf(456L), fromLong);
        // Null input should result in null output
        assertNull(fromNull);

        // Verify that the mock was used exactly once for the map case
        Mockito.verify(converter, Mockito.times(1)).convert("123", Long.class);
        // No conversion should be attempted for the already‑Long and null cases
        Mockito.verifyNoMoreInteractions(converter);
    }
}
