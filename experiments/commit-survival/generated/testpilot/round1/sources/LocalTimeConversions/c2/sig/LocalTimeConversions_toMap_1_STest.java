package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.LocalTime;
import java.util.Map;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.Assert.*;

public class LocalTimeConversions_toMap_1_STest {

    @Test
    public void testToMap() {
        // Arrange – a mock Converter that simply returns the supplied value (identity conversion)
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(Mockito.any(), Mockito.any()))
               .thenAnswer(invocation -> invocation.getArgument(0));

        // Act & Assert – passing a null source should yield a null map
        assertNull("toMap(null, …) must return null", LocalTimeConversions.toMap(null, mockConverter));

        // Arrange – a concrete LocalTime instance
        LocalTime time = LocalTime.of(13, 45, 30, 123_456_789);

        // Act – convert the LocalTime to a map
        Map<String, Object> result = LocalTimeConversions.toMap(time, mockConverter);

        // Assert – the result should be a non‑null map with the expected entries
        assertNotNull("Resulting map must not be null", result);
        assertTrue("Result should be a CompactLinkedMap", result instanceof CompactLinkedMap);

        // Verify each component is present and correctly converted
        assertThat(result, allOf(
                hasEntry("hour",   (Object) time.getHour()),
                hasEntry("minute", (Object) time.getMinute()),
                hasEntry("second", (Object) time.getSecond()),
                hasEntry("nano",   (Object) time.getNano())
        ));

        // Verify that the mock converter was invoked for each field (4 times)
        Mockito.verify(mockConverter, Mockito.times(4))
               .convert(Mockito.any(), Mockito.any());
    }
}
