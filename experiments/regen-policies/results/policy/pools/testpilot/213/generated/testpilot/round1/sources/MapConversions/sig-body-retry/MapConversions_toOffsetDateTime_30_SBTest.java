package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.OffsetDateTime;

import static org.junit.Assert.*;

public class MapConversions_toOffsetDateTime_30_SBTest {

    @Test
    public void testToOffsetDateTime() {
        // Arrange
        Converter mockConverter = Mockito.mock(Converter.class);
        OffsetDateTime now = OffsetDateTime.now();

        // -----------------------------------------------------------------
        // 1) When the source object is already an OffsetDateTime it should be
        //    returned unchanged and the Converter must not be invoked.
        // -----------------------------------------------------------------
        OffsetDateTime resultFromOffset = MapConversions.toOffsetDateTime(now, mockConverter);
        assertSame("The same OffsetDateTime instance should be returned", now, resultFromOffset);
        // verify that the mock was not interacted with
        Mockito.verifyNoInteractions(mockConverter);

        // -----------------------------------------------------------------
        // 2) When the source object is a String the method should delegate to
        //    Converter.convert(Object, Class) and return the value supplied by
        //    the mock.
        // -----------------------------------------------------------------
        String isoString = "2023-03-15T10:15:30+01:00";
        OffsetDateTime expected = OffsetDateTime.parse(isoString);
        Mockito.when(mockConverter.convert(isoString, OffsetDateTime.class)).thenReturn(expected);

        OffsetDateTime resultFromString = MapConversions.toOffsetDateTime(isoString, mockConverter);
        assertEquals("Converted OffsetDateTime should match the mock's return value", expected, resultFromString);
        Mockito.verify(mockConverter).convert(isoString, OffsetDateTime.class);
    }
}
