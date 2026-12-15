/*
 * Copyright © 2026 litetex & Contributors (https://github.com/litetex-oss)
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
package net.litetex.lang;

import java.util.function.Supplier;


/**
 * This class is designed as a stopgap measure until Lazy Constants are introduced.
 *
 * @apiNote You should use lazy constants directly when available
 * @implNote Based on
 * <a href="https://github.com/google/guava/blob/v33.6.0/guava/src/com/google/common/base/Suppliers.java">
 * Guava Supplier
 * </a>
 * and minimized.
 */
public final class LazyConstantSuppliers
{
	public static <T> Supplier<T> of(final Supplier<T> delegate)
	{
		return delegate instanceof LazyConstantSupplier
			? delegate
			: new LazyConstantSupplier<>(delegate);
	}
	
	private LazyConstantSuppliers()
	{
	}
}
