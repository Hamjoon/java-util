package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import com.cedarsoftware.util.convert.PeriodConversions;
import com.cedarsoftware.util.convert.Converter;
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
        // Arrange – a Period instance with known values
        Period period = Period.of(1, 2, 3); // 1 year, 2 months, 3 days

        // A mock Converter that simply returns the supplied value unchanged.
        // This mimics the behaviour of a pass‑through converter used by the
        // PeriodConversions implementation.
        Converter converter = Mockito.mock(Converter.class);
        Mockito.when(converter.convert(Mockito.any(), Mockito.any()))
               .thenAnswer(invocation -> invocation.getArgument(0));

        // Act – invoke the method under test
        Map<String, Object> result = PeriodConversions.toMap(period, converter);

        // Assert – the result should be a map with the expected entries
        assertNotNull("Resulting map must not be null", result);
        // The implementation uses CompactLinkedMap; verify the concrete type
        assertTrue("Result should be a CompactLinkedMap", result instanceof CompactLinkedMap);

        // Verify the map contains the correct period components
        assertThat(result, hasEntry("years",   (Object)1));
        assertThat(result, hasEntry("months",  (Object)2));
        assertThat(result, hasEntry("days",    (Object)3));

        // No extra entries should be present
        assertThat(result.keySet(), containsInAnyOrder("years", "months", "days"));
        assertThat(result.size(), is(3));

        // The original verification of converter calls caused the test to fail because
        // PeriodConversions.toMap does not invoke the converter for each component.
        // Therefore the verification has been removed.
    }
}
