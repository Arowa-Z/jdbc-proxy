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
import spoon.reflect.cu.SourcePosition;
import spoon.reflect.declaration.CtExecutable;
import spoon.reflect.declaration.CtParameter;
import spoon.reflect.declaration.CtType;
import spoon.reflect.reference.CtTypeReference;
import spoon.reflect.visitor.filter.InvocationFilter;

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
            var hasResult = !isVoid(method);
            var sourceResult = findJoint(type);
            var sourceSelf = findJoint(impl.getReference());
            var source = sourceSelf != null ? sourceSelf : sourceResult;
            if (source == null) {
                throw new RuntimeException("No valid source: " + impl.getQualifiedName() + "." + method.getSignature());
            }
            var doc = createJavaDoc();
            doc.setContent(docLink(doc, iface, iface.getSimpleName() + "#" + method.getSignature()));
            var args = new ArrayList<CtParameter<?>>();
            if (sourceSelf != null) {
                args.add(parameter(SOURCE, source.getValue()));
                doc.addTag(createJavaDocTag(SOURCE + " the " + docLink(doc, sourceSelf.getValue()) + " wrapper", CtJavaDocTag.TagType.PARAM));
            }
            args.add(parameter(DELEGATE, iface));
            doc.addTag(createJavaDocTag(DELEGATE + " the underlying " + docLink(doc, iface), CtJavaDocTag.TagType.PARAM));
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
            var call = method("on" + name, type, args);
            if (hasResult) {
                doc.addTag(createJavaDocTag("the result returned by the underlying operation", CtJavaDocTag.TagType.RETURN));
            }
            for (var thrownType : method.getThrownTypes()) {
                call.addThrownType(thrownType);
                doc.addTag(createJavaDocTag(thrownType.getSimpleName() + " if thrown by the underlying operation", CtJavaDocTag.TagType.EXCEPTION));
            }
            var api = method.getAnnotation(typeReference(Api.class));
            if (api != null) {
                var clone = api.clone();
                clone.setPositions(SourcePosition.NOPOSITION);
                call.addAnnotation(clone);
            }
            call.addComment(doc);

            var listener = "On" + source.getKey().getSimpleName() + name;
            event(listener, call);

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

            var body = method.getBody();
            var elements = body.getElements(new InvocationFilter(method.getReference()));
            if (elements.size() != 1) {
                throw new RuntimeException("No delegate method call found");
            }
            var condition = expression("%s instanceof %s".formatted(reference, listener));
            var code = "((%s) %s).%s(%s)".formatted(listener, reference, call.getSimpleName(), args.stream().map(parameter -> {
                var arg = parameter.getSimpleName();
                return SOURCE.equals(arg) ? THIS : arg;
            }).collect(Collectors.joining(SEPARATOR)));
            var invocation = elements.getFirst();
            if (hasResult) {
                var replace = conditional(condition, expression(code), invocation.clone());
                invocation.replace(replace);
            } else {
                var replace = ifBlock(condition, statement(code));
                replace.setElseStatement(invocation.clone());
                invocation.replace(replace);
            }
        }
    }

    @Override
    protected Set<Class<? extends Handler>> after() {
        return Set.of(Handler.class);
    }
}
