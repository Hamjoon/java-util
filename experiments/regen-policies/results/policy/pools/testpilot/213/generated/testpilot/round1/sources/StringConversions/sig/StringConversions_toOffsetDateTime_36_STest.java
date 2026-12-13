package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import org.mockito.Mockito;

/**
 * Tests for {@link StringConversions#toOffsetDateTime(Object, Converter)}.
 */
public class StringConversions_toOffsetDateTime_36_STest {

    @Test
    public void testToOffsetDateTime() {
        // Arrange
        Converter converter = Mockito.mock(Converter.class);

        // 1. Convert a well‑formed ISO‑8601 string with an explicit offset.
        String isoString = "2021-01-02T03:04:05+01:00";
        OffsetDateTime expectedFromString = OffsetDateTime.of(
                2021, 1, 2, 3, 4, 5, 0, ZoneOffset.ofHours(1));

        // Act
        OffsetDateTime actualFromString = StringConversions.toOffsetDateTime(isoString, converter);

        // Assert
        assertEquals("String conversion failed", expectedFromString, actualFromString);

        // 2. Pass an OffsetDateTime instance directly – the method should return the same instance.
        OffsetDateTime now = OffsetDateTime.now();
        OffsetDateTime actualFromOffsetDateTime = StringConversions.toOffsetDateTime(now, converter);
        assertSame("OffsetDateTime instance should be returned unchanged", now, actualFromOffsetDateTime);

        // 3. Null input should yield null (no NPE).
        assertNull("Null input should return null", StringConversions.toOffsetDateTime(null, converter));
    }
}
