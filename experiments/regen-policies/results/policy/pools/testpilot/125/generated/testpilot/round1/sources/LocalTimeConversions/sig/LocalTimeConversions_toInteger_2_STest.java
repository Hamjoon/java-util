package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalTimeConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.time.LocalTime;

/**
 * Tests for {@link LocalTimeConversions#toInteger(Object, Converter)}.
 */
public class LocalTimeConversions_toInteger_2_STest {

    @Test
    public void testToInteger() {
        // Arrange: a LocalTime representing 01:02:03 (1 hour, 2 minutes, 3 seconds)
        LocalTime time = LocalTime.of(1, 2, 3);
        // Expected integer value is the number of seconds since midnight
        int expectedSeconds = 1 * 3600 + 2 * 60 + 3; // 3723

        // A mock Converter – the method under test should not invoke it for a LocalTime
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act
        int result = LocalTimeConversions.toInteger(time, mockConverter);

        // Assert
        assertThat("LocalTime should be converted to seconds of day", result, Matchers.is(expectedSeconds));

        // Verify that the mock Converter was never used
        Mockito.verifyZeroInteractions(mockConverter);
    }
}
