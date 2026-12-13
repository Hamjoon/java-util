package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.TimestampConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.sql.Timestamp;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

public class TimestampConversions_toLong_10_SBTest {

    @Test
    public void testToLong() {
        // Arrange: create a known Timestamp instance
        Timestamp ts = Timestamp.valueOf("2023-01-01 12:34:56.789");
        long expected = ts.getTime();

        // A mock Converter is supplied even though the implementation does not use it
        Converter mockConverter = mock(Converter.class);

        // Act: invoke the static conversion method
        long actual = TimestampConversions.toLong(ts, mockConverter);

        // Assert: the returned value must equal the timestamp's epoch milliseconds
        assertThat(actual, is(expected));

        // Verify that the converter was never interacted with (method is independent of it)
        verifyZeroInteractions(mockConverter);
    }
}
