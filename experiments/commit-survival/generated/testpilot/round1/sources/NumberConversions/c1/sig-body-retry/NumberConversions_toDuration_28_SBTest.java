package com.cedarsoftware.util.convert;

import org.junit.Test;
import java.time.Duration;
import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link NumberConversions#toDuration(Object, Converter)}.
 */
public class NumberConversions_toDuration_28_SBTest {

    @Test
    public void testToDuration() {
        // Arrange – use a numeric value (the method expects a Number, not a String)
        long expectedMillis = 456L;

        // Act – invoke the method under test with a Long value
        Duration result = NumberConversions.toDuration(expectedMillis, null);

        // Assert – the result must be a Duration built from the supplied long value
        assertEquals(Duration.ofMillis(expectedMillis), result);
    }
}
