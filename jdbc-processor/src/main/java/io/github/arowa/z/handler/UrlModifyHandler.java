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
import io.github.arowa.z.util.Handler;
import spoon.reflect.declaration.CtType;
import spoon.reflect.declaration.CtExecutable;
import spoon.reflect.reference.CtTypeReference;

import java.sql.Driver;
import java.util.Set;

@AutoService(Handler.class)
public class UrlModifyHandler extends Handler {
    @Override
    protected void handle(CtTypeReference<?> iface, CtType<?> impl, CtExecutable<?> method) {
        var url = "url";
        if (equals(iface, Driver.class) && method.getParameters().stream()
                .anyMatch(parameter -> url.equals(parameter.getSimpleName()))) {
            method.getBody().addStatement(0, statement("""
                    %1$s = %1$s.startsWith(%2$s) ? "jdbc:" + %1$s.substring(%2$s.length()) : %1$s
                    """.formatted(url, "prefix")));
        }
    }

    @Override
    protected Set<Class<? extends Handler>> after() {
        return Set.of(DelegateCallHandler.class);
    }
}
