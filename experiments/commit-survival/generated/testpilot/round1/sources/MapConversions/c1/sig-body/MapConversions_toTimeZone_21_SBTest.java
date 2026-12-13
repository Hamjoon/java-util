package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.TimeZone;

import static org.junit.Assert.*;

public class MapConversions_toTimeZone_21_SBTest {

    @Test
    public void testToTimeZone() {
        // Arrange – a map that contains the expected key ("zone") with a string value.
        CompactLinkedMap<String, Object> map = new CompactLinkedMap<>();
        map.put("zone", "GMT");

        // A dummy Converter – the implementation of toTimeZone does not use it for this simple case.
        Converter dummyConverter = Mockito.mock(Converter.class);

        // Act – invoke the static method under test.
        TimeZone tz = MapConversions.toTimeZone(map, dummyConverter);

        // Assert – the returned TimeZone must match the one represented by the string.
        assertNotNull("TimeZone should not be null", tz);
        assertEquals("GMT", tz.getID());

        // -----------------------------------------------------------------
        // Additional sanity check: if the map already contains a TimeZone
        // instance the same instance should be returned.
        // -----------------------------------------------------------------
        TimeZone expected = TimeZone.getTimeZone("America/New_York");
        map.put("zone", expected);
        TimeZone tz2 = MapConversions.toTimeZone(map, dummyConverter);
        assertSame("When a TimeZone object is supplied it should be returned unchanged",
                expected, tz2);
    }
}
