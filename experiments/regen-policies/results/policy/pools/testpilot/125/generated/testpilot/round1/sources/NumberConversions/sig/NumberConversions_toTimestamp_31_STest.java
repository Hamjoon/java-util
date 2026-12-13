package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import org.junit.Test;
import java.sql.Timestamp;
import java.util.Date;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.mockito.Mockito.*;

public class NumberConversions_toTimestamp_31_STest {

    @Test
    public void testToTimestamp() {
        // 1. Convert java.util.Date to Timestamp
        Date utilDate = new Date(1609459200123L); // 2021-01-01 00:00:00.123 UTC
        Timestamp tsFromDate = NumberConversions.toTimestamp(utilDate, null);
        assertNotNull("Timestamp from java.util.Date should not be null", tsFromDate);
        assertEquals("Timestamp value should match Date.getTime()", utilDate.getTime(), tsFromDate.getTime());

        // 2. Convert Long (epoch millis) to Timestamp
        Long epochMillis = 1609459200456L; // 2021-01-01 00:00:00.456 UTC
        Timestamp tsFromLong = NumberConversions.toTimestamp(epochMillis, null);
        assertNotNull("Timestamp from Long should not be null", tsFromLong);
        assertEquals("Timestamp value should match Long epoch millis", epochMillis.longValue(), tsFromLong.getTime());

        // 3. Convert null input should return null
        Timestamp tsFromNull = NumberConversions.toTimestamp(null, null);
        assertNull("Timestamp from null input should be null", tsFromNull);

        // 4. Use a custom Converter for an unknown type
        class Foo {}
        Foo foo = new Foo();
        Timestamp expectedFooTs = new Timestamp(12345L);
        Converter mockConverter = mock(Converter.class);
        // Configure mock to return expectedFooTs when asked to convert Foo to Timestamp
        when(mockConverter.convert(eq(foo), eq(Timestamp.class))).thenReturn(expectedFooTs);

        Timestamp tsFromFoo = NumberConversions.toTimestamp(foo, mockConverter);
        assertNotNull("Timestamp from custom Converter should not be null", tsFromFoo);
        assertSame("Timestamp should be the one returned by the mock Converter", expectedFooTs, tsFromFoo);

        // Verify that the mock was called exactly once with the expected arguments
        verify(mockConverter, times(1)).convert(eq(foo), eq(Timestamp.class));
    }
}
