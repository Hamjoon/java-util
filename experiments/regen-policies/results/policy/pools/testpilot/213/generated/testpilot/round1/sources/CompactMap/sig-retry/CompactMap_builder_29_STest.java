package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import com.cedarsoftware.util.CompactMap.Builder;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class CompactMap_builder_29_STest {

    @Test
    public void testBuilder() {
        // Build a map with two entries using the fluent builder API
        CompactMap<String, Integer> map = CompactMap.<String, Integer>builder()
                .add("one", 1)
                .add("two", 2)
                .build();

        // Verify the resulting map is a CompactMap and contains the expected data
        assertThat(map, instanceOf(CompactMap.class));
        assertEquals(2, map.size());
        assertEquals(Integer.valueOf(1), map.get("one"));
        assertEquals(Integer.valueOf(2), map.get("two"));

        // Verify that the builder can be reused without affecting already built maps
        Builder<String, Integer> reusableBuilder = CompactMap.builder();
        reusableBuilder.add("alpha", 10);
        CompactMap<String, Integer> firstMap = reusableBuilder.build();

        // Add another entry after the first build
        reusableBuilder.add("beta", 20);
        CompactMap<String, Integer> secondMap = reusableBuilder.build();

        // The first map must not contain the entry added after it was built
        assertNull(firstMap.get("beta"));
        assertEquals(Integer.valueOf(10), firstMap.get("alpha"));

        // The second map must contain both entries
        assertEquals(Integer.valueOf(10), secondMap.get("alpha"));
        assertEquals(Integer.valueOf(20), secondMap.get("beta"));
    }
}
