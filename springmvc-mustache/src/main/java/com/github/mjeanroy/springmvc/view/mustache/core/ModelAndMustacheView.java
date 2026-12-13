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

import com.github.mjeanroy.springmvc.view.mustache.MustacheSettings;
import com.github.mjeanroy.springmvc.view.mustache.MustacheView;
import com.github.mjeanroy.springmvc.view.mustache.exceptions.MustachePartialsMappingException;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.View;

import java.util.HashMap;
import java.util.Map;

import static com.github.mjeanroy.springmvc.view.mustache.commons.lang.PreConditions.notNull;

/// Extension of [org.springframework.web.servlet.ModelAndView] with shortcuts to read and
/// add the partial aliases used to render the view.
///
/// If the view is a [MustacheView] instance, partial aliases are added to the view itself.
/// Otherwise, for example when only a view name is set, they are stored in the model under
/// the [MustacheSettings#PARTIALS_KEY] key, and [MustacheView] reads them there when it
/// renders the template.
public class ModelAndMustacheView extends ModelAndView {

	/// Default constructor for bean-style usage: populating bean
	/// properties instead of passing in constructor arguments.
	///
	/// @see #setView(org.springframework.web.servlet.View)
	/// @see #setViewName(String)
	public ModelAndMustacheView() {
		super();
	}

	/// Convenient constructor when there is no model data to expose.
	/// Can also be used in conjunction with `addObject`.
	///
	/// @param viewName name of the View to render, to be resolved by the DispatcherServlet's ViewResolver
	/// @see #addObject
	public ModelAndMustacheView(String viewName) {
		super(viewName);
	}

	/// Convenient constructor when there is no model data to expose.
	/// Can also be used in conjunction with `addObject`.
	///
	/// @param view View object to render
	/// @see #addObject
	public ModelAndMustacheView(MustacheView view) {
		super(view);
	}

	/// Creates new ModelAndView given a view name and a model.
	///
	/// @param viewName name of the View to render, to be resolved by the DispatcherServlet's ViewResolver
	/// @param model Map of model names (Strings) to model objects (Objects).
	///              Model entries must not be `null`, but the model Map may be `null` if there is no model data.
	public ModelAndMustacheView(String viewName, Map<String, ?> model) {
		super(viewName, model);
	}

	/// Creates new ModelAndView given a View object and a model.
	/// The supplied model data is copied into the internal storage of this class.
	///
	/// @param view View object to render
	/// @param model Map of model names (Strings) to model objects (Objects).
	///              Model entries must not be `null`, but the model Map may be `null` if there is no model data.
	public ModelAndMustacheView(MustacheView view, Map<String, ?> model) {
		super(view, model);
	}

	/// Convenient constructor to take a single model object.
	///
	/// @param viewName name of the View to render, to be resolved by the DispatcherServlet's ViewResolver
	/// @param modelName name of the single entry in the model
	/// @param modelObject the single model object
	public ModelAndMustacheView(String viewName, String modelName, Object modelObject) {
		super(viewName, modelName, modelObject);
	}

	/// Convenient constructor to take a single model object.
	///
	/// @param view View object to render
	/// @param modelName name of the single entry in the model
	/// @param modelObject the single model object
	public ModelAndMustacheView(MustacheView view, String modelName, Object modelObject) {
		super(view, modelName, modelObject);
	}

	/// Get the partial aliases of this view.
	///
	/// If the view is a [MustacheView], the aliases of the view are returned as an
	/// unmodifiable map. Otherwise, the map stored in the model is returned, or a new empty
	/// map if the model has no aliases.
	///
	/// @return Current partials: partial name to template name.
	/// @throws MustachePartialsMappingException If the model entry [MustacheSettings#PARTIALS_KEY] is not a map.
	@SuppressWarnings("unchecked")
	public Map<String, String> getPartials() {
		final View view = this.getView();
		if (view instanceof MustacheView) {
			MustacheView mustacheView = (MustacheView) view;
			return mustacheView.getAliases();
		}
		else {
			final Object object = getModelMap().get(MustacheSettings.PARTIALS_KEY);

			if (object != null && !(object instanceof Map)) {
				throw new MustachePartialsMappingException();
			}

			final Map<String, String> map;

			if (object == null) {
				map = new HashMap<>();
			}
			else {
				map = (Map<String, String>) object;
			}

			return map;
		}
	}

	/// Add a partial alias. See the class documentation for where it is stored.
	///
	/// @param key Partial name used in templates.
	/// @param name Name of the template to use for this partial.
	public void addPartial(final String key, final String name) {
		notNull(key, "Partial key must be defined");
		notNull(name, "Partials path must be defined");

		View view = this.getView();
		if (view instanceof MustacheView) {
			// First try to not pollute view model object
			final MustacheView mustacheView = (MustacheView) view;
			mustacheView.addAlias(key, name);
		}
		else {
			// Otherwise, add partials to model object
			final Map<String, String> currentPartials = getPartials();
			currentPartials.put(key, name);
			super.addObject(MustacheSettings.PARTIALS_KEY, currentPartials);
		}
	}

	/// Add partial aliases. See the class documentation for where they are stored.
	///
	/// @param partials Partial aliases: partial name to template name.
	public void addPartials(final Map<String, String> partials) {
		notNull(partials, "Partials mappings must not be null");

		View view = this.getView();
		if (view instanceof MustacheView) {
			// First try to not pollute model object
			final MustacheView mustacheView = (MustacheView) view;
			mustacheView.addAliases(partials);
		}
		else {
			// Otherwise, add partials to model object
			final Map<String, String> currentPartials = getPartials();
			for (Map.Entry<String, String> entry : partials.entrySet()) {
				notNull(entry.getKey(), "Partial key must be defined");
				notNull(entry.getValue(), "Partial path must be defined");
				currentPartials.put(entry.getKey(), entry.getValue());
			}
			super.addObject(MustacheSettings.PARTIALS_KEY, currentPartials);
		}
	}
}
