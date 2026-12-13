package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.InstantConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.math.BigDecimal;
import java.time.Instant;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link InstantConversions#toBigDecimal(Object, Converter)}.
 */
public class InstantConversions_toBigDecimal_12_STest {

    @Test
    public void testToBigDecimal() {
        // Arrange: an Instant with a known second and nanosecond component.
        Instant instant = Instant.ofEpochSecond(10, 250_000_000); // 10.25 seconds
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: convert the Instant to a BigDecimal.
        BigDecimal result = InstantConversions.toBigDecimal(instant, mockConverter);

        // Assert: the conversion yields the expected decimal representation.
        BigDecimal expected = new BigDecimal("10.25");
        assertEquals("Instant should be converted to its exact decimal seconds value", expected, result);

        // Verify that the supplied Converter is not used for this conversion path.
        Mockito.verifyZeroInteractions(mockConverter);
    }
}
