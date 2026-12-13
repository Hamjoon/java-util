package com.cedarsoftware.util;

import com.cedarsoftware.util.MapUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.util.Map;
import java.util.HashMap;

public class MapUtilities_get_1_SBTest {

    @Test
    public void testGet() {
        // Arrange: a map with a present value, an explicit null, and no entry for a missing key
        Map<String, String> map = new HashMap<>();
        map.put("present", "value");
        map.put("nullKey", null);
        String defaultValue = "default";

        // Act & Assert: value present -> returns the stored value
        assertThat(MapUtilities.get(map, "present", defaultValue), Matchers.is("value"));

        // Act & Assert: key missing -> returns the default
        assertThat(MapUtilities.get(map, "missing", defaultValue), Matchers.is(defaultValue));

        // Act & Assert: key present but mapped to null -> returns the default
        assertThat(MapUtilities.get(map, "nullKey", defaultValue), Matchers.is(defaultValue));

        // Additional sanity check with a different type (Integer)
        Map<Integer, Integer> intMap = new HashMap<>();
        intMap.put(1, 100);
        intMap.put(2, null);
        Integer intDefault = 999;

        assertThat(MapUtilities.get(intMap, 1, intDefault), Matchers.is(100));
        assertThat(MapUtilities.get(intMap, 3, intDefault), Matchers.is(intDefault));
        assertThat(MapUtilities.get(intMap, 2, intDefault), Matchers.is(intDefault));
    }
}
