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

import com.github.mjeanroy.springmvc.view.mustache.MustacheTemplateLoader;
import com.github.mjeanroy.springmvc.view.mustache.commons.lang.ToStringBuilder;
import com.github.mjeanroy.springmvc.view.mustache.exceptions.MustacheTemplateException;
import com.github.mjeanroy.springmvc.view.mustache.exceptions.MustacheTemplateNotFoundException;
import com.github.mjeanroy.springmvc.view.mustache.logging.Logger;
import com.github.mjeanroy.springmvc.view.mustache.logging.LoggerFactory;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

import static com.github.mjeanroy.springmvc.view.mustache.commons.io.Files.isUnderRoot;
import static com.github.mjeanroy.springmvc.view.mustache.commons.lang.PreConditions.notNull;

/// Default [MustacheTemplateLoader] implementation. It reads templates with a Spring
/// [ResourceLoader].
///
/// Templates are read as UTF-8 by default. A `null` charset means the platform default
/// charset.
///
/// A resolved location must stay under the prefix: [#resolve(String)] rejects a template
/// name (or the template name a partial alias maps to) that:
/// - leaves the prefix with `..` segments, such as `../../WEB-INF/web` (a `..` segment that
///   stays under the prefix, such as `pages/../partials/header`, is accepted);
/// - starts with a URL scheme, such as `http://example.com/x` or `file:/etc/x`;
/// - contains an encoded dot, slash or backslash (`%2e`, `%2f` or `%5c`), which some
///   resource loaders decode after this check.
///
/// The prefix itself is not checked: it can use a scheme, such as `classpath:/templates/`.
/// Since the check compares strings, a prefix should end with `/`: with the prefix
/// `/templates`, the name `/../templates-old/x` would be accepted.
///
/// Temporary partial aliases are stored per thread, so that concurrent requests do not
/// see each other's aliases. Other settings (prefix, suffix, charset and permanent partial
/// aliases) should be set at startup. This class is thread safe as long as these
/// settings are not changed while templates are loaded.
public final class DefaultTemplateLoader implements MustacheTemplateLoader {

	private static final Logger log = LoggerFactory.getLogger(DefaultTemplateLoader.class);

	/// Resource loader that will be used to retrieve mustache template
	/// from template name.
	private final ResourceLoader resourceLoader;

	/// Prefix to prepend to resource before retrieving template name.
	// Volatile because it can be accessed by more than one thread
	private volatile String prefix;

	/// Suffix to append to resource before retrieving template name.
	// Volatile because it can be accessed by more than one thread
	private volatile String suffix;

	/// The charset to use.
	// Volatile because it can be accessed by more than one thread
	private volatile Charset charset;

	/// Partial aliases.
	private final Map<String, String> partialAliases = new HashMap<>();

	/// Temporary partial aliases: i.e. aliases that can be added
	/// before compilation with [#addTemporaryPartialAliases(java.util.Map)] method and
	/// removed after compilation with [#removeTemporaryPartialAliases()] method.
	/// This implementation uses a thread local object to be thread safe.
	private final ThreadLocal<Map<String, String>> temporaryPartialAliases = ThreadLocal.withInitial(
			HashMap::new
	);

	/// Build new template loader, without prefix and suffix.
	///
	/// @param resourceLoader Resource loader implementation to use.
	public DefaultTemplateLoader(ResourceLoader resourceLoader) {
		this.resourceLoader = notNull(resourceLoader, "Resource loader must not be null");
		this.charset = StandardCharsets.UTF_8;
		this.prefix = null;
		this.suffix = null;
	}

	/// Build new template loader.
	///
	/// @param resourceLoader Resource loader implementation to use.
	/// @param prefix         Prefix to prepend to template name before loading it using resource loader.
	/// @param suffix         Suffix to append to template name before loading it using resource loader.
	public DefaultTemplateLoader(ResourceLoader resourceLoader, String prefix, String suffix) {
		this(resourceLoader);
		this.prefix = notNull(prefix, "Prefix must not be null");
		this.suffix = notNull(suffix, "Suffix must not be null");
	}

	@Override
	public void setPrefix(String prefix) {
		log.trace("Set template loader prefix: {}", prefix);
		this.prefix = prefix;
	}

	@Override
	public void setSuffix(String suffix) {
		log.trace("Set template loader suffix: {}", suffix);
		this.suffix = suffix;
	}

	@Override
	public String getPrefix() {
		return prefix;
	}

	@Override
	public String getSuffix() {
		return suffix;
	}

	@Override
	public Charset getCharset() {
		return charset;
	}

	@Override
	public void setCharset(Charset charset) {
		log.trace("Set charset: {}", charset);
		this.charset = charset;
	}

	@Override
	public void addPartialAliases(Map<String, String> partialAliases) {
		log.trace("Add new partial aliases: {}", partialAliases);
		notNull(partialAliases, "Partial aliases must not be null");
		this.partialAliases.putAll(partialAliases);
	}

	@Override
	public Reader getTemplate(String name) {
		final String templateName = resolve(name);
		final Resource resource = resourceLoader.getResource(templateName);

		if (!resource.exists()) {
			// Debug only: the exception reports the missing template, and a user who can choose
			// the template name (with a view name built from the request) could flood the logs.
			log.debug("Mustache template '{}' does not exist, template is not found", templateName);
			throw new MustacheTemplateNotFoundException(templateName);
		}

		try {
			final InputStream inputStream = resource.getInputStream();
			return charset == null ? new InputStreamReader(inputStream) : new InputStreamReader(inputStream, charset);
		}
		catch (IOException ex) {
			log.error(ex.getMessage(), ex);
			throw new MustacheTemplateException(ex);
		}
	}

	/// Resolve the template location from the template name: partial aliases are applied
	/// first, then the prefix and the suffix are added. The location must stay under the
	/// prefix (see the class documentation).
	///
	/// @param name Template name.
	/// @return Full template location.
	/// @throws MustacheTemplateNotFoundException If the resolved location is rejected.
	@Override
	public String resolve(String name) {
		final String currentPrefix = prefix;
		final String location = formatName(resolveTemplateName(name));

		// Check that a resolved template location stays under the prefix
		if (!isUnderRoot(location, currentPrefix)) {
			log.debug("Reject template location '{}': it is not under the prefix '{}'", location, currentPrefix);
			throw new MustacheTemplateNotFoundException(location);
		}

		return location;
	}

	@Override
	public void addTemporaryPartialAliases(Map<String, String> partialAliases) {
		notNull(partialAliases, "Partial aliases must not be null");
		temporaryPartialAliases.get().putAll(partialAliases);
	}

	@Override
	public void removeTemporaryPartialAliases() {
		temporaryPartialAliases.remove();
	}

	@Override
	public Map<String, String> getTemporaryPartialAliases() {
		final Map<String, String> aliases = temporaryPartialAliases.get();
		return aliases.isEmpty() ? Collections.emptyMap() : Collections.unmodifiableMap(new HashMap<>(aliases));
	}

	private String formatName(String name) {
		name = prependPrefix(name);
		name = appendSuffix(name);
		return name;
	}

	private String prependPrefix(String name) {
		if (prefix == null) {
			return name;
		}

		if (!name.startsWith(prefix)) {
			name = prefix + name;
		}

		return name;
	}

	private String appendSuffix(String name) {
		if (suffix == null) {
			return name;
		}

		if (!name.endsWith(suffix)) {
			name = name + suffix;
		}

		return name;
	}

	private String resolveTemplateName(String name) {
		final Map<String, String> partialsAliases = getPartialAliases();
		final String realName = partialsAliases.getOrDefault(name, name);

		if (log.isDebugEnabled()) {
			log.debug("Load template: {}", name);

			if (log.isTraceEnabled()) {
				log.trace("  => Real name: {}", realName);
				log.trace("  => Template name: {}", realName);
				log.trace("  => Partials: ");

				for (Map.Entry<String, String> entry : partialsAliases.entrySet()) {
					log.trace("     {} -> {}", entry.getKey(), entry.getValue());
				}
			}
		}

		return realName;
	}

	private Map<String, String> getPartialAliases() {
		Map<String, String> aliases = new HashMap<>();
		aliases.putAll(partialAliases);
		aliases.putAll(temporaryPartialAliases.get());
		return aliases;
	}

	@Override
	public String toString() {
		return ToStringBuilder.builder(this)
				.append("resourceLoader", resourceLoader)
				.append("prefix", prefix)
				.append("suffix", suffix)
				.append("charset", charset)
				.append("partialAliases", partialAliases)
				.append("temporaryPartialAliases", temporaryPartialAliases.get())
				.build();
	}

	@Override
	public boolean equals(Object o) {
		if (o == this) {
			return true;
		}

		if (o instanceof DefaultTemplateLoader) {
			DefaultTemplateLoader tl = (DefaultTemplateLoader) o;
			return Objects.equals(resourceLoader, tl.resourceLoader)
					&& Objects.equals(prefix, tl.prefix)
					&& Objects.equals(suffix, tl.suffix)
					&& Objects.equals(charset, tl.charset)
					&& Objects.equals(partialAliases, tl.partialAliases);
		}

		return false;
	}

	@Override
	public int hashCode() {
		return Objects.hash(resourceLoader, prefix, suffix, charset, partialAliases);
	}
}
