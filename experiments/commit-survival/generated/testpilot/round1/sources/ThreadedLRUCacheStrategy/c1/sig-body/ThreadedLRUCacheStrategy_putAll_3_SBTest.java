package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.ThreadedLRUCacheStrategy;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ThreadedLRUCacheStrategy_putAll_3_SBTest {

    @Test
    public void testPutAll() {
        // Arrange – create a simple map with three entries
        Map<Integer, String> source = new HashMap<>();
        source.put(1, "one");
        source.put(2, "two");
        source.put(3, "three");

        // Create a spy of the cache so we can verify that put(...) is invoked for each entry
        ThreadedLRUCacheStrategy<Integer, String> realCache = new ThreadedLRUCacheStrategy<>();
        ThreadedLRUCacheStrategy<Integer, String> cache = Mockito.spy(realCache);

        // Act – invoke the method under test
        cache.putAll(source);

        // Assert – verify that put was called exactly once for each entry with the correct arguments
        Mockito.verify(cache, Mockito.times(1)).put(1, "one");
        Mockito.verify(cache, Mockito.times(1)).put(2, "two");
        Mockito.verify(cache, Mockito.times(1)).put(3, "three");

        // Additionally, ensure that the entries are actually stored in the cache
        assertThat(cache.get(1), is("one"));
        assertThat(cache.get(2), is("two"));
        assertThat(cache.get(3), is("three"));

        // The cache size should now be 3 (assuming no eviction policy triggered)
        assertThat(cache.size(), is(3));
    }
}
