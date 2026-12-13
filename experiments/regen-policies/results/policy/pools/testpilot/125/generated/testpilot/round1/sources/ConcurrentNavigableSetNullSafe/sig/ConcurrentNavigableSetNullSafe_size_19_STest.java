package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.concurrent.ConcurrentSkipListSet;
import java.lang.reflect.Field;

/**
 * Tests for {@link ConcurrentNavigableSetNullSafe#size()}.
 */
public class ConcurrentNavigableSetNullSafe_size_19_STest {

    @Test
    public void testSize() throws Exception {
        // ----- normal case: underlying set is non‑null -----
        ConcurrentSkipListSet<String> underlying = new ConcurrentSkipListSet<>();
        underlying.add("alpha");
        underlying.add("beta");

        ConcurrentNavigableSetNullSafe<String> wrapper = new ConcurrentNavigableSetNullSafe<>(underlying);
        assertEquals("Size should reflect the number of elements in the underlying set", 2, wrapper.size());

        // ----- null‑safe case: underlying set is forced to null via reflection -----
        // (the class is expected to treat a null delegate as an empty set)
        Field setField = wrapper.getClass().getDeclaredField("set");
        setField.setAccessible(true);
        setField.set(wrapper, null);

        assertEquals("Size should be 0 when the underlying set is null", 0, wrapper.size());
    }
}
