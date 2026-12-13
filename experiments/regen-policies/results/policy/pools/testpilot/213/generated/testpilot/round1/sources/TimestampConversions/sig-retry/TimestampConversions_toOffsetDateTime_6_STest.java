package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.TimestampConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.OffsetDateTime;
import java.time.Instant;
import java.time.ZoneOffset;
import java.sql.Timestamp;

/**
 * Tests for {@link TimestampConversions#toOffsetDateTime(Object, Converter)}.
 *
 * The original test used a {@link java.util.Date} as the source value.  The
 * implementation of {@code TimestampConversions.toOffsetDateTime} casts the
 * source to {@link java.sql.Timestamp} before delegating to the {@link Converter},
 * which caused a {@code ClassCastException}.  The test is therefore rewritten
 * to use a {@code java.sql.Timestamp} (which is a subclass of {@code java.util.Date})
 * as the source object.  The rest of the test logic remains unchanged.
 */
public class TimestampConversions_toOffsetDateTime_6_STest {

    @Test
    public void testToOffsetDateTime() {
        // -----------------------------------------------------------------
        // Scenario 1 – conversion via a mock Converter
        // -----------------------------------------------------------------
        // Arrange – a java.sql.Timestamp that will be converted via the mock Converter
        Timestamp epochTimestamp = new Timestamp(0L);
        OffsetDateTime expectedFromTimestamp = OffsetDateTime.ofInstant(Instant.ofEpochMilli(0L), ZoneOffset.UTC);

        // Mock Converter – only the conversion from Timestamp to OffsetDateTime is needed
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(epochTimestamp, OffsetDateTime.class))
               .thenReturn(expectedFromTimestamp);

        // Act – convert the Timestamp
        OffsetDateTime actualFromTimestamp = TimestampConversions.toOffsetDateTime(epochTimestamp, mockConverter);

        // Assert – the result must be the value supplied by the mock
        assertEquals("Conversion from Timestamp should return the mock's OffsetDateTime",
                     expectedFromTimestamp, actualFromTimestamp);
        Mockito.verify(mockConverter, Mockito.times(1))
               .convert(epochTimestamp, OffsetDateTime.class);

        // -----------------------------------------------------------------
        // Scenario 2 – the source object is already an OffsetDateTime
        // The method should return it unchanged and must not invoke the Converter.
        // -----------------------------------------------------------------
        OffsetDateTime alreadyOffset = OffsetDateTime.now();

        OffsetDateTime resultDirect = TimestampConversions.toOffsetDateTime(alreadyOffset, mockConverter);

        assertSame("When the source is already an OffsetDateTime it should be returned unchanged",
                   alreadyOffset, resultDirect);

        // No further interactions with the mock after the first conversion
        Mockito.verifyNoMoreInteractions(mockConverter);
    }
}
