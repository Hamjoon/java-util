package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.PeriodConversions;
import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;
import java.time.Period;
import java.util.Map;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link PeriodConversions#toMap(Object, Converter)}.
 */
public class PeriodConversions_toMap_1_STest {

    @Test
    public void testToMap() {
        // Arrange – a Period instance and a mock Converter that simply returns the supplied value.
        Period period = Period.of(5, 6, 7);
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(Mockito.any(), Mockito.any()))
               .thenAnswer(invocation -> invocation.getArgument(0));

        // Act – convert the Period to a Map.
        Map<String, Object> result = PeriodConversions.toMap(period, mockConverter);

        // Assert – the result is a non‑null map with the expected entries.
        assertNotNull("Resulting map must not be null", result);
        // The implementation uses CompactLinkedMap; verify the concrete type as well.
        assertTrue("Resulting map should be a CompactLinkedMap", result instanceof CompactLinkedMap);

        // Verify map content.
        assertThat(result, aMapWithSize(3));
        assertThat(result, hasEntry("years",   (Object)5));
        assertThat(result, hasEntry("months",  (Object)6));
        assertThat(result, hasEntry("days",    (Object)7));
    }
}
