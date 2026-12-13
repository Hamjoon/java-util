package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.OffsetDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.OffsetDateTime;
import java.time.Instant;
import java.time.ZoneOffset;
import org.mockito.Mockito;

public class OffsetDateTimeConversions_toInstant_1_SBTest {

    @Test
    public void testToInstant() {
        // Arrange: a known OffsetDateTime instance
        OffsetDateTime odt = OffsetDateTime.of(2023, 5, 10, 12, 34, 56, 0, ZoneOffset.UTC);
        Instant expectedInstant = odt.toInstant();

        // A mock Converter – the method under test does not use it, but the signature requires it
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: invoke the conversion
        Instant actualInstant = OffsetDateTimeConversions.toInstant(odt, mockConverter);

        // Assert: the Instant returned matches the expected value
        assertEquals("The Instant produced should match the OffsetDateTime's instant", expectedInstant, actualInstant);

        // Additional check: passing an incompatible type should result in a ClassCastException
        try {
            OffsetDateTimeConversions.toInstant("not an OffsetDateTime", mockConverter);
            fail("Expected ClassCastException when passing a non‑OffsetDateTime object");
        } catch (ClassCastException e) {
            // Expected path – test passes
        }
    }
}
