package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DoubleConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.Duration;
import org.mockito.Mockito;

public class DoubleConversions_toDuration_11_SBTest {

    @Test
    public void testToDuration() {
        // Arrange
        Converter mockConverter = Mockito.mock(Converter.class);

        // Positive fractional seconds
        Double positive = 1.5;
        Duration expectedPositive = Duration.ofSeconds(1, 500_000_000L);
        Duration actualPositive = DoubleConversions.toDuration(positive, mockConverter);
        assertEquals("Duration for 1.5 should be 1 second + 500,000,000 nanos",
                expectedPositive, actualPositive);

        // Negative fractional seconds (casting truncates toward zero)
        Double negative = -2.25;
        // -2.25 seconds normalises to -3 seconds + 750,000,000 nanos
        Duration expectedNegative = Duration.ofSeconds(-3, 750_000_000L);
        Duration actualNegative = DoubleConversions.toDuration(negative, mockConverter);
        assertEquals("Duration for -2.25 should normalise to -3 seconds + 750,000,000 nanos",
                expectedNegative, actualNegative);
    }
}
