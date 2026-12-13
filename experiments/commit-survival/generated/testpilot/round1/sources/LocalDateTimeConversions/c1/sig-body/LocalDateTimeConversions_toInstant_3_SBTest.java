package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests the {@code LocalDateTimeConversions.toInstant(Object, Converter)} method.
 */
public class LocalDateTimeConversions_toInstant_3_SBTest {

    @Test
    public void testToInstant() {
        // Arrange: a known ZonedDateTime and a mock Converter (which should not be used)
        ZoneId zone = ZoneId.of("UTC");
        ZonedDateTime zonedDateTime = ZonedDateTime.of(2023, 5, 10, 12, 34, 56, 0, zone);
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: invoke the method under test
        Instant instant = LocalDateTimeConversions.toInstant(zonedDateTime, mockConverter);

        // Assert: the returned Instant matches the ZonedDateTime's instant
        assertThat(instant, is(zonedDateTime.toInstant()));

        // Verify that the mock Converter was never interacted with (the method should
        // simply cast the ZonedDateTime to an Instant without delegating to the converter)
        Mockito.verifyZeroInteractions(mockConverter);
    }
}
