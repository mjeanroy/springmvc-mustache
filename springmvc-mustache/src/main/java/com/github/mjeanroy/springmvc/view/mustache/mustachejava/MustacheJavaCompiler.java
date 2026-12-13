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

package com.github.mjeanroy.springmvc.view.mustache.mustachejava;

import com.github.mjeanroy.springmvc.view.mustache.MustacheTemplate;
import com.github.mjeanroy.springmvc.view.mustache.MustacheTemplateLoader;
import com.github.mjeanroy.springmvc.view.mustache.commons.lang.ToStringBuilder;
import com.github.mjeanroy.springmvc.view.mustache.core.AbstractMustacheCompiler;
import com.github.mustachejava.Mustache;
import com.github.mustachejava.MustacheFactory;

import java.util.Objects;

/// Mustache compiler that uses Mustache.java.
///
/// Templates are compiled by the [MustacheFactory]. With a [SpringMustacheFactory],
/// templates and partials are loaded with the template loader, so the prefix, suffix and
/// partial aliases are applied.
public final class MustacheJavaCompiler extends AbstractMustacheCompiler {

	/// Implementation of [MustacheFactory] used internally
	/// to compile mustache templates.
	private final MustacheFactory mustacheFactory;

	/// Build new compiler based on Mustache.java.
	///
	/// The factory should be a [SpringMustacheFactory] that uses the same template loader.
	/// Otherwise, templates are resolved by the factory, and the prefix, suffix and partial
	/// aliases of this compiler may be ignored.
	///
	/// @param mustacheFactory The Mustache Factory implementation.
	/// @param templateLoader Template loader.
	public MustacheJavaCompiler(MustacheFactory mustacheFactory, MustacheTemplateLoader templateLoader) {
		super(templateLoader);
		this.mustacheFactory = mustacheFactory;
	}

	@Override
	protected MustacheTemplate doCompile(String name) {
		Mustache mustache = mustacheFactory.compile(name);
		return new MustacheJavaTemplate(mustache);
	}

	@Override
	public String toString() {
		return ToStringBuilder.builder(this)
				.append("mustacheFactory", mustacheFactory)
				.append("templateLoader", templateLoader)
				.build();
	}

	@Override
	public boolean equals(Object o) {
		if (o == this) {
			return true;
		}

		if (o instanceof MustacheJavaCompiler) {
			MustacheJavaCompiler c = (MustacheJavaCompiler) o;
			return Objects.equals(mustacheFactory, c.mustacheFactory) && Objects.equals(templateLoader, c.templateLoader);
		}

		return false;
	}

	@Override
	public int hashCode() {
		return Objects.hash(mustacheFactory, templateLoader);
	}
}
