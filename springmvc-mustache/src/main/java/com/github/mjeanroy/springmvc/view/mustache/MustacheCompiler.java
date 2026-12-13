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

package com.github.mjeanroy.springmvc.view.mustache;

import java.util.Map;

/// Engine-neutral Mustache compiler: it compiles Mustache templates, and the partials
/// they include, into [MustacheTemplate] instances that can be rendered.
///
/// There are implementations for JMustache, Handlebars.java and Mustache.java. They load
/// templates and partials with a [MustacheTemplateLoader], and the prefix, suffix and
/// partial aliases set on the compiler are passed to this loader.
public interface MustacheCompiler {

	/// Compile the template with the given name.
	///
	/// The name is resolved by the template loader: partial aliases are applied first, then
	/// the prefix and suffix are added if the name does not already contain them.
	///
	/// @param name Template name.
	/// @return Compiled template.
	/// @throws com.github.mjeanroy.springmvc.view.mustache.exceptions.MustacheCompilationException If the template cannot be loaded or compiled.
	MustacheTemplate compile(String name);

	/// Set the prefix prepended to template names when templates are loaded.
	///
	/// @param prefix New prefix value.
	void setPrefix(String prefix);

	/// Set the suffix appended to template names when templates are loaded.
	///
	/// @param suffix New suffix value.
	void setSuffix(String suffix);

	/// Get prefix prepended to template names.
	///
	/// @return Prefix.
	String getPrefix();

	/// Get suffix appended to template names.
	///
	/// @return Suffix.
	String getSuffix();

	/// Add temporary partial aliases. Each alias maps a partial name used in templates to
	/// the name of the template to load instead.
	///
	/// These aliases can be removed later with [#removeTemporaryPartialAliases()].
	/// [MustacheView] adds them before each rendering and removes them afterwards.
	///
	/// Implementations should be thread safe. The default template loader stores these
	/// aliases per thread.
	///
	/// @param partialAliases Partial aliases to add.
	void addTemporaryPartialAliases(Map<String, String> partialAliases);

	/// Remove the temporary partial aliases previously added
	/// with [#addTemporaryPartialAliases(java.util.Map)].
	///
	/// Implementations should be thread safe.
	void removeTemporaryPartialAliases();
}
