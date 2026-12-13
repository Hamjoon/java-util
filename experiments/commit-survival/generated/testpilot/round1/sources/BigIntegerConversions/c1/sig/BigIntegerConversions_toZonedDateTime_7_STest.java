package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigIntegerConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.ZonedDateTime;
import java.time.ZoneId;
import org.mockito.Mockito;

/**
 * Tests for {@link BigIntegerConversions#toZonedDateTime(Object, Converter)}.
 */
public class BigIntegerConversions_toZonedDateTime_7_STest {

    @Test
    public void testToZonedDateTime() {
        // Arrange: create a ZonedDateTime instance and a mock Converter (not used for this path)
        ZonedDateTime expected = ZonedDateTime.of(2023, 5, 17, 12, 30, 45, 0, ZoneId.of("UTC"));
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: invoke the conversion method with a ZonedDateTime already supplied
        ZonedDateTime actual = BigIntegerConversions.toZonedDateTime(expected, mockConverter);

        // Assert: the method should return the same ZonedDateTime (or an equal one) without delegating to the converter
        assertSame("The returned ZonedDateTime should be the same instance supplied", expected, actual);
        // Verify that the converter was never used for this simple pass‑through case
        Mockito.verifyNoInteractions(mockConverter);
    }
}
