package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.InstantConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.time.Instant;
import static org.junit.Assert.assertEquals;
import org.mockito.Mockito;

public class InstantConversions_toDouble_5_SBTest {

    @Test
    public void testToDouble() {
        // Arrange: create an Instant with known seconds and nanos
        long epochSeconds = 1_234_567_890L;
        int nanos = 123_456_789;
        Instant instant = Instant.ofEpochSecond(epochSeconds, nanos);

        // Expected double value: seconds + nanos / 1_000_000_000
        double expected = epochSeconds + nanos / 1_000_000_000d;

        // Converter is not used by the method, but we must supply one
        Converter converter = Mockito.mock(Converter.class);

        // Act: invoke the method under test
        double actual = InstantConversions.toDouble(instant, converter);

        // Assert: the conversion result matches the expected value within a tiny tolerance
        assertEquals("Instant should be converted to the correct double representation",
                     expected, actual, 1e-12);
    }
}
