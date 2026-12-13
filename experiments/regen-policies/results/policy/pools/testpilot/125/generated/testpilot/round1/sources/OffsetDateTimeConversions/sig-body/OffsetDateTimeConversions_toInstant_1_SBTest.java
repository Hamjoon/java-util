package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.OffsetDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.Instant;
import org.mockito.Mockito;

public class OffsetDateTimeConversions_toInstant_1_SBTest {

    @Test
    public void testToInstant() {
        // Arrange: create a known OffsetDateTime and a mock Converter (not used by the method)
        OffsetDateTime odt = OffsetDateTime.of(
                2023, 5, 10,               // year, month, day
                12, 34, 56, 123_456_789,   // hour, minute, second, nano-of-second
                ZoneOffset.ofHoursMinutes(2, 30) // +02:30 offset
        );
        Instant expected = odt.toInstant();
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: invoke the static conversion method
        Instant actual = OffsetDateTimeConversions.toInstant(odt, mockConverter);

        // Assert: the returned Instant matches the expected value
        assertEquals("Instant produced by toInstant should match the OffsetDateTime's instant", expected, actual);

        // Additional check: passing null should result in a NullPointerException
        try {
            OffsetDateTimeConversions.toInstant(null, mockConverter);
            fail("Expected NullPointerException when passing null as the source object");
        } catch (NullPointerException ignored) {
            // Expected path
        }
    }
}
