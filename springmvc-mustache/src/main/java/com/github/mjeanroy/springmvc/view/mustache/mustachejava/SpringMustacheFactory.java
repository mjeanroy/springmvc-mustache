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

import com.github.mjeanroy.springmvc.view.mustache.MustacheTemplateLoader;
import com.github.mjeanroy.springmvc.view.mustache.commons.lang.ToStringBuilder;
import com.github.mjeanroy.springmvc.view.mustache.logging.Logger;
import com.github.mjeanroy.springmvc.view.mustache.logging.LoggerFactory;
import com.github.mustachejava.DefaultMustacheFactory;
import com.github.mustachejava.MustacheResolver;

/// Mustache.java factory that resolves partials with a [MustacheTemplateLoader].
///
/// Compared to [DefaultMustacheFactory], this factory:
/// - resolves partial names with the template loader, so the prefix, suffix and partial
///   aliases are applied;
/// - treats the number zero as a falsey value
///   (see [GitHub](https://github.com/spullara/mustache.java/pull/111)).
///
/// Use it with a [SpringMustacheResolver] that uses the same template loader.
public final class SpringMustacheFactory extends DefaultMustacheFactory {

	private static final Logger log = LoggerFactory.getLogger(SpringMustacheFactory.class);

	/// Mustache template loader that will load
	/// templates and partials.
	///
	/// This template loader will also be used to resolve template
	/// location from name.
	private final MustacheTemplateLoader templateLoader;

	/// Build new mustache factory.
	///
	/// @param mustacheResolver The mustache template resolver.
	/// @param templateLoader Template loader to use.
	public SpringMustacheFactory(MustacheResolver mustacheResolver, MustacheTemplateLoader templateLoader) {
		super(mustacheResolver);
		this.templateLoader = templateLoader;

		// Use a custom reflection object handler to "see" zero as a falsey value
		// See: https://github.com/spullara/mustache.java/pull/111
		this.oh = new SpringMustacheReflectionObjectHandler();
	}

	@Override
	public String resolvePartialPath(String dir, String name, String extension) {
		// Future release of mustache.java will be prevent dir and extension being
		// always added to template name
		// See: https://github.com/spullara/mustache.java/pull/110
		// For now, this method has to be overridden
		log.debug("Resolve partial path for name: {}", name);
		return templateLoader.resolve(name);
	}

	@Override
	public String toString() {
		return ToStringBuilder.builder(this)
				.append("templateLoader", templateLoader)
				.build();
	}
}
