package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DoubleConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.OffsetDateTime;
import java.time.Instant;
import java.time.ZoneOffset;
import org.mockito.Mockito;

/**
 * Tests for {@link DoubleConversions#toOffsetDateTime(Object, Converter)}.
 */
public class DoubleConversions_toOffsetDateTime_10_STest {

    @Test
    public void testToOffsetDateTime() {
        // Arrange – a Double that represents epoch milliseconds with a fractional part
        Double source = Double.valueOf(12_345.678);
        Converter mockConverter = Mockito.mock(Converter.class); // not used by the method but required by signature

        // Act
        OffsetDateTime actual = DoubleConversions.toOffsetDateTime(source, mockConverter);

        // Assert – the expected OffsetDateTime is built from the same epoch‑millisecond value
        Instant expectedInstant = Instant.ofEpochMilli(12_345L).plusNanos(678_000L);
        OffsetDateTime expected = OffsetDateTime.ofInstant(expectedInstant, ZoneOffset.UTC);
        assertEquals("OffsetDateTime conversion from Double is incorrect", expected, actual);

        // Also verify that a null source returns null (same method contract)
        assertNull("Conversion of null should return null", DoubleConversions.toOffsetDateTime(null, mockConverter));
    }
}
