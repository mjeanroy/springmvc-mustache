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

package com.github.mjeanroy.springmvc.view.mustache.configuration;

import com.github.mjeanroy.springmvc.view.mustache.MustacheCompiler;
import com.github.mjeanroy.springmvc.view.mustache.MustacheSettings;
import com.github.mjeanroy.springmvc.view.mustache.MustacheViewResolver;
import com.github.mjeanroy.springmvc.view.mustache.logging.Logger;
import com.github.mjeanroy.springmvc.view.mustache.logging.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Condition;
import org.springframework.context.annotation.ConditionContext;
import org.springframework.context.annotation.Conditional;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;
import org.springframework.core.env.Environment;
import org.springframework.core.type.AnnotatedTypeMetadata;

import java.util.HashMap;
import java.util.Map;

import static java.lang.String.valueOf;
import static java.util.Collections.emptyMap;
import static java.util.Collections.unmodifiableMap;

/// Spring Web configuration for mustache engine. It registers the [MustacheViewResolver].
///
/// This configuration automatically loads the `mustache.properties` file, if it exists at
/// the root of the classpath. The view resolver is configured with these properties:
/// - `mustache.prefix` and `mustache.suffix`: see [#getPrefix()] and [#getSuffix()];
/// - `mustache.order`: see [#getOrder()];
/// - `mustache.cache`: see [#getCache()];
/// - `mustache.viewNames`: see [#getViewNames()];
/// - `mustache.defaultLayout`, `mustache.layoutKey` and `mustache.layoutMappings`: see
///   [#getDefaultLayout()], [#getLayoutKey()] and [#getLayoutMappings()].
///
/// Set the `mustache.viewResolver` property to `false` to disable the view resolver.
@Configuration
@PropertySource(
		value = "classpath:mustache.properties",
		ignoreResourceNotFound = true
)
public class MustacheWebConfiguration {

	private static final Logger log = LoggerFactory.getLogger(MustacheWebConfiguration.class);

	private final Environment environment;
	private final MustacheCompiler mustacheCompiler;

	/// Create configuration.
	///
	/// @param environment The environment, automatically injected by Spring.
	/// @param mustacheCompiler The mustache compiler, automatically injected by Spring.
	@Autowired
	public MustacheWebConfiguration(Environment environment, MustacheCompiler mustacheCompiler) {
		this.environment = environment;
		this.mustacheCompiler = mustacheCompiler;
	}

	/// Build mustache view resolver.
	///
	/// This view resolver needs an instance of [com.github.mjeanroy.springmvc.view.mustache.MustacheCompiler]
	/// to be created.
	///
	/// @return Mustache view resolver instance.
	@Bean
	@Conditional(MustacheViewResolverCondition.class)
	public MustacheViewResolver mustacheViewResolver() {
		String prefix = getPrefix();
		String suffix = getSuffix();
		int order = getOrder();
		boolean cache = getCache();
		String[] viewNames = getViewNames();
		String defaultLayout = getDefaultLayout();
		String layoutKey = getLayoutKey();
		Map<String, String> mappings = getLayoutMappings();

		log.info("Create mustache view resolver");

		if (log.isTraceEnabled()) {
			log.trace("  => Cache: {}", cache);
			log.trace("  => Prefix: {}", prefix);
			log.trace("  => Suffix: {}", suffix);
			log.trace("  => Order: {}", order);
			log.trace("  => View Names: {}", viewNames);
			log.trace("  => Default layout: {}", defaultLayout);
			log.trace("  => Layout key: {}", layoutKey);
			log.trace("  => Mappings: {}", mappings);
		}

		MustacheViewResolver resolver = new MustacheViewResolver(mustacheCompiler);
		resolver.setCache(cache);
		resolver.setPrefix(prefix);
		resolver.setSuffix(suffix);
		resolver.setOrder(order);
		resolver.setViewNames(viewNames);
		resolver.setLayoutKey(layoutKey);

		if (defaultLayout != null && !defaultLayout.isEmpty()) {
			resolver.setDefaultLayout(defaultLayout);
		}

		if (!mappings.isEmpty()) {
			resolver.setLayoutMappings(mappings);
		}

		return resolver;
	}

	/// Resolve views prefix value.
	///
	/// Default is to look for "mustache.prefix" property or use [com.github.mjeanroy.springmvc.view.mustache.MustacheSettings#PREFIX] if
	/// property cannot be resolved.
	///
	/// @return Prefix value.
	public String getPrefix() {
		return environment.getProperty("mustache.prefix", MustacheSettings.PREFIX).trim();
	}

	/// Resolve views suffix value.
	///
	/// Default is to look for "mustache.suffix" property or use [MustacheSettings#SUFFIX] if
	/// property cannot be resolved.
	///
	/// @return Suffix value.
	public String getSuffix() {
		return environment.getProperty("mustache.suffix", MustacheSettings.SUFFIX).trim();
	}

	/// Resolve mustache view resolver order.
	///
	/// Default is to look for "mustache.order" property or use [MustacheSettings#ORDER] if
	/// property cannot be resolved.
	///
	/// @return Order value.
	public int getOrder() {
		return Integer.parseInt(environment.getProperty("mustache.order", valueOf(MustacheSettings.ORDER)).trim());
	}

	/// Resolve mustache view resolver cache settings.
	///
	/// Default is to look for "mustache.cache" property or use [MustacheSettings#CACHE] if
	/// property cannot be resolved.
	///
	/// @return Cache settings.
	public boolean getCache() {
		return Boolean.parseBoolean(environment.getProperty("mustache.cache", valueOf(MustacheSettings.CACHE)).trim());
	}

	/// Resolve default layout to use.
	///
	/// The default layout is the template used as main layout: views are rendered within
	/// this layout.
	///
	/// Default is to look for "mustache.defaultLayout" property or use
	/// [MustacheSettings#DEFAULT_LAYOUT] (no default layout) if property cannot be resolved.
	///
	/// @return Layout name.
	public String getDefaultLayout() {
		return environment.getProperty("mustache.defaultLayout", MustacheSettings.DEFAULT_LAYOUT).trim();
	}

	/// Resolve the layout key: the name of the partial that is replaced by the view in a
	/// layout.
	///
	/// Default is to look for "mustache.layoutKey" property or use [MustacheSettings#LAYOUT_KEY] if
	/// property cannot be resolved.
	///
	/// @return Partial key in layout.
	public String getLayoutKey() {
		return environment.getProperty("mustache.layoutKey", MustacheSettings.LAYOUT_KEY).trim();
	}

	/// Resolve view names matchers of mustache view resolver.
	///
	/// Default is to look for "mustache.viewNames" property (a comma-separated list) or use
	/// [MustacheSettings#VIEW_NAMES] if property cannot be resolved.
	///
	/// @return View names patterns.
	public String[] getViewNames() {
		String viewNames = environment.getProperty("mustache.viewNames", MustacheSettings.VIEW_NAMES).trim();
		String[] names = viewNames.split(",");
		for (int i = 0; i < names.length; i++) {
			names[i] = names[i].trim();
		}
		return names;
	}

	/// Resolve layout mappings: the views that are rendered with a specific layout.
	///
	/// Default is to look for "mustache.layoutMappings" property or use
	/// [MustacheSettings#LAYOUT_MAPPINGS] if property cannot be resolved. Mappings use the
	/// `viewName:layoutName` format and are separated by `;`, for example
	/// `home:layouts/main;admin:layouts/admin`.
	///
	/// @return Layout mappings: view name to layout name (unmodifiable).
	/// @throws IllegalArgumentException If a mapping does not use the `viewName:layoutName` format.
	public Map<String, String> getLayoutMappings() {
		String mappingsValues = environment.getProperty("mustache.layoutMappings", MustacheSettings.LAYOUT_MAPPINGS).trim();

		if (mappingsValues.isEmpty()) {
			return emptyMap();
		}

		Map<String, String> mappings = new HashMap<>();
		String[] values = mappingsValues.split(";");
		if (values.length > 0) {
			for (String value : values) {
				String val = value == null ? "" : value.trim();
				if (val.isEmpty()) {
					continue;
				}

				String[] mapping = val.split(":");
				if (mapping.length != 2) {
					throw new IllegalArgumentException("Mapping must use [viewName]:[layout] format!");
				}

				mappings.put(mapping[0].trim(), mapping[1].trim());
			}
		}

		return unmodifiableMap(mappings);
	}

	private static class MustacheViewResolverCondition implements Condition {

		@Override
		public boolean matches(ConditionContext context, AnnotatedTypeMetadata metadata) {
			Environment environment = context.getEnvironment();
			String viewResolver = environment.getProperty("mustache.viewResolver");
			String state = viewResolver == null || viewResolver.isEmpty() ? "true" : viewResolver.trim();
			boolean enabled = state.equalsIgnoreCase("true");

			if (!enabled) {
				log.info("Mustache view resolver is disabled, if this is a mistake, please check 'mustache.viewResolver' property (current value is: {})", viewResolver);
			}

			return enabled;
		}
	}
}
