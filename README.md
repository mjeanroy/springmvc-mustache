# SpringMVC-Mustache
---------------------

[![Build Status](https://github.com/mjeanroy/springmvc-mustache/actions/workflows/build.yml/badge.svg)](https://github.com/mjeanroy/springmvc-mustache/actions/workflows/build.yml)
[![Maven Central](https://img.shields.io/maven-central/v/com.github.mjeanroy/springmvc-mustache)](https://central.sonatype.com/artifact/com.github.mjeanroy/springmvc-mustache)

Simple library that allows you to use Mustache templates in your Spring MVC application.

Note: this library uses JMustache, Handlebars.java or Mustache.java under the hood.

[Documentation](https://mjeanroy.github.io/springmvc-mustache/) - [Javadoc](https://javadoc.io/doc/com.github.mjeanroy/springmvc-mustache/) - [Changelog](https://mjeanroy.github.io/springmvc-mustache/changelogs)

## Requirements

- Java 8 or later.
- Spring Framework 5 (with the `javax.servlet` API). Spring Framework 6 and Spring Boot 3 are not supported.
- Spring Boot 2 is optional: the library provides an auto-configuration for it.

## Installation

Add the module of the template engine you want to use. It brings both the library and the engine:

```xml
<!-- JMustache -->
<dependency>
  <groupId>com.github.mjeanroy</groupId>
  <artifactId>springmvc-mustache-jmustache</artifactId>
  <version>2.0.0</version>
</dependency>

<!-- Or Handlebars.java -->
<dependency>
  <groupId>com.github.mjeanroy</groupId>
  <artifactId>springmvc-mustache-handlebars</artifactId>
  <version>2.0.0</version>
</dependency>

<!-- Or Mustache.java -->
<dependency>
  <groupId>com.github.mjeanroy</groupId>
  <artifactId>springmvc-mustache-mustachejava</artifactId>
  <version>2.0.0</version>
</dependency>
```

You can also depend on `springmvc-mustache` directly and add the engine yourself.

The library depends on Spring MVC. Without Spring Boot, declare your own `spring-webmvc` dependency (or import the
Spring BOM) to choose your Spring version: otherwise, you get the version the library was built with.

## Quick start with Spring MVC

Add `@EnableMustache` to your Spring MVC configuration:

```java
@Configuration
@EnableWebMvc
@EnableMustache
@ComponentScan("com.example")
public class WebConfig {
}
```

By default, a view named `hello` is rendered with the `/templates/hello.template.html` template. Templates are
looked up in the web application, then in the classpath (for example, `src/main/resources/templates/hello.template.html`):

```html
<div>
  Hello, my name is {{name}}
</div>
```

```java
@Controller
public class HelloController {

  @GetMapping("/")
  public ModelAndView hello() {
    ModelAndView modelAndView = new ModelAndView("hello");
    modelAndView.addObject("name", "John Doe");
    return modelAndView;
  }
}
```

The engine is detected from the classpath. To choose it explicitly, use for example
`@EnableMustache(provider = MustacheProvider.HANDLEBARS)`.

## Quick start with Spring Boot

Add the dependency: the auto-configuration registers the template loader, the compiler and the view resolver.
Exclude the Spring Boot Mustache auto-configuration. Otherwise, with JMustache, both auto-configurations define a
`mustacheViewResolver` bean, and the application fails to start:

```java
@SpringBootApplication(exclude = MustacheAutoConfiguration.class)
public class Application {

  public static void main(String[] args) {
    SpringApplication.run(Application.class, args);
  }
}
```

Settings (see [Configuration](#configuration)) can be set in `application.properties` or `application.yml`, and
templates go in `src/main/resources/templates`.

## Layouts and partials

A layout is a template that includes the view with the `content` partial. For example,
`/templates/layout.template.html`:

```html
<html>
  <body>
    {{> content}}
  </body>
</html>
```

To render every view in this layout, set the `mustache.defaultLayout` property:

```properties
mustache.defaultLayout = layout
```

Partials are loaded like views: `{{> header}}` includes `/templates/header.template.html`. Use
`ModelAndMustacheView` to map a partial to another template, for one request only:

```java
@GetMapping("/jane")
public ModelAndMustacheView jane() {
  ModelAndMustacheView modelAndView = new ModelAndMustacheView("jane");
  modelAndView.addObject("name", "Jane Doe");
  modelAndView.addPartial("greeting", "hello"); // {{> greeting}} renders /templates/hello.template.html
  return modelAndView;
}
```

## Configuration

Settings are read from the Spring environment (with Spring Boot, `application.properties` or `application.yml`).
They can also be set in a `mustache.properties` file at the root of the classpath.

| Property                  | Default          | Description                                                               |
|---------------------------|------------------|---------------------------------------------------------------------------|
| `mustache.prefix`         | `/templates/`    | Prefix added to view and partial names.                                  |
| `mustache.suffix`         | `.template.html` | Suffix added to view and partial names.                                  |
| `mustache.cache`          | `true`           | Cache the views.                                                          |
| `mustache.order`          | `1`              | Order of the view resolver.                                               |
| `mustache.viewNames`      | `*`              | View names (or patterns) handled by the view resolver, comma-separated.  |
| `mustache.defaultLayout`  | none             | Layout used to render every view.                                         |
| `mustache.layoutKey`      | `content`        | Name of the partial that includes the view in a layout.                   |
| `mustache.layoutMappings` | none             | Layout of specific views, for example `home:layouts/main;admin:layouts/admin`. |
| `mustache.viewResolver`   | `true`           | Set to `false` to disable the view resolver.                              |

Each engine also has its own settings (`mustache.jmustache.*`, `mustache.handlebars.*`, `mustache.mustachejava.*`)
and a customizer interface (`JMustacheCustomizer`, `HandlebarsCustomizer`, `MustacheJavaCustomizer`): see the
[documentation](https://mjeanroy.github.io/springmvc-mustache/).

## Samples

If you clone the repository, you will find samples using:

- JMustache (Java config & XML config).
- Mustache.java (Java config & XML config).
- Handlebars.java (Java config & XML config).
- Spring Boot with JMustache.
- JSP tags (rendering Mustache templates from a JSP page), with JMustache.
- A custom compiler, registered with the Java Service Provider Interface (SPI).

These samples are deliberately simple: each one renders a few small templates. Do not hesitate to submit your own sample.

## License

MIT License (MIT)

## Contributing

If you find a bug or think something is missing, feel free to contribute: submit an issue or a pull request.
