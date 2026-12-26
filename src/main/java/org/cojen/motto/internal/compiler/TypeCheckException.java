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

package org.cojen.motto.internal.compiler;

import org.cojen.motto.internal.model.BaseType;

/**
 * 
 *
 * @author Brian S. O'Neill
 */
public class TypeCheckException extends CompileException {
    public final BaseType target, source;

    /**
     * @param target required
     * @param source required
     */
    public TypeCheckException(CompilationEnv env, int position,
                              BaseType target, BaseType source)
    {
        this.target = target;
        this.source = source;

        var b = new StringBuilder();
        source.appendDisplayNameTo(b).append(" cannot be converted to ");
        target.appendDisplayNameTo(b);
        String message = b.toString();

        super(env, position, message);
    }
}
