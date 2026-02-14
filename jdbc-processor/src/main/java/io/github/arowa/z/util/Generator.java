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

import io.github.arowa.z.annotation.Api;
import io.github.arowa.z.annotation.Event;
import io.github.arowa.z.annotation.Raw;
import lombok.SneakyThrows;
import spoon.Launcher;
import spoon.reflect.code.CtComment;
import spoon.reflect.declaration.CtElement;
import spoon.reflect.declaration.CtMethod;
import spoon.reflect.declaration.ModifierKind;
import spoon.reflect.factory.Factory;
import spoon.reflect.reference.CtTypeReference;
import spoon.reflect.visitor.filter.TypeFilter;
import spoon.support.SerializationModelStreamer;
import spoon.support.compiler.VirtualFile;

import javax.lang.model.SourceVersion;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.Reader;
import java.math.BigDecimal;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.sql.*;
import java.sql.Date;
import java.util.*;
import java.util.logging.Logger;
import java.util.stream.Collectors;

public class Generator {
    private static final SerializationModelStreamer streamer = new SerializationModelStreamer();
    private static final ClassLoader loader = Generator.class.getClassLoader();

    public record Result(byte[] store, List<Source> sources) {
    }

    public record Source(String name, String content, int maxApi) {
    }

    @SneakyThrows
    private static Launcher launcher(byte[] store) {
        var launcher = store == null ? new Launcher() : new Launcher(streamer.load(new ByteArrayInputStream(store)));
        var factory = launcher.getFactory();
        var environment = factory.getEnvironment();
        environment.setComplianceLevel(8);
        environment.setNoClasspath(true);
        environment.setAutoImports(true);
        environment.setInputClassLoader(loader);
        return launcher;
    }

    @SneakyThrows
    private static Map<Class<?>, List<Class<?>>> scan() {
        var ignores = Set.of(
                void.class,
                boolean.class,
                byte.class,
                byte[].class,
                short.class,
                int.class,
                int[].class,
                long.class,
                long[].class,
                float.class,
                double.class,

                Object.class,
                String.class,
                BigDecimal.class,

                Map.class,
                Properties.class,
                Logger.class,

                InputStream.class,
                Reader.class,
                URL.class,

                Date.class,
                Time.class,
                Timestamp.class,
                RowId.class,
                Ref.class,
                NClob.class,
                Clob.class,
                Blob.class,
                Array.class,
                Struct.class,
                SQLXML.class,

                Savepoint.class,
                SQLWarning.class,

                DatabaseMetaData.class,
                ParameterMetaData.class,
                ResultSetMetaData.class,

                DriverPropertyInfo[].class
        );
        var list = new ArrayList<Class<?>>();
        list.add(Driver.class);
        var result = new HashMap<Class<?>, List<Class<?>>>();
        for (int i = 0; i < list.size(); i++) {
            var type = list.get(i);
            for (var method : type.getMethods()) {
                var returnType = method.getReturnType();
                if (!ignores.contains(returnType) && !list.contains(returnType)) {
                    list.add(returnType);
                }
            }
            var impl = Class.forName("io.github.arowa.z.jdbc.Proxy" + type.getSimpleName(), false, loader);
            var all = result.computeIfAbsent(type, _ -> new ArrayList<>());
            load(all, impl);
        }
        return result;
    }

    private static void load(List<Class<?>> all, Class<?> type) {
        if (all.contains(type)) {
            return;
        }
        all.add(type);
        var pkg = type.getPackage();
        for (var field : type.getDeclaredFields()) {
            var fieldType = field.getType();
            if (pkg.equals(fieldType.getPackage())) {
                load(all, fieldType);
            }
        }
        var superClass = type.getSuperclass();
        if (superClass != null && pkg.equals(superClass.getPackage())) {
            load(all, superClass);
        }
        for (var iface : type.getInterfaces()) {
            if (pkg.equals(iface.getPackage())) {
                load(all, iface);
            }
        }
    }

    @SneakyThrows
    private static void load(Launcher launcher, Collection<Class<?>> types) {
        for (var type : types) {
            var name = type.getName();
            try (var input = loader.getResourceAsStream(name.replace('.', '/') + ".java")) {
                Objects.requireNonNull(input, "Unable to retrieve the source code: " + name);
                launcher.addInputResource(new VirtualFile(new String(input.readAllBytes(), StandardCharsets.UTF_8), name));
            }
        }
        launcher.buildModel();
    }

    @SneakyThrows
    private static byte[] save(Factory factory) {
        var output = new ByteArrayOutputStream();
        streamer.save(factory, output);
        return output.toByteArray();
    }

    private static List<Handler> handlers() {
        var result = new ArrayList<Handler>();
        var group = ServiceLoader.load(Handler.class, loader).stream().map(ServiceLoader.Provider::get).collect(Collectors.groupingBy(Handler::isConstructor));
        sort(result, group.get(true));
        sort(result, group.get(false));
        return result;
    }

    private static void sort(List<Handler> handlers, List<Handler> items) {
        if (items == null || items.isEmpty()) {
            return;
        }
        var classify = new HashMap<Class<? extends Handler>, List<Handler>>();
        for (var item : items) {
            var type = item.getClass();
            classify.computeIfAbsent(type, _ -> new ArrayList<>()).add(item);
        }
        var depend = new HashMap<Class<?>, Set<Class<?>>>();
        for (var item : items) {
            var type = item.getClass();
            item.before().stream().flatMap(target -> classify.keySet().stream().filter(target::isAssignableFrom)).filter(target -> target != type)
                    .forEach(target -> depend.computeIfAbsent(target, _ -> new HashSet<>()).add(type));
            item.after().stream().flatMap(target -> classify.keySet().stream().filter(target::isAssignableFrom)).filter(target -> target != type)
                    .forEach(target -> depend.computeIfAbsent(type, _ -> new HashSet<>()).add(target));
            if (!depend.containsKey(type)) {
                depend.put(type, new HashSet<>());
            }
        }
        while (!depend.isEmpty()) {
            var type = depend.entrySet().stream().filter(entry -> entry.getValue().isEmpty())
                    .map(Map.Entry::getKey).findFirst().orElseThrow(() -> new RuntimeException("Circular dependency exists: " + depend.keySet()));
            depend.remove(type);
            var item = classify.remove(type);
            if (item != null) {
                handlers.addAll(item);
            }
            depend.values().forEach(values -> values.remove(type));
        }
    }

    @SuppressWarnings("unchecked")
    @SneakyThrows
    public static Result generate(String packageName, SourceVersion version, byte[] store) {
        var launcher = launcher(store);
        var factory = launcher.getFactory();
        if (store == null) {
            var types = scan();
            load(launcher, types.values().stream().flatMap(Collection::stream).distinct().toList());
            var structure = types.entrySet().stream().collect(Collectors.toMap(entry ->
                    factory.createCtTypeReference(entry.getKey()), entry ->
                    Map.entry(factory.createCtTypeReference(entry.getValue().getLast()),
                            factory.Class().get(entry.getValue().getFirst()))));
            var handlers = handlers();
            var events = new HashMap<String, Set<CtMethod<?>>>();
            Handler.bind(new Context(factory, structure, events), () -> {
                for (var handler : handlers) {
                    structure.forEach((iface, entry) -> {
                        var impl = entry.getValue();
                        if (handler.isConstructor()) {
                            for (var constructor : impl.getConstructors()) {
                                handler.handle(iface, impl, constructor);
                            }
                        } else {
                            for (var method : impl.getMethods()) {
                                handler.handle(iface, impl, method);
                            }
                        }
                    });
                }
            });
            for (var entry : structure.values()) {
                var impl = entry.getValue();
                for (var type : List.of(Raw.class, Event.class)) {
                    for (var element : impl.getAnnotatedChildren(type)) {
                        element.getAnnotation(factory.createCtTypeReference(type)).delete();
                    }
                }
                impl.removeModifier(ModifierKind.ABSTRACT);
                for (var method : impl.getMethods()) {
                    method.removeModifier(ModifierKind.ABSTRACT);
                }
                entry.getKey().getDeclaration().addModifier(ModifierKind.PUBLIC);
            }
            var listener = structure.get(factory.createCtTypeReference(Driver.class)).getKey();
            events.forEach((name, methods) -> {
                var iface = factory.createInterface(name);
                iface.addModifier(ModifierKind.PUBLIC);
                iface.addSuperInterface(listener);
                var content = methods.stream()
                        .map(CtElement::getComments)
                        .flatMap(Collection::stream)
                        .map(CtComment::getContent)
                        .collect(Collectors.joining("\n"));
                var doc = factory.createJavaDoc();
                doc.setContent(content);
                iface.addComment(doc);
                for (var method : methods) {
                    iface.addMethod(method);
                }
            });
            store = save(factory);
        }
        var model = factory.getModel();
        var newPkg = factory.createPackage(null, packageName);
        var pkgNames = new HashSet<String>();
        model.getAllTypes().forEach(type -> {
            pkgNames.add(type.getPackage().getQualifiedName());
            type.delete();
            newPkg.addType(type);
        });
        model.getElements(new TypeFilter<>(CtTypeReference.class)).stream().filter(reference -> {
            var pkg = reference.getPackage();
            return pkg != null && pkgNames.contains(pkg.getQualifiedName());
        }).forEach(reference -> reference.setPackage(newPkg.getReference()));
        var sources = model.getAllTypes().stream().map(type -> {
            int maxApi = 0;
            int count = 0;
            for (var element : type.getAnnotatedChildren(Api.class)) {
                var annotation = element.getAnnotation(factory.createCtTypeReference(Api.class));
                var api = ((Api) annotation.getActualAnnotation()).value();
                annotation.delete();
                if (api > version.ordinal()) {
                    element.delete();
                    count++;
                    continue;
                }
                maxApi = Math.max(maxApi, api);
            }
            if (count > 0 && type.getTypeMembers().isEmpty()) {
                return null;
            }
            return new Source(type.getQualifiedName(), type.toStringWithImports(), maxApi);
        }).filter(Objects::nonNull).toList();
        return new Result(store, sources);
    }
}
