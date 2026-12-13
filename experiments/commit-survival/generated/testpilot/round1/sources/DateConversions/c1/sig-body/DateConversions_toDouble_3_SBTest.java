package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DateConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.util.Date;
import static org.junit.Assert.*;

public class DateConversions_toDouble_3_SBTest {

    @Test
    public void testToDouble() {
        // Arrange: create a known Date instance (epoch milliseconds)
        long epochMillis = 1_234_567_890L; // corresponds to 1234567.89 seconds
        Date date = new Date(epochMillis);

        // A Converter is required by the method signature but not used in the implementation.
        // We can safely pass a mock or null; here we use a mock for completeness.
        Converter mockConverter = org.mockito.Mockito.mock(Converter.class);

        // Act: invoke the static toDouble method
        double result = DateConversions.toDouble(date, mockConverter);

        // Assert: the result should be the epoch seconds as a double
        double expected = epochMillis / 1000.0;
        assertEquals("The double conversion of Date should equal epoch seconds", expected, result, 1e-9);
    }
}
