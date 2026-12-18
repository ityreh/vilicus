# Modular monolith with Spring Modulith

Vilicus is one deployable for one household, but it is built to grow by
modules. We keep a single Spring Boot application and organize code by module:
each module exposes a small `api` package (interfaces, DTOs, events) and hides
its implementation in `internal`. Modules read each other through the `api`
interface and react through domain events, and the boundaries are verified by
Spring Modulith's tests in CI.

## Considered Options

- Maven multi-module: stronger compile-time enforcement, but pom-per-module
  ceremony for a single-developer household project.
- Microservices: real network boundaries, but distributed operations on one
  Raspberry Pi for no scaling need.
- Plain packages + ArchUnit: works, but we'd write and maintain the
  verification ourselves.
