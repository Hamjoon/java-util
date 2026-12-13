package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.OffsetTimeConversions;
import org.junit.Test;
import java.time.OffsetTime;
import java.time.ZoneOffset;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link OffsetTimeConversions#toString(Object, Converter)}.
 */
public class OffsetTimeConversions_toString_1_STest {

    @Test
    public void testToString() {
        // Arrange: create an OffsetTime instance and a mock Converter
        OffsetTime offsetTime = OffsetTime.of(13, 45, 30, 0, ZoneOffset.ofHoursMinutes(2, 0));
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: invoke the method under test
        String result = OffsetTimeConversions.toString(offsetTime, mockConverter);

        // Assert: the result should be the ISO‑8601 representation of the OffsetTime
        assertThat(result, is("13:45:30+02:00"));

        // Verify that the Converter was not used (the method should rely on OffsetTime's own toString)
        Mockito.verifyZeroInteractions(mockConverter);
    }
}
