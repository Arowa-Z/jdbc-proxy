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
import spoon.reflect.declaration.ModifierKind;
import spoon.reflect.reference.CtTypeReference;

import java.util.concurrent.atomic.AtomicLong;

@AutoService(Handler.class)
public class GenerateIdHandler extends Handler {
    @Override
    protected boolean isConstructor() {
        return true;
    }

    @Override
    protected void handle(CtTypeReference<?> iface, CtType<?> impl, CtExecutable<?> method) {
        var id = impl.getMethod(GET_ID);
        if (id != null) {
            var name = getter2field(id.getSimpleName());
            var generator = "GENERATOR";
            impl.addFieldAtTop(createCtField(name, typeReference(Long.TYPE),
                    "%s.incrementAndGet()".formatted(generator), ModifierKind.FINAL));
            impl.addFieldAtTop(createCtField(generator, typeReference(AtomicLong.class),
                    "new AtomicLong()", ModifierKind.PRIVATE, ModifierKind.STATIC, ModifierKind.FINAL));
        }
    }
}
