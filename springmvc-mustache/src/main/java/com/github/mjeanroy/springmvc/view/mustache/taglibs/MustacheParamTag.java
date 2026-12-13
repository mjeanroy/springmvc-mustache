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

package com.github.mjeanroy.springmvc.view.mustache.taglibs;

import javax.servlet.jsp.JspException;
import javax.servlet.jsp.tagext.BodyTagSupport;
import javax.servlet.jsp.tagext.Tag;

/// JSP tag (`mustache:parameter`) that sets a parameter of the enclosing
/// `mustache:render` tag (see [MustacheRenderTag]).
///
/// It must be nested directly in a `mustache:render` tag, and its `name` attribute must
/// not be empty.
public class MustacheParamTag extends BodyTagSupport {

	/// Parameter name.
	private String name;

	/// Parameter value.
	private Object value;

	/// Create JSP tag.
	public MustacheParamTag() {
		super();
	}

	@Override
	public int doEndTag() throws JspException {
		Tag parentTag = getParent();

		// Looks like a bad usage.
		if (!(parentTag instanceof MustacheRenderTag)) {
			throw new JspException(
					"The mustache:parameter tag must be a direct child of a mustache:render tag"
			);
		}

		// Name paramater is mandatory
		if (name == null || name.isEmpty()) {
			throw new JspException(
					"The name parameter of mustache:parameter tag is mandatory and must not be empty"
			);
		}

		MustacheRenderTag renderTag = (MustacheRenderTag) parentTag;
		renderTag.addParameter(name, value);

		return EVAL_PAGE;
	}

	@Override
	public void release() {
		super.release();
		this.name = null;
		this.value = null;
	}

	/// Set [#name]
	///
	/// @param name New [#name]
	public void setName(String name) {
		this.name = name;
	}

	/// Set [#value]
	///
	/// @param value New [#value]
	public void setValue(Object value) {
		this.value = value;
	}
}
