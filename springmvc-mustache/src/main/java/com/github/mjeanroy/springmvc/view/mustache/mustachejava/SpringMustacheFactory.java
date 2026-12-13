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
import com.github.mustachejava.Mustache;
import com.github.mustachejava.MustacheResolver;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

/// Mustache.java factory that resolves partials with a [MustacheTemplateLoader].
///
/// Compared to [DefaultMustacheFactory], this factory:
/// - resolves partial names with the template loader, so the prefix, suffix and partial
///   aliases are applied;
/// - treats the number zero as a falsey value
///   (see [GitHub](https://github.com/spullara/mustache.java/pull/111));
/// - caches templates compiled with temporary partial aliases (see
///   [MustacheTemplateLoader#addTemporaryPartialAliases(Map)]) by name and aliases, not by
///   name only.
///
/// Mustache.java resolves the partials of a template when the template is compiled, and
/// caches the compiled template by name. Layouts and partial aliases rely on temporary
/// aliases, which change from one rendering to the next: if the template were cached by
/// name only, the partials resolved for the first rendering would be used for all the
/// following ones, so a layout would always render the first view that used it.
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

	/// Templates compiled while temporary partial aliases were set, by name and aliases.
	/// Templates compiled without temporary aliases are kept in the cache of
	/// [DefaultMustacheFactory].
	private final ConcurrentHashMap<AliasedTemplateKey, Mustache> aliasedMustacheCache;

	/// Build new mustache factory.
	///
	/// @param mustacheResolver The mustache template resolver.
	/// @param templateLoader Template loader to use.
	public SpringMustacheFactory(MustacheResolver mustacheResolver, MustacheTemplateLoader templateLoader) {
		super(mustacheResolver);
		this.templateLoader = templateLoader;
		this.aliasedMustacheCache = new ConcurrentHashMap<>();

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
	public Mustache compile(String name) {
		final Map<String, String> aliases = templateLoader.getTemporaryPartialAliases();
		if (aliases.isEmpty()) {
			return super.compile(name);
		}

		log.debug("Compile template {} with temporary partial aliases {}", name, aliases);

		// Same as DefaultMustacheFactory#compile(String), with a cache key that includes
		// the aliases, since the partials of the template are resolved with them.
		final AliasedTemplateKey key = new AliasedTemplateKey(name, aliases);
		final Mustache mustache = aliasedMustacheCache.computeIfAbsent(key, k -> getMustacheCacheFunction().apply(k.name));
		mustache.init();
		return mustache;
	}

	@Override
	public String toString() {
		return ToStringBuilder.builder(this)
				.append("templateLoader", templateLoader)
				.build();
	}

	/// Cache key of a template compiled with temporary partial aliases.
	private static final class AliasedTemplateKey {

		/// The template name.
		private final String name;

		/// The temporary partial aliases set when the template was compiled.
		private final Map<String, String> aliases;

		private AliasedTemplateKey(String name, Map<String, String> aliases) {
			this.name = name;
			this.aliases = new HashMap<>(aliases);
		}

		@Override
		public boolean equals(Object o) {
			if (o == this) {
				return true;
			}

			if (o instanceof AliasedTemplateKey) {
				AliasedTemplateKey k = (AliasedTemplateKey) o;
				return Objects.equals(name, k.name) && Objects.equals(aliases, k.aliases);
			}

			return false;
		}

		@Override
		public int hashCode() {
			return Objects.hash(name, aliases);
		}
	}
}
