package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateTimeConversions;
import org.junit.Test;
import java.time.Instant;
import java.time.LocalDateTime;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link LocalDateTimeConversions#toLong(Object, Converter)}.
 */
public class LocalDateTimeConversions_toLong_4_SBTest {

    @Test
    public void testToLong() {
        // Arrange: create a mock Converter that pretends to convert any LocalDateTime to a known Instant
        Converter mockConverter = Mockito.mock(Converter.class);
        Instant expectedInstant = Instant.ofEpochMilli(1_609_459_200_000L); // 2020‑12‑31T00:00:00Z
        LocalDateTime dummyInput = LocalDateTime.of(2020, 12, 31, 0, 0);

        Mockito.when(mockConverter.convert(Mockito.eq(dummyInput), Mockito.eq(Instant.class)))
               .thenReturn(expectedInstant);

        // Act: invoke the method under test with a LocalDateTime (the type it expects)
        long result = LocalDateTimeConversions.toLong(dummyInput, mockConverter);

        // Assert: the returned long must be the epoch milli of the Instant supplied by the mock
        assertThat(result, is(expectedInstant.toEpochMilli()));
        assertEquals(expectedInstant.toEpochMilli(), result);
    }
}
