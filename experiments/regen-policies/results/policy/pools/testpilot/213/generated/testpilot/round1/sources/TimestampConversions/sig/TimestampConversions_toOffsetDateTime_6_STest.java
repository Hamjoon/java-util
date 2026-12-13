package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.TimestampConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.Date;
import java.time.OffsetDateTime;
import java.time.Instant;
import java.time.ZoneOffset;

/**
 * Tests for {@link TimestampConversions#toOffsetDateTime(Object, Converter)}.
 */
public class TimestampConversions_toOffsetDateTime_6_STest {

    @Test
    public void testToOffsetDateTime() {
        // Arrange – a java.util.Date that will be converted via the mock Converter
        Date epochDate = new Date(0L);
        OffsetDateTime expectedFromDate = OffsetDateTime.ofInstant(Instant.ofEpochMilli(0L), ZoneOffset.UTC);

        // Mock Converter – only the conversion from Date to OffsetDateTime is needed
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(epochDate, OffsetDateTime.class)).thenReturn(expectedFromDate);

        // Act – convert the Date
        OffsetDateTime actualFromDate = TimestampConversions.toOffsetDateTime(epochDate, mockConverter);

        // Assert – the result must be the value supplied by the mock
        assertEquals("Conversion from Date should return the mock's OffsetDateTime", expectedFromDate, actualFromDate);
        Mockito.verify(mockConverter, Mockito.times(1)).convert(epochDate, OffsetDateTime.class);

        // -----------------------------------------------------------------
        // Additional scenario – the source object is already an OffsetDateTime
        // The method should return it unchanged and must not invoke the Converter.
        OffsetDateTime alreadyOffset = OffsetDateTime.now();

        OffsetDateTime resultDirect = TimestampConversions.toOffsetDateTime(alreadyOffset, mockConverter);

        assertSame("When the source is already an OffsetDateTime it should be returned unchanged", 
                   alreadyOffset, resultDirect);
        // No further interactions with the mock after the first conversion
        Mockito.verifyNoMoreInteractions(mockConverter);
    }
}
