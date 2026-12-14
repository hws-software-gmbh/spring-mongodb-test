/*
 * The MIT License (MIT)
 *
 * Copyright (c) 2026 HWS Software GmbH, Jimi Steidl <www.hws-software.com>
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in all
 * copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
 * SOFTWARE.
 */

package com.hwssoftware.springmongotest;

import org.junit.jupiter.api.Test;
import org.springframework.test.context.TestContext;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class MongoDBTestExecutionListenerTest {
    @SuppressWarnings("unchecked")
    private final AnnotationHandler<Doc> mongoDB = mock(AnnotationHandler.class);
    @SuppressWarnings("unchecked")
    private final AnnotationHandler<GridFsFile> gridFs = mock(AnnotationHandler.class);
    private final TestContext ctx = mock(TestContext.class);
    private final MongoDBTestExecutionListener listener = new MongoDBTestExecutionListener(mongoDB, gridFs);

    @Test
    public void beforeTestMethodRunsEachCleanupExactlyOnce() throws Exception {
        doReturn(Fixture.class).when(ctx).getTestClass();
        when(ctx.getTestMethod()).thenReturn(Fixture.class.getDeclaredMethod("annotated"));

        listener.beforeTestMethod(ctx);

        verify(mongoDB, times(1)).cleanup(eq(ctx), any());
        verify(gridFs, times(1)).cleanup(eq(ctx), any());
    }

    @Test
    public void beforeTestMethodSkipsCleanupWithoutMongoDBTestAnnotation() throws Exception {
        doReturn(Fixture.class).when(ctx).getTestClass();
        when(ctx.getTestMethod()).thenReturn(Fixture.class.getDeclaredMethod("notAnnotated"));

        listener.beforeTestMethod(ctx);

        verify(mongoDB, never()).cleanup(any(), any());
        verify(gridFs, never()).cleanup(any(), any());
    }

    @Test
    public void beforeTestMethodKeepsNothingWithoutKeepConfiguration() throws Exception {
        doReturn(Fixture.class).when(ctx).getTestClass();
        when(ctx.getTestMethod()).thenReturn(Fixture.class.getDeclaredMethod("annotated"));

        listener.beforeTestMethod(ctx);

        verify(mongoDB).cleanup(ctx, Collections.emptySet());
        verify(gridFs).cleanup(ctx, Collections.emptySet());
    }

    @Test
    public void beforeTestMethodKeepsCollectionsFromMethodAnnotation() throws Exception {
        doReturn(Fixture.class).when(ctx).getTestClass();
        when(ctx.getTestMethod()).thenReturn(Fixture.class.getDeclaredMethod("keepsPerson"));

        listener.beforeTestMethod(ctx);

        verify(mongoDB).cleanup(ctx, setOf("person"));
    }

    @Test
    public void beforeTestMethodKeepsCollectionsFromClassAnnotation() throws Exception {
        doReturn(ConfiguredFixture.class).when(ctx).getTestClass();
        when(ctx.getTestMethod()).thenReturn(ConfiguredFixture.class.getDeclaredMethod("annotated"));

        listener.beforeTestMethod(ctx);

        verify(mongoDB).cleanup(ctx, setOf("changelog", "lock"));
    }

    @Test
    public void beforeTestMethodKeepsCollectionsFromInheritedClassAnnotation() throws Exception {
        doReturn(InheritingFixture.class).when(ctx).getTestClass();
        when(ctx.getTestMethod()).thenReturn(InheritingFixture.class.getDeclaredMethod("annotated"));

        listener.beforeTestMethod(ctx);

        verify(mongoDB).cleanup(ctx, setOf("changelog", "lock"));
    }

    @Test
    public void beforeTestMethodMergesClassAndMethodKeepConfiguration() throws Exception {
        doReturn(InheritingFixture.class).when(ctx).getTestClass();
        when(ctx.getTestMethod()).thenReturn(InheritingFixture.class.getDeclaredMethod("keepsPerson"));

        listener.beforeTestMethod(ctx);

        verify(mongoDB).cleanup(ctx, setOf("changelog", "lock", "person"));
        verify(gridFs).cleanup(ctx, setOf("changelog", "lock", "person"));
    }

    private static Set<String> setOf(String... names) {
        return new HashSet<>(Arrays.asList(names));
    }

    static class Fixture {
        @MongoDBTest
        void annotated() {
        }

        void notAnnotated() {
        }

        @MongoDBTest(keep = {"person"})
        void keepsPerson() {
        }
    }

    @MongoDBTestConfig(keep = {"changelog", "lock"})
    static class ConfiguredFixture {
        @MongoDBTest
        void annotated() {
        }
    }

    static class InheritingFixture extends ConfiguredFixture {
        @Override
        @MongoDBTest
        void annotated() {
        }

        @MongoDBTest(keep = {"person", "lock"})
        void keepsPerson() {
        }
    }
}
