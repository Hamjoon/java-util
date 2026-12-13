package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.InstantConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.math.BigDecimal;
import static org.junit.Assert.*;

import org.mockito.Mockito;

/**
 * Tests for {@link InstantConversions#toBigDecimal(Object, Converter)}.
 */
public class InstantConversions_toBigDecimal_12_STest {

    @Test
    public void testToBigDecimal() {
        // Arrange: a known BigDecimal value and a mock Converter (not used for this path)
        BigDecimal expected = new BigDecimal("12345.6789");
        Object from = expected;
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: invoke the static conversion method
        BigDecimal actual = InstantConversions.toBigDecimal(from, mockConverter);

        // Assert: the result should be equal to the original BigDecimal
        assertNotNull("Result should not be null", actual);
        assertEquals("Converted BigDecimal should match the original value", expected, actual);
    }
}
