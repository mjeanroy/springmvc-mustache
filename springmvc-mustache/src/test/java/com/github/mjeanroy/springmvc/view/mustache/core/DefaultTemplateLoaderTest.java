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

import com.github.mjeanroy.springmvc.view.mustache.exceptions.MustacheTemplateNotFoundException;
import nl.jqno.equalsverifier.EqualsVerifier;
import nl.jqno.equalsverifier.Warning;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.core.io.DefaultResourceLoader;
import org.springframework.core.io.ResourceLoader;

import java.io.Reader;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

import static com.github.mjeanroy.springmvc.view.mustache.tests.utils.IOTestUtils.read;
import static com.github.mjeanroy.springmvc.view.mustache.tests.utils.ReflectionTestUtils.readField;
import static java.util.Collections.singletonMap;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.entry;

class DefaultTemplateLoaderTest {

	@Test
	@SuppressWarnings("unchecked")
	void it_should_build_template_loader_using_custom_resource_loader() {
		ResourceLoader resourceLoader = new DefaultResourceLoader();
		DefaultTemplateLoader loader = new DefaultTemplateLoader(resourceLoader);

		assertThat(readField(loader, "resourceLoader", ResourceLoader.class)).isSameAs(resourceLoader);
		assertThat(loader.getPrefix()).isNull();
		assertThat(loader.getSuffix()).isNull();
		assertThat(loader.getCharset()).isEqualTo(StandardCharsets.UTF_8);
		assertThat((Map<String, String>) readField(loader, "partialAliases")).isNotNull().isEmpty();
	}

	@Test
	@SuppressWarnings("unchecked")
	void it_should_build_template_loader_using_custom_resource_loader_with_prefix_and_suffix() {
		String prefix = "/templates/";
		String suffix = ".template.html";
		ResourceLoader resourceLoader = new DefaultResourceLoader();
		DefaultTemplateLoader loader = new DefaultTemplateLoader(resourceLoader, prefix, suffix);

		assertThat(readField(loader, "resourceLoader", ResourceLoader.class)).isSameAs(resourceLoader);
		assertThat(loader.getPrefix()).isEqualTo(prefix);
		assertThat(loader.getSuffix()).isEqualTo(suffix);
		assertThat(loader.getCharset()).isEqualTo(StandardCharsets.UTF_8);
		assertThat((Map<String, String>) readField(loader, "partialAliases")).isNotNull().isEmpty();
	}

	@Test
	void it_should_add_partial_aliases() {
		String k1 = "foo";
		String v1 = "bar";
		String k2 = "bar";
		String v2 = "foo";

		Map<String, String> aliases = new HashMap<>();
		aliases.put(k1, v1);
		aliases.put(k2, v2);

		DefaultTemplateLoader loader = defaultTemplateLoader();
		loader.addPartialAliases(aliases);

		Map<String, String> partialsAliases = readField(loader, "partialAliases");
		assertThat(partialsAliases).isNotNull().isNotEmpty().hasSize(aliases.size()).containsOnly(
				entry(k1, v1),
				entry(k2, v2)
		);
	}

	@Test
	void it_should_add_temporary_partial_aliases() {
		String k1 = "foo";
		String v1 = "bar";
		String k2 = "bar";
		String v2 = "foo";

		Map<String, String> aliases = new HashMap<>();
		aliases.put(k1, v1);
		aliases.put(k2, v2);

		DefaultTemplateLoader loader = defaultTemplateLoader();
		loader.addTemporaryPartialAliases(aliases);

		ThreadLocal<Map<String, String>> tl = readField(loader, "temporaryPartialAliases");
		Map<String, String> partialsAliases = tl.get();
		assertThat(partialsAliases).isNotNull().isNotEmpty().hasSize(aliases.size()).containsOnly(
				entry(k1, v1),
				entry(k2, v2)
		);
	}

	@Test
	void it_should_remove_temporary_partial_aliases() {
		String k1 = "foo";
		String v1 = "bar";
		String k2 = "bar";
		String v2 = "foo";

		Map<String, String> aliases = new HashMap<>();
		aliases.put(k1, v1);
		aliases.put(k2, v2);

		DefaultTemplateLoader loader = defaultTemplateLoader();
		loader.addTemporaryPartialAliases(aliases);

		ThreadLocal<Map<String, String>> tl = readField(loader, "temporaryPartialAliases");
		Map<String, String> partialsAliases = tl.get();
		assertThat(partialsAliases).isNotNull().isNotEmpty().hasSize(aliases.size()).containsOnly(
				entry(k1, v1),
				entry(k2, v2)
		);

		loader.removeTemporaryPartialAliases();

		tl = readField(loader, "temporaryPartialAliases");
		partialsAliases = tl.get();
		assertThat(partialsAliases).isNotNull().isEmpty();
	}

	@Test
	void it_should_get_temporary_partial_aliases() {
		Map<String, String> aliases = new HashMap<>();
		aliases.put("foo", "bar");

		DefaultTemplateLoader loader = defaultTemplateLoader();
		assertThat(loader.getTemporaryPartialAliases()).isEmpty();

		loader.addTemporaryPartialAliases(aliases);
		Map<String, String> result = loader.getTemporaryPartialAliases();
		assertThat(result).containsOnly(entry("foo", "bar"));

		// The result is a snapshot: later changes are not visible.
		loader.addTemporaryPartialAliases(singletonMap("bar", "foo"));
		assertThat(result).containsOnly(entry("foo", "bar"));
		assertThatThrownBy(() -> result.put("baz", "baz")).isInstanceOf(UnsupportedOperationException.class);

		loader.removeTemporaryPartialAliases();
		assertThat(loader.getTemporaryPartialAliases()).isEmpty();
	}

	@Test
	void it_should_throw_exception_when_resource_does_not_exist() {
		String name = "/templates/does_not_exist.template.html";
		DefaultTemplateLoader loader = defaultTemplateLoader();

		assertThatThrownBy(() -> loader.getTemplate(name))
				.isInstanceOf(MustacheTemplateNotFoundException.class)
				.hasMessage("Mustache template /templates/does_not_exist.template.html does not exist");
	}

	@Test
	void it_should_return_reader_when_resource_exist() {
		String name = "/templates/foo.template.html";
		ResourceLoader resourceLoader = new DefaultResourceLoader();
		DefaultTemplateLoader mustacheTemplateLoader = new DefaultTemplateLoader(resourceLoader);

		Reader reader = mustacheTemplateLoader.getTemplate(name);

		assertThat(reader).isNotNull();
		assertThat(read(reader)).isEqualTo("<div>Hello {{name}}</div>");
	}

	@Test
	void it_should_return_reader_when_resource_exist_using_prefix_suffix() {
		String prefix = "/templates/";
		String suffix = ".template.html";
		String name = "foo";
		ResourceLoader resourceLoader = new DefaultResourceLoader();
		DefaultTemplateLoader mustacheTemplateLoader = new DefaultTemplateLoader(resourceLoader, prefix, suffix);

		Reader reader = mustacheTemplateLoader.getTemplate(name);

		assertThat(reader).isNotNull();
		assertThat(read(reader)).isEqualTo("<div>Hello {{name}}</div>");
	}

	@Test
	void it_should_read_template_using_prefix_and_suffix() {
		String name = "foo";
		String prefix = "/";
		String suffix = ".template.html";
		ResourceLoader resourceLoader = new DefaultResourceLoader();
		DefaultTemplateLoader mustacheTemplateLoader = new DefaultTemplateLoader(resourceLoader, prefix, suffix);

		assertThatThrownBy(() -> mustacheTemplateLoader.getTemplate(name))
				.isInstanceOf(MustacheTemplateNotFoundException.class)
				.hasMessage("Mustache template /foo.template.html does not exist");
	}

	@Test
	void it_should_get_and_set_prefix() {
		String prefix = "/templates/";
		String suffix = ".template.html";
		ResourceLoader resourceLoader = new DefaultResourceLoader();
		DefaultTemplateLoader mustacheTemplateLoader = new DefaultTemplateLoader(resourceLoader, prefix, suffix);
		assertThat(mustacheTemplateLoader.getPrefix()).isEqualTo(prefix);

		String newPrefix = "foobar";
		mustacheTemplateLoader.setPrefix(newPrefix);
		assertThat(mustacheTemplateLoader.getPrefix()).isEqualTo(newPrefix);
	}

	@Test
	void it_should_get_and_set_suffix() {
		String prefix = "/templates/";
		String suffix = ".template.html";
		ResourceLoader resourceLoader = new DefaultResourceLoader();
		DefaultTemplateLoader mustacheTemplateLoader = new DefaultTemplateLoader(resourceLoader, prefix, suffix);
		assertThat(mustacheTemplateLoader.getSuffix()).isEqualTo(suffix);

		String newSuffix = "foobar";
		mustacheTemplateLoader.setSuffix(newSuffix);
		assertThat(mustacheTemplateLoader.getSuffix()).isEqualTo(newSuffix);
	}

	@Test
	void it_should_get_and_set_charset() {
		ResourceLoader resourceLoader = new DefaultResourceLoader();
		DefaultTemplateLoader mustacheTemplateLoader = new DefaultTemplateLoader(resourceLoader);
		assertThat(mustacheTemplateLoader.getCharset()).isEqualTo(StandardCharsets.UTF_8);

		Charset charset = StandardCharsets.UTF_16;
		mustacheTemplateLoader.setCharset(charset);
		assertThat(mustacheTemplateLoader.getCharset()).isEqualTo(charset);
	}

	@Test
	void it_should_resolve_template_location_without_prefix_suffix() {
		String templateName = "foo";
		ResourceLoader resourceLoader = new DefaultResourceLoader();
		DefaultTemplateLoader mustacheTemplateLoader = new DefaultTemplateLoader(resourceLoader);
		String location = mustacheTemplateLoader.resolve(templateName);
		assertThat(location).isEqualTo(templateName);
	}

	@Test
	void it_should_resolve_template_location_with_prefix_suffix() {
		String prefix = "/templates/";
		String suffix = ".template.html";
		String templateName = "foo";
		ResourceLoader resourceLoader = new DefaultResourceLoader();
		DefaultTemplateLoader mustacheTemplateLoader = new DefaultTemplateLoader(resourceLoader, prefix, suffix);

		String location = mustacheTemplateLoader.resolve(templateName);

		assertThat(location).isEqualTo(prefix + templateName + suffix);
	}

	@Test
	void it_should_resolve_template_location_with_prefix_suffix_and_aliases() {
		String prefix = "/templates/";
		String suffix = ".template.html";
		String templateName = "foo";
		String realName = "bar";
		ResourceLoader resourceLoader = new DefaultResourceLoader();
		DefaultTemplateLoader mustacheTemplateLoader = new DefaultTemplateLoader(resourceLoader, prefix, suffix);
		mustacheTemplateLoader.addPartialAliases(singletonMap(templateName, realName));

		String location = mustacheTemplateLoader.resolve(templateName);

		assertThat(location).isEqualTo(prefix + realName + suffix);
	}

	@ParameterizedTest
	@ValueSource(strings = {
			"../foo",
			"a/../../foo",
			"..\\foo",
			"/templates/../foo",
			"/templates/../templates-old/foo",
			"%2e%2e/foo",
			"%2E%2E/foo",
			"a%2f..%2f..%2ffoo",
			"a%5c..%5c..%5cfoo",
			"http://example.com/foo",
			"file:/etc/foo",
			"classpath:foo",
	})
	void it_should_reject_template_location_outside_prefix(String templateName) {
		DefaultTemplateLoader loader = new DefaultTemplateLoader(new DefaultResourceLoader(), "/templates/", ".template.html");

		assertThatThrownBy(() -> loader.resolve(templateName))
				.isInstanceOf(MustacheTemplateNotFoundException.class)
				.hasMessageStartingWith("Mustache template ")
				.hasMessageEndingWith(" does not exist");
	}

	@ParameterizedTest
	@ValueSource(strings = {
			"../foo",
			"/../foo",
			"a/../../foo",
			"http://example.com/foo",
	})
	void it_should_reject_template_location_outside_prefix_without_prefix(String templateName) {
		DefaultTemplateLoader loader = new DefaultTemplateLoader(new DefaultResourceLoader());
		assertThatThrownBy(() -> loader.resolve(templateName)).isInstanceOf(
				MustacheTemplateNotFoundException.class
		);
	}

	@Test
	void it_should_accept_template_location_under_prefix() {
		DefaultTemplateLoader loader = new DefaultTemplateLoader(new DefaultResourceLoader(), "/templates/", ".template.html");

		assertThat(loader.resolve("foo")).isEqualTo("/templates/foo.template.html");
		assertThat(loader.resolve("pages/foo")).isEqualTo("/templates/pages/foo.template.html");
		assertThat(loader.resolve("pages/../foo")).isEqualTo("/templates/pages/../foo.template.html");
		assertThat(loader.resolve("./foo")).isEqualTo("/templates/./foo.template.html");
		assertThat(loader.resolve("/templates/foo.template.html")).isEqualTo("/templates/foo.template.html");
		assertThat(loader.resolve("foo..bar")).isEqualTo("/templates/foo..bar.template.html");
		assertThat(loader.resolve("pages/a:b")).isEqualTo("/templates/pages/a:b.template.html");
	}

	@Test
	void it_should_accept_template_location_with_scheme_in_prefix() {
		DefaultTemplateLoader loader = new DefaultTemplateLoader(new DefaultResourceLoader(), "classpath:/templates/", ".template.html");

		assertThat(loader.resolve("foo")).isEqualTo("classpath:/templates/foo.template.html");
		assertThatThrownBy(() -> loader.resolve("../foo")).isInstanceOf(MustacheTemplateNotFoundException.class);
	}

	@Test
	void it_should_reject_partial_alias_outside_prefix() {
		DefaultTemplateLoader loader = new DefaultTemplateLoader(new DefaultResourceLoader(), "/templates/", ".template.html");
		loader.addPartialAliases(singletonMap("foo", "../../WEB-INF/web"));
		loader.addTemporaryPartialAliases(singletonMap("bar", "../bar"));

		try {
			assertThatThrownBy(() -> loader.resolve("foo")).isInstanceOf(MustacheTemplateNotFoundException.class);
			assertThatThrownBy(() -> loader.resolve("bar")).isInstanceOf(MustacheTemplateNotFoundException.class);
		}
		finally {
			loader.removeTemporaryPartialAliases();
		}
	}

	@Test
	void it_should_not_read_template_outside_prefix() {
		DefaultTemplateLoader loader = new DefaultTemplateLoader(new DefaultResourceLoader(), "/templates/", ".template.html");

		assertThatThrownBy(() -> loader.getTemplate("../outside-templates"))
				.isInstanceOf(MustacheTemplateNotFoundException.class)
				.hasMessage("Mustache template /templates/../outside-templates.template.html does not exist");
	}

	@Test
	void it_should_implement_equals_hash_code() {
		EqualsVerifier.forClass(DefaultTemplateLoader.class)
				.suppress(Warning.NONFINAL_FIELDS)
				.withIgnoredFields("temporaryPartialAliases")
				.withPrefabValues(Charset.class, StandardCharsets.UTF_8, StandardCharsets.UTF_16)
				.verify();
	}

	private static DefaultTemplateLoader defaultTemplateLoader() {
		ResourceLoader resourceLoader = new DefaultResourceLoader();
		return defaultTemplateLoader(resourceLoader);
	}

	private static DefaultTemplateLoader defaultTemplateLoader(ResourceLoader resourceLoader) {
		String prefix = "/templates/";
		String suffix = ".template.html";
		return new DefaultTemplateLoader(resourceLoader, prefix, suffix);
	}
}
