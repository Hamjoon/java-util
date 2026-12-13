package com.cedarsoftware.util;

import com.cedarsoftware.util.GraphComparator.Delta;
import com.cedarsoftware.util.GraphComparator.Delta.Command;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class GraphComparator_applyDelta_2_SBDTest {

    /** Simple bean used as the source graph object. */
    public static class TestBean {
        public int value;
        public TestBean(int v) { this.value = v; }
    }

    @Test
    public void testApplyDelta() throws Exception {
        // --------------------------------------------------------------------
        // Arrange – source graph, ID fetcher and a mock DeltaProcessor
        // --------------------------------------------------------------------
        TestBean source = new TestBean(10);

        // ID fetcher – returns a constant id for the source object
        GraphComparator.ID idFetcher = mock(GraphComparator.ID.class);
        when(idFetcher.getId(source)).thenReturn("bean-1");

        // Mock processor – we will verify which method is invoked
        GraphComparator.DeltaProcessor deltaProcessor = mock(GraphComparator.DeltaProcessor.class);

        // --------------------------------------------------------------------
        // Arrange – a valid delta that should be applied successfully
        // --------------------------------------------------------------------
        // Delta constructor: (Object source, String id, String fieldName,
        //                    Object oldValue, Object newValue, Object cmd)
        Delta goodDelta = new Delta(
                source,                     // source object (used only for id lookup)
                "bean-1",                  // id that matches the source
                "value",                   // field name that exists on TestBean
                null,                      // old value (not needed for this test)
                42,                        // new value to assign
                Command.OBJECT_ASSIGN_FIELD);

        // --------------------------------------------------------------------
        // Arrange – a delta that refers to a non‑existent object (error case)
        // --------------------------------------------------------------------
        Delta missingDelta = new Delta(
                null,                       // no source object
                "does-not-exist",           // id that will not be found
                "value",                    // field name (irrelevant here)
                null,
                null,
                Command.OBJECT_ASSIGN_FIELD);

        // --------------------------------------------------------------------
        // Act – invoke applyDelta with both deltas
        // --------------------------------------------------------------------
        List<Delta> deltas = new ArrayList<>();
        deltas.add(goodDelta);
        deltas.add(missingDelta);

        List<GraphComparator.DeltaError> errors = GraphComparator.applyDelta(
                source,
                deltas,
                idFetcher,
                deltaProcessor,
                false);

        // --------------------------------------------------------------------
        // Assert – no error for the good delta, one error for the missing one
        // --------------------------------------------------------------------
        assertEquals("Exactly one error should be reported for the missing object", 1, errors.size());
        assertTrue("Error description should contain the missing id",
                errors.get(0).toString().contains("does-not-exist"));

        // --------------------------------------------------------------------
        // Verify – the processor was called only for the good delta
        // --------------------------------------------------------------------
        ArgumentCaptor<Object> srcCaptor = ArgumentCaptor.forClass(Object.class);
        ArgumentCaptor<Field> fieldCaptor = ArgumentCaptor.forClass(Field.class);
        ArgumentCaptor<Delta> deltaCaptor = ArgumentCaptor.forClass(Delta.class);

        verify(deltaProcessor, times(1))
                .processObjectAssignField(srcCaptor.capture(), fieldCaptor.capture(), deltaCaptor.capture());

        // captured source must be the original bean
        assertSame("Processor should receive the original source object", source, srcCaptor.getValue());

        // captured field must be the 'value' field of TestBean
        Field expectedField = TestBean.class.getDeclaredField("value");
        assertEquals("Processor should receive the correct Field instance", expectedField, fieldCaptor.getValue());

        // captured delta must be the goodDelta instance
        assertSame("Processor should receive the exact Delta instance supplied", goodDelta, deltaCaptor.getValue());

        // Ensure no other processor methods were invoked
        verifyNoMoreInteractions(deltaProcessor);
    }
}
