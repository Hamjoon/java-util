package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.time.OffsetDateTime;

/**
 * Tests for {@link NumberConversions#toOffsetDateTime(Object, Converter)}.
 */
public class NumberConversions_toOffsetDateTime_36_STest {

    @Test
    public void testToOffsetDateTime() {
        // Arrange
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1. Input is already an OffsetDateTime – should be returned unchanged.
        OffsetDateTime original = OffsetDateTime.parse("2023-01-01T12:34:56+02:00");
        OffsetDateTime fromOffset = NumberConversions.toOffsetDateTime(original, mockConverter);
        assertSame("When the source is already an OffsetDateTime it should be returned unchanged", original, fromOffset);

        // 2. Input is a String that can be parsed as an OffsetDateTime.
        String isoString = "2024-02-29T23:59:59-05:00";
        OffsetDateTime expected = OffsetDateTime.parse(isoString);
        OffsetDateTime fromString = NumberConversions.toOffsetDateTime(isoString, mockConverter);
        assertEquals("String ISO‑8601 representation should be parsed to the correct OffsetDateTime", expected, fromString);
    }
}
