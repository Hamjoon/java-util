package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.OffsetDateTimeConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.sql.Timestamp;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;

/**
 * Tests for {@link OffsetDateTimeConversions#toTimestamp(Object, Converter)}.
 */
public class OffsetDateTimeConversions_toTimestamp_7_SBTest {

    @Test
    public void testToTimestamp() {
        // Arrange – a known OffsetDateTime instance
        OffsetDateTime odt = OffsetDateTime.of(
                2023, 1, 1,
                12, 34, 56, 789_000_000,   // 789 milliseconds
                ZoneOffset.ofHours(2));

        Timestamp expected = Timestamp.from(odt.toInstant());

        // A mock Converter – the method under test does not use it
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act – convert the OffsetDateTime to a Timestamp
        Timestamp actual = OffsetDateTimeConversions.toTimestamp(odt, mockConverter);

        // Assert – the conversion result matches the expected Timestamp
        assertEquals("Timestamp should match the one derived from the OffsetDateTime's instant",
                expected, actual);

        // Verify that the converter was never interacted with
        Mockito.verifyZeroInteractions(mockConverter);

        // Additional check – passing an incompatible type should throw ClassCastException
        try {
            OffsetDateTimeConversions.toTimestamp("not an OffsetDateTime", mockConverter);
            fail("Expected ClassCastException when passing a non‑OffsetDateTime object");
        } catch (ClassCastException expectedException) {
            // Expected path – nothing to do
        }
    }
}
