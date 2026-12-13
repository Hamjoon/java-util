package com.cedarsoftware.util.convert;

import org.junit.Test;
import org.mockito.Mockito;

import java.time.ZoneId;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class MapConversions_toZoneId_36_STest {

    /**
     * The current implementation of {@link MapConversions#toZoneId(Object, Converter)}
     * expects the first argument to be a {@link Map}.  Any non‑map value is cast
     * to {@code Map} which results in a {@code ClassCastException}.  The test
     * therefore verifies the only supported usage: delegating the conversion
     * to the supplied {@link Converter} when a map is supplied.
     */
    @Test
    public void testToZoneIdDelegatesForMap() {
        // -----------------------------------------------------------------
        // 1. Prepare a map that represents a value that needs to be turned
        //    into a ZoneId.  The concrete contents of the map are irrelevant
        //    for this test because the conversion is delegated to the mock.
        // -----------------------------------------------------------------
        Map<String, Object> map = new HashMap<>();
        map.put("anyKey", "anyValue");

        // -----------------------------------------------------------------
        // 2. Mock a Converter that will be asked to perform the conversion.
        // -----------------------------------------------------------------
        Converter mockConverter = mock(Converter.class);
        ZoneId expected = ZoneId.of("UTC");
        when(mockConverter.convert(map, ZoneId.class)).thenReturn(expected);

        // -----------------------------------------------------------------
        // 3. Call the method under test.
        // -----------------------------------------------------------------
        ZoneId result = MapConversions.toZoneId(map, mockConverter);

        // -----------------------------------------------------------------
        // 4. Verify that the result is exactly what the mock returned and that
        //    the mock was invoked exactly once with the correct arguments.
        // -----------------------------------------------------------------
        assertSame("The ZoneId returned by the delegate must be propagated", expected, result);
        verify(mockConverter, times(1)).convert(map, ZoneId.class);
        verifyNoMoreInteractions(mockConverter);
    }
}
