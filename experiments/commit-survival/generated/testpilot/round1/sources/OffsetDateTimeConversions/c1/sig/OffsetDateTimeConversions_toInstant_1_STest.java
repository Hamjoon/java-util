package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.OffsetDateTimeConversions;
import org.junit.Test;
import static org.junit.Assert.*;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;

/**
 * Tests for {@link OffsetDateTimeConversions#toInstant(Object, Converter)}.
 */
public class OffsetDateTimeConversions_toInstant_1_STest {

    @Test
    public void testToInstant() {
        // Arrange: create a known OffsetDateTime in UTC
        OffsetDateTime offsetDateTime = OffsetDateTime.of(
                2023, 5, 10,               // year, month, day
                12, 34, 56, 0,             // hour, minute, second, nano
                ZoneOffset.UTC);          // offset

        Instant expectedInstant = offsetDateTime.toInstant();

        // Act: invoke the static conversion method (converter not needed for this type)
        Instant actualInstant = OffsetDateTimeConversions.toInstant(offsetDateTime, null);

        // Assert: the returned Instant must match the expected value
        assertEquals("The Instant produced from OffsetDateTime should match the expected value",
                     expectedInstant, actualInstant);
    }
}
