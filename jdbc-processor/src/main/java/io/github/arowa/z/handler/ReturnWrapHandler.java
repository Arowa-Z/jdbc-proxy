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
package io.github.arowa.z.handler;

import com.google.auto.service.AutoService;
import io.github.arowa.z.annotation.Raw;
import io.github.arowa.z.util.Handler;
import spoon.reflect.code.CtInvocation;
import spoon.reflect.code.CtReturn;
import spoon.reflect.declaration.CtType;
import spoon.reflect.declaration.CtExecutable;
import spoon.reflect.reference.CtTypeReference;

import java.util.Set;
import java.util.stream.Collectors;

@AutoService(Handler.class)
public class ReturnWrapHandler extends Handler {
    @Override
    protected void handle(CtTypeReference<?> iface, CtType<?> impl, CtExecutable<?> method) {
        if (method.hasAnnotation(Raw.class)) {
            return;
        }
        if (method.getBody().getLastStatement() instanceof CtReturn<?> statement && statement.getReturnedExpression() instanceof CtInvocation<?> expression) {
            var type = findImpl(method.getType());
            if (type != null) {
                var name = naming(method.getType().getSimpleName(), false);
                var args = type.getConstructors().stream().limit(1)
                        .flatMap(constructor -> constructor.getParameters().stream())
                        .map(parameter -> {
                            if (assign(parameter.getType(), impl.getReference())) {
                                return THIS;
                            }
                            if (assign(parameter, method)) {
                                return name;
                            }
                            for (var value : method.getParameters()) {
                                if (assign(parameter, value)) {
                                    return value.getSimpleName();
                                }
                            }
                            for (var value : impl.getFields()) {
                                if (assign(parameter.getType(), value.getType())) {
                                    return value.getSimpleName();
                                }
                            }
                            throw new RuntimeException("No valid input parameters found: " + type.getSimpleName() + "(" + parameter + ")");
                        }).collect(Collectors.joining(SEPARATOR));
                statement.insertBefore(localVariable(method.getType(), name, expression));
                statement.setReturnedExpression(expression("%s == null ? null : new %s(%s)".formatted(name, type.getSimpleName(), args)));
            }
        }
    }

    @Override
    protected Set<Class<? extends Handler>> after() {
        return Set.of(DelegateCallHandler.class);
    }
}
