package com.cedarsoftware.util.convert;

import org.junit.Test;
import java.time.LocalTime;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;

public class LocalTimeConversions_toString_9_SUTest {

    @Test
    public void testToString() {
        // Arrange: create a LocalTime instance
        LocalTime time = LocalTime.of(13, 45, 30, 123_000_000); // 13:45:30.123
        String expected = time.toString();   // the format produced by LocalTime.toString()

        // Act: invoke the method under test. The converter argument is not used by the
        // implementation, so we can safely pass null.
        String result = LocalTimeConversions.toString(time, null);

        // Assert: the result should match the expected string representation.
        assertThat(result, is(expected));
    }
}
