/**
 * @typedef {Object} ApiMeta
 * @property {string} timestamp - ISO 8601 timestamp
 * @property {string} requestId - Unique request identifier
 * @property {number} processingTimeMs - Processing time in milliseconds
 */

/**
 * @typedef {Object} ApiError
 * @property {string} code - Error code (e.g., VALIDATION_ERROR, NOT_FOUND, SERVER_ERROR)
 * @property {string} message - Human-readable error message
 * @property {Array} [details] - Additional error details
 */

/**
 * @typedef {Object} ApiResponse
 * @property {boolean} success - Whether the request succeeded
 * @property {*} [data] - Response data (type varies by endpoint)
 * @property {ApiError} [error] - Error information if success is false
 * @property {ApiMeta} [meta] - Response metadata
 */

/**
 * @typedef {Object} ChatRequest
 * @property {string} message - User message
 */

/**
 * @typedef {Object} ContentSafetyResult
 * @property {boolean} safe - Whether content is safe
 * @property {string} category - Safety category (SAFE, SEXUAL_EXPLICIT, etc.)
 * @property {string} [reason] - Reason for classification
 * @property {number} [confidence] - Confidence score (0-1)
 * @property {string[]} [detectedPatterns] - Patterns that triggered classification
 * @property {string} [fallbackResponse] - Fallback response for blocked content
 */

/**
 * @typedef {Object} ToolCall
 * @property {string} name - Tool name (e.g., get_current_time, calculate)
 * @property {Object} arguments - Tool arguments
 * @property {*} [result] - Tool execution result
 * @property {string} [error] - Error message if tool failed
 * @property {string} [status] - Tool status (pending, running, completed, failed)
 * @property {number} [durationMs] - Execution duration in milliseconds
 */

/**
 * @typedef {Object} ChatResponse
 * @property {string} response - AI-generated response text
 * @property {ContentSafetyResult} [safetyResult] - Content safety classification result
 * @property {ToolCall[]} [toolCalls] - Tool execution metadata
 * @property {Object} [structuredOutput] - Parsed structured output (JSON)
 */

/**
 * @typedef {Object} ChatMessage
 * @property {string} id - Message UUID
 * @property {string} role - Message role (USER, ASSISTANT, SYSTEM)
 * @property {string} content - Message content
 * @property {string} createdAt - ISO 8601 timestamp
 * @property {ContentSafetyResult} [safetyResult] - Content safety result for this message
 * @property {ToolCall[]} [toolCalls] - Tool calls for this message
 * @property {Object} [structuredOutput] - Structured output for this message
 */

/**
 * @typedef {Object} Conversation
 * @property {string} id - Conversation UUID
 * @property {string} title - Conversation title
 * @property {ChatMessage[]} [messages] - Conversation messages (when fetched with messages)
 * @property {string} createdAt - ISO 8601 timestamp
 * @property {string} updatedAt - ISO 8601 timestamp
 * @property {boolean} [pinned] - Whether conversation is pinned
 * @property {string} [pinnedAt] - ISO 8601 timestamp when pinned
 */

/**
 * @typedef {Object} CreateConversationRequest
 * @property {string} title - Conversation title
 */

/**
 * @typedef {Object} UpdateConversationRequest
 * @property {string} title - New conversation title
 */

/**
 * @typedef {Object} PageResponse
 * @property {Array} content - Page content
 * @property {number} page - Page number (0-indexed)
 * @property {number} size - Page size
 * @property {number} totalElements - Total elements
 * @property {number} totalPages - Total pages
 * @property {boolean} first - Whether this is the first page
 * @property {boolean} last - Whether this is the last page
 */