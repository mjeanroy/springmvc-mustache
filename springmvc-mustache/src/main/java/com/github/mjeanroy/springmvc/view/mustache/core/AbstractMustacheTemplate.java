/*
 * The MIT License (MIT)
 *
 * Copyright (c) 2014-2026 Mickael Jeanroy
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in
 * all copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN
 * THE SOFTWARE.
 */

package com.github.mjeanroy.springmvc.view.mustache.core;

import com.github.mjeanroy.springmvc.view.mustache.MustacheTemplate;
import com.github.mjeanroy.springmvc.view.mustache.exceptions.MustacheExecutionException;

import java.io.Writer;
import java.util.Map;

/// Base class of [MustacheTemplate] implementations.
///
/// Exceptions thrown by [#doExecute(Map, Writer)] are wrapped in a
/// [MustacheExecutionException].
public abstract class AbstractMustacheTemplate implements MustacheTemplate {

	/// Create template.
	protected AbstractMustacheTemplate() {
	}

	@Override
	public void execute(Map<String, Object> model, Writer writer) {
		try {
			doExecute(model, writer);
		}
		catch (Exception ex) {
			throw new MustacheExecutionException(ex);
		}
	}

	/// Render the template.
	///
	/// Implementations do not need to catch exceptions: [#execute(Map, Writer)] wraps any
	/// exception thrown by this method in a [MustacheExecutionException].
	///
	/// @param model Data model.
	/// @param writer Target writer.
	/// @throws Exception If the template cannot be rendered.
	protected abstract void doExecute(Map<String, Object> model, Writer writer) throws Exception;
}
