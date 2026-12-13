package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigIntegerConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.ZonedDateTime;
import java.time.ZoneId;
import java.time.Instant;
import java.math.BigInteger;
import org.mockito.Mockito;

/**
 * Tests for {@link BigIntegerConversions#toZonedDateTime(Object, Converter)}.
 */
public class BigIntegerConversions_toZonedDateTime_7_STest {

    @Test
    public void testToZonedDateTimeFromBigInteger() {
        // Arrange: create a ZonedDateTime we expect after conversion.
        // Use UTC to avoid any offset complications.
        ZonedDateTime expected = ZonedDateTime.of(
                2023, 5, 17, 12, 30, 45, 0,
                ZoneId.of("UTC")
        );

        // The conversion method expects a BigInteger that represents the epoch
        // milliseconds of the desired instant.
        BigInteger epochMillis = BigInteger.valueOf(expected.toInstant().toEpochMilli());

        // Mock Converter – it should not be used for the direct BigInteger path.
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: invoke the conversion method with the BigInteger.
        ZonedDateTime actual = BigIntegerConversions.toZonedDateTime(epochMillis, mockConverter);

        // Assert: the returned ZonedDateTime should be equal to the expected one.
        assertEquals("Converted ZonedDateTime does not match expected value",
                expected, actual);

        // Verify that the converter was never interacted with.
        Mockito.verifyNoInteractions(mockConverter);
    }
}
