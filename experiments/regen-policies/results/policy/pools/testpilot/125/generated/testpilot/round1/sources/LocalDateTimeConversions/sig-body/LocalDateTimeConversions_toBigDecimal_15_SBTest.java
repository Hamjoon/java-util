package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateTimeConversions;
import com.cedarsoftware.util.convert.InstantConversions;
import org.junit.Test;
import java.time.Instant;
import java.math.BigDecimal;
import static org.junit.Assert.*;

public class LocalDateTimeConversions_toBigDecimal_15_SBTest {

    @Test
    public void testToBigDecimal() {
        // Arrange: create a known Instant instance
        Instant instant = Instant.parse("2023-01-01T12:34:56.789Z");

        // Act: invoke the method under test
        BigDecimal actual = LocalDateTimeConversions.toBigDecimal(instant, null);

        // Compute the expected result using the same logic that the method delegates to
        BigDecimal expected = InstantConversions.toBigDecimal(instant, null);

        // Assert: the values should be equal
        assertEquals("The BigDecimal conversion of the Instant should match the delegated Instant conversion",
                     expected, actual);
    }
}
