package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.OffsetDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.sql.Timestamp;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.verifyNoInteractions;

public class OffsetDateTimeConversions_toTimestamp_7_STest {

    @Test
    public void testToTimestamp() {
        // Arrange – an OffsetDateTime with a known instant
        OffsetDateTime odt = OffsetDateTime.of(
                2023, 5, 17,               // year, month, day
                12, 34, 56,                // hour, minute, second
                123_000_000,               // nanosecond (123 ms)
                ZoneOffset.UTC);          // UTC offset

        // Expected java.sql.Timestamp (the method should produce the same instant)
        Timestamp expected = Timestamp.from(odt.toInstant());

        // A mock Converter – the conversion should not need to delegate to it
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act – invoke the method under test
        Timestamp actual = OffsetDateTimeConversions.toTimestamp(odt, mockConverter);

        // Assert – the Timestamp matches the expected value
        assertEquals("Timestamp produced from OffsetDateTime is incorrect", expected, actual);

        // Verify that the mock Converter was never used (conversion is handled directly)
        verifyNoInteractions(mockConverter);
    }
}
