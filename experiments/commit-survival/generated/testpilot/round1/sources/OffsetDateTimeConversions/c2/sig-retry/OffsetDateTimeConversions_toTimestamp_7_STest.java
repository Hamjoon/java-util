package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.OffsetDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.sql.Timestamp;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;

import static org.junit.Assert.*;

public class OffsetDateTimeConversions_toTimestamp_7_STest {

    @Test
    public void testToTimestamp() {
        // Arrange – create a mock Converter (the method does not use it, but the signature requires it)
        Converter mockConverter = Mockito.mock(Converter.class);

        // Create a deterministic OffsetDateTime with a non‑zero offset and nanoseconds
        OffsetDateTime offsetDateTime = OffsetDateTime.of(
                2023, 5, 15,               // year, month, day
                12, 34, 56,                // hour, minute, second
                123_456_789,               // nanosecond
                ZoneOffset.ofHoursMinutes(2, 30) // +02:30 offset
        );

        // Expected Timestamp – built from the same instant
        Timestamp expected = Timestamp.from(offsetDateTime.toInstant());

        // Act – invoke the conversion method
        Timestamp actual = OffsetDateTimeConversions.toTimestamp(offsetDateTime, mockConverter);

        // Assert – the result must not be null and must match the expected instant and nanos
        assertNotNull("Conversion should produce a non‑null Timestamp", actual);
        assertEquals("Epoch milliseconds differ", expected.getTime(), actual.getTime());
        assertEquals("Nanosecond component differs", expected.getNanos(), actual.getNanos());

        // Additional sanity check: converting a null source should throw NullPointerException
        assertThrows("Null input should throw NullPointerException",
                NullPointerException.class,
                () -> OffsetDateTimeConversions.toTimestamp(null, mockConverter));
    }
}
