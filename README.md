# LLM Gateway - Architecture Documentation

## Architecture Overview

The LLM Gateway is a **provider abstraction layer** built on Spring Boot that implements the **Strategy Pattern** and **Dependency Injection** to provide a unified interface for multiple Large Language Model (LLM) providers. The architecture is designed with **defensive programming principles** to ensure fail-fast behavior and clear error reporting.

### Design Patterns

- **Strategy Pattern**: The `LlmService` interface defines the contract, with multiple implementations (OpenAI, Local Stub, etc.)
- **Dependency Injection**: Spring's IoC container manages provider selection and lifecycle
- **Factory Pattern**: `LlmProviderConfig` acts as a factory for creating the appropriate provider instance
- **Fail-Fast Principle**: Invalid configurations cause immediate application startup failure

## Architecture Layers

```
┌─────────────────────────────────────────────────────────┐
│                    API Layer                            │
│              (GenerateController)                       │
│         - REST endpoint: POST /generate                │
│         - Request/Response DTOs                         │
└────────────────────┬────────────────────────────────────┘
                     │
┌────────────────────▼────────────────────────────────────┐
│                  Core Layer                              │
│              (LlmService Interface)                      │
│         - Contract definition                           │
│         - Provider-agnostic abstraction                  │
└────────────────────┬────────────────────────────────────┘
                     │
┌────────────────────▼────────────────────────────────────┐
│              Provider Implementation Layer               │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐ │
│  │   OpenAI     │  │    Local    │  │   Gemini      │ │
│  │   Service    │  │    Stub      │  │   Service    │ │
│  └──────────────┘  └──────────────┘  └──────────────┘ │
└────────────────────┬────────────────────────────────────┘
                     │
┌────────────────────▼────────────────────────────────────┐
│              Configuration Layer                        │
│            (LlmProviderConfig)                          │
│         - Runtime provider selection                    │
│         - Defensive validation                          │
│         - Exception handling                            │
└─────────────────────────────────────────────────────────┘
```

## Project Structure

```
llm-gateway/
├── README.md
├── pom.xml
└── src
    └── main
        ├── java
        │   └── com
        │       └── vupico
        │           └── llmgateway
        │               ├── LlmGatewayApplication.java
        │               │
        │               ├── api/                    # Presentation Layer
        │               │   └── GenerateController.java
        │               │
        │               ├── core/                   # Domain Layer
        │               │   └── LlmService.java     # Contract Interface
        │               │
        │               ├── provider/               # Implementation Layer
        │               │   ├── openai/
        │               │   │   └── OpenAiLlmService.java
        │               │   └── local/
        │               │       └── LocalStubLlmService.java
        │               │
        │               ├── config/                 # Configuration Layer
        │               │   └── LlmProviderConfig.java
        │               │
        │               └── exception/              # Exception Layer
        │                   └── LlmProviderNotConfiguredException.java
        │
        └── resources
            ├── application.yml
            └── application-local.yml
```

## Defensive Implementation Strategy

### 1. Fail-Fast Configuration Validation

The gateway implements **fail-fast behavior** during application startup. Invalid provider configurations are detected immediately, preventing runtime errors.

**Implementation Location**: `LlmProviderConfig.llmService()`

**Behavior**:
- Invalid provider names throw `LlmProviderNotConfiguredException` at startup
- Application context fails to initialize if provider is misconfigured
- Clear error messages indicate the problem and available options

**Example Failure Scenario**:
```yaml
llm:
  provider: invalid_provider  # ❌ Application startup fails
```

**Error Output**:
```
LlmProviderNotConfiguredException: Invalid LLM provider configured: 'invalid_provider'. 
Supported providers are: 'openai', 'local'
```

### 2. Missing Implementation Detection

If a provider implementation is not available (e.g., missing dependency, bean not created), Spring's dependency injection will fail during context initialization.

**Failure Modes**:

1. **Missing Provider Bean**: If `OpenAiLlmService` or `LocalStubLlmService` cannot be instantiated, Spring throws `BeanCreationException` at startup.

2. **Missing Dependencies**: If a provider requires external dependencies (e.g., OpenAI API client) that are not on the classpath, the application fails to start with a `NoClassDefFoundError` or `BeanCreationException`.

3. **Configuration Mismatch**: If `llm.provider=openai` is set but OpenAI dependencies are not included in `pom.xml`, the `OpenAiLlmService` bean cannot be created, causing startup failure.

### 3. Exception Hierarchy

```
RuntimeException
    └── LlmProviderNotConfiguredException
            ├── Invalid provider name
            ├── Missing provider implementation
            └── Configuration errors
```

**Exception Characteristics**:
- **Unchecked Exception**: Extends `RuntimeException` to allow fail-fast behavior
- **Self-Documenting**: Exception message includes configured value and valid options
- **Chainable**: Supports cause chaining for root cause analysis

### 4. Provider Availability Validation

The configuration validates provider availability through Spring's dependency injection:

```java
@Bean
@Primary
public LlmService llmService(OpenAiLlmService openAiLlmService, 
                               LocalStubLlmService localStubLlmService) {
    // If either service cannot be injected, this method never executes
    // Spring throws BeanCreationException during context initialization
}
```

**Validation Flow**:
1. Spring attempts to create all `@Service` beans
2. If a provider service fails to instantiate → `BeanCreationException`
3. If provider name is invalid → `LlmProviderNotConfiguredException`
4. Application does not start until all dependencies are resolved

## Adding a New Provider Implementation

This section demonstrates how to extend the gateway with a new provider (e.g., Google Gemini) following the established architecture.

### Step 1: Add Dependencies

Add the Spring AI Gemini starter to `pom.xml`:

```xml
<dependencies>
    <!-- Existing dependencies -->
    
    <!-- Spring AI Gemini -->
    <dependency>
        <groupId>org.springframework.ai</groupId>
        <artifactId>spring-ai-google-gemini-spring-boot-starter</artifactId>
    </dependency>
</dependencies>
```

**Note**: The version is managed by the Spring AI BOM already configured in `dependencyManagement`.

### Step 2: Create Provider Implementation

Create the Gemini service implementation following the established pattern:

**File**: `src/main/java/com/vupico/llmgateway/provider/gemini/GeminiLlmService.java`

```java
package com.vupico.llmgateway.provider.gemini;

import com.vupico.llmgateway.core.LlmService;
import org.springframework.ai.chat.ChatClient;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.stereotype.Service;

@Service
public class GeminiLlmService implements LlmService {

    private final ChatClient chatClient;

    public GeminiLlmService(ChatClient chatClient) {
        this.chatClient = chatClient;
    }

    @Override
    public String generate(String prompt) {
        return chatClient.call(new Prompt(prompt))
                .getResult()
                .getOutput()
                .getContent();
    }
}
```

**Architectural Requirements**:
- Must implement `LlmService` interface
- Must be annotated with `@Service` for Spring component scanning
- Must follow the same method signature: `String generate(String prompt)`
- Should handle provider-specific exceptions appropriately

### Step 3: Update Configuration

Modify `LlmProviderConfig.java` to include the new provider:

```java
@Bean
@Primary
public LlmService llmService(OpenAiLlmService openAiLlmService, 
                             LocalStubLlmService localStubLlmService,
                             GeminiLlmService geminiLlmService) {  // Add parameter
    return switch (provider.toLowerCase()) {
        case "openai" -> openAiLlmService;
        case "local" -> localStubLlmService;
        case "gemini" -> geminiLlmService;  // Add case
        default -> throw new LlmProviderNotConfiguredException(
            "Invalid LLM provider configured: '" + provider + "'. " +
            "Supported providers are: 'openai', 'local', 'gemini'");  // Update message
    };
}
```

**Defensive Implementation Notes**:
- Case-insensitive matching via `.toLowerCase()`
- Default case throws exception with updated provider list
- Spring validates all required beans are available before method execution

### Step 4: Add Configuration Properties

Update `application.yml` with Gemini-specific configuration:

```yaml
llm:
  provider: gemini  # or keep as 'local' for default

spring:
  ai:
    google:
      gemini:
        api-key: ${GEMINI_API_KEY}
        chat:
          options:
            model: gemini-pro
            temperature: 0.7
```

### Step 5: Create Tests

Follow the established test pattern:

**File**: `src/test/java/com/vupico/llmgateway/provider/gemini/GeminiLlmServiceTest.java`

```java
package com.vupico.llmgateway.provider.gemini;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.ChatClient;
import org.springframework.ai.chat.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class GeminiLlmServiceTest {
    // Test implementation following LocalStubLlmServiceTest pattern
}
```

### Step 6: Update Configuration Tests

Add test cases to `LlmProviderConfigTest.java`:

```java
@Test
void testLlmService_WithGeminiProvider() {
    ReflectionTestUtils.setField(config, "provider", "gemini");
    
    LlmService result = config.llmService(openAiLlmService, localStubLlmService, geminiLlmService);
    
    assertNotNull(result);
    assertEquals(geminiLlmService, result);
}
```

## Configuration Management

### Provider Selection

The provider is selected at **application startup** via the `llm.provider` property. This is a **compile-time decision** that cannot be changed without restarting the application.

**Configuration Priority**:
1. Command-line: `-Dllm.provider=openai`
2. Profile-specific: `application-{profile}.yml`
3. Default: `application.yml`
4. Code default: `local` (in `@Value` annotation)

### Provider-Specific Configuration

Each provider may require additional configuration:

**OpenAI**:
```yaml
spring:
  ai:
    openai:
      api-key: ${OPENAI_API_KEY}
      chat:
        options:
          model: gpt-3.5-turbo
          temperature: 0.7
```

**Local Stub**:
```yaml
llm:
  provider: local
# No additional configuration required
```

## API Contract

### POST /generate

**Request**:
```json
{
  "prompt": "What is Spring AI?"
}
```

**Success Response** (200 OK):
```json
{
  "response": "Spring AI is a framework..."
}
```

**Error Scenarios**:
- Invalid provider configuration → Application fails to start (never reaches API)
- Missing provider implementation → Application fails to start
- Provider API errors → Handled by provider implementation (may throw runtime exceptions)

## Runtime Behavior

### Application Startup Sequence

1. **Spring Context Initialization**: Spring Boot scans for components
2. **Bean Creation**: All `@Service` annotated classes are instantiated
3. **Dependency Validation**: Spring verifies all required dependencies are available
4. **Configuration Validation**: `LlmProviderConfig.llmService()` is called
5. **Provider Selection**: Switch statement validates and selects provider
6. **Fail-Fast Check**: Invalid configuration throws exception, preventing startup
7. **Application Ready**: Only if all validations pass

### Failure Modes

| Scenario | Failure Point | Exception Type | Application State |
|----------|--------------|----------------|-------------------|
| Invalid provider name | `LlmProviderConfig` | `LlmProviderNotConfiguredException` | Does not start |
| Missing provider bean | Spring DI | `BeanCreationException` | Does not start |
| Missing dependency | ClassLoader | `NoClassDefFoundError` | Does not start |
| Provider API error | Runtime | Provider-specific | Running (handled) |

## Testing Strategy

The architecture supports comprehensive testing at multiple levels:

- **Unit Tests**: Individual provider implementations
- **Integration Tests**: Full Spring context with provider selection
- **Configuration Tests**: Provider validation logic
- **API Tests**: REST endpoint behavior

See `src/test/java` for complete test suite.

## Requirements

- **Java**: 17+
- **Maven**: 3.6+
- **Spring Boot**: 3.2.0+
- **Spring AI**: 0.8.1+ (via BOM)

## Building and Running

```bash
# Build
mvn clean install

# Run with default profile (local provider)
mvn spring-boot:run

# Run with specific profile
mvn spring-boot:run -Dspring-boot.run.profiles=local

# Run with provider override
mvn spring-boot:run -Dllm.provider=openai
```

## Architecture Benefits

1. **Extensibility**: Add new providers without modifying existing code (Open/Closed Principle)
2. **Testability**: Each provider can be tested in isolation
3. **Maintainability**: Clear separation of concerns across layers
4. **Reliability**: Fail-fast behavior prevents runtime configuration errors
5. **Flexibility**: Runtime provider switching via configuration
6. **Type Safety**: Interface contract ensures consistent behavior

## Future Enhancements

Potential architectural improvements:

- **Provider Health Checks**: Add health indicators for each provider
- **Circuit Breaker Pattern**: Implement resilience for external provider calls
- **Provider Fallback**: Automatic fallback to secondary provider on failure
- **Dynamic Provider Selection**: Runtime provider switching via API
- **Provider Metrics**: Monitoring and observability per provider
- **Multi-Provider Support**: Route requests to multiple providers simultaneously
