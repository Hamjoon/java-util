package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import java.util.TimeZone;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link MapConversions#toTimeZone(Object, Converter)}.
 */
public class MapConversions_toTimeZone_21_SBTest {

    @Test
    public void testToTimeZone() {
        // ----- scenario 1: map contains a "zone" entry -----
        CompactLinkedMap mapWithZone = new CompactLinkedMap();
        mapWithZone.put("zone", "UTC");

        // mock a Converter that will be asked to convert the string "UTC" to a TimeZone
        Converter converter = Mockito.mock(Converter.class);
        TimeZone utcZone = TimeZone.getTimeZone("UTC");
        Mockito.when(converter.convert("UTC", TimeZone.class)).thenReturn(utcZone);

        // invoke the method under test
        TimeZone result = MapConversions.toTimeZone(mapWithZone, converter);

        // verify the conversion result and that the converter was used correctly
        assertEquals("The returned TimeZone should be the one supplied by the mock converter.", utcZone, result);
        Mockito.verify(converter, Mockito.times(1)).convert("UTC", TimeZone.class);

        // ----- scenario 2: map does NOT contain a "zone" entry -----
        CompactLinkedMap mapWithoutZone = new CompactLinkedMap(); // empty map

        TimeZone resultWhenMissing = MapConversions.toTimeZone(mapWithoutZone, converter);

        // when the key is missing the method should return null and not call the converter again
        assertNull("When the map lacks a 'zone' key the conversion should yield null.", resultWhenMissing);
        // No further interactions with the mock after the first successful conversion
        Mockito.verifyNoMoreInteractions(converter);
    }
}
