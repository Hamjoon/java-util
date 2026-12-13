package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import java.math.BigInteger;
import java.time.LocalTime;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class LocalTimeConversions_toBigInteger_5_SBTest {

    @Test
    public void testToBigInteger() {
        // Arrange: create a LocalTime with a known nanosecond-of-day value
        LocalTime lt = LocalTime.of(12, 34, 56, 789_123_456); // 12:34:56.789123456
        BigInteger expected = BigInteger.valueOf(lt.toNanoOfDay());

        // The Converter argument is not used by the method, so a mock is sufficient
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: invoke the static conversion method
        BigInteger result = LocalTimeConversions.toBigInteger(lt, mockConverter);

        // Assert: the result matches the expected nanosecond count as a BigInteger
        assertEquals("BigInteger conversion of LocalTime should match toNanoOfDay()", expected, result);

        // Verify that the converter was not interacted with (method should ignore it)
        Mockito.verifyNoInteractions(mockConverter);
    }
}
