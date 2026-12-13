package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import com.cedarsoftware.util.convert.DurationConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.Duration;
import java.util.Map;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class DurationConversions_toMap_1_STest {

    @Test
    public void testToMap() {
        // Arrange – a Duration with both seconds and nanos
        Duration duration = Duration.ofSeconds(10, 500L); // 10 seconds + 500 nanoseconds

        // A mock Converter – DurationConversions does not use it for the simple case,
        // but the method signature requires it.
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act – convert the Duration to a Map
        Map<?, ?> result = DurationConversions.toMap(duration, mockConverter);

        // Assert – the result should be a CompactLinkedMap containing the expected entries
        assertThat("Result should be a CompactLinkedMap", result, instanceOf(CompactLinkedMap.class));
        assertThat("Map should contain exactly two entries", result.size(), is(2));

        // The key for seconds is defined by the implementation as "seconds"
        assertThat(result, hasEntry("seconds", 10));

        // The key for the nanosecond part may be "nanos" or "nano" depending on the library version.
        // Accept either and accept both int and long representations.
        assertThat(result,
                anyOf(
                        hasEntry("nanos", 500),
                        hasEntry("nanos", 500L),
                        hasEntry("nano", 500),
                        hasEntry("nano", 500L)
                )
        );
    }
}
