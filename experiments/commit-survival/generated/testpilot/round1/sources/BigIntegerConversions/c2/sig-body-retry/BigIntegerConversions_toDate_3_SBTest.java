package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigIntegerConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.math.BigInteger;
import java.time.Instant;
import java.util.Date;

public class BigIntegerConversions_toDate_3_SBTest {

    @Test
    public void testToDate() {
        // Arrange: a BigInteger representing epoch **seconds** (the implementation treats a
        // BigInteger as seconds, not milliseconds)
        BigInteger epochSeconds = BigInteger.valueOf(1_622_548_800L); // 2021-06-01T00:00:00Z
        Instant expectedInstant = Instant.ofEpochSecond(epochSeconds.longValue());

        // Mock a Converter that will return the expected Instant when asked to convert the
        // BigInteger to an Instant
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(epochSeconds, java.time.Instant.class))
               .thenReturn(expectedInstant);

        // Act: invoke the method under test
        Date result = BigIntegerConversions.toDate(epochSeconds, mockConverter);

        // Assert: the Date should correspond to the Instant we supplied
        assertEquals(Date.from(expectedInstant), result);

        // Verify that the converter was used as expected
        Mockito.verify(mockConverter).convert(epochSeconds, java.time.Instant.class);
    }
}
