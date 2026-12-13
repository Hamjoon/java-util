package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigIntegerConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.sql.Timestamp;
import java.time.Instant;
import java.math.BigInteger;

/**
 * Tests for {@link BigIntegerConversions#toTimestamp(Object, Converter)}.
 */
public class BigIntegerConversions_toTimestamp_5_SBTest {

    @Test
    public void testToTimestamp() {
        // Arrange: a known Instant and the Timestamp that should be produced from it.
        Instant instant = Instant.ofEpochSecond(1609459200L); // 2021‑01‑01T00:00:00Z
        Timestamp expected = Timestamp.from(instant);

        // The source value must be a BigInteger – the method under test casts to this type.
        BigInteger source = BigInteger.valueOf(12345L);

        // Mock a Converter that returns the above Instant when asked to convert the BigInteger to an Instant.
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(Mockito.eq(source), Mockito.eq(Instant.class)))
               .thenReturn(instant);

        // Act: invoke the method under test.
        Timestamp actual = BigIntegerConversions.toTimestamp(source, mockConverter);

        // Assert: the returned Timestamp matches the expected one.
        assertEquals("Timestamp should be created from the Instant supplied by the Converter",
                     expected, actual);

        // Verify: the Converter was asked to convert the original argument to an Instant.
        Mockito.verify(mockConverter).convert(source, Instant.class);
    }
}
