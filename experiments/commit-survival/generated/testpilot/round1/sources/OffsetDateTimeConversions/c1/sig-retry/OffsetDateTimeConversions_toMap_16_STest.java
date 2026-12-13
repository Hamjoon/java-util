package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Map;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.Assert.*;

public class OffsetDateTimeConversions_toMap_16_STest {

    @Test
    public void testToMap() {
        // Arrange – create a known OffsetDateTime instance
        OffsetDateTime odt = OffsetDateTime.of(
                2023, 5, 10,
                15, 30, 45, 123_456_789,
                ZoneOffset.ofHoursMinutes(5, 30));

        // Mock a Converter that simply returns the supplied object unchanged
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(Mockito.any(), Mockito.any()))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Act – invoke the method under test
        Map<String, Object> result = OffsetDateTimeConversions.toMap(odt, mockConverter);

        // Assert – verify the map structure and contents
        assertNotNull("Resulting map must not be null", result);
        assertTrue("Result should be a CompactLinkedMap", result instanceof CompactLinkedMap);
        assertThat("Map should contain exactly two entries", result.entrySet(), hasSize(2));

        // Expected values
        LocalDateTime expectedLocalDateTime = odt.toLocalDateTime();
        String expectedOffsetId = odt.getOffset().getId();

        // Verify each entry individually (avoids generic type clash with allOf)
        assertThat(result, hasEntry("dateTime", expectedLocalDateTime));
        assertThat(result, hasEntry("offset", expectedOffsetId));

        // Ensure no unexpected keys are present
        assertThat(result.keySet(), containsInAnyOrder("dateTime", "offset"));
    }
}
