# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project

A library that adds Mustache view rendering to Spring MVC. It can use any of three template engines: **JMustache**, **Handlebars.java** or **Mustache.java**. It is published to Maven Central as `com.github.mjeanroy:springmvc-mustache`. The user docs are at https://mjeanroy.github.io/springmvc-mustache/.

## Commands

Always use the Maven wrapper (`./mvnw`).

```sh
./mvnw install -DskipTests          # build all modules
./mvnw verify                       # build + run all tests (+ animal-sniffer API check)
./mvnw javadoc:javadoc              # CI fails on invalid javadoc (needed for releases)

./mvnw -pl springmvc-mustache test                                   # tests of one module
./mvnw -pl springmvc-mustache test -Dtest=MustacheViewResolverTest   # single test class
./mvnw -pl springmvc-mustache test -Dtest='MustacheViewResolverTest#it_should_*'  # single method
```

The engine modules and the samples depend on the core module through `${project.version}`. Run `./mvnw install -DskipTests` first, or add `-am` to the `-pl` command.

CI (`.github/workflows/build.yml`) compiles on JDK 25, then runs `verify` on JDK 8, 11, 17, 19, 21, 25 and 27 (Windows, Linux and macOS).

## Java / compatibility constraints

- The code targets **Java 8** (`<release>8</release>`). The `animal-sniffer-maven-plugin` runs in the `test` phase and fails the build if a JDK API newer than Java 8 is used. Don't use `var`, `List.of`, records, and so on.
- Spring Framework 5.3.x. Spring Boot is an `optional` dependency, used only for auto-configuration.
- Javadoc uses the Markdown doc-comment style (`/// ...` with `[Type]` links), not `/** */`.
- **Dependency upgrades are capped by the Java 8 floor.** `.github/dependabot.yml` lists each cap and why: Spring 6, Spring Boot 3, JUnit 6 and Handlebars ≥ 4.4 need Java 17, while Mockito 5, Logback ≥ 1.4, JMustache ≥ 1.16 and EqualsVerifier 4 need Java 11. Don't bump past these caps. When a new dependency or version is added, check which Java version it needs and add an `ignore` rule if needed.
- **The library POMs don't inherit from the root POM.** `springmvc-mustache` and the three engine modules each declare their own `<properties>`, with dependency and plugin versions repeated in each file. A version bump must be made in every POM that declares that version (`grep -r '<foo.version>' --include=pom.xml .`). Only the samples use `<parent>`.
- Every source file starts with the MIT license header (see any existing file). Tests use JUnit 5, AssertJ and Mockito, and test methods are named `it_should_...`.
- Formatting uses tabs (see `.editorconfig` and `idea-formatting.xml`).
- Commit messages follow Conventional Commits (`chore(deps): ...`, `chore(ci): ...`, `fix: ...`).
- Releases use `maven-release-plugin`, run from the root POM. It activates the `-Prelease` profile (GPG signing, sources and javadoc jars) and tags as `springmvc-mustache-<version>`. To regenerate the Maven wrapper, run `generate-mvn-wrapper.sh`.

## Module layout

- `springmvc-mustache/`: the library itself; it holds all the production code. The three template engines are **`optional`** dependencies here, so the code that uses each engine compiles against them but must not load them unless they are on the classpath.
- `springmvc-mustache-jmustache/`, `-handlebars/`, `-mustachejava/`: these contain only a test (`MustacheProviderTest`) that runs with **only one** engine on the classpath, to check that classpath detection and isolation work. They have no production code.
- `springmvc-mustache-samples/`: sample apps (Java config, XML config, JSP taglib, SPI, Spring Boot), one per engine.

## Architecture (core module, package `com.github.mjeanroy.springmvc.view.mustache`)

**Engine abstraction.** `MustacheCompiler`, `MustacheTemplate` and `MustacheTemplateLoader` are the engine-neutral interfaces. `core/AbstractMustacheCompiler` and `core/AbstractMustacheTemplate` hold the shared logic, such as partials and the template loader. Each engine has its own package (`jmustache/`, `handlebars/`, `mustachejava/`) with the concrete compiler, template and loader adapters.

**Rendering.** `MustacheViewResolver` (an `AbstractTemplateViewResolver`) creates `MustacheView` instances. `MustacheView` handles layouts (a default layout, a layout key, layout mappings) and partial aliases, and asks the `MustacheCompiler` to render. `core/ModelAndMustacheView` is a helper for controllers. `taglibs/` lets JSPs render Mustache templates (`META-INF/springmvc-mustache.tld`).

**Configuration and engine selection** (`configuration/`):
- `@EnableMustache(provider = ...)` imports `MustacheTemplateLoaderConfiguration`, `MustacheEngineConfiguration` (an `ImportSelector`) and `MustacheWebConfiguration`, which registers the view resolver.
- `MustacheProvider` is an enum: `SPI`, `JMUSTACHE`, `HANDLEBARS`, `MUSTACHE_JAVA` and `AUTO`. Each value detects its engine by class name (`isAvailable()`), names its `@Configuration` class **as a String** (`configurationClass()`) so that the engine's classes aren't loaded too early, and can build a compiler directly from an `ApplicationContext` (`instantiate`). If the user defined an engine bean (for example a `Mustache.Compiler` or `Handlebars` bean), that bean is used; otherwise the provider falls back to the engine's factory bean. `AUTO` picks the first available provider **in enum declaration order**, so reordering the enum changes which engine is preferred.
- Each engine has its own sub-package (`configuration/jmustache`, `handlebars`, `mustachejava`). It holds the engine's `@Configuration`, its factory beans and a `*Customizer` hook. Handlebars customizers are collected from the context.
- `configuration/spi/`: other code can supply a compiler through `ServiceLoader<MustacheCompilerProvider>`.
- `configuration/autoconfiguration/SpringMustacheAutoConfiguration` is the Spring Boot auto-configuration, registered in `META-INF/spring.factories`.
- `MustacheSettings` holds the environment property keys and their defaults that the configuration classes read. For example, templates default to the prefix `/templates/` and the suffix `.template.html`, and the layout key defaults to `content`.

**Logging** (`logging/`): a small internal facade. `LoggerFactory` detects SLF4J, Log4j2 or Commons Logging at runtime, and falls back to a no-op logger. Use it instead of depending on a specific logging library.

**Utilities** (`commons/`): `PreConditions`, `ToStringBuilder`, `Classes` (reflection and `isPresent` checks) and `Ios`. The library stays light on dependencies, so use these instead of adding new dependencies.
