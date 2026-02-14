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

import java.util.Set;

@AutoService(Handler.class)
public class ReturnFieldHandler extends Handler {
    @Override
    protected void handle(CtTypeReference<?> iface, CtType<?> impl, CtExecutable<?> method) {
        if (todo(method)) {
            var name = getter2field(method.getSimpleName());
            if (name != null) {
                var field = impl.getField(name);
                if (field != null && assign(method, field)) {
                    method.setBody(createCtReturn(variableRead(field.getReference())));
                }
            }
        }
    }

    @Override
    protected Set<Class<? extends Handler>> before() {
        return Set.of(DelegateCallHandler.class);
    }
}
