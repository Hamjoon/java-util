package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigIntegerConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import java.math.BigInteger;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class BigIntegerConversions_toZonedDateTime_7_SBTest {

    @Test
    public void testToZonedDateTime() {
        // Arrange: mock a Converter that returns a ConverterOptions with a known ZoneId
        Converter converter = mock(Converter.class);
        ConverterOptions options = mock(ConverterOptions.class);
        when(converter.getOptions()).thenReturn(options);
        when(options.getZoneId()).thenReturn(ZoneId.of("UTC"));

        // Use a BigInteger representing the epoch second 0 (i.e., Instant.EPOCH)
        BigInteger from = BigInteger.valueOf(0L);

        // Act: invoke the method under test
        ZonedDateTime result = BigIntegerConversions.toZonedDateTime(from, converter);

        // Assert: the result should be the epoch instant at the UTC zone
        ZonedDateTime expected = ZonedDateTime.ofInstant(Instant.EPOCH, ZoneId.of("UTC"));
        assertEquals("ZonedDateTime conversion did not match expected value", expected, result);
    }
}
