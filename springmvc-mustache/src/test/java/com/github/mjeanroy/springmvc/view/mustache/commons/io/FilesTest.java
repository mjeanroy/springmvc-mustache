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
package com.github.mjeanroy.springmvc.view.mustache.commons.io;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class FilesTest {

	@Test
	void it_should_accept_location_under_root() {
		assertThat(Files.isUnderRoot("/templates/foo", "/templates/")).isTrue();
		assertThat(Files.isUnderRoot("/templates/a/b/foo", "/templates/")).isTrue();
		assertThat(Files.isUnderRoot("/templates/a/../foo", "/templates/")).isTrue();
		assertThat(Files.isUnderRoot("/templates/./foo", "/templates/")).isTrue();
		assertThat(Files.isUnderRoot("/templates/foo..bar", "/templates/")).isTrue();
		assertThat(Files.isUnderRoot("/templates/..foo/bar..", "/templates/")).isTrue();
		assertThat(Files.isUnderRoot("/templates/foo/.../bar", "/templates/")).isTrue();
		assertThat(Files.isUnderRoot("/templates/a/b:c", "/templates/")).isTrue();
		assertThat(Files.isUnderRoot("/templates/50%25", "/templates/")).isTrue();
		assertThat(Files.isUnderRoot("classpath:/templates/foo", "classpath:/templates/")).isTrue();
		assertThat(Files.isUnderRoot("foo", "")).isTrue();
		assertThat(Files.isUnderRoot("/foo", "")).isTrue();
		assertThat(Files.isUnderRoot("foo", null)).isTrue();
		assertThat(Files.isUnderRoot("/foo", null)).isTrue();
	}

	@Test
	void it_should_reject_location_outside_root() {
		assertThat(Files.isUnderRoot("/other/foo", "/templates/")).isFalse();
		assertThat(Files.isUnderRoot("/templates/../foo", "/templates/")).isFalse();
		assertThat(Files.isUnderRoot("/templates/a/../../foo", "/templates/")).isFalse();
		assertThat(Files.isUnderRoot("/templates/..\\foo", "/templates/")).isFalse();
		assertThat(Files.isUnderRoot("/templates/a\\..\\..\\foo", "/templates/")).isFalse();
		assertThat(Files.isUnderRoot("/templates/a/../..", "/templates/")).isFalse();
		assertThat(Files.isUnderRoot("/templates/../templates-old/foo", "/templates/")).isFalse();
		assertThat(Files.isUnderRoot("classpath:/templates/../foo", "classpath:/templates/")).isFalse();
		assertThat(Files.isUnderRoot("classpath:../foo", "classpath:")).isFalse();
		assertThat(Files.isUnderRoot("../foo", "")).isFalse();
		assertThat(Files.isUnderRoot("/../foo", "")).isFalse();
		assertThat(Files.isUnderRoot("..\\foo", "")).isFalse();
		assertThat(Files.isUnderRoot("..", "")).isFalse();
		assertThat(Files.isUnderRoot("../foo", null)).isFalse();
		assertThat(Files.isUnderRoot("/../foo", null)).isFalse();
	}

	@Test
	void it_should_reject_location_with_scheme() {
		assertThat(Files.isUnderRoot("http://example.com/foo", "")).isFalse();
		assertThat(Files.isUnderRoot("file:/etc/foo", "")).isFalse();
		assertThat(Files.isUnderRoot("http://example.com/foo", null)).isFalse();
		assertThat(Files.isUnderRoot("/templates/classpath:foo", "/templates/")).isFalse();
	}

	@Test
	void it_should_reject_location_with_encoded_separator() {
		assertThat(Files.isUnderRoot("/templates/%2e%2e/foo", "/templates/")).isFalse();
		assertThat(Files.isUnderRoot("/templates/%2E%2E/foo", "/templates/")).isFalse();
		assertThat(Files.isUnderRoot("/templates/a%2f..%2ffoo", "/templates/")).isFalse();
		assertThat(Files.isUnderRoot("/templates/a%5Cfoo", "/templates/")).isFalse();
	}
}
