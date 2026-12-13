package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.OffsetDateTimeConversions;
import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.sql.Timestamp;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;

/**
 * Tests for {@link OffsetDateTimeConversions#toTimestamp(Object, Converter)}.
 */
public class OffsetDateTimeConversions_toTimestamp_7_SBTest {

    @Test
    public void testToTimestamp() {
        // Arrange: create a known OffsetDateTime and the expected Timestamp
        OffsetDateTime odt = OffsetDateTime.of(2023, 1, 1, 12, 34, 56, 0, ZoneOffset.ofHours(2));
        Timestamp expected = Timestamp.from(odt.toInstant());

        // A Converter is required by the signature but not used by the method.
        // Use a Mockito mock to satisfy the parameter.
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: invoke the static conversion method
        Timestamp actual = OffsetDateTimeConversions.toTimestamp(odt, mockConverter);

        // Assert: the returned Timestamp must match the expected value
        assertEquals("Timestamp should match the instant of the OffsetDateTime", expected, actual);

        // Additional sanity checks
        assertEquals("Nanoseconds should be preserved", expected.getNanos(), actual.getNanos());
        assertEquals("Time in milliseconds should be identical", expected.getTime(), actual.getTime());
    }
}
