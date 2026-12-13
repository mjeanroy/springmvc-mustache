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

import com.github.mjeanroy.springmvc.view.mustache.commons.lang.ToStringBuilder;
import com.github.mjeanroy.springmvc.view.mustache.exceptions.MustachePartialsMappingException;
import com.github.mjeanroy.springmvc.view.mustache.logging.Logger;
import com.github.mjeanroy.springmvc.view.mustache.logging.LoggerFactory;
import org.springframework.web.servlet.view.AbstractTemplateView;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.Writer;
import java.util.HashMap;
import java.util.Map;

import static com.github.mjeanroy.springmvc.view.mustache.commons.lang.PreConditions.notNull;
import static java.util.Collections.unmodifiableMap;

/// Spring MVC view that renders a Mustache template with a [MustacheCompiler].
///
/// The view URL is the name of the template to render. When a layout is used, this is the
/// layout's name, and the view itself is included through a partial alias (see
/// [MustacheViewResolver#setLayoutKey(String)]).
///
/// Partial aliases come from this view (see [#addAlias(String, String)]) and from the
/// model entry [MustacheSettings#PARTIALS_KEY], if it exists. They are added to the
/// compiler only while the template is rendered.
///
/// The default content type is `text/html; charset=utf-8`.
public class MustacheView extends AbstractTemplateView {

	private static final Logger log = LoggerFactory.getLogger(MustacheView.class);

	/// Mustache compiler.
	private MustacheCompiler compiler;

	/// List of aliases that map alias name to partial path.
	private final Map<String, String> aliases;

	/// Build new view.
	public MustacheView() {
		setContentType("text/html; charset=utf-8");
		this.aliases = new HashMap<>();
	}

	/// Set new mustache compiler that can be used to compile view.
	///
	/// @param compiler Mustache compiler.
	public void setCompiler(MustacheCompiler compiler) {
		notNull(compiler, "Compiler must not be null");
		this.compiler = compiler;
	}

	/// Get compiler that will be used to compile view.
	///
	/// @return Mustache compiler.
	public MustacheCompiler getCompiler() {
		return compiler;
	}

	/// Add partial aliases. Each alias maps a partial name to the name of the template to use.
	///
	/// @param aliases New aliases.
	public void addAliases(Map<String, String> aliases) {
		notNull(aliases, "Aliases must not be null");
		for (Map.Entry<String, String> entry : aliases.entrySet()) {
			addAlias(entry.getKey(), entry.getValue());
		}
	}

	/// Add a partial alias.
	///
	/// @param key Partial name used in templates.
	/// @param value Name of the template to use for this partial.
	public void addAlias(String key, String value) {
		this.aliases.put(
				notNull(key, "Key must not be null"),
				notNull(value, "Value must not be null")
		);
	}

	/// Get the partial aliases of this view: partial name to template name.
	///
	/// @return Aliases, as an unmodifiable map.
	public Map<String, String> getAliases() {
		return unmodifiableMap(aliases);
	}

	@Override
	protected void renderMergedTemplateModel(Map<String, Object> model, HttpServletRequest request, HttpServletResponse response) throws Exception {
		notNull(compiler, "Compiler must not be null and must have been set");
		notNull(model, "Model must not be null");

		if (log.isDebugEnabled()) {
			log.debug("Render template {}", viewLayoutName());

			if (log.isTraceEnabled()) {
				log.trace("Using model: ");
				for (Map.Entry<String, Object> entry : model.entrySet()) {
					log.trace("  => {} = {}", entry.getKey(), entry.getValue());
				}
			}
		}

		response.setContentType(getContentType());
		renderTemplate(model, response.getWriter());
	}

	@SuppressWarnings("unchecked")
	private void renderTemplate(Map<String, Object> model, Writer writer) {
		final Map<String, String> viewPartials = new HashMap<>(aliases);
		final Object object = model.get(MustacheSettings.PARTIALS_KEY);

		if (object != null) {
			if (!(object instanceof Map)) {
				throw new MustachePartialsMappingException();
			}

			viewPartials.putAll((Map<String, String>) object);
		}

		final boolean hasAliases = !viewPartials.isEmpty();
		if (hasAliases) {
			compiler.addTemporaryPartialAliases(viewPartials);
		}

		try {
			final MustacheTemplate template = compiler.compile(viewLayoutName());
			template.execute(model, writer);
		}
		finally {
			if (hasAliases) {
				compiler.removeTemporaryPartialAliases();
			}
		}
	}

	private String viewLayoutName() {
		return getUrl();
	}

	@Override
	public String toString() {
		return ToStringBuilder.builder(this)
				.append("compiler", compiler)
				.append("aliases", aliases)
				.build();
	}
}
