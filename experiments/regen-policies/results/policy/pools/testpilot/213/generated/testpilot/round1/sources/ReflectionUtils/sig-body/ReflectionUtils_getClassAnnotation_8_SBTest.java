package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ReflectionUtils_getClassAnnotation_8_SBTest {

    @Retention(RetentionPolicy.RUNTIME)
    private @interface TestAnno {
        String value() default "default";
    }

    @TestAnno("present")
    private static class AnnotatedClass {
    }

    @Test
    public void testGetClassAnnotation() {
        // Positive case: annotation is present on the class
        TestAnno anno = ReflectionUtils.getClassAnnotation(AnnotatedClass.class, TestAnno.class);
        assertThat("Annotation should be found on AnnotatedClass", anno, notNullValue());
        assertThat(anno.value(), is("present"));

        // Negative case: class argument is null → should return null
        TestAnno nullResult = ReflectionUtils.getClassAnnotation(null, TestAnno.class);
        assertThat("When classToCheck is null the result must be null", nullResult, nullValue());

        // Negative case: annotation not present on the class
        class NoAnnoClass { }
        TestAnno missing = ReflectionUtils.getClassAnnotation(NoAnnoClass.class, TestAnno.class);
        assertThat("When annotation is absent the result must be null", missing, nullValue());
    }
}
