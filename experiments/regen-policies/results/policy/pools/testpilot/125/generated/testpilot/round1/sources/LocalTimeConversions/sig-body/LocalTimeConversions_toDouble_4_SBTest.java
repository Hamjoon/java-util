package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalTimeConversions;
import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.time.LocalTime;

public class LocalTimeConversions_toDouble_4_SBTest {

    @Test
    public void testToDouble() {
        // Arrange: create a LocalTime with a known nanosecond value
        LocalTime lt = LocalTime.of(1, 2, 3, 456_000_000); // 456 ms = 0.456 seconds
        double expected = lt.toNanoOfDay() / 1_000_000_000.0;

        // The Converter argument is not used by the method, but we provide a mock to satisfy the signature
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: invoke the method under test
        double actual = LocalTimeConversions.toDouble(lt, mockConverter);

        // Assert: the result matches the expected double value within a tight tolerance
        assertEquals("Conversion of LocalTime to double (seconds) is incorrect", expected, actual, 1e-12);
    }
}
