package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Collection;
import java.util.function.Function;

import static org.junit.Assert.assertSame;

/**
 * Tests for {@link ReflectionUtils#setClassFieldsCache(Map)}.
 */
public class ReflectionUtils_setClassFieldsCache_2_SUTest {

    @Test
    public void testSetClassFieldsCache() throws Exception {
        // ----- arrange -------------------------------------------------------
        // a simple class whose field we will cache
        class Sample {
            public int value;
        }

        // obtain the real Field instance for the cache entry
        Field field = Sample.class.getDeclaredField("value");
        List<Field> cachedFields = Collections.singletonList(field);

        // create a mock cache map and program it to return our cached list via computeIfAbsent
        @SuppressWarnings("unchecked")
        Map<Object, Collection<Field>> mockCache = Mockito.mock(Map.class);
        // any key + any mapping function should yield our cached collection
        Mockito.when(mockCache.computeIfAbsent(Mockito.any(), Mockito.<Function<Object, Collection<Field>>>any()))
               .thenReturn(cachedFields);

        // ----- act -----------------------------------------------------------
        // install the mock cache
        ReflectionUtils.setClassFieldsCache(mockCache);
        // invoke a method that should consult the cache
        List<Field> result = ReflectionUtils.getDeclaredFields(Sample.class);

        // ----- assert --------------------------------------------------------
        // verify that the cache was consulted via computeIfAbsent
        Mockito.verify(mockCache).computeIfAbsent(Mockito.any(), Mockito.any());
        // the result should be exactly the collection we supplied
        assertSame("Returned fields should be the cached collection", cachedFields, result);
    }
}
