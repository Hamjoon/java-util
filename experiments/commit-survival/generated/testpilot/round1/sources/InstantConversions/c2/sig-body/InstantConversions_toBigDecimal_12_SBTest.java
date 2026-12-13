package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.InstantConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.math.BigDecimal;
import java.time.Instant;
import static org.junit.Assert.*;

public class InstantConversions_toBigDecimal_12_SBTest {

    @Test
    public void testToBigDecimal() {
        // Arrange – create a mock Converter (not used by the method but required by signature)
        Converter mockConverter = org.mockito.Mockito.mock(Converter.class);

        // Case 1: Positive seconds with fractional nanos
        Instant instant1 = Instant.ofEpochSecond(1, 500_000_000L); // 1.5 seconds
        BigDecimal expected1 = BigDecimal.valueOf(instant1.getEpochSecond())
                .add(BigDecimal.valueOf(instant1.getNano(), 9));
        BigDecimal actual1 = InstantConversions.toBigDecimal(instant1, mockConverter);
        assertEquals("BigDecimal conversion for 1.5 seconds failed", 0, expected1.compareTo(actual1));

        // Case 2: Whole second, zero nanos
        Instant instant2 = Instant.ofEpochSecond(42, 0L); // 42 seconds
        BigDecimal expected2 = BigDecimal.valueOf(instant2.getEpochSecond())
                .add(BigDecimal.valueOf(instant2.getNano(), 9));
        BigDecimal actual2 = InstantConversions.toBigDecimal(instant2, mockConverter);
        assertEquals("BigDecimal conversion for whole seconds failed", 0, expected2.compareTo(actual2));

        // Case 3: Negative epoch second with nanos (should produce a negative decimal)
        Instant instant3 = Instant.ofEpochSecond(-2, 300_000_000L); // -1.7 seconds
        BigDecimal expected3 = BigDecimal.valueOf(instant3.getEpochSecond())
                .add(BigDecimal.valueOf(instant3.getNano(), 9));
        BigDecimal actual3 = InstantConversions.toBigDecimal(instant3, mockConverter);
        assertEquals("BigDecimal conversion for negative seconds failed", 0, expected3.compareTo(actual3));
    }
}
