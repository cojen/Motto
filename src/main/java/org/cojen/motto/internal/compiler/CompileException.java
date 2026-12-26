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

/**
 * 
 *
 * @author Brian S. O'Neill
 */
public class CompileException extends RuntimeException {
    public final CompilationEnv env;
    public final int position;

    /**
     * @param env optional if unknown
     * @param position 0 if unknown
     */
    public CompileException(CompilationEnv env, int position, String message) {
        super(message);
        this.env = env;
        this.position = position;
    }

    /**
     * @param env optional if unknown
     * @param position 0 if unknown
     */
    public CompileException(CompilationEnv env, int position, String message, Throwable cause) {
        super(message, cause);
        this.env = env;
        this.position = position;
    }
}
