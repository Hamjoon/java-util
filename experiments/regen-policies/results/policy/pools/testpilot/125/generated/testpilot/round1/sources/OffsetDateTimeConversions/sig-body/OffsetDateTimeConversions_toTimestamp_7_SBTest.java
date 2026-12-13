package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.OffsetDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.sql.Timestamp;
import org.mockito.Mockito;

public class OffsetDateTimeConversions_toTimestamp_7_SBTest {

    @Test
    public void testToTimestamp() {
        // Arrange: create a known OffsetDateTime and a mock Converter (not used by the method)
        OffsetDateTime odt = OffsetDateTime.of(2023, 5, 10, 12, 34, 56, 123_456_789, ZoneOffset.UTC);
        Converter mockConverter = Mockito.mock(Converter.class);

        // Expected Timestamp built directly from the OffsetDateTime's instant
        Timestamp expected = Timestamp.from(odt.toInstant());

        // Act: invoke the method under test
        Timestamp actual = OffsetDateTimeConversions.toTimestamp(odt, mockConverter);

        // Assert: the returned Timestamp matches the expected one (both milliseconds and nanos)
        assertEquals("Timestamp milliseconds should match", expected.getTime(), actual.getTime());
        assertEquals("Timestamp nanos should match", expected.getNanos(), actual.getNanos());
        // Additionally, ensure the object is indeed a java.sql.Timestamp
        assertTrue("Result should be an instance of Timestamp", actual instanceof Timestamp);
    }
}
