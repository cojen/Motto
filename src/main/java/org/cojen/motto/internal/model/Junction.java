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

import java.util.Iterator;
import java.util.Map;

/**
 * Defines a pseudo action resulting from a block merge operation. When a block ends in a
 * junction, the block is physically terminated, but it's not necessarily actually terminated.
 * Operations to add actions or check if the block is actually terminated are forwarded to the
 * junction instead. See BaseBlock.merge() and BaseBlock.activeBlock().
 *
 * <p>Junctions should never be observed when traversing the actions of a block.
 *
 * @author Brian S. O'Neill
 */
final class Junction extends BaseBlock implements BaseAction {
    Junction(BlockContext context) {
        super(context);
    }

    @Override
    public <R> R accept(ActionVisitor<R> visitor) {
        return visitor.visit(this);
    }

    @Override
    public Junction rebuild(Map<Object, Object> copied) {
        throw new UnsupportedOperationException();
    }

    @Override
    public Junction doRebuild(Map<Object, Object> copied) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int position() {
        BaseAction first = firstAction();
        return first == null ? 0 : first.position();
    }

    @Override
    public Junction copy() {
        // Junction instances should never be appended via the public API. See BaseBlock.append.
        throw new UnsupportedOperationException();
    }

    @Override
    public void trackBlockLocalBindings(Map<BaseBinding.Anonymous, Boolean> map) {
        // FIXME: Do nothing? Throw UnsupportedOperationException? AssertionError?
        throw null;
    }

    @Override
    @SuppressWarnings("unchecked")
    public Iterator iterator() {
        return baseIterator();
    }
}
