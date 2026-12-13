package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DateConversions;
import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.util.Date;

/**
 * Tests for {@link DateConversions#toDouble(Object, Converter)}.
 */
public class DateConversions_toDouble_3_SBTest {

    @Test
    public void testToDouble() {
        // Arrange: a known timestamp (milliseconds since epoch)
        long millis = 123_456_789L;               // 123,456.789 seconds
        Date date = new Date(millis);

        // The Converter argument is not used by the implementation, but we provide a mock
        // to verify that it is indeed ignored.
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: invoke the method under test
        double result = DateConversions.toDouble(date, mockConverter);

        // Assert: the result should be the epoch seconds as a double
        double expected = millis / 1000.0;
        assertEquals("The double value should represent seconds since epoch", expected, result, 1e-9);

        // Verify that the converter was never interacted with
        Mockito.verifyZeroInteractions(mockConverter);
    }
}
