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

import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.concurrent.locks.ReentrantLock;
import java.util.function.Supplier;


class LazyConstantSupplier<T> implements Supplier<T>
{
	protected final ReentrantLock lock = new ReentrantLock();
	
	@SuppressWarnings("UnnecessaryLambda") // Must be a fixed singleton object
	protected static final Supplier<Void> COMPUTED =
		() -> {
			throw new IllegalStateException(); // Should never get called.
		};
	
	@SuppressWarnings("PMD.AvoidUsingVolatile")
	protected volatile Supplier<T> delegate;
	// "value" does not need to be volatile; visibility piggybacks on volatile read of "delegate".
	protected T value;
	
	protected String exceptionType;
	
	protected LazyConstantSupplier(final Supplier<T> delegate)
	{
		this.delegate = Objects.requireNonNull(delegate);
	}
	
	@Override
	public T get()
	{
		// Because Supplier is read-heavy, we use the "double-checked locking" pattern.
		if(this.delegate != COMPUTED)
		{
			this.lock.lock();
			try
			{
				if(this.delegate != COMPUTED)
				{
					return this.initiallyComputeValue();
				}
			}
			finally
			{
				this.lock.unlock();
			}
		}
		// This is safe because we checked `delegate`.
		return this.returnCachedValue();
	}
	
	protected T initiallyComputeValue()
	{
		try
		{
			this.value = this.delegate.get();
			this.setComputed();
			return this.value;
		}
		catch(final RuntimeException rex)
		{
			this.setComputed();
			this.exceptionType = rex.getClass().getName();
			throw unableToAccessConstant(this.exceptionType, rex);
		}
	}
	
	@SuppressWarnings("unchecked") // Cast from Supplier<Void> to Supplier<T> is always valid
	protected void setComputed()
	{
		this.delegate = (Supplier<T>)COMPUTED;
	}
	
	protected T returnCachedValue()
	{
		if(this.exceptionType != null)
		{
			throw unableToAccessConstant(this.exceptionType, null);
		}
		return this.value;
	}
	
	static NoSuchElementException unableToAccessConstant(final String exceptionType, final Throwable cause)
	{
		return new NoSuchElementException(
			"Unable to access the constant because " + exceptionType + " was thrown at initial computation",
			cause);
	}
	
	@Override
	public String toString()
	{
		final Supplier<T> currentDelegate = this.delegate;
		return "LazyConstantSuppliers.of("
			+ (currentDelegate == COMPUTED
			? "<supplier that returned " + Objects.requireNonNullElse(this.exceptionType, this.value) + ">"
			: currentDelegate)
			+ ")";
	}
}
