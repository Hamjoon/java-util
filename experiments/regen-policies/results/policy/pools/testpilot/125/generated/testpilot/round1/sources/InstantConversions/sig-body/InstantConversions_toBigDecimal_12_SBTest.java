package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.InstantConversions;
import org.junit.Test;
import java.time.Instant;
import java.math.BigDecimal;
import static org.junit.Assert.*;

public class InstantConversions_toBigDecimal_12_SBTest {

    @Test
    public void testToBigDecimal() {
        // Arrange: create an Instant with a known second and nanosecond component
        Instant instant = Instant.ofEpochSecond(1L, 500_000_000L); // 1.5 seconds

        // Act: invoke the method under test (the Converter argument is not used)
        BigDecimal result = InstantConversions.toBigDecimal(instant, null);

        // Assert: the result should represent 1.5 as a BigDecimal
        BigDecimal expected = new BigDecimal("1.5");
        assertEquals("The BigDecimal conversion of the Instant is incorrect", 0, expected.compareTo(result));
    }
}
