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

import com.github.jknack.handlebars.Handlebars;
import com.github.mjeanroy.springmvc.view.mustache.MustacheCompiler;
import com.github.mjeanroy.springmvc.view.mustache.MustacheTemplateLoader;
import com.github.mjeanroy.springmvc.view.mustache.configuration.jmustache.JMustacheCustomizer;
import com.github.mjeanroy.springmvc.view.mustache.configuration.mustachejava.MustacheJavaCustomizer;
import com.github.mjeanroy.springmvc.view.mustache.core.DefaultTemplateLoader;
import com.github.mustachejava.MustacheFactory;
import com.samskivert.mustache.Mustache;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.NoSuchBeanDefinitionException;
import org.springframework.context.ApplicationContext;
import org.springframework.core.env.Environment;
import org.springframework.core.io.DefaultResourceLoader;
import org.springframework.core.io.ResourceLoader;
import org.springframework.mock.env.MockEnvironment;

import static com.github.mjeanroy.springmvc.view.mustache.tests.utils.ReflectionTestUtils.readField;
import static java.util.Collections.singletonMap;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class MustacheProviderTest {

	@Test
	void it_should_check_if_jmustache_is_available() {
		assertThat(MustacheProvider.JMUSTACHE.isAvailable()).isTrue();
	}

	@Test
	void it_should_get_jmustache_configuration_class() {
		MustacheProvider provider = MustacheProvider.JMUSTACHE;
		String className = "com.github.mjeanroy.springmvc.view.mustache.configuration.jmustache.JMustacheConfiguration";
		it_should_get_provider_configuration_class(provider, className);
	}

	@Test
	void it_should_instantiate_jmustache_engine_compiler() {
		Mustache.Compiler compiler = Mustache.compiler();
		ApplicationContext applicationContext = mock(ApplicationContext.class);
		when(applicationContext.getBean(Mustache.Compiler.class)).thenReturn(compiler);

		MustacheProvider provider = MustacheProvider.JMUSTACHE;
		String className = "com.github.mjeanroy.springmvc.view.mustache.jmustache.JMustacheCompiler";
		it_should_instantiate_engine_compiler(provider, applicationContext, className);
	}

	@Test
	void it_should_apply_jmustache_customizers_when_creating_jmustache_compiler() throws Exception {
		Mustache.Compiler customized = Mustache.compiler().escapeHTML(false);
		JMustacheCustomizer customizer = mock(JMustacheCustomizer.class);
		when(customizer.customize(any(Mustache.Compiler.class))).thenReturn(customized);

		ApplicationContext applicationContext = applicationContextWithoutEngineBean(Mustache.Compiler.class);
		when(applicationContext.getBeansOfType(JMustacheCustomizer.class)).thenReturn(singletonMap("customizer", customizer));

		MustacheCompiler mustacheCompiler = MustacheProvider.JMUSTACHE.instantiate(applicationContext);

		Mustache.Compiler compiler = readField(mustacheCompiler, "compiler");
		assertThat(compiler).isSameAs(customized);
	}

	@Test
	void it_should_check_if_mustachejava_is_available() {
		assertThat(MustacheProvider.MUSTACHE_JAVA.isAvailable()).isTrue();
	}

	@Test
	void it_should_get_mustachejava_configuration_class() {
		MustacheProvider provider = MustacheProvider.MUSTACHE_JAVA;
		String className = "com.github.mjeanroy.springmvc.view.mustache.configuration.mustachejava.MustacheJavaConfiguration";
		it_should_get_provider_configuration_class(provider, className);
	}

	@Test
	void it_should_instantiate_mustachejava_engine_compiler() {
		ApplicationContext applicationContext = mock(ApplicationContext.class);
		MustacheProvider provider = MustacheProvider.MUSTACHE_JAVA;
		String className = "com.github.mjeanroy.springmvc.view.mustache.mustachejava.MustacheJavaCompiler";
		it_should_instantiate_engine_compiler(provider, applicationContext, className);
	}

	@Test
	void it_should_apply_mustachejava_customizers_when_creating_mustache_factory() throws Exception {
		MustacheJavaCustomizer customizer = mock(MustacheJavaCustomizer.class);

		ApplicationContext applicationContext = applicationContextWithoutEngineBean(MustacheFactory.class);
		when(applicationContext.getBeansOfType(MustacheJavaCustomizer.class)).thenReturn(singletonMap("customizer", customizer));

		MustacheCompiler mustacheCompiler = MustacheProvider.MUSTACHE_JAVA.instantiate(applicationContext);

		MustacheFactory mustacheFactory = readField(mustacheCompiler, "mustacheFactory");
		verify(customizer).customize(mustacheFactory);
	}

	@Test
	void it_should_check_if_handlebars_is_available() {
		assertThat(MustacheProvider.HANDLEBARS.isAvailable()).isTrue();
	}

	@Test
	void it_should_get_handlebars_configuration_class() {
		MustacheProvider provider = MustacheProvider.HANDLEBARS;
		String className = "com.github.mjeanroy.springmvc.view.mustache.configuration.handlebars.HandlebarsConfiguration";
		it_should_get_provider_configuration_class(provider, className);
	}

	@Test
	void it_should_instantiate_handlebars_engine_compiler() {
		Handlebars handlebars = new Handlebars();
		ApplicationContext applicationContext = mock(ApplicationContext.class);
		when(applicationContext.getBean(Handlebars.class)).thenReturn(handlebars);

		MustacheProvider provider = MustacheProvider.HANDLEBARS;
		String className = "com.github.mjeanroy.springmvc.view.mustache.handlebars.HandlebarsCompiler";
		it_should_instantiate_engine_compiler(provider, applicationContext, className);
	}

	@Test
	void it_should_get_auto_configuration_class() {
		MustacheProvider provider = MustacheProvider.AUTO;
		String className = "com.github.mjeanroy.springmvc.view.mustache.configuration.jmustache.JMustacheConfiguration";
		it_should_get_provider_configuration_class(provider, className);
	}

	@Test
	void it_should_instantiate_auto_engine_compiler() {
		Mustache.Compiler compiler = Mustache.compiler();
		ApplicationContext applicationContext = mock(ApplicationContext.class);
		when(applicationContext.getBean(Mustache.Compiler.class)).thenReturn(compiler);

		MustacheProvider provider = MustacheProvider.JMUSTACHE;
		String className = "com.github.mjeanroy.springmvc.view.mustache.jmustache.JMustacheCompiler";
		it_should_instantiate_engine_compiler(provider, applicationContext, className);
	}

	private static void it_should_get_provider_configuration_class(MustacheProvider provider, String className) {
		assertThat(provider.configurationClass()).isEqualTo(className);
	}

	private static void it_should_instantiate_engine_compiler(MustacheProvider provider, ApplicationContext applicationContext, String className) {
		ResourceLoader resourceLoader = new DefaultResourceLoader();
		MustacheTemplateLoader templateLoader = new DefaultTemplateLoader(resourceLoader);
		when(applicationContext.getBean(MustacheTemplateLoader.class)).thenReturn(templateLoader);

		MustacheCompiler mustacheCompiler = instantiate(provider, applicationContext);
		assertThat(mustacheCompiler).isNotNull();
		assertThat(mustacheCompiler.getClass().getName()).isEqualTo(className);
	}

	/// Create an application context that defines a template loader and an environment,
	/// but no bean of the given engine type: the provider has to create the engine itself.
	private static ApplicationContext applicationContextWithoutEngineBean(Class<?> engineType) {
		ApplicationContext applicationContext = mock(ApplicationContext.class);
		when(applicationContext.getBean(MustacheTemplateLoader.class)).thenReturn(new DefaultTemplateLoader(new DefaultResourceLoader()));
		when(applicationContext.getBean(Environment.class)).thenReturn(new MockEnvironment());
		when(applicationContext.getBean(engineType)).thenThrow(new NoSuchBeanDefinitionException(engineType));
		return applicationContext;
	}

	private static MustacheCompiler instantiate(MustacheProvider provider, ApplicationContext applicationContext) {
		try {
			return provider.instantiate(applicationContext);
		}
		catch (Exception ex) {
			throw new AssertionError(ex);
		}
	}
}
