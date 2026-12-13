package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.ThreadedLRUCacheStrategy;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.Map;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import static org.mockito.Mockito.times;

public class ThreadedLRUCacheStrategy_putAll_3_SBTest {

    @Test
    public void testPutAll() {
        // Arrange – create a simple map with three entries
        Map<Integer, String> source = new HashMap<>();
        source.put(1, "one");
        source.put(2, "two");
        source.put(3, "three");

        // The ThreadedLRUCacheStrategy does not have a no‑arg constructor.
        // Provide a reasonable max size (e.g., 10) so the cache can be instantiated.
        ThreadedLRUCacheStrategy<Integer, String> realCache = new ThreadedLRUCacheStrategy<>(10);
        ThreadedLRUCacheStrategy<Integer, String> cache = Mockito.spy(realCache);

        // Act – invoke the method under test
        cache.putAll(source);

        // Assert – verify that put was called exactly once for each entry with the correct arguments
        Mockito.verify(cache, times(1)).put(1, "one");
        Mockito.verify(cache, times(1)).put(2, "two");
        Mockito.verify(cache, times(1)).put(3, "three");

        // Additionally, ensure that the entries are actually stored in the cache
        assertThat(cache.get(1), is("one"));
        assertThat(cache.get(2), is("two"));
        assertThat(cache.get(3), is("three"));

        // The cache size should now be 3 (assuming no eviction policy triggered)
        assertThat(cache.size(), is(3));
    }
}
