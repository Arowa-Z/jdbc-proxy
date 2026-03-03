/*
 * Copyright © 2026 Arowa_Z (Arowa_Z@outlook.com)
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package io.github.arowa.z.util;

import lombok.experimental.Delegate;
import spoon.reflect.code.*;
import spoon.reflect.declaration.*;
import spoon.reflect.factory.Factory;
import spoon.reflect.reference.CtExecutableReference;
import spoon.reflect.reference.CtTypeReference;
import spoon.reflect.reference.CtVariableReference;

import java.util.*;
import java.util.regex.Pattern;

public abstract class Handler implements Factory {
    private static final ScopedValue<Context> CONTEXT = ScopedValue.newInstance();
    private static final Pattern GETTER = Pattern.compile("get([A-Z]\\w*)");

    protected static final String GET_ID = "getId";
    protected static final String SOURCE = "source";
    protected static final String DELEGATE = "delegate";
    protected static final String THIS = "this";
    protected static final String SEPARATOR = ", ";

    protected final Comparator<CtTypeReference<?>> COMPARATOR = (type0, type1) -> {
        if (assign(type0, type1)) {
            return 1;
        } else if (assign(type1, type0)) {
            return -1;
        } else {
            return 0;
        }
    };

    static void bind(Context context, Runnable runnable) {
        ScopedValue.where(CONTEXT, context).run(runnable);
    }

    @Delegate
    private Factory factory() {
        return CONTEXT.get().factory();
    }

    protected final String getter2field(String method) {
        var matcher = GETTER.matcher(method);
        if (matcher.matches()) {
            return naming(matcher.group(1), false);
        }
        return null;
    }

    protected final String naming(String name, boolean upperOrLower) {
        if (name.length() > 1) {
            var ch = name.charAt(0);
            return (upperOrLower ? Character.toUpperCase(ch) : Character.toLowerCase(ch)) + name.substring(1);
        } else {
            return upperOrLower ? name.toUpperCase() : name.toLowerCase();
        }
    }

    protected final void event(String name, CtMethod<?> method) {
        CONTEXT.get().events()
                .computeIfAbsent(name, _ -> new HashSet<>())
                .add(method);
    }

    private Map.Entry<? extends CtTypeReference<?>, ? extends Map.Entry<? extends CtTypeReference<?>, ? extends CtClass<?>>> findStructure(CtTypeReference<?> type) {
        return CONTEXT.get().structures().entrySet().stream().filter(entry ->
                assign(entry.getKey(), type)).min(Map.Entry.comparingByKey(COMPARATOR)).orElse(null);
    }

    protected final CtTypeReference<?> findExtend(CtTypeReference<?> type) {
        var structure = findStructure(type);
        return structure == null ? null : structure.getValue().getKey();
    }

    protected final CtClass<?> findImpl(CtTypeReference<?> type) {
        var structure = findStructure(type);
        return structure == null ? null : structure.getValue().getValue();
    }

    protected final Map.Entry<? extends CtTypeReference<?>, ? extends CtTypeReference<?>> findJoint(CtTypeReference<?> type) {
        var structure = findStructure(type);
        return structure != null && assign(structure.getKey(), structure.getValue().getKey()) ? Map.entry(structure.getKey(), structure.getValue().getKey()) : null;
    }

    protected final boolean trace(CtTypeReference<?> source, CtTypeReference<?> target, List<String> paths) {
        if (assign(target, source)) {
            return true;
        }
        for (var field : source.getAllFields()) {
            var reference = field.getType();
            if (reference.isInterface() || reference.equals(source) || findImpl(reference) == null) {
                continue;
            }
            paths.addLast(field.getSimpleName());
            var result = trace(reference, target, paths);
            if (result) {
                return true;
            }
            paths.removeLast();
        }
        return false;
    }

    protected final <T> CtTypeReference<T> typeReference(Class<T> type) {
        return factory().createCtTypeReference(type);
    }

    protected final boolean equals(CtTypeReference<?> reference, Class<?> type) {
        return typeReference(type).equals(reference);
    }

    protected final boolean assign(CtTypeReference<?> target, CtTypeReference<?> source) {
        return source.isSubtypeOf(target);
    }

    protected final boolean assign(CtTypedElement<?> target, CtTypedElement<?> source) {
        return assign(target.getType(), source.getType());
    }

    protected final <T, F> CtField<?> findField(CtType<T> type, CtTypeReference<F> reference) {
        var fields = type.getFields()
                .stream()
                .filter(field -> reference.equals(field.getType()))
                .toList();
        if (fields.size() == 1) {
            return fields.getFirst();
        } else {
            throw new RuntimeException("No field of type " + reference.getQualifiedName() + " was found in class " + type.getQualifiedName());
        }
    }

    protected final CtMethod<?> method(String name, CtTypeReference<?> type, List<CtParameter<?>> parameters, ModifierKind... modifiers) {
        var method = factory().createMethod();
        method.setSimpleName(name);
        method.setParameters(parameters);
        method.setType(type);
        for (var modifier : modifiers) {
            method.addModifier(modifier);
        }
        return method;
    }

    protected final CtParameter<?> parameter(String name, CtTypeReference<?> type) {
        var parameter = factory().createParameter();
        parameter.setSimpleName(name);
        parameter.setType(type);
        return parameter;
    }

    protected final CtStatement statement(String code) {
        return factory().createCodeSnippetStatement(code.strip());
    }

    protected final <T> CtExpression<T> expression(String code) {
        return factory().createCodeSnippetExpression(code.strip());
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    protected final CtLocalVariable<?> localVariable(CtTypeReference<?> type, String name, CtExpression<?> defaultExpression) {
        return createLocalVariable((CtTypeReference) type, name, (CtExpression) defaultExpression);
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    protected final CtVariableRead<?> variableRead(CtVariableReference<?> variable) {
        var read = createVariableRead();
        read.setVariable((CtVariableReference) variable);
        return read;
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    protected final CtInvocation<?> invocation(CtExpression<?> target, CtExecutableReference<?> executable, List<? extends CtExpression<?>> arguments) {
        var invocation = createInvocation();
        invocation.setTarget(target);
        invocation.setExecutable((CtExecutableReference) executable);
        for (var argument : arguments) {
            invocation.addArgument(argument);
        }
        return invocation;
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    protected final CtAssignment<?, ?> assignment(CtExpression<?> target, CtExpression<?> source) {
        var assignment = createAssignment();
        assignment.setAssigned((CtExpression) target);
        assignment.setAssignment((CtExpression) source);
        return assignment;
    }

    protected final CtBlock<?> block(CtStatement... statements) {
        if (statements.length == 1) {
            return Code().getOrCreateCtBlock(statements[0]);
        } else {
            var block = createBlock();
            for (var statement : statements) {
                block.addStatement(statement);
            }
            return block;
        }
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    protected final CtConditional<?> conditional(CtExpression<?> condition, CtExpression thenExpression, CtExpression elseExpression) {
        var conditional = createConditional();
        conditional.setCondition((CtExpression) condition);
        conditional.setThenExpression(thenExpression);
        conditional.setElseExpression(elseExpression);
        return conditional;
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    protected final CtIf ifBlock(CtExpression<?> condition, CtStatement... statements) {
        var ifCode = createIf();
        ifCode.setCondition((CtExpression) condition);
        ifCode.setThenStatement(block(statements));
        return ifCode;
    }

    protected final <T extends Throwable> CtCatch catchBlock(Class<T> type, String name, CtStatement... statements) {
        var catchCode = createCatch();
        catchCode.setParameter(createCatchVariable(typeReference(type), name));
        catchCode.setBody(block(statements));
        return catchCode;
    }

    protected final CtTry tryBlock(CtStatement body, CtCatch... catches) {
        var tryCode = createTry();
        tryCode.setBody(block(body));
        for (var item : catches) {
            tryCode.addCatcher(item);
        }
        return tryCode;
    }

    protected String docLink(CtJavaDoc doc, CtTypeReference<?> type) {
        return docLink(doc, type, type.getSimpleName());
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    protected final String docLink(CtJavaDoc doc, CtTypeReference<?> type, String text) {
        if (!doc.getReferencedTypes().contains(type)) {
            doc.addAnnotation(createAnnotation((CtTypeReference) type));
        }
        return "{@link %s}".formatted(text);
    }

    protected final boolean todo(CtExecutable<?> method) {
        return method.getBody() == null;
    }

    protected final boolean isVoid(CtExecutable<?> method) {
        return equals(method.getType(), void.class);
    }

    protected Set<Class<? extends Handler>> before() {
        return Set.of();
    }

    protected Set<Class<? extends Handler>> after() {
        return Set.of();
    }

    protected boolean isConstructor() {
        return false;
    }

    protected abstract void handle(CtTypeReference<?> iface, CtType<?> impl, CtExecutable<?> method);
}
