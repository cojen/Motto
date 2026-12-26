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

import java.util.Objects;
import java.util.Set;

import org.cojen.motto.model.FunctionType;
import org.cojen.motto.model.Item;
import org.cojen.motto.model.Type;

import org.cojen.motto.internal.util.InternSet;

/**
 * 
 *
 * @author Brian S. O'Neill
 */
public final class BaseFunctionType extends GeneratedType
    implements BaseObjectType, FunctionType, EncodableType.FunctionT
{
    public static BaseFunctionType from(BaseType outputType, BaseType inputType) {
        return InternSet.apply(new BaseFunctionType(outputType.unwrap(), inputType.unwrap()));
    }

    private final BaseType mOutputType;
    private final BaseType mInputType;

    private volatile BaseFunctionType mNoFieldNames;

    private BaseFunctionType(BaseType outputType, BaseType inputType) {
        mOutputType = Objects.requireNonNull(outputType);
        mInputType = Objects.requireNonNull(inputType);
    }

    @Override
    public StringBuilder appendDisplayNameTo(StringBuilder b) {
        mInputType.appendDisplayNameTo(b).append(" -> ");
        mOutputType.appendDisplayNameTo(b);
        return b;
    }

    @Override
    public boolean isInterface() {
        return true;
    }

    @Override
    public boolean isArray() {
        return false;
    }

    @Override
    public BaseClassTypeItem superType() {
        return LoadedClass.forObject();
    }

    @Override
    public Set<BaseClassTypeItem> interfaces() {
        return Set.of();
    }

    @Override
    public BaseFunctionType noFieldNames() {
        BaseFunctionType noFieldNames = mNoFieldNames;

        if (noFieldNames == null) {
            noFieldNames = from(mOutputType.noFieldNames(), mInputType.noFieldNames());
            mNoFieldNames = noFieldNames;
        }

        return noFieldNames;
    }

    @Override
    public boolean isEquivalentTo(Type other) {
        return super.isEquivalentTo(other) || other instanceof FunctionType otherFunction
            && outputType().isEquivalentTo(otherFunction.outputType())
            && inputType().isEquivalentTo(otherFunction.inputType());
    }

    @Override
    public boolean isAssignableFrom(Type other) {
        /* FIXME: Function type compatibility is more nuanced.
        return super.isAssignableFrom(other)
            || (other instanceof BaseFunctionType oft
                && mInputType.isAssignableFrom(oft.mInputType)
                && mOutputType.isAssignableFrom(oft.mOutputType));
        */
        return true;
    }

    @Override
    public boolean isAccessibleVia(Item via) {
        return mInputType.isAccessibleVia(via) && mOutputType.isAccessibleVia(via);
    }

    @Override
    public int canConvertTo(Type to) {
        int code = super.canConvertTo(to);

        if (code == Integer.MAX_VALUE && BaseType.isJavaLangObject(to)) {
            code = 0;
        }

        return code;
    }

    @Override
    public int bindCompare(Type aParam, Type bParam) {
        if (aParam instanceof BaseFunctionType aft && bParam instanceof BaseFunctionType bft) {
            return inputType().bindCompare(aft.inputType(), bft.inputType());
        }

        return super.bindCompare(aParam, bParam);
    }

    @Override
    public BaseType outputType() {
        return mOutputType;
    }

    @Override
    public BaseType inputType() {
        return mInputType;
    }

    @Override
    void generateTypeDependencies(NewClass clazz) {
        clazz.generateType(mOutputType);
        clazz.generateType(mInputType);
    }

    @Override
    BaseClassTypeItem makeClassType() {
        var classType = new TopClassTypeItem(Modifiers.PUBLIC | Modifiers.INTERFACE, this);
        classType.setSuperTypes(LoadedClass.classFrom(Object.class), Set.of());

        BaseTupleType inputType;

        if (mInputType instanceof BaseTupleType tt) {
            inputType = tt.prependThis(classType);
        } else {
            inputType = BaseTupleType.from(classType, mInputType).withNames("this");
        }

        var signature = BaseCallSignature.from(mOutputType, "apply", inputType);

        classType.tryAddMethod(Modifiers.PUBLIC | Modifiers.ABSTRACT, signature);

        return classType;
    }

    @Override
    public int hashCode() {
        return mOutputType.hashCode() * 31 + mInputType.hashCode();
    }

    @Override
    public boolean equals(Object obj) {
        return this == obj || obj instanceof BaseFunctionType other
            && mOutputType.equals(other.mOutputType) && mInputType.equals(other.mInputType);
    }
}
