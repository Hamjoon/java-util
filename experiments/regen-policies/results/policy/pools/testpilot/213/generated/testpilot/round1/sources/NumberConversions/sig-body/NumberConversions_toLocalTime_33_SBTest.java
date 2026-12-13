package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.time.LocalTime;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class NumberConversions_toLocalTime_33_SBTest {

    @Test
    public void testToLocalTime() {
        // Arrange – a mock Converter (the method does not use it, but the signature requires it)
        Converter converter = Mockito.mock(Converter.class);

        // Act & Assert – valid conversions
        assertEquals(LocalTime.MIDNIGHT,
                NumberConversions.toLocalTime(0L, converter));

        assertEquals(LocalTime.of(0, 0, 1),
                NumberConversions.toLocalTime(1_000, converter));

        assertEquals(LocalTime.of(23, 59, 59, 999_000_000),
                NumberConversions.toLocalTime(86_399_999L, converter));

        // Act & Assert – negative value should throw IllegalArgumentException
        try {
            NumberConversions.toLocalTime(-1, converter);
            fail("Expected IllegalArgumentException for negative millis");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(),
                    Matchers.containsString("must be >= 0"));
        }

        // Act & Assert – value larger than the maximum allowed millis should throw IllegalArgumentException
        try {
            NumberConversions.toLocalTime(86_400_000L, converter);
            fail("Expected IllegalArgumentException for millis exceeding the day length");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(),
                    Matchers.containsString("must be >= 0 && <= 86399999"));
        }
    }
}
