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

import java.io.Reader;
import java.nio.charset.Charset;
import java.util.Collections;
import java.util.Map;

/// Loads Mustache templates and partials by name.
///
/// A template name is resolved to a location in two steps:
/// 1. If the name is a partial alias (see [#addPartialAliases(Map)] and
///    [#addTemporaryPartialAliases(Map)]), it is replaced by the template name it maps to.
/// 2. The prefix is prepended unless the name already starts with it, and the suffix is
///    appended unless the name already ends with it. A `null` prefix or suffix is not added.
///
/// For example, with the prefix `/templates/` and the suffix `.template.html`:
///
/// ```
/// resolve("foo");                // "/templates/foo.template.html"
/// resolve("/templates/foo");     // "/templates/foo.template.html"
/// resolve("foo.template.html");  // "/templates/foo.template.html"
/// ```
///
/// The default implementation is
/// [com.github.mjeanroy.springmvc.view.mustache.core.DefaultTemplateLoader]. It reads
/// templates with a Spring [org.springframework.core.io.ResourceLoader].
public interface MustacheTemplateLoader {

	/// Open the template with the given name, resolved with [#resolve(String)].
	///
	/// The caller is responsible for closing the returned reader.
	///
	/// @param name Name of template.
	/// @return Template reader.
	/// @throws com.github.mjeanroy.springmvc.view.mustache.exceptions.MustacheTemplateNotFoundException If the template does not exist.
	Reader getTemplate(String name);

	/// Resolve the template location from the template name. Partial aliases are applied
	/// first, then the prefix and the suffix are added (see the class documentation).
	///
	/// Implementations may reject a name that would resolve to a location outside the
	/// prefix: [com.github.mjeanroy.springmvc.view.mustache.core.DefaultTemplateLoader] does.
	///
	/// @param name Template name.
	/// @return Full template location.
	String resolve(String name);

	/// Set the prefix prepended to template names.
	///
	/// @param prefix New prefix.
	void setPrefix(String prefix);

	/// Set the suffix appended to template names.
	///
	/// @param suffix New suffix.
	void setSuffix(String suffix);

	/// The charset that will be used to read templates.
	///
	/// @return Charset.
	Charset getCharset();

	/// Set the charset to use to read templates.
	///
	/// @param charset New charset.
	void setCharset(Charset charset);

	/// Get prefix used on template names.
	///
	/// @return Prefix.
	String getPrefix();

	/// Get suffix used on template names.
	///
	/// @return Suffix.
	String getSuffix();

	/// Add permanent partial aliases. Each alias maps a partial name used in templates to
	/// the name of the template to load instead.
	///
	/// These aliases cannot be removed. To add aliases for one rendering only, use
	/// [#addTemporaryPartialAliases(java.util.Map)].
	///
	/// @param partialAliases Partial aliases.
	void addPartialAliases(Map<String, String> partialAliases);

	/// Add temporary partial aliases. Each alias maps a partial name used in templates to
	/// the name of the template to load instead. Temporary aliases take precedence over
	/// permanent aliases.
	///
	/// These aliases can be removed later with [#removeTemporaryPartialAliases()].
	///
	/// Implementations should be thread safe, so that concurrent renderings do not see
	/// each other's aliases.
	///
	/// @param partialAliases Partial aliases to add.
	void addTemporaryPartialAliases(Map<String, String> partialAliases);

	/// Remove the temporary partial aliases previously added
	/// with [#addTemporaryPartialAliases(java.util.Map)].
	///
	/// Implementations should be thread safe.
	void removeTemporaryPartialAliases();

	/// Get the temporary partial aliases of the current rendering, added
	/// with [#addTemporaryPartialAliases(java.util.Map)].
	///
	/// Template engines that cache compiled templates, such as Mustache.java, use these
	/// aliases in their cache key: a template compiled with some aliases must not be
	/// reused for a rendering with other aliases, because its partials would point to
	/// the wrong templates.
	///
	/// The default implementation returns an empty map: engines then cache templates by
	/// name only. Implementations that support temporary aliases should override it.
	///
	/// @return The temporary partial aliases, never `null`.
	default Map<String, String> getTemporaryPartialAliases() {
		return Collections.emptyMap();
	}
}
