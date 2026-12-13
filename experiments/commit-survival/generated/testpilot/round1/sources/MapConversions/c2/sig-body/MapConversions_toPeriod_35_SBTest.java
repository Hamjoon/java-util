package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.Period;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;

public class MapConversions_toPeriod_35_SBTest {

    @Test
    public void testToPeriod() {
        // Arrange – a map that does NOT contain the special keys VALUE or V
        CompactLinkedMap<String, Object> map = new CompactLinkedMap<>();
        map.put(MapConversions.YEARS, "3");   // String that must be converted to int
        // MONTHS key is omitted on purpose – default 0 should be used
        map.put(MapConversions.DAYS, "7");

        // Mock a Converter that simply returns the integer value of the supplied object
        Converter converter = Mockito.mock(Converter.class);
        Mockito.when(converter.convert("3", int.class)).thenReturn(Integer.valueOf(3));
        Mockito.when(converter.convert("7", int.class)).thenReturn(Integer.valueOf(7));
        // The method will also request conversion of the default value 0 (as Integer)
        Mockito.when(converter.convert(0, int.class)).thenReturn(Integer.valueOf(0));

        // Act
        Period result = MapConversions.toPeriod(map, converter);

        // Assert – the period must reflect the supplied values and the default for months
        Period expected = Period.of(3, 0, 7);
        assertThat(result, equalTo(expected));

        // Verify that the converter was called exactly three times with the expected arguments
        Mockito.verify(converter).convert("3", int.class);
        Mockito.verify(converter).convert(0, int.class); // months default
        Mockito.verify(converter).convert("7", int.class);
        Mockito.verifyNoMoreInteractions(converter);
    }
}
