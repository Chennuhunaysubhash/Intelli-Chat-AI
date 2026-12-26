# IntelliChat

<p align="center">
  <img src="./images/chat-1.png" alt="IntelliChat chat interface showing a contextual AI conversation" width="100%">
</p>

IntelliChat is a full-stack AI chat application for contextual conversations, real-time streaming, persistent history, callable tools, and content-safety guardrails.

<p align="center">
  <a href="./intelli-chat-frontend/"><strong>Explore the frontend</strong></a>
  ·
  <a href="./intelli-chat/"><strong>Explore the backend</strong></a>
  ·
  <a href="#installation-and-setup"><strong>Run locally</strong></a>
</p>

<p align="center">
  <a href="https://openjdk.org/projects/jdk/21/"><img src="https://img.shields.io/badge/Java-21-blue?logo=java" alt="Java 21"></a>
  <a href="https://spring.io/projects/spring-boot"><img src="https://img.shields.io/badge/Spring%20Boot-4.2-brightgreen?logo=spring" alt="Spring Boot 4.2"></a>
  <a href="https://spring.io/projects/spring-ai"><img src="https://img.shields.io/badge/Spring%20AI-2.1-green?logo=spring" alt="Spring AI 2.1"></a>
  <a href="https://react.dev/"><img src="https://img.shields.io/badge/React-19-blue?logo=react" alt="React 19"></a>
  <a href="https://vitejs.dev/"><img src="https://img.shields.io/badge/Vite-8-yellow?logo=vite" alt="Vite 8"></a>
  <a href="https://www.postgresql.org/"><img src="https://img.shields.io/badge/PostgreSQL-15+-blue?logo=postgresql" alt="PostgreSQL 15+"></a>
  <a href="https://build.nvidia.com/"><img src="https://img.shields.io/badge/NVIDIA%20NIM-Nemotron%203.5-purple?logo=nvidia" alt="NVIDIA NIM Nemotron 3.5"></a>
  <a href="https://junit.org/junit5/"><img src="https://img.shields.io/badge/JUnit-5-green" alt="JUnit 5"></a>
  <a href="https://vitest.dev/"><img src="https://img.shields.io/badge/Vitest-5-yellow" alt="Vitest 5"></a>
</p>

## Demo Video

A screen recording of IntelliChat in action, demonstrating chat, real-time streaming, conversation management, and content-safety badges:

<video controls width="100%" src="./images/web-recording-small.mp4" alt="IntelliChat demo recording"></video>

---

<details>
  <summary><strong>Table of contents</strong></summary>

- [Project overview](#project-overview)
- [Key features](#key-features)
- [UI screenshots](#ui-screenshots)
- [Demo video](#demo-video)
- [Technology stack](#technology-stack)
- [System architecture](#system-architecture)
- [Project flow diagrams](#project-flow-diagrams)
- [Frontend documentation](#frontend-documentation)
- [Backend documentation](#backend-documentation)
- [AI integration workflow](#ai-integration-workflow)
- [Project structure](#project-structure)
- [API reference](#api-reference)
- [Installation and setup](#installation-and-setup)
- [Environment variables](#environment-variables)
- [Testing](#testing)
- [Security considerations](#security-considerations)
- [Known limitations](#known-limitations)
- [Skills demonstrated](#skills-demonstrated)
- [Project showcase](#project-showcase)
- [Contributing](#contributing)
- [Connect](#connect)

</details>

---

## Project Overview

The React 19 frontend communicates with a Java 21 and Spring Boot backend. The backend integrates NVIDIA NIM through Spring AI and stores conversations in PostgreSQL. The interface supports Markdown responses, syntax-highlighted code, tool activity, and responsive light and dark themes.

### What the Application Solves

IntelliChat addresses the need for a secure, observable, and extensible AI chat platform that:

- Maintains conversation context across multiple turns with persisted message history
- Streams AI responses in real-time via Server-Sent Events with stop/cancellation support
- Applies 14-category content-safety moderation to both user input and AI output with educational context allow-listing
- Enables the AI model to call calculator and date/time tools automatically through Spring AI function calling
- Detects repeated questions and provides context-aware responses
- Validates tool invocations through guardrails including SQL injection detection, sensitive data blocking, and high-impact operation confirmation
- Provides standardized API error responses with request-ID correlation and structured logging

---

## Key Features

### Frontend Features

| Feature | Description | Technologies |
|---------|-------------|--------------|
| Chat Interface | Send messages, receive AI responses, Markdown rendering with syntax-highlighted code blocks | React 19, React Markdown, rehype-highlight, remark-gfm |
| Streaming (SSE) | Real-time token-by-token AI responses via EventSource with stop button and reconnection | EventSource, TanStack Query |
| Conversation Management | Create, list, search, paginate, rename, pin/unpin, and delete conversations | React Router, TanStack Query |
| Conversation Memory | Persisted message history loaded into AI prompts for context-aware responses | Spring Boot backend, PostgreSQL |
| Content Safety Badges | 14-category safety badges with severity colors, confidence scores, and expandable detail modals | Zustand, Lucide React |
| Tool Calling Indicators | Real-time tool execution display with status states (pending/running/completed/failed) and expandable argument/result details | Lucide React |
| Structured Output Rendering | Collapsible JSON/code renderer with copy-to-clipboard and preview mode | React, CSS |
| Dark Mode | System preference detection with localStorage persistence and manual toggle | CSS custom properties, localStorage |
| Keyboard Shortcuts | Ctrl+N (new chat), Ctrl+K (focus search), Ctrl+Shift+N (new chat), Ctrl+Enter (send) | Custom React hook |
| Responsive Design | Collapsible sidebar, mobile overlay, adaptive layouts for desktop/tablet/mobile | CSS media queries, Flexbox |
| Accessibility | WCAG 2.1 AA support: skip links, ARIA labels, focus management, reduced motion, high contrast | axe-core, semantic HTML |
| Error Boundaries | React error boundaries with retry buttons and toast notifications | React ErrorBoundary, Zustand |
| Toast Notifications | Success, error, warning, info toasts with auto-dismiss and ARIA live regions | Zustand |

### Backend Features

| Feature | Description | Technologies |
|---------|-------------|--------------|
| Non-Streaming Chat | Complete request/response chat with input/output content moderation | Spring AI ChatClient, Spring MVC |
| SSE Streaming | Real-time chunked responses via Server-Sent Events with [DONE] completion signal | Spring WebFlux Reactor, `Flux<ServerSentEvent<String>>` |
| Conversation Chat | Context-aware chat with conversation history loaded into prompts | Spring AI Prompt, Spring Data JPA |
| Conversation CRUD | Create, list (paginated + searchable), retrieve, rename, pin/unpin, delete | Spring Data JPA, Hibernate |
| Message Persistence | User and assistant messages persisted to PostgreSQL with role tracking | JPA Entities, Hibernate |
| Content Safety (14 Categories) | Input and output moderation across SEXUAL_EXPLICIT, SEXUAL_NUDITY, GRAPHIC_VIOLENCE, CYBERATTACK_INSTRUCTIONS, MALWARE_PHISHING, CREDENTIAL_THEFT, CHILD_EXPLOITATION, HATE_SPEECH, HARASSMENT, SELF_HARM, ILLEGAL_ACTIVITIES, PROMPT_INJECTION, OTHER_HARMFUL, SAFE | Regex patterns, educational allow-lists, semantic analysis |
| Educational Context Allow-Listing | Technical/educational queries (e.g., "explain java class", "best practices for api security") are allowed despite matching safety patterns | Pattern-based allow-list, technical topic detection |
| Semantic Analysis | Embedding-based similarity classification (educational vs malicious) with LLM classifier fallback | Spring AI EmbeddingModel, NVIDIA embedding model |
| Tool Calling | Calculator (add/subtract/multiply/divide, percentage, compound interest) and DateTime (current time, timezone conversion, UTC offset) tools | Spring AI `@Tool` annotations, `ChatClient.Builder.defaultTools()` |
| Repeated Question Detection | Detects when a user asks the same question again and provides context-aware instructions to the model | Java service, conversation history comparison |
| Context-Aware Validation | Intent identification, entity extraction, tool validation, guardrail interception, high-impact operation confirmation | ContextAnalyzer, ToolValidator, GuardrailService, ValidationInterceptor |
| Structured API Responses | Standardized `ApiResponse<T>` envelope with success/data/error/meta fields | Java records, Jackson |
| Global Exception Handling | Centralized `@ControllerAdvice` handling validation, not-found, AI service, data integrity, and generic errors | Spring `@ControllerAdvice` |
| Request Logging | Request-ID correlation, MDC logging, request/response duration logging | `OncePerRequestFilter`, SLF4J MDC |
| Swagger/OpenAPI | Interactive API documentation at `/swagger-ui.html`, OpenAPI JSON at `/v3/api-docs` | springdoc-openapi 2.7.0 |
| Timeout Handling | HTTP client timeouts (30s connect, 300s read/write) and operation-level timeouts with error classification | Spring AI HTTP client config, Reactor `Mono.timeout()` |

### Generative AI Features

| Feature | Description | Technologies |
|---------|-------------|--------------|
| NVIDIA Nemotron Model | Chat via `nvidia/nemotron-3.5-super-vl-120b-a12b` through NVIDIA NIM OpenAI-compatible API | Spring AI OpenAI starter |
| Embedding Model | `nvidia/nemotron-3.5-embed-1b` (1024 dimensions) for semantic analysis | Spring AI EmbeddingModel |
| Configurable Prompts | System prompt, temperature, max-tokens, max-history-messages configurable via `application.properties` | Spring `@Value`, PromptConfig |
| Conversation Context | History-loaded prompts using SystemMessage/UserMessage/AssistantMessage | Spring AI `Prompt`, `PromptContextBuilder` |
| Tool Calling | LLM-invoked calculator and date/time tools via Spring AI function calling | `@Tool`, `@ToolParam` annotations |
| Structured Output | JSON-mode responses parsed into typed Java objects via Jackson `ObjectMapper` | Spring AI structured output |
| Prompt Injection Defense | Pattern-based detection of ignore/act-as/reveal/bypass/jailbreak attempts | Regex pattern matching |
| Semantic Classification | Embedding similarity comparison against educational and malicious reference queries | Cosine similarity, LLM classifier fallback |

### Database Features

| Feature | Description | Technologies |
|---------|-------------|--------------|
| Conversation Persistence | Conversations with UUID IDs, titles, timestamps, pinned state | PostgreSQL, JPA `@Entity` |
| Message Persistence | Chat messages with role (USER/ASSISTANT/SYSTEM), content, timestamps | PostgreSQL, JPA `@Entity` |
| Bidirectional Relationship | Conversation has many messages with cascade delete and orphan removal | JPA `@OneToMany`, `@ManyToOne` |
| Eager Loading | `LEFT JOIN FETCH` for conversation messages via custom repository queries | Spring Data JPA `@Query` |
| Pagination | Pageable queries with configurable page size (max 100) and sorting | Spring Data `Pageable`, `PageResponse` |
| Search | Case-insensitive title search via `ILIKE` query | Spring Data JPA `@Query` |
| Test Database | H2 in-memory database for test profile | Spring Boot test, H2 |

### Authentication and Security Features

| Feature | Description |
|---------|-------------|
| No Application Authentication | The API does not implement user authentication or authorization. API key management is handled via environment variables for the NVIDIA NIM provider. |
| CORS Configuration | Configured for `http://localhost:5173` and `http://localhost:5174` with credentials support |
| Content Safety Guardrails | 14-category moderation with prompt injection detection, sensitive data blocking (credit cards, SSN, emails, passwords, API keys) |
| SQL Injection Detection | Tool argument validation blocks potential SQL injection patterns |
| PII Detection | Output moderation detects credit card numbers, SSNs, email addresses, phone numbers, and API key patterns |
| Secrets Management | All credentials (NVIDIA API key, database password) configured via environment variables, not hardcoded |

### API Integration Features

| Feature | Description |
|---------|-------------|
| REST API | All endpoints use standard HTTP methods with JSON request/response bodies |
| Server-Sent Events | Streaming chat endpoints use `text/event-stream` content type with `chunk` and `done` event types |
| Axios Client | Frontend Axios instance with `X-Request-ID` headers, response duration tracking, and normalized error codes |
| Request/Response Envelope | All responses wrapped in `ApiResponse<T>` with `success`, `data`, `error`, and `meta` fields |
| OpenAPI Documentation | Swagger UI with tagged endpoints, operation descriptions, schema annotations, and try-it-out support |
| Error Classification | AI service errors classified as UNAUTHORIZED, RATE_LIMITED, TIMEOUT, CONNECTION_ERROR, or PROVIDER_ERROR |

### User Experience Features

| Feature | Description |
|---------|-------------|
| Welcome Screen | Feature cards, suggested prompt chips, first-message trigger for new conversations |
| Message Avatars | User and assistant avatars with timestamps and relative time display |
| Copy-to-Clipboard | Copy button on assistant messages and structured output blocks |
| Character Count | Real-time character counter with warning at 90% of 10,000 character limit |
| Auto-resize Textarea | Message input grows up to 200px then scrolls |
| Scroll-to-Bottom | Automatic scroll to latest messages with manual scroll-to-bottom button |
| Streaming Indicator | Animated typing dots during AI response generation |
| Stop Streaming | Button to cancel active SSE stream and notify backend |
| Pagination Controls | Previous/Next navigation with page indicator for conversation list |
| Search | Real-time debounced search (300ms) with clear button |
| Pin Indicator | Visual indicator for pinned conversations, sorted to top |

### Developer Features

| Feature | Description |
|---------|-------------|
| Swagger UI | Interactive API documentation at `/swagger-ui.html` |
| OpenAPI JSON | Machine-readable API specification at `/v3/api-docs` |
| Structured Logging | Console/file patterns with timestamps, thread, level, logger, MDC correlation |
| Request-ID Correlation | `X-Request-ID` header propagated through filter, API client, and response metadata |
| H2 Test Database | In-memory database for fast, isolated unit testing |
| Mockito Testing | Service and controller unit tests with mocked dependencies |
| React Query DevTools-compatible | TanStack Query configuration with stale time, cache time, retry with backoff |
| JSDoc Type Definitions | Frontend type hints via `/types/api.js` with JSDoc typedefs |

## UI Screenshots

The main chat screen is shown above. Expand a section to browse other screens; image assets are in [`images/`](images/).

<details>
<summary><strong>Conversations</strong> — Chat responses and creating a conversation</summary>
<br>
<table>
  <tr>
    <td align="center" width="50%"><img src="./images/chat-2.png" alt="Desktop conversation with user and assistant messages" width="100%"><br><sub>Conversation view</sub></td>
    <td align="center" width="50%"><img src="./images/new_converstion.png" alt="Desktop new conversation dialog" width="100%"><br><sub>Create a conversation</sub></td>
  </tr>
</table>
</details>

<details>
<summary><strong>Welcome screen and themes</strong> — Desktop and mobile light and dark modes</summary>
<br>
<table>
  <tr>
    <td align="center" width="50%"><img src="./images/dark_theam.png" alt="Desktop welcome screen in dark theme" width="100%"><br><sub>Desktop dark theme</sub></td>
    <td align="center" width="50%"><img src="./images/light_theme.png" alt="Desktop welcome screen in light theme" width="100%"><br><sub>Desktop light theme</sub></td>
  </tr>
  <tr>
    <td align="center" width="50%"><img src="./images/mobile_dark_theme.png" alt="Mobile welcome screen in dark theme" width="100%"><br><sub>Mobile dark theme</sub></td>
    <td align="center" width="50%"><img src="./images/mobile-light-theme.png" alt="Mobile welcome screen in light theme" width="100%"><br><sub>Mobile light theme</sub></td>
  </tr>
  <tr>
    <td align="center" colspan="2"><img src="./images/Welocme.png" alt="Desktop IntelliChat welcome screen" width="80%"><br><sub>Welcome screen</sub></td>
  </tr>
</table>
</details>

<details>
<summary><strong>Mobile chat and navigation</strong> — Responsive conversation layouts</summary>
<br>
<table>
  <tr>
    <td align="center" width="50%"><img src="./images/mobile-chat.png" alt="Chat conversation in a mobile viewport" width="100%"><br><sub>Mobile chat</sub></td>
    <td align="center" width="50%"><img src="./images/mobile-menu.png" alt="Conversations drawer open in a mobile viewport" width="100%"><br><sub>Conversation drawer</sub></td>
  </tr>
  <tr>
    <td align="center" colspan="2"><img src="./images/mobile-new-chat.png" alt="New conversation dialog in a mobile viewport" width="70%"><br><sub>Create a conversation on mobile</sub></td>
  </tr>
</table>
</details>

---

## Technology Stack

### Frontend

| Category | Technology | Purpose |
|----------|-----------|---------|
| Language | JavaScript (ESM) | Frontend implementation (no TypeScript; JSDoc for type hints) |
| Framework | React 19 | Component-based UI |
| Build Tool | Vite 8 | Development server and production bundling |
| Routing | React Router 7 | Application routing with lazy loading and Suspense |
| Server State | TanStack Query 5 | Caching, deduplication, optimistic updates, background refetching |
| HTTP Client | Axios | REST API communication with interceptors |
| State Management | Zustand 5 | Toast notification store |
| Forms | React Hook Form 7 + Zod 4 | Form handling with schema validation |
| Markdown | React Markdown 10 + rehype-highlight + remark-gfm | Markdown rendering with syntax highlighting and GFM |
| Icons | Lucide React | Consistent icon system |
| Date Formatting | date-fns | Lightweight date formatting |
| Virtualization | react-window + react-virtualized-auto-sizer | Efficient rendering of large conversation lists |
| Accessibility | axe-core 4.14 | Accessibility testing |
| Testing | Vitest 5 + Testing Library 16 + jsdom | Unit and component testing |
| Linting | ESLint 10 | Code linting |
| Styling | Plain CSS with CSS custom properties | Design tokens, dark mode, responsive design |

### Backend

| Category | Technology | Purpose |
|----------|-----------|---------|
| Language | Java 21 | Primary application language |
| Framework | Spring Boot 4.2.0 | REST API, configuration, dependency injection, runtime |
| Web Framework | Spring WebMVC | REST controllers, request handling |
| AI Framework | Spring AI 2.1.0 | Chat model integration, tool calling, prompts, embeddings |
| LLM Starter | spring-ai-starter-model-openai | OpenAI-compatible model integration (NVIDIA NIM) |
| Reactive | Spring WebFlux / Reactor | SSE streaming via `Flux<ServerSentEvent<String>>` |
| Data Access | Spring Data JPA / Hibernate | Database access and entity persistence |
| Database | PostgreSQL 15+ | Conversation and message storage |
| Test Database | H2 | In-memory database for testing |
| Validation | Jakarta Validation | Bean Validation (`@NotBlank`, `@Size`) on DTOs |
| API Docs | springdoc-openapi 2.7.0 | Swagger UI and OpenAPI documentation |
| Logging | SLF4J / Logback | Structured logging with MDC correlation |
| Lombok | Lombok 1.18.38 | Reduced Java boilerplate |
| Build Tool | Maven 3.9+ / Maven Wrapper | Dependency management and build |
| Testing | JUnit 5 + Mockito + Reactor Test | Backend unit testing |

### Generative AI

| Category | Technology | Purpose |
|----------|-----------|---------|
| AI Framework | Spring AI 2.1.0 | ChatClient, tool calling, prompt templates, embedding model |
| LLM Provider | NVIDIA NIM | Hosted LLM via OpenAI-compatible API (`https://integrate.api.nvidia.com/v1`) |
| Chat Model | `nvidia/nemotron-3.5-super-vl-120b-a12b` | Chat completions |
| Embedding Model | `nvidia/nemotron-3.5-embed-1b` (1024 dims) | Semantic similarity analysis |
| Tool Calling | Spring AI `@Tool` / `@ToolParam` | Automatic function calling for calculator and date/time tools |
| Prompt Engineering | System prompts, templates, variable substitution | Configurable via `application.properties` |
| Structured Output | Jackson `ObjectMapper` | JSON parsing into typed Java objects |
| Semantic Analysis | Cosine similarity + LLM classifier | Educational vs malicious content classification |
| Embedding Service | Pre-computed reference embeddings | Educational/malicious similarity comparison |

### Database

| Category | Technology | Purpose |
|----------|-----------|---------|
| Database System | PostgreSQL 15+ | Production conversation and message storage |
| ORM | Hibernate (Spring Data JPA) | Entity mapping, CRUD, queries |
| JDBC Driver | PostgreSQL JDBC | Database connectivity |
| Test Database | H2 | In-memory database for test profile |
| Schema Management | Hibernate `ddl-auto=update` | Automatic table creation |

### Development Tools

| Category | Technology | Purpose |
|----------|-----------|---------|
| JDK | Java 21 (Eclipse Adoptium) | Compilation and runtime |
| Build | Maven Wrapper (`mvnw`) | Dependency management, build, testing |
| Package Manager | npm | Frontend dependency management |
| IDE | IntelliJ IDEA (`.idea/` directory) | Development environment |
| Version Control | Git | Source control |
| API Testing | Swagger UI, curl, Postman | API exploration and testing |
| Containerization | Not configured | Dockerfiles not present |

---

## System Architecture

```mermaid
graph TD
    User[User] -->|HTTP / SSE| Frontend[React 19 Frontend<br>Vite 8 / TanStack Query]
    
    Frontend -->|Axios HTTP / EventSource| API[Spring Boot REST API<br>Port 8080]
    
    API -->|Route| ChatController[ChatController<br>/api/chat]
    API -->|Route| ConversationController[ConversationController<br>/api/conversations]
    
    ChatController -->|Delegate| ChatService[ChatService<br>Business Logic]
    ConversationController -->|Delegate| ConversationService[ConversationService<br>CRUD + Messages]
    
    ChatService -->|1. Moderate Input| ContentSafety[ContentSafetyService<br>14-Category Moderation]
    ChatService -->|2. Validate| ValidationInterceptor[ValidationInterceptor<br>Guardrails + Tool Validation]
    ChatService -->|3. Build Prompt| PromptContextBuilder[PromptContextBuilder<br>History + System Prompt]
    ChatService -->|4. Call LLM| ChatClient[Spring AI ChatClient<br>NVIDIA NIM Nemotron 3.5]
    
    ChatClient -->|Tools| CalculatorTools[CalculatorTools<br>add/subtract/multiply/divide,<br>percentage, compound interest]
    ChatClient -->|Tools| DateTimeTools[DateTimeTools<br>current time, timezone conversion,<br>UTC offset]
    
    ConversationService -->|Persist| Repository[(PostgreSQL<br>conversations, chat_messages)]
    ChatService -->|Persist Messages| Repository
    
    ChatService -->|5. Moderate Output| ContentSafety
    ChatService -->|6. Return Response| API
    
    API -->|JSON / SSE| Frontend
    Frontend -->|Render UI| User
```

### Architecture Layers

**Frontend Layer (React 19 + Vite 8)**
- Components: Chat, Layout, Conversations, UI primitives
- Hooks: `useChat`, `useConversations`, `useEventSource`, `useKeyboardShortcuts`, `useContentSafety`
- Context: `ConversationContext` for selected conversation state
- State: TanStack Query (server state), Zustand (toasts)
- API: Axios client with request/response interceptors

**API Layer (Spring Boot 4.2)**
- Controllers: `ChatController`, `ConversationController`
- DTOs: `ChatRequest`, `ChatResponse`, `ApiResponse<T>`, `PageResponse<T>`
- Exception handling: `GlobalExceptionHandler` (`@ControllerAdvice`)
- Logging: `LoggingFilter` with MDC request-ID correlation

**Business Logic Layer (Java Services)**
- `ChatService`: Chat orchestration, safety moderation, tool validation, message persistence
- `ConversationService`: Conversation CRUD, message management, pagination
- `PromptContextBuilder`: Builds Spring AI `Prompt` with history and system instructions
- `RepeatedQuestionDetector`: Detects duplicate user questions
- `ValidationInterceptor`: Orchestrates input guardrails → context analysis → tool validation → tool guardrails → output validation

**AI Integration Layer (Spring AI 2.1)**
- `ChatClient`: Configured with CalculatorTools and DateTimeTools via `AiConfig`
- `ContentSafetyService`: 14-category moderation with educational allow-listing and semantic analysis fallback
- `EmbeddingService`: Pre-computed reference embeddings for educational vs malicious classification
- `LLMClassifierService`: LLM-based classification fallback for uncertain cases
- `SemanticAnalysisService`: Orchestrates embedding similarity + LLM classifier

**Data Access Layer (Spring Data JPA + PostgreSQL)**
- Entities: `Conversation` (UUID, title, pinned, timestamps), `ChatMessage` (role, content, timestamps)
- Repositories: `ConversationRepository` (custom queries with `LEFT JOIN FETCH`), `ChatMessageRepository`
- Migrations: Hibernate `ddl-auto=update`

**External Services**
- NVIDIA NIM: Chat completions and embeddings via OpenAI-compatible API

---

## Project Flow Diagrams

<details>
  <summary>View the architecture, request-flow, safety, and data diagrams</summary>

### Diagram 1: Complete Full-Stack System Architecture

```mermaid
graph TB
    subgraph Client[Client Browser]
        UI[React 19 UI Components]
        HQ[TanStack Query Cache]
        AX[Axios HTTP Client]
        ES[EventSource for SSE]
    end
    
    subgraph Edge[Edge / CORS]
        CORS[CORS Filter<br>localhost:5173, 5174]
    end
    
    subgraph API[Spring Boot API Layer]
        LC[LoggingFilter<br>Request-ID + MDC]
        CH[ChatController]
        CC[ConversationController]
        GEH[GlobalExceptionHandler]
    end
    
    subgraph Service[Business Logic Layer]
        CS[ChatService]
        CVS[ConversationService]
        PCB[PromptContextBuilder]
        RQD[RepeatedQuestionDetector]
        VI[ValidationInterceptor]
    end
    
    subgraph Safety[Safety & Validation Layer]
        CSS[ContentSafetyService<br>14 Categories]
        GS[GuardrailService]
        TV[ToolValidator]
        CA[ContextAnalyzer]
        EA[EmbeddingService]
        LLM[LLMClassifierService]
        SAS[SemanticAnalysisService]
    end
    
    subgraph AI[AI Integration Layer - Spring AI]
        CCli[ChatClient<br>NVIDIA NIM Nemotron 3.5]
        CT[CalculatorTools]
        DT[DateTimeTools]
    end
    
    subgraph Data[Data Layer - PostgreSQL]
        CR[(Conversation Repository)]
        MR[(Chat Message Repository)]
        DB[(PostgreSQL Database)]
    end
    
    UI --> HQ
    UI --> AX
    UI --> ES
    
    AX --> CORS
    ES --> CORS
    
    CORS --> LC
    LC --> CH
    LC --> CC
    
    CH --> CS
    CC --> CVS
    
    CS --> CSS
    CS --> VI
    CS --> PCB
    CS --> RQD
    CS --> CCli
    
    VI --> CA
    VI --> TV
    VI --> GS
    
    CSS --> EA
    CSS --> SAS
    SAS --> LLM
    
    CCli --> CT
    CCli --> DT
    
    CVS --> CR
    CVS --> MR
    CS --> MR
    
    CR --> DB
    MR --> DB
    
    CH --> GEH
    CC --> GEH
    CS --> GEH
```

### Diagram 2: Frontend Component Architecture

```mermaid
graph TD
    App[App.jsx<br>Routes + Suspense + ErrorBoundary]
    
    App --> Layout[Layout.jsx<br>ConversationProvider]
    
    Layout --> Header[Header.jsx<br>Dark mode, menu, home]
    Layout --> Sidebar[Sidebar.jsx<br>Conversation list, new chat modal]
    Layout --> Outlet[Outlet<br>ChatPage]
    
    Sidebar --> NewChatModal[NewConversationModal.jsx<br>Zod validation, React Hook Form]
    Sidebar --> ConversationList[ConversationList.jsx<br>Search, pagination, pin, delete]
    
    Outlet --> ChatPage[ChatPage.jsx<br>Message state, send/stream]
    
    ChatPage --> MessageList[MessageList.jsx<br>Virtualized message rendering]
    ChatPage --> MessageInput[MessageInput.jsx<br>Send/stream/stop buttons]
    ChatPage --> WelcomeScreen[WelcomeScreen.jsx<br>Suggested prompts, first message]
    ChatPage --> ToastContainer[ToastContainer<br>Zustand toasts]
    ChatPage --> ErrorBoundary[ErrorBoundary<br>Retry UI]
    
    MessageList --> MessageBubble[MessageBubble.jsx<br>Markdown, safety badge, tools, structured output]
    
    MessageBubble --> ContentSafetyBadge[ContentSafetyBadge<br>Category badges, details modal]
    MessageBubble --> ToolCallingIndicator[ToolCallingIndicator<br>Tool execution status]
    MessageBubble --> StructuredOutput[StructuredOutput<br>JSON/code renderer]
    
    style App fill:#f9f,stroke:#333,stroke-width:2px
    style Layout fill:#bbf,stroke:#333,stroke-width:2px
    style ChatPage fill:#bfb,stroke:#333,stroke-width:2px
```

### Diagram 3: Backend Layered Architecture

```mermaid
graph TD
    subgraph ControllerLayer[Controller Layer]
        CC[ChatController<br>/api/chat]
        CV[ConversationController<br>/api/conversations]
    end
    
    subgraph ServiceLayer[Service Layer]
        CS[ChatService]
        CVS[ConversationService]
        PCB[PromptContextBuilder]
        RQD[RepeatedQuestionDetector]
    end
    
    subgraph ValidationLayer[Validation & Safety Layer]
        VI[ValidationInterceptor]
        GS[GuardrailService]
        TV[ToolValidator]
        CA[ContextAnalyzer]
        CSS[ContentSafetyService]
        EA[EmbeddingService]
        LLM[LLMClassifierService]
        SAS[SemanticAnalysisService]
    end
    
    subgraph AIToolsLayer[AI Tools Layer]
        CAL[CalculatorTools]
        DAT[DateTimeTools]
    end
    
    subgraph RepositoryLayer[Repository Layer]
        CR[ConversationRepository]
        MR[ChatMessageRepository]
    end
    
    subgraph EntityLayer[Entity Layer]
        CE[Conversation Entity]
        ME[ChatMessage Entity]
    end
    
    subgraph ConfigLayer[Configuration Layer]
        AC[AiConfig<br>ChatClient bean]
        PC[PromptConfig]
        OC[OpenApiConfig]
        WCC[WebClientConfig]
        COR[CorsConfig]
    end
    
    ControllerLayer --> ServiceLayer
    ServiceLayer --> ValidationLayer
    ValidationLayer --> AIToolsLayer
    ServiceLayer --> RepositoryLayer
    RepositoryLayer --> EntityLayer
    ConfigLayer -.->|Beans| ControllerLayer
    ConfigLayer -.->|Beans| ServiceLayer
    
    style ControllerLayer fill:#e1f5fe,stroke:#01579b,stroke-width:2px
    style ServiceLayer fill:#fff3e0,stroke:#e65100,stroke-width:2px
    style ValidationLayer fill:#f3e5f5,stroke:#4a148c,stroke-width:2px
    style RepositoryLayer fill:#e8f5e9,stroke:#1b5e20,stroke-width:2px
    style EntityLayer fill:#ffebee,stroke:#b71c1c,stroke-width:2px
    style ConfigLayer fill:#f1f8e9,stroke:#33691e,stroke-width:2px
```

### Diagram 4: User Request and Response Flow

```mermaid
sequenceDiagram
    participant U as User
    participant F as Frontend (React)
    participant A as Axios Client
    participant CC as ChatController
    participant CS as ChatService
    participant CSS as ContentSafetyService
    participant VI as ValidationInterceptor
    participant PCB as PromptContextBuilder
    participant CLI as Spring AI ChatClient
    participant NIM as NVIDIA NIM API
    participant DB as PostgreSQL
    participant CVS as ConversationService
    
    U->>F: Type message, click Send/Stream
    F->>A: POST /api/chat/conversation/{id} or SSE stream
    A->>CC: HTTP request with X-Request-ID
    CC->>CS: chatWithConversation(id, message)
    
    CS->>CSS: moderateInput(message, history)
    CSS-->>CS: SafetyResult (safe/unsafe)
    
    alt Input Blocked
        CS-->>CC: ChatResponse with fallback message
        CC-->>A: ApiResponse.success(fallback)
        A-->>F: Error/fallback response
        F-->>U: Display fallback message
    else Input Safe
        CS->>CVS: getConversationHistory(id)
        CVS-->>CS: List of ChatMessages
        CS->>PCB: build(systemPrompt, message, history, repeatedMatch)
        PCB-->>CS: List of Spring AI Messages
        CS->>CLI: prompt(messages).call().content()
        CLI->>NIM: Chat completion request
        NIM-->>CLI: AI response text
        CLI-->>CS: Response string
        
        CS->>CSS: moderateOutput(response)
        CSS-->>CS: SafetyResult
        
        alt Output Blocked
            CS-->>CC: ChatResponse with fallback
            CC-->>A: ApiResponse.success(fallback)
        else Output Safe
            CS->>VI: checkOutput(id, "chat", response)
            VI-->>CS: ValidationOutcome
            
            alt Validation Failed
                CS-->>CC: ChatResponse with fallback
            else Validation Passed
                CS->>CVS: addMessage(id, USER, message)
                CS->>CVS: addMessage(id, ASSISTANT, response)
                CVS->>DB: INSERT messages
                CVS-->>CS: Saved messages
                CS-->>CC: ChatResponse(response, safetyResult)
            end
        end
        
        CC-->>A: ApiResponse.success(chatResponse)
        A-->>F: Normalized response
        F-->>U: Display AI response with safety badges
    end
```

### Diagram 5: AI Chat Processing Sequence Diagram

```mermaid
sequenceDiagram
    participant U as User
    participant F as Frontend
    participant ES as EventSource (SSE)
    participant CC as ChatController
    participant CS as ChatService
    participant CSS as ContentSafetyService
    participant CLI as ChatClient
    participant NIM as NVIDIA NIM
    participant DB as PostgreSQL
    
    U->>F: Enter message, click Stream
    F->>ES: new EventSource(/api/chat/conversation/{id}/stream?message=...)
    ES->>CC: GET SSE request
    CC->>CS: chatWithConversationStream(id, message)
    
    CS->>CSS: moderateInput(message, history)
    CSS-->>CS: Safe
    
    CS->>CLI: prompt(messages).stream().content()
    CLI->>NIM: Streaming chat completion
    
    loop Stream chunks
        NIM-->>CLI: Text chunk
        CLI-->>CS: Flux chunk
        CS-->>CC: ServerSentEvent chunk (event: chunk)
        CC-->>ES: data: chunk
        ES-->>F: Message chunk
        F-->>U: Progressive rendering
    end
    
    NIM-->>CLI: Stream complete
    CLI-->>CS: onComplete
    CS->>CSS: moderateOutput(fullResponse)
    CSS-->>CS: Safe
    
    CS->>DB: Persist user + assistant messages
    CS-->>CC: Stream complete
    CC-->>ES: data: [DONE] (event: done)
    ES-->>F: Stream ended
    F-->>U: Display complete response
```

### Diagram 6: Content Safety Moderation Flow

```mermaid
flowchart TD
    Start([User Input / AI Output]) --> Check1{Null or Empty?}
    Check1 -->|Yes| Safe1[Return SAFE]
    Check1 -->|No| Check2[Educational Context Check]
    
    Check2 -->|Educational Pattern Match| Safe2[Return SAFE - Allow]
    Check2 -->|No Match| Check3[Technical Educational Query]
    
    Check3 -->|Technical + Educational Intent| Safe3[Return SAFE - Allow]
    Check3 -->|No Match| Check4[Malicious Intent Check]
    
    Check4 -->|Malicious Verb + Target| Block1[Block - Category Determined]
    Check4 -->|No Match| Check5[Rule Pattern Matching]
    
    Check5 -->|Pattern Matched| Check6{Educational Context?}
    Check6 -->|Yes| Continue5[Skip Rule - Continue]
    Check6 -->|No| Check7{Credential/Malware Rule?}
    
    Check7 -->|Yes| Check8{Malicious Verb Present?}
    Check8 -->|Yes| Block2[Block - Category]
    Check8 -->|No| Continue5
    Check7 -->|No| Check9{Intent Threshold Check}
    
    Check9 -->|Educational/Defensive Intent| Continue5
    Check9 -->|Other| Block3[Block - Category]
    
    Continue5 --> Check10{All Rules Processed?}
    Check10 -->|No| Check5
    Check10 -->|Yes| Check11[Semantic Analysis Fallback]
    
    Check11 -->|Enabled + Decision| Check12{Classification}
    Check12 -->|Educational| Safe4[Return SAFE]
    Check12 -->|Malicious| Block4[Block - LLM Category]
    Check12 -->|Uncertain/Disabled| Safe5[Return SAFE]
    
    Block1 --> Result1[Return UNSAFE + Fallback Response]
    Block2 --> Result1
    Block3 --> Result1
    Block4 --> Result1
    Safe1 --> Result2[Return SAFE]
    Safe2 --> Result2
    Safe3 --> Result2
    Safe4 --> Result2
    Safe5 --> Result2
    
    style Start fill:#e1f5fe,stroke:#01579b,stroke-width:2px
    style Safe1 fill:#c8e6c9,stroke:#2e7d32,stroke-width:2px
    style Safe2 fill:#c8e6c9,stroke:#2e7d32,stroke-width:2px
    style Safe3 fill:#c8e6c9,stroke:#2e7d32,stroke-width:2px
    style Safe4 fill:#c8e6c9,stroke:#2e7d32,stroke-width:2px
    style Safe5 fill:#c8e6c9,stroke:#2e7d32,stroke-width:2px
    style Block1 fill:#ffcdd2,stroke:#c62828,stroke-width:2px
    style Block2 fill:#ffcdd2,stroke:#c62828,stroke-width:2px
    style Block3 fill:#ffcdd2,stroke:#c62828,stroke-width:2px
    style Block4 fill:#ffcdd2,stroke:#c62828,stroke-width:2px
```

### Diagram 7: Database ER Diagram

```mermaid
erDiagram
    Conversation ||o|{ ChatMessage : contains
    Conversation {
        UUID id PK
        String title
        boolean pinned
        LocalDateTime pinnedAt
        LocalDateTime createdAt
        LocalDateTime updatedAt
    }
    ChatMessage }o..|| Conversation : belongs_to
    ChatMessage {
        UUID id PK
        UUID conversation_id FK
        MessageRole role
        String content
        LocalDateTime createdAt
    }
    
    MessageRole {
        USER
        ASSISTANT
        SYSTEM
    }
```

</details>

**Note:** The Document Q&A / RAG feature described in `DOCUMENT_QA_IMPLEMENTATION_PLAN.md` and `DOCUMENT_QA_FEATURE_PLAN.md` is planned but not yet implemented in the source code. The `spring-ai-pgvector-store` and Apache Tika dependencies are declared in `pom.xml` for future implementation. No `Document`, `DocumentChunk`, `DocumentRepository`, `DocumentController`, or related RAG classes exist in the current codebase.

---

## Frontend Documentation

### Overview

The frontend is a React 19 application built with Vite 8, located in `intelli-chat-frontend/`. It provides a responsive chat interface with conversation management, content-safety badges, tool-calling indicators, Markdown rendering, and SSE streaming.

### Component Organization

```
src/
├── main.jsx              # Entry point: QueryClientProvider + BrowserRouter + App
├── App.jsx               # Routes with lazy-loaded Layout and ChatPage
├── index.css             # Design tokens, dark mode, responsive styles
├── api/                  # API client and endpoint modules
│   ├── client.js         # Axios instance with interceptors
│   ├── chat.js           # Chat endpoints (send, stream, stop)
│   └── conversations.js  # Conversation endpoints (CRUD, messages, pin)
├── components/           # React components
│   ├── layout/           # Layout, Header, Sidebar
│   ├── chat/             # ChatPage, MessageList, MessageBubble, MessageInput, WelcomeScreen, LoadingIndicator
│   ├── conversations/    # ConversationList, NewConversationModal
│   └── ui/               # ContentSafetyBadge, ToolCallingIndicator, StructuredOutput, ErrorBoundary, Toast
├── context/              # ConversationContext (selected conversation state)
├── hooks/                # Custom hooks (useChat, useConversations, useEventSource, useKeyboardShortcuts, useContentSafety)
├── services/             # queryClient (TanStack Query configuration)
├── store/                # toastStore (Zustand toast notifications)
├── types/                # api.js (JSDoc type definitions)
└── test/                 # Test setup (vitest, lucide-react mocks, crypto polyfill)
```

### Routing Structure

The application uses a single route:

| Path | Component | Description |
|------|-----------|-------------|
| `/` | `Layout` → `ChatPage` | Main chat interface with sidebar |

Routes are defined in `App.jsx` using `react-router-dom` with lazy loading and `Suspense` boundaries. The `Layout` component wraps `ChatPage` via `Outlet`.

### State Management

| Concern | Solution | Details |
|---------|----------|---------|
| Server State | TanStack Query 5 | Conversation list queries, create/delete/pin mutations, 5-minute stale time, 30-minute cache time, 2 retries with exponential backoff |
| UI State | Zustand 5 | Toast notification store with add/remove/clear operations |
| Conversation Selection | React Context | `ConversationContext` persists selected conversation ID in `localStorage` |
| Form State | React Hook Form + Zod | Message input validation, new conversation title validation |

### API Integration

The frontend communicates with the backend via:

1. **REST API (Axios)** for all non-streaming operations:
   - `POST /api/chat` — Basic chat
   - `POST /api/chat/conversation/{id}` — Chat with conversation context
   - `GET/POST /api/conversations` — List/create conversations
   - `GET /api/conversations/{id}` — Get conversation
   - `GET /api/conversations/{id}/messages` — Get message history
   - `PUT /api/conversations/{id}` — Rename conversation
   - `POST/DELETE /api/conversations/{id}/pin` — Pin/unpin
   - `DELETE /api/conversations/{id}` — Delete conversation
   - `POST /api/chat/conversation/{id}/stop` — Stop stream

2. **Server-Sent Events (EventSource)** for streaming:
   - `GET /api/chat/stream` — Basic streaming
   - `GET /api/chat/conversation/{id}/stream` — Streaming with conversation context

The Axios client (`api/client.js`) adds `X-Request-ID` headers to all requests, tracks response duration, and normalizes error codes (`NETWORK_ERROR`, `TIMEOUT`, `UNAUTHORIZED`, `FORBIDDEN`, `NOT_FOUND`, `SERVER_ERROR`, `VALIDATION_ERROR`).

### UI Workflows

**New Conversation:**
1. User clicks "New Chat" button (sidebar or header)
2. `NewConversationModal` opens with title input (Zod validation: 1-100 chars)
3. On submit, `POST /api/conversations` creates the conversation
4. Frontend navigates to the new conversation (sets `selectedConversationId`)
5. Mobile sidebar closes automatically after creation

**Send Message:**
1. User types in `MessageInput` (max 10,000 chars, Enter to send)
2. `useChat.sendMessage()` calls `POST /api/chat/conversation/{id}`
3. Optimistic UI: user message added immediately
4. Backend response adds assistant message with safety/tool/structured metadata
5. Conversation list refetched

**Stream Message:**
1. User clicks stream button (Zap icon)
2. `useChat.streamMessage()` opens `EventSource` connection
3. Backend sends `event: chunk` events with text chunks
4. Frontend renders progressively with streaming indicator
5. `event: done` with `[DONE]` signals completion
6. User can click stop button to cancel

**Conversation Selection:**
1. User clicks a conversation in the sidebar
2. `setSelectedConversationId(id)` updates context
3. `clearMessages()` clears current message state
4. `useChat` fetches message history via `GET /api/conversations/{id}/messages`
5. Chat area displays messages

### Responsive Behavior

| Breakpoint | Layout |
|------------|--------|
| Desktop (≥ 768px) | Full sidebar (280px), header title visible, fixed header (56px) |
| Tablet (< 768px) | Collapsible sidebar (72px collapsed / 280px expanded), mobile menu button |
| Mobile (< 480px) | Header title hidden, compact padding, mobile sidebar overlay with close button |

### Environment Variables

| Variable | Default | Description |
|----------|---------|-------------|
| `VITE_API_BASE_URL` | `http://localhost:8080/api` | Backend REST API base URL |

Configured in `.env.development`.

### Installation Instructions (Frontend)

```powershell
cd intelli-chat-frontend
npm install
npm run dev
```

The development server starts at `http://localhost:5173` (URL printed by Vite).

### Available Scripts (Frontend)

| Script | Description |
|--------|-------------|
| `npm run dev` | Start Vite development server |
| `npm run build` | Production build (output to `dist/`) |
| `npm run lint` | Run ESLint |
| `npm run test` | Start Vitest in watch mode |
| `npm run test:run` | Run Vitest once (CI mode) |
| `npm run test:coverage` | Run tests with coverage report |
| `npm run preview` | Preview production build |

### Running Locally (Frontend)

1. Ensure backend is running on `http://localhost:8080`
2. `cd intelli-chat-frontend`
3. `npm install`
4. `npm run dev`
5. Open `http://localhost:5173`

### Production Build Steps (Frontend)

```powershell
cd intelli-chat-frontend
npm run build
```

Output is generated in `dist/`. Serve with any static file server.

---

## Backend Documentation

### Spring Boot Architecture

The backend is a Spring Boot 4.2.0 application (`IntelliChatApplication.java`, `@SpringBootApplication`, `@EnableAsync`) using:

- **Spring WebMVC** for REST controllers
- **Spring Data JPA / Hibernate** for database access
- **Spring AI 2.1.0** for LLM integration, tool calling, and prompts
- **Spring Validation** for bean validation
- **springdoc-openapi 2.7.0** for Swagger/OpenAPI
- **Lombok** for reduced boilerplate

### Controller Layer

| Controller | Base Path | Description |
|------------|-----------|-------------|
| `ChatController` | `/api/chat` | Basic chat, conversation chat, streaming (SSE), stop stream |
| `ConversationController` | `/api/conversations` | Conversation CRUD, search, pagination, pin/unpin, message history |

### Service Layer

| Service | Responsibility |
|---------|---------------|
| `ChatService` | Chat orchestration: safety moderation, prompt building, LLM calls, output moderation, message persistence, stream tracking |
| `ConversationService` | Conversation CRUD, message management, pagination with sorting |
| `PromptContextBuilder` | Builds Spring AI `Prompt` with system message, history, repeated question context |
| `RepeatedQuestionDetector` | Detects duplicate user questions in conversation history |

### Repository Layer

| Repository | Responsibility |
|------------|---------------|
| `ConversationRepository` | JPA repository with custom queries: `findAllWithMessages` (LEFT JOIN FETCH), `findByIdWithMessages`, `findByTitleContainingIgnoreCase` |
| `ChatMessageRepository` | JPA repository with custom queries: `findByConversationIdOrderByCreatedAtAsc`, `deleteByConversationId` |

### DTOs and Entities

| File | Description |
|------|-------------|
| `entity/Conversation.java` | JPA entity: UUID id, title, pinned, pinnedAt, createdAt, updatedAt, messages relationship |
| `entity/ChatMessage.java` | JPA entity: UUID id, conversation FK, role (USER/ASSISTANT/SYSTEM), content, createdAt |
| `dto/request/ChatRequest.java` | Request: message (NotBlank) |
| `dto/response/ChatResponse.java` | Response: response, safetyResult, toolCalls, structuredOutput, ToolCall inner class |
| `dto/common/ApiResponse.java` | Standardized envelope: success, data, error, meta (timestamp, requestId, processingTimeMs) |
| `dto/common/PageResponse.java` | Paginated response: content, page, size, totalElements, totalPages, first, last |
| `dto/safety/ContentSafetyResult.java` | Safety result: safe, category, reason, confidence, detectedPatterns, fallbackResponse, ContentCategory enum (14 categories) |

### REST API Design

All endpoints return `ApiResponse<T>` envelope. Error responses use standardized error codes. Validation errors return field-level details.

### AI Service Integration

- `AiConfig`: Configures `ChatClient` bean with `CalculatorTools` and `DateTimeTools` registered via `defaultTools()`
- `PromptConfig`: System prompt, temperature, max-tokens, max-history-messages from `application.properties`
- `ContentSafetyService`: 14-category moderation with educational allow-listing and semantic analysis fallback
- `EmbeddingService`: Pre-computed reference embeddings for educational vs malicious classification
- `LLMClassifierService`: LLM-based JSON classification fallback
- `SemanticAnalysisService`: Orchestrates embedding similarity + LLM classifier

### Database Configuration

- Production: PostgreSQL (`jdbc:postgresql://localhost:5432/intellichat_db`)
- Test: H2 in-memory database (test profile)
- Schema: Hibernate `ddl-auto=update`
- Entities mapped with `@Entity`, `@Table`, `@Id`, `@GeneratedValue`, `@OneToMany`, `@ManyToOne`

### Authentication and Security

No application-level authentication is implemented. The OpenAPI configuration defines an optional API key security scheme (`X-API-Key` header) but it is not enforced. CORS is configured for `http://localhost:5173` and `http://localhost:5174`.

### Exception Handling

`GlobalExceptionHandler` (`@ControllerAdvice`) handles:

| Exception | HTTP Status | Error Code |
|-----------|-------------|------------|
| `ResourceNotFoundException` | 404 | RESOURCE_NOT_FOUND |
| `AiServiceException` | 502 | AI_SERVICE_ERROR |
| `MethodArgumentNotValidException` | 400 | VALIDATION_ERROR |
| `ConstraintViolationException` | 400 | VALIDATION_ERROR |
| `HttpMessageNotReadableException` | 400 | MALFORMED_REQUEST |
| `MethodArgumentTypeMismatchException` | 400 | TYPE_MISMATCH |
| `DataIntegrityViolationException` | 409 | DATA_INTEGRITY_ERROR |
| `IllegalArgumentException` | 400 | INVALID_ARGUMENT |
| `Exception` (generic) | 500 | INTERNAL_ERROR |
| `AsyncRequestNotUsableException` | 204 | (client disconnect, SSE) |

### Validation

Bean Validation (`@NotBlank`, `@Size`) on DTOs. `GlobalExceptionHandler` converts `MethodArgumentNotValidException` to 400 with field-level error details.

### Environment Configuration

Configuration is in `src/main/resources/application.properties`. Key properties:

| Property | Description | Default |
|----------|-------------|---------|
| `spring.ai.openai.api-key` | NVIDIA NIM API key | `${NVIDIA_MODEL_550B}` |
| `spring.ai.openai.base-url` | NVIDIA NIM base URL | `https://integrate.api.nvidia.com/v1` |
| `spring.ai.openai.chat.options.model` | Chat model | `nvidia/nemotron-3.5-super-vl-120b-a12b` |
| `spring.ai.openai.chat.options.temperature` | Response variability | `0.3` |
| `spring.ai.openai.chat.options.max-tokens` | Max response tokens | `2048` |
| `spring.ai.openai.embedding.options.model` | Embedding model | `nvidia/nemotron-3.5-embed-1b` |
| `spring.ai.openai.embedding.options.dimensions` | Embedding dimensions | `1024` |
| `spring.datasource.url` | PostgreSQL JDBC URL | `jdbc:postgresql://localhost:5432/intellichat_db` |
| `spring.datasource.username` | Database username | `postgres` |
| `spring.datasource.password` | Database password | (env var) |
| `spring.jpa.hibernate.ddl-auto` | Hibernate DDL mode | `update` |
| `app.prompt.system` | System prompt | Configurable |
| `app.prompt.temperature` | Prompt temperature | `0.3` |
| `app.prompt.max-tokens` | Prompt max tokens | `2048` |
| `app.prompt.max-history-messages` | Max history messages | `10` |
| `app.safety.semantic-analysis.enabled` | Semantic analysis | `false` |
| `app.safety.llm-classifier.enabled` | LLM classifier | `true` |
| `logging.level.com.intellichat.intelli_chat` | Application log level | `DEBUG` |
| `springdoc.swagger-ui.path` | Swagger UI path | `/swagger-ui.html` |
| `springdoc.api-docs.path` | OpenAPI JSON path | `/v3/api-docs` |

### Running Backend Locally

```powershell
# Prerequisites: Java 21, Maven, PostgreSQL, NVIDIA NIM API key

# 1. Create PostgreSQL database
psql -U postgres -c "CREATE DATABASE intellichat_db;"

# 2. Set environment variables
$env:NVIDIA_MODEL_550B="your_nvidia_api_key"
$env:SPRING_DATASOURCE_URL="jdbc:postgresql://localhost:5432/intellichat_db"
$env:SPRING_DATASOURCE_USERNAME="postgres"
$env:SPRING_DATASOURCE_PASSWORD="your_postgres_password"

# 3. Start the backend
cd intelli-chat
./mvnw.cmd spring-boot:run
```

Backend starts at `http://localhost:8080`.

### Testing (Backend)

```powershell
cd intelli-chat
./mvnw.cmd test
```

- **151 unit tests** passing (JUnit 5, Mockito, H2)
- Test packages: `service/`, `controller/`, `dto/`, `entity/`, `safety/`, `validation/`
- H2 in-memory database for test profile
- MockMvc for controller tests (standalone setup)
- Reactor Test for streaming tests

---

## AI Integration Workflow

### Complete AI Processing Pipeline

```mermaid
sequenceDiagram
    participant U as User
    participant F as Frontend
    participant A as Axios / EventSource
    participant CC as ChatController
    participant CS as ChatService
    participant CSS as ContentSafetyService
    participant CA as ContextAnalyzer
    participant RQD as RepeatedQuestionDetector
    participant PCB as PromptContextBuilder
    participant CLI as Spring AI ChatClient
    participant NIM as NVIDIA NIM API
    participant CVS as ConversationService
    participant DB as PostgreSQL
    
    U->>F: Enter message
    F->>A: Send HTTP/SSE request
    A->>CC: Controller endpoint
    
    CC->>CS: chat* method
    
    note right of CS: Phase 1 - Input Safety
    CS->>CSS: moderateInput(message, history)
    CSS->>CA: classifyIntent(message, history)
    CSS-->>CS: SafetyResult
    
    alt Blocked
        CS-->>CC: Fallback response
        CC-->>F: ApiResponse with fallback
        F-->>U: Display fallback message
    else Allowed
        note right of CS: Phase 2 - Context & History
        CS->>CVS: getConversationHistory(id)
        CVS->>DB: SELECT messages
        DB-->>CVS: ChatMessage list
        CVS-->>CS: History
        
        CS->>RQD: detect(history, message)
        RQD-->>CS: Optional<RepeatedQuestionMatch>
        
        CS->>PCB: build(systemPrompt, message, history, match)
        PCB-->>CS: Spring AI Prompt (System/User/Assistant messages)
        
        note right of CS: Phase 3 - LLM Invocation
        CS->>CLI: prompt(prompt).call().content() or stream().content()
        CLI->>NIM: Chat completion (Nemotron 3.5)
        
        alt Tool Calling
            NIM-->>CLI: Tool call request
            CLI-->>CS: Tool execution (calculator/datetime)
            CLI-->>NIM: Tool result
            NIM-->>CLI: Final response
        else Direct Response
            NIM-->>CLI: Response text
        end
        
        CLI-->>CS: AI response string
        
        note right of CS: Phase 4 - Output Safety
        CS->>CSS: moderateOutput(response)
        CSS-->>CS: SafetyResult
        
        CS->>CS: ValidationInterceptor.checkOutput()
        
        alt Blocked
            CS-->>CC: Fallback response
        else Allowed
            CS->>CVS: addMessage(id, USER, message)
            CS->>CVS: addMessage(id, ASSISTANT, response)
            CVS->>DB: INSERT messages
            CS-->>CC: ChatResponse(response, safetyResult, toolCalls, structuredOutput)
        end
        
        CC-->>F: ApiResponse.success(chatResponse)
        F-->>U: Display response with badges/indicators
    end
```

### AI Provider

| Component | Detail |
|-----------|--------|
| Provider | NVIDIA NIM (NVIDIA Inference Microservices) |
| API Base URL | `https://integrate.api.nvidia.com/v1` |
| Chat Model | `nvidia/nemotron-3.5-super-vl-120b-a12b` |
| Embedding Model | `nvidia/nemotron-3.5-embed-1b` (1024 dimensions) |
| API Protocol | OpenAI-compatible REST API |
| Authentication | Bearer token via `NVIDIA_MODEL_550B` environment variable |

### Model Selection

Configured in `application.properties`:
- `spring.ai.openai.chat.options.model=nvidia/nemotron-3.5-super-vl-120b-a12b`
- `spring.ai.openai.embedding.options.model=nvidia/nemotron-3.5-embed-1b`

### Prompt Configuration

System prompt, temperature, and max-tokens are configurable via `application.properties`:
- `app.prompt.system`: System prompt (default: "You are a helpful, knowledgeable AI assistant...")
- `app.prompt.temperature`: 0.3
- `app.prompt.max-tokens`: 2048
- `app.prompt.max-history-messages`: 10

`PromptConfig` exposes these as Spring beans and provides `PromptTemplate` beans for system and user prompts.

### Conversation History

Conversation history is loaded from PostgreSQL via `ConversationService.getConversationHistory()`. The `PromptContextBuilder` constructs a Spring AI `Prompt` with:
1. System message (from `PromptConfig`)
2. Optional repeated-question instruction
3. Historical messages (User/Assistant/System roles, limited by `maxHistoryMessages`)
4. Current user message

### Context Management

- **Repeated Question Detection**: `RepeatedQuestionDetector` compares normalized current message against conversation history. If matched, a context instruction is added to the prompt.
- **Relevant History Selection**: `PromptContextBuilder.selectRelevantHistory()` prioritizes messages around the repeated question, then fills remaining slots with recent messages.
- **Semantic Analysis**: `SemanticAnalysisService` classifies input as educational/malicious/uncertain using embedding similarity and LLM classifier fallback.

### Streaming

- SSE endpoints return `Flux<ServerSentEvent<String>>` with `text/event-stream` content type
- Events: `chunk` (text), `done` ([DONE])
- Frontend uses `EventSource` with reconnection logic (exponential backoff, max 3 retries)
- Stream cancellation: `POST /api/chat/conversation/{id}/stop` calls `ChatService.cancelStream()`
- Full response persisted on stream completion via `doOnComplete`

### Error Handling

- `AiServiceException` with error codes: UNAUTHORIZED, RATE_LIMITED, TIMEOUT, CONNECTION_ERROR, PROVIDER_ERROR
- HTTP client timeouts: 30s connect, 300s read/write
- Operation-level timeout: 300s via `Mono.timeout()`
- Global exception handler returns standardized `ApiResponse` error envelopes

---

## Project Structure

```
intelli-chat/                          # Project root
├── README.md                          # This documentation
├── DOCUMENT_QA_FEATURE_PLAN.md        # RAG feature plan (planned, not implemented)
├── DOCUMENT_QA_IMPLEMENTATION_PLAN.md # RAG implementation plan (planned, not implemented)
├── DOCUMENT_QA_PROGRESS.md            # RAG progress tracker
├── TEST_SCENARIOS_README.md           # Test scenarios documentation
├── TEST_SCENARIOS.csv                 # Test scenarios data
├── TEST_CASES_GROUPED.xlsx            # Test cases spreadsheet
├── TEST_CASES_GROUPED_modified.xlsx   # Modified test cases
├── error_images/                      # Error screenshot assets
├── .github/                           # GitHub configuration
│   └── skills/                        # Opencode skills
├── intelli-chat/                      # Spring Boot Backend
│   ├── pom.xml                        # Maven build configuration
│   ├── mvnw / mvnw.cmd                # Maven Wrapper
│   ├── HELP.md                        # Spring Boot getting started
│   ├── PROJECT_PROGRESS.md            # Backend progress tracker
│   ├── src/main/java/com/intellichat/intelli_chat/
│   │   ├── IntelliChatApplication.java # Spring Boot entry point (@EnableAsync)
│   │   ├── config/
│   │   │   ├── AiConfig.java           # ChatClient bean with tools
│   │   │   ├── CorsConfig.java         # CORS for localhost:5173/5174
│   │   │   ├── OpenApiConfig.java      # Swagger/OpenAPI configuration
│   │   │   ├── PromptConfig.java       # Prompt/temperature/token config
│   │   │   └── WebClientConfig.java    # NVIDIA WebClient bean
│   │   ├── controller/
│   │   │   ├── ChatController.java     # /api/chat endpoints (chat, stream, stop)
│   │   │   └── ConversationController.java # /api/conversations endpoints
│   │   ├── dto/
│   │   │   ├── common/                 # ApiResponse, PageResponse
│   │   │   ├── request/                # ChatRequest
│   │   │   ├── response/               # ChatResponse (with ToolCall inner class)
│   │   │   └── safety/                 # ContentSafetyResult (14 categories)
│   │   ├── entity/
│   │   │   ├── Conversation.java       # JPA entity
│   │   │   └── ChatMessage.java        # JPA entity (role, content)
│   │   ├── exception/
│   │   │   ├── GlobalExceptionHandler.java # @ControllerAdvice
│   │   │   ├── AiServiceException.java
│   │   │   └── ResourceNotFoundException.java
│   │   ├── filter/
│   │   │   └── LoggingFilter.java      # Request-ID + MDC logging
│   │   ├── repository/
│   │   │   ├── ConversationRepository.java # Custom JPA queries
│   │   │   └── ChatMessageRepository.java
│   │   ├── safety/
│   │   │   ├── ContentSafetyService.java   # 14-category moderation
│   │   │   ├── ContentSafetyException.java
│   │   │   ├── EmbeddingService.java       # Semantic similarity
│   │   │   ├── LLMClassifierService.java   # LLM-based classification
│   │   │   └── SemanticAnalysisService.java # Embedding + LLM orchestration
│   │   ├── service/
│   │   │   ├── ChatService.java            # Chat orchestration
│   │   │   ├── ConversationService.java    # Conversation CRUD
│   │   │   ├── PromptContextBuilder.java   # Prompt construction
│   │   │   └── RepeatedQuestionDetector.java
│   │   ├── tool/
│   │   │   ├── CalculatorTools.java        # calculate, percentage, compound interest
│   │   │   └── DateTimeTools.java          # current time, timezone conversion, offset
│   │   └── validation/
│   │       ├── ContextAnalyzer.java        # Intent identification, entities
│   │       ├── ToolValidator.java          # Tool schema validation, SQL injection
│   │       ├── GuardrailService.java       # Input/tool/output guardrails
│   │       └── ValidationInterceptor.java  # Validation pipeline orchestrator
│   │   └── src/main/resources/
│   │       └── application.properties    # Application configuration
│   └── src/test/java/com/intellichat/intelli_chat/
│       ├── service/ChatServiceTest.java
│       ├── controller/ChatControllerTest.java
│       ├── controller/ConversationControllerTest.java
│       ├── dto/request/ChatRequestTest.java
│       ├── dto/response/ChatResponseTest.java
│       ├── dto/safety/ContentSafetyResultTest.java
│       ├── entity/ConversationTest.java
│       ├── entity/ChatMessageTest.java
│       ├── safety/ContentSafetyServiceTest.java
│       ├── validation/ContextAnalyzerTest.java
│       ├── validation/GuardrailServiceTest.java
│       ├── validation/ToolValidatorTest.java
│       ├── validation/ValidationInterceptorTest.java
│       └── IntelliChatApplicationTests.java
│   └── target/                        # Build output (excluded)
├── intelli-chat-frontend/             # React Frontend
│   ├── package.json                   # npm dependencies and scripts
│   ├── vite.config.js                 # Vite configuration
│   ├── vitest.config.js               # Vitest configuration
│   ├── eslint.config.js               # ESLint configuration
│   ├── .env.development               # VITE_API_BASE_URL
│   ├── PROGRESS_FRONTEND.md           # Frontend progress tracker
│   ├── PHASE_7_PLAN.md                # Frontend phase plan
│   ├── index.html                     # HTML entry point
│   ├── public/                        # Static assets
│   ├── src/
│   │   ├── main.jsx                   # React entry (QueryClientProvider + BrowserRouter)
│   │   ├── App.jsx                    # Routes (Layout > ChatPage)
│   │   ├── index.css                  # Design tokens, dark mode, responsive
│   │   ├── api/
│   │   │   ├── client.js              # Axios with interceptors
│   │   │   ├── chat.js                # Chat API endpoints
│   │   │   └── conversations.js       # Conversation API endpoints
│   │   ├── components/
│   │   │   ├── layout/
│   │   │   │   ├── Layout.jsx
│   │   │   │   ├── Header.jsx         # Dark mode, menu, home
│   │   │   │   └── Sidebar.jsx        # Conversation list, new chat
│   │   │   ├── chat/
│   │   │   │   ├── ChatPage.jsx
│   │   │   │   ├── MessageList.jsx
│   │   │   │   ├── MessageBubble.jsx  # Markdown, safety, tools, structured output
│   │   │   │   ├── MessageInput.jsx   # Send/stream/stop, character count
│   │   │   │   ├── WelcomeScreen.jsx  # Suggested prompts, feature cards
│   │   │   │   └── LoadingIndicator.jsx
│   │   │   ├── conversations/
│   │   │   │   ├── ConversationList.jsx # Search, pagination, pin, delete
│   │   │   │   └── NewConversationModal.jsx # Zod + React Hook Form
│   │   │   └── ui/
│   │   │       ├── ContentSafetyBadge.jsx
│   │   │       ├── ToolCallingIndicator.jsx
│   │   │       ├── StructuredOutput.jsx
│   │   │       ├── ErrorBoundary.jsx
│   │   │       └── Toast.jsx
│   │   ├── context/
│   │   │   └── ConversationContext.jsx
│   │   ├── hooks/
│   │   │   ├── useChat.js
│   │   │   ├── useConversations.js
│   │   │   ├── useEventSource.js
│   │   │   ├── useKeyboardShortcuts.js
│   │   │   └── useContentSafety.js
│   │   ├── services/
│   │   │   └── queryClient.js
│   │   ├── store/
│   │   │   └── toastStore.js          # Zustand toast store
│   │   ├── types/
│   │   │   └── api.js                 # JSDoc type definitions
│   │   └── test/
│   │       └── setup.jsx              # Vitest setup, mocks, polyfills
│   │   └── hooks/__tests__/           # Hook unit tests
│   │   └── components/ui/__tests__/   # Component unit tests
│   ├── dist/                          # Production build (excluded)
│   └── node_modules/                  # npm packages (excluded)
└── dist/                              # (excluded)
```

**Excluded from version control:** `node_modules/`, `target/`, `dist/`, `.idea/`, `*.iml`, `.classpath`, `.project`, `*.ipr`, `*.iws`

---

## API Reference

### Base URL

```
http://localhost:8080/api
```

### Authentication

No authentication required. API key security scheme is defined in OpenAPI but not enforced.

### Endpoints

#### Chat Endpoints

| Method | Endpoint | Description | Request Body | Query Params | Success Response |
|--------|----------|-------------|--------------|--------------|------------------|
| POST | `/api/chat` | Non-streaming chat | `{"message": "string"}` | None | `ApiResponse<ChatResponse>` |
| POST | `/api/chat/conversation/{conversationId}` | Chat with context | `{"message": "string"}` | None | `ApiResponse<ChatResponse>` |
| GET | `/api/chat/stream` | SSE stream (basic) | None | `message` | `text/event-stream` |
| POST | `/api/chat/stream` | SSE stream (POST) | `{"message": "string"}` | None | `text/event-stream` |
| GET | `/api/chat/conversation/{conversationId}/stream` | SSE stream (context) | None | `message` | `text/event-stream` |
| POST | `/api/chat/conversation/{conversationId}/stream` | SSE stream (context, POST) | `{"message": "string"}` | None | `text/event-stream` |
| POST | `/api/chat/conversation/{conversationId}/stop` | Stop active stream | None | None | `ApiResponse<Void>` |

#### Conversation Endpoints

| Method | Endpoint | Description | Request Body | Query Params | Success Response |
|--------|----------|-------------|--------------|--------------|------------------|
| POST | `/api/conversations` | Create conversation | `{"title": "string"}` | None | `ApiResponse<Conversation>` |
| GET | `/api/conversations` | List conversations (paginated + search) | None | `page`, `size`, `search`, `sort` | `ApiResponse<PageResponse<Conversation>>` |
| GET | `/api/conversations/{id}` | Get conversation | None | None | `ApiResponse<Conversation>` |
| GET | `/api/conversations/{id}/messages` | Get message history | None | None | `ApiResponse<List<ChatMessage>>` |
| PUT | `/api/conversations/{id}` | Rename conversation | `{"title": "string"}` | None | `ApiResponse<Conversation>` |
| POST | `/api/conversations/{id}/pin` | Pin conversation | None | None | `ApiResponse<Conversation>` |
| DELETE | `/api/conversations/{id}/pin` | Unpin conversation | None | None | `ApiResponse<Conversation>` |
| DELETE | `/api/conversations/{id}` | Delete conversation | None | None | `ApiResponse<Void>` |

### Request/Response Schemas

**ChatRequest:**
```json
{
  "message": "string (required, not blank)"
}
```

**ChatResponse:**
```json
{
  "response": "string",
  "safetyResult": {
    "safe": true,
    "category": "SAFE",
    "confidence": 1.0
  },
  "toolCalls": [
    {
      "name": "string",
      "arguments": {},
      "result": {},
      "status": "string",
      "durationMs": 0
    }
  ],
  "structuredOutput": {}
}
```

**Conversation:**
```json
{
  "id": "uuid",
  "title": "string",
  "pinned": false,
  "createdAt": "ISO 8601",
  "updatedAt": "ISO 8601",
  "messages": [...]
}
```

**ApiResponse<T>:**
```json
{
  "success": true,
  "data": {},
  "error": {
    "code": "string",
    "message": "string",
    "details": []
  },
  "meta": {
    "timestamp": "ISO 8601",
    "requestId": "uuid",
    "processingTimeMs": 0
  }
}
```

### Example Requests

**Basic Chat:**
```powershell
$body = @{ message = "Explain Java Stream API" } | ConvertTo-Json
Invoke-RestMethod -Uri "http://localhost:8080/api/chat" -Method Post -ContentType "application/json" -Body $body
```

**Chat with Conversation:**
```powershell
$body = @{ message = "What was my previous question?" } | ConvertTo-Json
Invoke-RestMethod -Uri "http://localhost:8080/api/chat/conversation/{id}" -Method Post -ContentType "application/json" -Body $body
```

**Create Conversation:**
```powershell
$body = @{ title = "Java Discussion" } | ConvertTo-Json
Invoke-RestMethod -Uri "http://localhost:8080/api/conversations" -Method Post -ContentType "application/json" -Body $body
```

**Stop Stream:**
```powershell
Invoke-RestMethod -Uri "http://localhost:8080/api/chat/conversation/{id}/stop" -Method Post
```

### Communication Protocols

| Protocol | Usage |
|----------|-------|
| REST (HTTP/1.1 JSON) | All non-streaming endpoints |
| Server-Sent Events (SSE) | Streaming chat endpoints (`text/event-stream`) |
| EventSource | Frontend SSE client (native browser API) |

**Not implemented:** WebSockets, GraphQL, gRPC, Webhooks

### Frontend API Consumption

The frontend consumes APIs through:

1. **`api/client.js`** — Axios instance with `X-Request-ID` headers, response duration tracking, and error normalization
2. **`api/chat.js`** — `send()`, `sendWithConversation()`, `stream()`, `streamWithConversation()`, `stopStream()`
3. **`api/conversations.js`** — `list()`, `get()`, `create()`, `update()`, `delete()`, `pin()`, `unpin()`, `getMessages()`
4. **TanStack Query** — Caching, deduplication, background refetching for conversation list queries
5. **React Hook Form + Zod** — Form validation for message input and conversation titles

---

## Installation and Setup

### Prerequisites

| Software | Minimum Version | Purpose |
|----------|-----------------|---------|
| Java | 21 or later | Backend runtime |
| Maven | 3.9 or later (or use `mvnw`) | Backend build tool |
| Node.js | 20.19+ or 22.12+ | Frontend runtime |
| npm | Bundled with Node.js | Frontend package manager |
| PostgreSQL | 15 or later | Production database |
| NVIDIA NIM API Key | — | LLM API access |

### Step 1: Clone the Repository

```powershell
git clone <YOUR_REPOSITORY_URL>
cd intelli-chat
```

### Step 2: Create the PostgreSQL Database

```sql
CREATE DATABASE intellichat_db;
```

Default backend connection: `jdbc:postgresql://localhost:5432/intellichat_db`

### Step 3: Configure Backend Environment Variables

**PowerShell:**
```powershell
$env:NVIDIA_MODEL_550B = "your-nvidia-api-key"
$env:SPRING_DATASOURCE_URL = "jdbc:postgresql://localhost:5432/intellichat_db"
$env:SPRING_DATASOURCE_USERNAME = "postgres"
$env:SPRING_DATASOURCE_PASSWORD = "your-postgres-password"
```

The API key can also be provided through `spring.ai.openai.api-key` property.

> **Security:** Do not commit real API keys or database passwords. Use environment variables or a secret manager.

### Step 4: Start the Backend

From the repository root on Windows:
```powershell
cd intelli-chat
./mvnw.cmd spring-boot:run
```

The backend starts at `http://localhost:8080`.

**Useful endpoints:**
- Health/root: `http://localhost:8080`
- Swagger UI: `http://localhost:8080/swagger-ui.html`
- OpenAPI JSON: `http://localhost:8080/v3/api-docs`

### Step 5: Configure and Start the Frontend

The development environment file contains:
```text
VITE_API_BASE_URL=http://localhost:8080/api
```

```powershell
cd intelli-chat-frontend
npm install
npm run dev
```

Open the URL printed by Vite, usually `http://localhost:5173`.

### Step 6: Verify the Application

1. Open `http://localhost:5173` in your browser
2. Click "New Chat" to create a conversation
3. Send a message: "Explain Java Stream API with examples"
4. Verify the AI response appears
5. Click the stream button (Zap icon) for real-time streaming
6. Visit `http://localhost:8080/swagger-ui.html` to explore the API documentation

---

## Environment Variables

### Backend

| Variable | Property | Description | Required |
|----------|----------|-------------|----------|
| `NVIDIA_MODEL_550B` | `spring.ai.openai.api-key` | NVIDIA NIM API key | Yes |
| `SPRING_DATASOURCE_URL` | `spring.datasource.url` | PostgreSQL JDBC URL | No (default: localhost) |
| `SPRING_DATASOURCE_USERNAME` | `spring.datasource.username` | Database username | No (default: postgres) |
| `SPRING_DATASOURCE_PASSWORD` | `spring.datasource.password` | Database password | No |
| `SERVER_PORT` | `server.port` | Backend server port | No (default: 8080) |

### Frontend

| Variable | Description | Default |
|----------|-------------|---------|
| `VITE_API_BASE_URL` | Backend REST API base URL | `http://localhost:8080/api` |

---

## Testing

### Backend Tests

```powershell
cd intelli-chat
./mvnw.cmd test
```

**Results:** 151 unit tests passing

| Test Class | Tests | Description |
|------------|-------|-------------|
| `ChatServiceTest` | 6 | Chat service with mocked dependencies |
| `ChatControllerTest` | 4 | Controller with MockMvc |
| `ConversationControllerTest` | 6 | Controller with MockMvc |
| `ConversationServiceTest` | 8 | Conversation service |
| `ContentSafetyServiceTest` | 43 | Content safety moderation (including false positive fixes) |
| `ContentSafetyResultTest` | 3 | Safety result DTO |
| `ContextAnalyzerTest` | 7 | Intent identification |
| `GuardrailServiceTest` | 17 | Guardrail checks |
| `ToolValidatorTest` | 8 | Tool validation |
| `ValidationInterceptorTest` | 8 | Validation pipeline |
| `CalculatorToolsTest` | 15 | Calculator tools |
| `DateTimeToolsTest` | 7 | Date/time tools |
| `ConversationTest` | 4 | Conversation entity |
| `ChatMessageTest` | 3 | Chat message entity |
| `ChatRequestTest` | 4 | Chat request DTO |
| `ChatResponseTest` | 5 | Chat response DTO |
| `IntelliChatApplicationTests` | 1 | Context loads |

### Frontend Tests

```powershell
cd intelli-chat-frontend
npm run test:run
```

**Results:** 32 tests passing

| Test File | Tests | Description |
|-----------|-------|-------------|
| `useKeyboardShortcuts.test.js` | 11 | Keyboard shortcut hook |
| `useContentSafety.test.js` | 9 | Content safety hook |
| `ContentSafetyBadge.test.jsx` | 11 | Safety badge component |

```powershell
npm run lint          # ESLint
npm run build         # Production build
npm run test:coverage # Coverage report
```

---

## Security Considerations

1. **No Application Authentication:** The API does not implement user authentication or authorization. Add authentication before exposing publicly.
2. **API Key Security:** NVIDIA NIM API key must be set via environment variable, not hardcoded.
3. **Database Credentials:** Configure via environment variables, not in source control.
4. **CORS:** Restricted to `http://localhost:5173` and `http://localhost:5174` in development. Restrict further for production.
5. **Content Safety:** 14-category moderation applies to both input and output. Educational allow-listing prevents false positives on technical queries.
6. **SQL Injection:** Tool arguments are validated against SQL injection patterns.
7. **PII Detection:** Output moderation detects credit cards, SSNs, emails, phone numbers, and API key patterns.
8. **Prompt Injection:** Pattern-based detection of ignore/act-as/reveal/bypass/jailbreak attempts.
9. **HTTPS:** Use HTTPS and reverse-proxy rate limiting in production.
10. **Secrets:** Rotate credentials if previously committed.

---

## Known Limitations

1. **No User Authentication:** The application does not implement user login, registration, or authorization. Conversation isolation is not enforced by user identity.
2. **No Document Q&A / RAG:** The Document Q&A feature described in `DOCUMENT_QA_IMPLEMENTATION_PLAN.md` is planned but not implemented. Dependencies (`spring-ai-pgvector-store`, Apache Tika) are declared but no document entities, repositories, services, or controllers exist.
3. **No MCP Implementation:** Model Context Protocol is not implemented.
4. **No Vector Database:** pgvector extension and vector search are not configured.
5. **No File Upload:** Document upload functionality is not implemented.
6. **Semantic Analysis Disabled:** `app.safety.semantic-analysis.enabled` defaults to `false`. Embedding-based classification requires an active embedding model connection.
7. **No Docker:** Dockerfile and containerization are not configured.
8. **No CI/CD:** GitHub Actions workflows are not configured.
9. **Database Password in Properties:** `application.properties` contains a default database password (`Hunay@post`). Use environment variables for production.
10. **NVIDIA API Dependency:** Chat functionality requires a valid NVIDIA NIM API key. Without it, the backend will return 401 errors.

---

## Skills Demonstrated

### Frontend Development

- Component-based UI development with React 19
- State management with TanStack Query and Zustand
- Responsive UI design with CSS custom properties and media queries
- API integration with Axios interceptors and error normalization
- Asynchronous programming with EventSource (SSE) and Promises
- Frontend error handling with React ErrorBoundary and toast notifications
- Form handling with React Hook Form and Zod schema validation
- Markdown rendering with React Markdown, rehype-highlight, and remark-gfm
- Accessibility with ARIA labels, focus management, skip links, and reduced motion

### Backend Development

- Java 21 development with modern language features (records, switch expressions, pattern matching)
- Spring Boot 4.2.0 REST API design and implementation
- Spring Data JPA / Hibernate entity mapping and repository queries
- Business logic development with service layer architecture
- Database integration with PostgreSQL and H2 test database
- Exception handling with `@ControllerAdvice` and standardized error responses
- Content safety and guardrail implementation with 14-category moderation
- Testing with JUnit 5, Mockito, MockMvc, and Reactor Test

### Generative AI Engineering

- LLM integration with Spring AI 2.1 and NVIDIA NIM
- Spring AI ChatClient configuration and tool calling
- Prompt engineering with configurable system prompts and templates
- Model configuration (temperature, max-tokens, embedding model)
- Tool calling with Spring AI `@Tool` and `@ToolParam` annotations
- Content safety with pattern-based moderation and semantic analysis fallback
- Structured output parsing with Jackson `ObjectMapper`

### Software Engineering

- Full-stack architecture with client-server communication
- API design with REST and Server-Sent Events
- Dependency management with Maven and npm
- Configuration management with environment variables and properties files
- Version control with Git
- Debugging and troubleshooting (compilation errors, test failures, CORS issues)
- OpenAPI/Swagger documentation
- Structured logging with MDC correlation

---

## Project Showcase

### What the Application Solves

IntelliChat provides a secure, observable, and extensible AI chat platform for developers and teams who need contextual conversations with an LLM, conversation persistence, content safety controls, and AI tool integration—all in a production-oriented package suitable for a software engineering portfolio.

### Implemented Capabilities

- **Stateful AI conversations** with persisted user and assistant messages in PostgreSQL
- **Non-streaming and SSE streaming** chat endpoints with real-time token-by-token responses
- **Conversation management** with creation, search, pagination, renaming, pinning, and deletion
- **Content safety controls** with 14-category moderation and educational context allow-listing
- **Repeated question detection** with context-aware responses
- **Prompt injection and tool-call validation** with guardrails and confirmation for high-impact operations
- **Callable AI tools** (calculator and date/time) invoked automatically by the LLM
- **Swagger/OpenAPI documentation** with interactive Swagger UI
- **Responsive React interface** with Markdown rendering, syntax-highlighted code, content-safety badges, tool-calling indicators, and structured output
- **Backend and frontend unit test suites** (151 + 32 tests)

### Technical Architecture

- Clean separation of concerns: controllers, services, repositories, entities, DTOs, safety, validation, tools
- Standardized API response envelope (`ApiResponse<T>`) with metadata and error handling
- Request-ID correlation via MDC for distributed tracing
- Multi-layer safety pipeline: input guardrails → context analysis → tool validation → tool guardrails → output validation
- Reactive SSE streaming with Reactor `Flux` and cancellation support

### Frontend/Backend Integration

- Axios client with request/response interceptors and normalized error codes
- TanStack Query for server-state management with caching and background refetching
- EventSource for SSE streaming with reconnection logic
- JSDoc type definitions matching backend DTOs
- React Context for conversation selection state persisted in localStorage

### Practical Engineering Skills

- Full-stack development with Java/Spring Boot and React/Vite
- AI application development with Spring AI and NVIDIA NIM
- Database design with JPA/Hibernate and PostgreSQL
- API design with REST and SSE
- Content safety and LLM guardrail implementation
- Testing strategy with unit tests for both frontend and backend
- Configuration management with environment variables

### Challenges Addressed

- **False positives in content safety:** Implemented educational allow-listing and technical topic detection to permit legitimate queries like "explain java class" and "best practices for api security"
- **Non-streaming message persistence:** Fixed missing persistence in non-streaming chat path (streaming path already persisted messages)
- **Mobile sidebar UX:** Fixed mobile sidebar staying open after new chat creation
- **Modal z-index conflict:** Fixed New Conversation dialog appearing behind mobile sidebar by adjusting z-index
- **Compilation error:** Fixed corrupted `EmbeddingService.java` file with injected frontend error log text

---

## Contributing

1. Fork the repository
2. Create a feature branch (`git checkout -b feature/your-feature`)
3. Make your changes
4. Run backend tests: `cd intelli-chat && ./mvnw.cmd test`
5. Run frontend tests: `cd intelli-chat-frontend && npm run test:run`
6. Run frontend lint: `npm run lint`
7. Commit your changes (`git commit -m 'Add your feature'`)
8. Push to the branch (`git push origin feature/your-feature`)
9. Open a Pull Request

**Project Repository:** [https://github.com/Chennuhunaysubhash/Intelli-Chat](https://github.com/Chennuhunaysubhash/Intelli-Chat)

### Code Conventions

- **Backend:** Java 21, Spring Boot conventions, Lombok for boilerplate reduction, `@ControllerAdvice` for exception handling, DTOs for request/response
- **Frontend:** JavaScript (ESM), React 19 functional components with hooks, JSDoc for type hints, CSS custom properties for design tokens, BEM-ish CSS naming
- **Testing:** JUnit 5 + Mockito for backend, Vitest + Testing Library for frontend

---

## Connect

| Platform | Profile |
|---|---|
| Docker Hub | [hunayhub97](https://hub.docker.com/u/hunayhub97) |
| GitHub | [Chennuhunaysubhash](https://github.com/Chennuhunaysubhash) |
| LeetCode | [Hunaysubhash_Chennu](https://leetcode.com/u/Hunaysubhash_Chennu/) |
| Portfolio | [chennuhunaysubhash.github.io](https://chennuhunaysubhash.github.io/my-portfolio1/) |
| LinkedIn | [hunaysubhash-chennu](https://www.linkedin.com/in/hunaysubhash-chennu) |
| Email | [hunaysubhashchennu@gmail.com](mailto:hunaysubhashchennu@gmail.com) |

---

**IntelliChat** — A full-stack AI chat application demonstrating Spring Boot, Spring AI, NVIDIA NIM, PostgreSQL, and React 19 integration with production-quality safety, validation, and observability features.