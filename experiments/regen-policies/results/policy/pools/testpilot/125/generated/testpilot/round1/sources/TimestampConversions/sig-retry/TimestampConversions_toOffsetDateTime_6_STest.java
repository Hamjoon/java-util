package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.TimestampConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.sql.Timestamp;

/**
 * Tests for {@link TimestampConversions#toOffsetDateTime(Object, Converter)}.
 */
public class TimestampConversions_toOffsetDateTime_6_STest {

    @Test
    public void testToOffsetDateTime() {
        // Arrange – a mock Converter (the method does not need any real conversion for the
        // types we are testing, but the signature requires a Converter instance).
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1️⃣ Convert a java.sql.Timestamp (epoch) to OffsetDateTime (UTC).
        Timestamp epochTimestamp = new Timestamp(0L); // 1970‑01‑01T00:00:00Z
        OffsetDateTime expectedFromTimestamp = OffsetDateTime.ofInstant(epochTimestamp.toInstant(), ZoneOffset.UTC);
        OffsetDateTime actualFromTimestamp = TimestampConversions.toOffsetDateTime(epochTimestamp, mockConverter);
        assertEquals("Conversion from java.sql.Timestamp should yield the correct UTC OffsetDateTime",
                expectedFromTimestamp, actualFromTimestamp);

        // 2️⃣ Pass an existing OffsetDateTime – the method should return the same instance (or an equal one).
        OffsetDateTime now = OffsetDateTime.now();
        OffsetDateTime actualFromOffset = TimestampConversions.toOffsetDateTime(now, mockConverter);
        // The implementation returns the same object for OffsetDateTime inputs.
        assertSame("When the source is already an OffsetDateTime the same instance should be returned",
                now, actualFromOffset);
    }
}
