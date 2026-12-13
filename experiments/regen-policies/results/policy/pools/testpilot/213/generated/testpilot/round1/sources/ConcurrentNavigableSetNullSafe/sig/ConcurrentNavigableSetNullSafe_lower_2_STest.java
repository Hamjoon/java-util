package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.concurrent.ConcurrentSkipListSet;

/**
 * Tests for {@link ConcurrentNavigableSetNullSafe#lower(Object)}.
 */
public class ConcurrentNavigableSetNullSafe_lower_2_STest {

    @Test
    public void testLower() {
        // Create a null‑safe concurrent navigable set backed by a ConcurrentSkipListSet
        ConcurrentNavigableSetNullSafe<String> set =
                new ConcurrentNavigableSetNullSafe<>(new ConcurrentSkipListSet<>());

        // Populate the set
        set.add("a");
        set.add("b");
        set.add("c");

        // The element immediately lower than "b" is "a"
        assertThat(set.lower("b"), Matchers.equalTo("a"));

        // There is no element lower than the smallest element ("a")
        assertThat(set.lower("a"), Matchers.nullValue());

        // The implementation should safely handle a null argument and return null
        assertThat(set.lower(null), Matchers.nullValue());
    }
}
