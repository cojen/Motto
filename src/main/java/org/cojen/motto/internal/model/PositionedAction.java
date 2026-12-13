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

/**
 * 
 *
 * @author Brian S. O'Neill
 */
public abstract sealed class PositionedAction implements BaseAction
    permits FlowAction, BaseTerminalAction
{
    private final int mPosition;

    /**
     * @param position encodes the source code line and column corresponding to this action;
     * pass 0 if not applicable
     */
    PositionedAction(int position) {
        mPosition = position;
    }

    @Override
    public int position() {
        return mPosition;
    }
}
