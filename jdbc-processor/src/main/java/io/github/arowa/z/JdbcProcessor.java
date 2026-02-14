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
package io.github.arowa.z;

import com.google.auto.service.AutoService;
import io.github.arowa.z.util.Generator;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.node.ObjectNode;

import javax.annotation.processing.AbstractProcessor;
import javax.annotation.processing.Processor;
import javax.annotation.processing.RoundEnvironment;
import javax.lang.model.SourceVersion;
import javax.lang.model.element.ElementKind;
import javax.lang.model.element.TypeElement;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.Set;

@Slf4j
@AutoService(Processor.class)
public class JdbcProcessor extends AbstractProcessor {
    private static final ObjectMapper mapper = new ObjectMapper();
    private static final String CONFIG = "config";

    @Override
    public Set<String> getSupportedAnnotationTypes() {
        return Set.of("io.github.arowa.z.Mark");
    }

    @Override
    public SourceVersion getSupportedSourceVersion() {
        return processingEnv.getSourceVersion();
    }

    @Override
    public Set<String> getSupportedOptions() {
        return Set.of(CONFIG);
    }

    @SneakyThrows
    @Override
    public boolean process(Set<? extends TypeElement> annotations, RoundEnvironment roundEnv) {
        for (var annotation : annotations) {
            var path = processingEnv.getOptions().get(CONFIG);
            try (var channel = FileChannel.open(Path.of(path), StandardOpenOption.CREATE, StandardOpenOption.READ, StandardOpenOption.WRITE);
                 var _ = channel.lock()
            ) {
                ObjectNode config;
                var size = channel.size();
                if (size > 0) {
                    var buffer = ByteBuffer.allocate((int) size);
                    channel.read(buffer);
                    buffer.flip();
                    config = mapper.readValue(buffer.array(), ObjectNode.class);
                } else {
                    config = mapper.createObjectNode();
                }
                for (var element : roundEnv.getElementsAnnotatedWith(annotation)) {
                    if (element.getKind() == ElementKind.PACKAGE) {
                        var packageName = processingEnv.getElementUtils().getPackageOf(element).getQualifiedName().toString();
                        var store = config.path("store");
                        var result = Generator.generate(packageName, processingEnv.getSourceVersion(), store.isString() ? store.binaryValue() : null);
                        config.put("store", result.store());
                        for (var source : result.sources()) {
                            var info = config.withObject(source.name());
                            var key = String.valueOf(source.maxApi());
                            if (!info.path(key).asBoolean(false)) {
                                info.put(key, true);
                                var file = processingEnv.getFiler().createSourceFile(source.name());
                                try (var writer = file.openWriter()) {
                                    writer.write(source.content());
                                }
                            }
                        }
                    }
                }
                var bytes = mapper.writeValueAsBytes(config);
                var buffer = ByteBuffer.wrap(bytes);
                channel.truncate(0);
                channel.position(0);
                while (buffer.hasRemaining()) {
                    //noinspection ResultOfMethodCallIgnored
                    channel.write(buffer);
                }
            } catch (Throwable throwable) {
                log.error(throwable.getMessage(), throwable);
                throw throwable;
            }
        }
        return true;
    }
}
