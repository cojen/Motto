/*
 *  Copyright 2026 Cojen.org
 *
 *  Licensed under the Apache License, Version 2.0 (the "License");
 *  you may not use this file except in compliance with the License.
 *  You may obtain a copy of the License at
 *
 *      https://www.apache.org/licenses/LICENSE-2.0
 *
 *  Unless required by applicable law or agreed to in writing, software
 *  distributed under the License is distributed on an "AS IS" BASIS,
 *  WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 *  See the License for the specific language governing permissions and
 *  limitations under the License.
 */

package org.cojen.motto.internal.model;

import java.util.Map;

import org.cojen.motto.internal.compiler.CompilationEnv;

import org.cojen.motto.model.ThrowAction;

/**
 * 
 *
 * @author Brian S. O'Neill
 */
public final class BaseThrowAction extends BaseTerminalAction implements ThrowAction {
    private final BaseBinding mException;

    BaseThrowAction(int position, BaseBinding exception) {
        super(position);
        mException = exception;
    }

    @Override
    public <R> R accept(ActionVisitor<R> visitor) {
        return visitor.visit(this);
    }

    @Override
    public BaseBinding exception() {
        return mException;
    }

    @Override
    public BaseThrowAction copy() {
        return this;
    }

    @Override
    public boolean resolve(CompilationEnv expected, int oldVersion, int newVersion) {
        return mException.resolve(expected, oldVersion, newVersion);
    }

    @Override
    public void trackBlockLocalBindings(Map<BaseBinding.Anonymous, Boolean> map) {
        mException.trackBlockLocalSource(map);
    }
}
