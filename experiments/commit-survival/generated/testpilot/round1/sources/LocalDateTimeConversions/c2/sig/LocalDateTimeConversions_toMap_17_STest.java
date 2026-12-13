package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateTimeConversions;
import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * Tests for {@link LocalDateTimeConversions#toMap(Object, Converter)}.
 */
public class LocalDateTimeConversions_toMap_17_STest {

    @Test
    public void testToMap() {
        // Arrange – a known LocalDateTime instance
        LocalDateTime ldt = LocalDateTime.of(2023, 5, 17, 13, 45, 30, 123_456_789);

        // A mock Converter – the method under test should not invoke it
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act – convert the LocalDateTime to a map
        Map<?, ?> result = LocalDateTimeConversions.toMap(ldt, mockConverter);

        // Assert – the result is a CompactLinkedMap containing the expected entries
        assertTrue("Result should be a CompactLinkedMap", result instanceof CompactLinkedMap);
        assertThat(result, Matchers.hasEntry("year",   2023));
        assertThat(result, Matchers.hasEntry("month",  5));
        assertThat(result, Matchers.hasEntry("day",    17));
        assertThat(result, Matchers.hasEntry("hour",   13));
        assertThat(result, Matchers.hasEntry("minute", 45));
        assertThat(result, Matchers.hasEntry("second", 30));
        assertThat(result, Matchers.hasEntry("nano",   123_456_789));

        // Verify that the Converter was not used at all
        Mockito.verifyZeroInteractions(mockConverter);
    }
}
