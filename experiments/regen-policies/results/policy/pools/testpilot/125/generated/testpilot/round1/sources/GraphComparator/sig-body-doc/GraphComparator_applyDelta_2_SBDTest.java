package com.cedarsoftware.util;

import com.cedarsoftware.util.GraphComparator.Delta;
import com.cedarsoftware.util.GraphComparator.DeltaError;
import com.cedarsoftware.util.GraphComparator.Delta.Command;
import com.cedarsoftware.util.GraphComparator.DeltaProcessor;
import com.cedarsoftware.util.GraphComparator.ID;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

public class GraphComparator_applyDelta_2_SBDTest {

    /** Simple bean used as the source graph. */
    public static class TestBean {
        public String value;

        public TestBean(String value) {
            this.value = value;
        }
    }

    @Test
    public void testApplyDelta() {
        // -----------------------------------------------------------------
        // Arrange – create a source object graph with a single identifiable bean
        // -----------------------------------------------------------------
        TestBean source = new TestBean("original");

        // ID fetcher – returns a constant id for the bean
        ID idFetcher = new ID() {
            @Override
            public Object getId(Object o) {
                return (o == source) ? "bean-1" : null;
            }
        };

        // -----------------------------------------------------------------
        // Arrange – build a Delta that assigns a new value to the bean's field
        // -----------------------------------------------------------------
        Delta delta = new Delta();
        delta.id = "bean-1";
        delta.fieldName = "value";
        delta.cmd = Command.OBJECT_ASSIGN_FIELD;
        delta.value = "changed";

        List<Delta> deltas = Collections.singletonList(delta);

        // -----------------------------------------------------------------
        // Arrange – mock the DeltaProcessor and capture the arguments it receives
        // -----------------------------------------------------------------
        DeltaProcessor processor = mock(DeltaProcessor.class);

        // -----------------------------------------------------------------
        // Act – invoke the method under test
        // -----------------------------------------------------------------
        List<DeltaError> errors = GraphComparator.applyDelta(source, deltas, idFetcher, processor, false);

        // -----------------------------------------------------------------
        // Assert – no errors were reported
        // -----------------------------------------------------------------
        assertThat(errors, is(empty()));

        // -----------------------------------------------------------------
        // Assert – the processor was asked to assign the field correctly
        // -----------------------------------------------------------------
        ArgumentCaptor<Object> srcCaptor = ArgumentCaptor.forClass(Object.class);
        ArgumentCaptor<Field> fieldCaptor = ArgumentCaptor.forClass(Field.class);
        ArgumentCaptor<Delta> deltaCaptor = ArgumentCaptor.forClass(Delta.class);

        verify(processor, times(1))
                .processObjectAssignField(srcCaptor.capture(), fieldCaptor.capture(), deltaCaptor.capture());

        // The source object passed to the processor must be our bean
        assertSame(source, srcCaptor.getValue());

        // The reflected field must be the "value" field of TestBean
        Field capturedField = fieldCaptor.getValue();
        assertNotNull(capturedField);
        assertEquals("value", capturedField.getName());
        assertEquals(String.class, capturedField.getType());

        // The delta object must be the same instance we supplied
        assertSame(delta, deltaCaptor.getValue());
    }
}
