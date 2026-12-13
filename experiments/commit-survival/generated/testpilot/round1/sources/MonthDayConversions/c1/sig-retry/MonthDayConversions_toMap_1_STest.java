package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MonthDayConversions;
import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.time.MonthDay;

/**
 * Tests for {@link MonthDayConversions#toMap(Object, Converter)}.
 */
public class MonthDayConversions_toMap_1_STest {

    @Test
    public void testToMap() {
        // Arrange: a MonthDay instance and a mock Converter (the mock is not required to be called,
        // but we keep it to match the method signature)
        MonthDay monthDay = MonthDay.of(5, 15);
        Converter mockConverter = Mockito.mock(Converter.class);
        // The mock can simply return the supplied value for any conversion request.
        Mockito.when(mockConverter.convert(Mockito.any(), Mockito.eq(Integer.class)))
               .thenAnswer(invocation -> invocation.getArgument(0));

        // Act: invoke the method under test
        Object result = MonthDayConversions.toMap(monthDay, mockConverter);

        // Assert: the result should be a CompactLinkedMap with the expected keys/values
        assertTrue("Result should be a CompactLinkedMap", result instanceof CompactLinkedMap);
        CompactLinkedMap map = (CompactLinkedMap) result;

        assertThat("Map should contain exactly two entries", map.size(), Matchers.is(2));
        assertThat("Month entry should be 5", map.get("month"), Matchers.is(5));
        assertThat("Day entry should be 15", map.get("day"), Matchers.is(15));

        // No verification of converter interactions is performed because the current
        // implementation of MonthDayConversions.toMap does not invoke the converter for
        // the individual month and day values.
    }
}
