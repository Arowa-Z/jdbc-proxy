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
import io.github.arowa.z.annotation.Api;
import io.github.arowa.z.annotation.Event;
import io.github.arowa.z.util.Handler;
import spoon.reflect.code.CtJavaDocTag;
import spoon.reflect.code.CtReturn;
import spoon.reflect.code.CtStatement;
import spoon.reflect.cu.SourcePosition;
import spoon.reflect.declaration.CtExecutable;
import spoon.reflect.declaration.CtParameter;
import spoon.reflect.declaration.CtType;
import spoon.reflect.reference.CtTypeReference;

import java.sql.Driver;
import java.util.ArrayList;
import java.util.Set;
import java.util.stream.Collectors;

@AutoService(Handler.class)
public class EventCallHandler extends Handler {
    @Override
    protected void handle(CtTypeReference<?> iface, CtType<?> impl, CtExecutable<?> method) {
        var event = method.getAnnotation(Event.class);
        if (event != null) {
            var name = event.value();
            if (name == null || name.isBlank()) {
                name = method.getSimpleName();
            }
            name = naming(name, true);
            var type = method.getType();
            var sourceResult = findJoint(type);
            var sourceSelf = findJoint(impl.getReference());
            var source = sourceSelf != null ? sourceSelf : sourceResult;
            if (source == null) {
                throw new RuntimeException("No valid source: " + impl.getQualifiedName() + "." + method.getSignature());
            }
            var doc = createJavaDoc();
            docLink(doc, iface, iface.getSimpleName() + "#" + method.getSignature());
            var args = new ArrayList<CtParameter<?>>();
            if (sourceSelf != null) {
                args.add(parameter(SOURCE, source.getValue()));
                doc.addTag(createJavaDocTag(SOURCE + " the class where this event occurs", CtJavaDocTag.TagType.PARAM));
            }
            args.add(parameter(ELAPSED, typeReference(Long.TYPE)));
            doc.addTag(createJavaDocTag(ELAPSED + " elapsed time of the operation (nanoseconds)", CtJavaDocTag.TagType.PARAM));
            args.add(parameter(ERROR, typeReference(Throwable.class)));
            doc.addTag(createJavaDocTag(ERROR + " the Throwable thrown during the operation, or null if none", CtJavaDocTag.TagType.PARAM));
            var hasResult = !isVoid(method);
            if (hasResult) {
                args.add(parameter(RESULT, sourceResult == null ? type.box() : sourceResult.getValue()));
                doc.addTag(createJavaDocTag(RESULT + " original method's return value, or null on error", CtJavaDocTag.TagType.PARAM));
            }
            var parameters = method.getParameters();
            for (int i = 0, size = parameters.size(); i < size; i++) {
                var unit = switch (i % 10) {
                    case 0 -> "st";
                    case 1 -> "nd";
                    case 2 -> "rd";
                    default -> "th";
                };
                var parameter = parameters.get(i);
                args.add(parameter);
                doc.addTag(createJavaDocTag(parameter.getSimpleName() + " original method's %d%s parameter".formatted(i + 1, unit), CtJavaDocTag.TagType.PARAM));
            }
            doc.addTag(createJavaDocTag("Throwable if callback processing fails", CtJavaDocTag.TagType.THROWS));
            var call = method("on" + name, typeReference(void.class), args);
            call.addThrownType(typeReference(Throwable.class));
            var api = method.getAnnotation(typeReference(Api.class));
            if (api != null) {
                var clone = api.clone();
                clone.setPositions(SourcePosition.NOPOSITION);
                call.addAnnotation(clone);
            }
            call.addComment(doc);

            var listener = "On" + source.getKey().getSimpleName() + name;
            event(listener, call);

            var time = "time";
            var body = method.getBody();
            var block = block(
                    statement("long %s = System.nanoTime()".formatted(time)),
                    statement("Throwable %s = null".formatted(ERROR))
            );
            CtStatement returnStatement = null;
            if (hasResult) {
                block.addStatement(statement("%s %s = null".formatted(sourceResult == null ? type.box() : sourceResult.getValue(), RESULT)));
                CtReturn<?> returnCode = body.getLastStatement();
                var result = expression(RESULT);
                var assignment = assignment(result, returnCode.getReturnedExpression());
                returnCode.replace(assignment);
                returnStatement = createCtReturn(result);
            }
            var throwable = "throwable";
            block.addStatement(tryBlock(body, catchBlock(Throwable.class, throwable,
                    statement("%s = %s".formatted(ERROR, throwable))
            )));
            var driverType = typeReference(Driver.class);
            var paths = new ArrayList<String>();
            if (!trace(impl.getReference(), driverType, paths)) {
                throw new RuntimeException("Unable to access the driver: " + impl.getQualifiedName() + "." + method.getSignature());
            }
            var driverImpl = findImpl(driverType);
            if (driverImpl == null) {
                throw new RuntimeException("No driver implementation found");
            }
            var field = findField(driverImpl, findExtend(driverType));
            paths.add(field.getSimpleName());
            var reference = String.join(".", paths);
            block.addStatement(ifBlock(expression("%s instanceof %s".formatted(reference, listener)),
                    tryBlock(statement("((%s) %s).%s(%s)".formatted(listener, reference, call.getSimpleName(), args.stream().map(parameter -> {
                        var arg = parameter.getSimpleName();
                        return switch (arg) {
                            case ELAPSED -> "System.nanoTime() - %s".formatted(time);
                            case SOURCE -> sourceSelf != null ? THIS : arg;
                            default -> arg;
                        };
                    }).collect(Collectors.joining(SEPARATOR)))), catchBlock(Throwable.class, throwable, ifBlock(expression("%s != null".formatted(ERROR)),
                            statement("%s.addSuppressed(%s)".formatted(throwable, ERROR))), statement("%s = %s".formatted(ERROR, throwable))))));
            block.addStatement(ifBlock(expression("%s != null".formatted(ERROR)), method.getThrownTypes().stream()
                    .sorted(COMPARATOR.reversed()).map(error ->
                            ifBlock(expression("%s instanceof %s".formatted(ERROR, error)), statement("throw (%s) %s".formatted(error, ERROR))))
                    .reduce(ifBlock(null, statement("throw new RuntimeException(%s)".formatted(ERROR))), (if0, if1) -> {
                        if1.setElseStatement(if0.getCondition() == null ? if0.getThenStatement() : if0);
                        return if1;
                    })));
            if (returnStatement != null) {
                block.addStatement(returnStatement);
            }
            method.setBody(block);
        }
    }

    @Override
    protected Set<Class<? extends Handler>> after() {
        return Set.of(Handler.class);
    }
}
