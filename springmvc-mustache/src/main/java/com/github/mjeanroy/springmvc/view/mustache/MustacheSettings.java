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

/// Default values of the settings used by the view resolver, the template loader and
/// the configuration classes.
///
/// Most of these values can be overridden with environment properties, such as
/// `mustache.prefix` or `mustache.suffix`. See
/// [com.github.mjeanroy.springmvc.view.mustache.configuration.MustacheWebConfiguration].
public final class MustacheSettings {

	private MustacheSettings() {
	}

	/// Default prefix prepended to view names (property `mustache.prefix`).
	/// This prefix is used by the view resolver and the Mustache template loader.
	public static final String PREFIX = "/templates/";

	/// Default suffix appended to view names (property `mustache.suffix`).
	/// This suffix is used by the view resolver and the Mustache template loader.
	public static final String SUFFIX = ".template.html";

	/// Default order of the [MustacheViewResolver] among the view resolvers
	/// (property `mustache.order`).
	///
	/// See [org.springframework.web.servlet.view.UrlBasedViewResolver#setOrder].
	public static final int ORDER = 1;

	/// Default cache setting of the [MustacheViewResolver] (property `mustache.cache`).
	///
	/// See [org.springframework.web.servlet.view.UrlBasedViewResolver#setCache].
	public static final boolean CACHE = true;

	/// Default view names, or name patterns such as `*`, that the [MustacheViewResolver] can
	/// handle (property `mustache.viewNames`, a comma-separated list).
	///
	/// See [org.springframework.web.servlet.view.UrlBasedViewResolver#setViewNames].
	public static final String VIEW_NAMES = "*";

	/// Default layout (property `mustache.defaultLayout`).
	/// The default value is empty, which means that views are rendered without a layout.
	///
	/// See [MustacheViewResolver#setDefaultLayout(String)].
	public static final String DEFAULT_LAYOUT = "";

	/// Default layout key: the name of the partial that is replaced by the view in a layout
	/// (property `mustache.layoutKey`).
	///
	/// See [MustacheViewResolver#setLayoutKey(String)].
	public static final String LAYOUT_KEY = "content";

	/// Default layout mappings (property `mustache.layoutMappings`).
	///
	/// Mappings use the `viewName:layoutName` format and are separated by `;`, for example
	/// `home:layouts/main;admin:layouts/admin`. The default value is empty, so there is no mapping.
	///
	/// See [MustacheViewResolver#setLayoutMappings(java.util.Map)].
	public static final String LAYOUT_MAPPINGS = "";

	/// Key of the model entry that holds partial aliases (see
	/// [org.springframework.web.servlet.ModelAndView]).
	///
	/// If this entry exists, it must be a `Map<String, String>` that maps a partial name to
	/// a template name. [MustacheView] uses these aliases when it renders the template.
	/// See [com.github.mjeanroy.springmvc.view.mustache.core.ModelAndMustacheView#addPartial(String, String)].
	public static final String PARTIALS_KEY = "$$partials$$";

	/// Layout key set on a new [MustacheViewResolver]: the name of the partial that is
	/// replaced by the view in a layout.
	public static final String DEFAULT_LAYOUT_KEY = "content";
}
