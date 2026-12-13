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

import org.springframework.util.StringUtils;

import java.util.Locale;
import java.util.regex.Pattern;

/// Common static utilities for file paths.
public final class Files {

	/// A URL scheme at the start of a path, such as `http:` or `file:`.
	private static final Pattern SCHEME = Pattern.compile("^[a-zA-Z][a-zA-Z0-9+.-]*:");

	/// Encoded characters that some resource loaders decode after a location is checked:
	/// a dot, a slash and a backslash.
	private static final String[] ENCODED_SEPARATORS = {"%2e", "%2f", "%5c"};

	private Files() {
	}

	/// Check if a location stays under a root. The location must start with the root, and
	/// the rest of the location (the part after the root):
	/// - must not leave the root with `..` segments, once `.` and `..` segments are
	///   collapsed (a `..` segment that stays under the root, such as `a/../b`, is
	///   accepted);
	/// - must not start with a URL scheme, such as `http:` or `file:`;
	/// - must not contain an encoded dot, slash or backslash (`%2e`, `%2f` or `%5c`),
	///   which some resource loaders decode after this check.
	///
	/// The root itself is not checked: it can use a scheme, such as `classpath:/templates/`.
	/// A `null` or empty root means "no root": the location must then not climb above its
	/// start.
	///
	/// Since the check compares strings, a root should end with `/`: with the root
	/// `/templates`, the location `/templates/../templates-old/x` is accepted.
	///
	/// ```
	/// isUnderRoot("/templates/foo", "/templates/");          // true
	/// isUnderRoot("/templates/a/../foo", "/templates/");     // true
	/// isUnderRoot("/templates/../foo", "/templates/");       // false
	/// isUnderRoot("/templates/%2e%2e/foo", "/templates/");   // false
	/// isUnderRoot("http://example.com/foo", "");             // false
	/// ```
	///
	/// @param location The location to check, must not be `null`.
	/// @param root The root, may be `null` or empty (no root).
	/// @return `true` if the location stays under the root, `false` otherwise.
	public static boolean isUnderRoot(String location, String root) {
		final String rootLocation = root == null ? "" : root;
		if (!location.startsWith(rootLocation)) {
			return false;
		}

		final String relative = location.substring(rootLocation.length());
		if (SCHEME.matcher(relative).find()) {
			return false;
		}

		final String lowerCaseRelative = relative.toLowerCase(Locale.ROOT);
		for (String encoded : ENCODED_SEPARATORS) {
			if (lowerCaseRelative.contains(encoded)) {
				return false;
			}
		}

		// Collapse the "." and ".." segments, then check that the location is still under
		// the root, and that no ".." segment is left (which would leave the root).
		final String cleanRoot = StringUtils.cleanPath(rootLocation);
		final String cleanLocation = StringUtils.cleanPath(location);
		return cleanLocation.startsWith(cleanRoot) && !hasParentSegment(cleanLocation.substring(cleanRoot.length()));
	}

	/// Check if a path contains a `..` (parent directory) segment, separated by `/` or `\`.
	/// A file name that contains two dots, such as `foo..bar`, is not a parent segment.
	///
	/// @param path The path.
	/// @return `true` if the path contains a `..` segment, `false` otherwise.
	private static boolean hasParentSegment(String path) {
		for (String segment : path.split("[/\\\\]")) {
			if (segment.equals("..")) {
				return true;
			}
		}

		return false;
	}
}
