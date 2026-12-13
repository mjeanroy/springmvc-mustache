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
import com.github.mjeanroy.springmvc.view.mustache.core.DefaultTemplateLoader;
import com.github.mustachejava.Mustache;
import com.github.mustachejava.MustacheResolver;
import org.junit.jupiter.api.Test;
import org.springframework.core.io.DefaultResourceLoader;
import org.springframework.core.io.ResourceLoader;

import java.io.Reader;
import java.io.StringWriter;
import java.util.Collections;

import static com.github.mjeanroy.springmvc.view.mustache.tests.utils.IOTestUtils.read;
import static com.github.mjeanroy.springmvc.view.mustache.tests.utils.TestUtils.hexIdentity;
import static org.assertj.core.api.Assertions.assertThat;

class SpringMustacheFactoryTest {

	@Test
	void it_should_resolve_template_name_with_template_loader() {
		String name = "foo";
		String location = "/templates/foo.template.html";

		ResourceLoader resourceLoader = new DefaultResourceLoader();
		String prefix = "/templates/";
		String suffix = ".template.html";

		MustacheTemplateLoader templateLoader = new DefaultTemplateLoader(resourceLoader, prefix, suffix);
		MustacheResolver mustacheResolver = new SpringMustacheResolver(templateLoader);
		SpringMustacheFactory springMustacheFactory = new SpringMustacheFactory(mustacheResolver, templateLoader);

		String result = springMustacheFactory.resolvePartialPath("dir", name, "extension");

		assertThat(result).isNotNull().isNotEmpty().isEqualTo(location);
	}

	@Test
	void it_should_resolve_template() {
		ResourceLoader resourceLoader = new DefaultResourceLoader();
		String prefix = "/templates/";
		String suffix = ".template.html";

		MustacheTemplateLoader templateLoader = new DefaultTemplateLoader(resourceLoader, prefix, suffix);
		MustacheResolver mustacheResolver = new SpringMustacheResolver(templateLoader);
		SpringMustacheFactory springMustacheFactory = new SpringMustacheFactory(mustacheResolver, templateLoader);

		String name = "foo";

		Reader result = springMustacheFactory.getReader(name);

		assertThat(result).isNotNull();
		assertThat(read(result)).isEqualTo("<div>Hello {{name}}</div>");
	}

	@Test
	void it_should_compile_template_with_each_set_of_temporary_partial_aliases() {
		ResourceLoader resourceLoader = new DefaultResourceLoader();
		String prefix = "/templates/";
		String suffix = ".template.html";

		MustacheTemplateLoader templateLoader = new DefaultTemplateLoader(resourceLoader, prefix, suffix);
		MustacheResolver mustacheResolver = new SpringMustacheResolver(templateLoader);
		SpringMustacheFactory springMustacheFactory = new SpringMustacheFactory(mustacheResolver, templateLoader);

		String name = "/templates/composite-aliases.template.html";

		Mustache withFoo1 = compile(springMustacheFactory, templateLoader, name, "foo");
		Mustache withZero = compile(springMustacheFactory, templateLoader, name, "zero");
		Mustache withFoo2 = compile(springMustacheFactory, templateLoader, name, "foo");

		assertThat(withFoo1).isNotSameAs(withZero);
		assertThat(withFoo2).isSameAs(withFoo1);
		assertThat(execute(withFoo1)).contains("Hello world").doesNotContain("Zero");
		assertThat(execute(withZero)).contains("Zero should be falsy.").doesNotContain("Hello");
	}

	@Test
	void it_should_cache_template_by_name_without_temporary_partial_aliases() {
		ResourceLoader resourceLoader = new DefaultResourceLoader();
		MustacheTemplateLoader templateLoader = new DefaultTemplateLoader(resourceLoader, "/templates/", ".template.html");
		MustacheResolver mustacheResolver = new SpringMustacheResolver(templateLoader);
		SpringMustacheFactory springMustacheFactory = new SpringMustacheFactory(mustacheResolver, templateLoader);

		String name = "/templates/foo.template.html";

		Mustache m1 = springMustacheFactory.compile(name);
		Mustache m2 = springMustacheFactory.compile(name);

		assertThat(m1).isSameAs(m2);
	}

	private static Mustache compile(SpringMustacheFactory factory, MustacheTemplateLoader templateLoader, String name, String fooAlias) {
		templateLoader.addTemporaryPartialAliases(Collections.singletonMap("foo", fooAlias));
		try {
			return factory.compile(name);
		}
		finally {
			templateLoader.removeTemporaryPartialAliases();
		}
	}

	private static String execute(Mustache mustache) {
		StringWriter writer = new StringWriter();
		mustache.execute(writer, Collections.singletonMap("name", "world"));
		return writer.toString();
	}

	@Test
	void it_should_implement_to_string() {
		ResourceLoader resourceLoader = new DefaultResourceLoader();
		MustacheTemplateLoader templateLoader = new DefaultTemplateLoader(resourceLoader);
		MustacheResolver mustacheResolver = new SpringMustacheResolver(templateLoader);
		SpringMustacheFactory springMustacheFactory = new SpringMustacheFactory(mustacheResolver, templateLoader);

		// @formatter:off
		String expectedToString =
				"com.github.mjeanroy.springmvc.view.mustache.mustachejava.SpringMustacheFactory@%s{" +
						"templateLoader=%s" +
				"}";
		// @formatter:on

		assertThat(springMustacheFactory).hasToString(String.format(
				expectedToString, hexIdentity(springMustacheFactory), templateLoader
		));
	}
}
