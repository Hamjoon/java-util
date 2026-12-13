package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.time.LocalTime;

import static org.junit.Assert.*;

public class LocalTimeConversions_toBigDecimal_6_STest {

    @Test
    public void testToBigDecimal() {
        // Arrange: a LocalTime with a known nanosecond component
        LocalTime time = LocalTime.of(12, 34, 56, 789_000_000); // 12:34:56.789
        // Expected total seconds as a BigDecimal: 12*3600 + 34*60 + 56 + 0.789 = 45296.789
        BigDecimal expected = new BigDecimal("45296.789");

        // A mock Converter – it should never be invoked for a LocalTime conversion
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: perform the conversion
        BigDecimal result = LocalTimeConversions.toBigDecimal(time, mockConverter);

        // Assert: the result matches the expected value (ignoring scale differences)
        assertEquals(0, expected.compareTo(result));

        // Verify that the mock Converter was not used
        Mockito.verifyNoInteractions(mockConverter);
    }
}
