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

/**
 * Tracks the result for a block of code.
 *
 * @author Brian S. O'Neill
 */
public abstract sealed class BlockContext implements Rebuildable {
    private final CompilationEnv mEnv;
    private final BaseBinding mResultBinding;
    private final BaseBlock mResultBlock;

    public BlockContext(CompilationEnv env, BaseType resultType) {
        mEnv = env;
        mResultBinding = new BaseBinding.Anonymous(env, resultType);
        mResultBlock = new BaseBlock(this);
    }

    /**
     * Constructor used by doRebuild.
     */
    protected BlockContext(BlockContext context, Map<Object, Object> copied) {
        mEnv = context.mEnv;
        mResultBinding = context.mResultBinding.rebuild(copied);
        mResultBlock = new BaseBlock(this);
    }

    @Override
    public BlockContext rebuild(Map<Object, Object> copied) {
        var copy = (BlockContext) copied.get(this);

        if (copy == null) {
            copy = doRebuild(copied);
            copied.put(this, copy);
            mResultBlock.rebuildInto(copy.mResultBlock, copied);
        }

        return copy;
    }

    @Override
    public abstract BlockContext doRebuild(Map<Object, Object> copied);

    final CompilationEnv env() {
        return mEnv;
    }

    /**
     * Returns an anonymous binding which must be assigned before jumping to the result block.
     */
    public final BaseBinding resultBinding() {
        return mResultBinding;
    }

    /**
     * Returns a block to jump to when the code is done.
     */
    public final BaseBlock resultBlock() {
        return mResultBlock;
    }

    /**
     * Returns true if the given block is the result block of this context, and the result is
     * excepted to be returned from a callable.
     */
    public abstract boolean isReturnBlock(BaseBlock block);

    /**
     * Assigns the context result binding and jumps to the result block.
     *
     * @param block and a jump from this block to the context result block
     * @return null if successful, or else an error message if this is a return context and the
     * result type isn't compatible
     */
    public final String assignResultAndJump(BaseBlock block, BaseBinding result) {
        BaseType conflict = mResultBinding.type().specialize(result.type());

        if (conflict == null) {
            block.copy(mResultBinding, result);
            block.jump(mResultBlock);
            return null;
        }

        String which = which();
        var b = new StringBuilder(which).append(" type of ");
        result.type().appendDisplayNameTo(b);
        b.append(" conflicts with required ").append(which).append(" type of ");
        mResultBinding.type().appendDisplayNameTo(b);

        return b.toString();
    }

    protected abstract String which();

    /**
     * Defines a context which doesn't generate a return instruction.
     */
    public static final class Yield extends BlockContext {
        public Yield(CompilationEnv env) {
            this(env, new BaseInferredType());
        }

        public Yield(CompilationEnv env, BaseType resultType) {
            super(env, resultType);
        }

        private Yield(BlockContext context, Map<Object, Object> copied) {
            super(context, copied);
        }

        @Override
        public Yield doRebuild(Map<Object, Object> copied) {
            return new Yield(this, copied);
        }

        @Override
        public boolean isReturnBlock(BaseBlock block) {
            return false;
        }

        @Override
        protected String which() {
            return "yield";
        }
    }

    /**
     * Defines a context which should generate a return instruction.
     */
    public static final class Return extends BlockContext {
        public Return(CompilationEnv env, BaseType resultType) {
            super(env, resultType);
        }

        private Return(BlockContext context, Map<Object, Object> copied) {
            super(context, copied);
        }

        @Override
        public Return doRebuild(Map<Object, Object> copied) {
            return new Return(this, copied);
        }

        @Override
        public boolean isReturnBlock(BaseBlock block) {
            return block == resultBlock();
        }

        @Override
        protected String which() {
            return "return";
        }
    }
}
