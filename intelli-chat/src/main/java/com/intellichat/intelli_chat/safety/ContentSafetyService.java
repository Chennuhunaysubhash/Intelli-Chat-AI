package com.intellichat.intelli_chat.safety;

import com.intellichat.intelli_chat.dto.safety.ContentSafetyResult;
import com.intellichat.intelli_chat.entity.ChatMessage;
import com.intellichat.intelli_chat.validation.ContextAnalyzer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class ContentSafetyService {

    private static final Logger log = LoggerFactory.getLogger(ContentSafetyService.class);

    private final ContextAnalyzer contextAnalyzer;
    private final SemanticAnalysisService semanticAnalysisService;

    @Value("${app.safety.semantic-analysis.enabled:true}")
    private boolean semanticAnalysisEnabled;

    public ContentSafetyService(ContextAnalyzer contextAnalyzer, SemanticAnalysisService semanticAnalysisService) {
        this.contextAnalyzer = contextAnalyzer;
        this.semanticAnalysisService = semanticAnalysisService;
    }

    // Phase 1: Educational Allow-List Patterns - checked FIRST before any rule matching
    // These are SPECIFIC educational phrases that strongly indicate legitimate intent
    // Avoid single words that appear in both educational and malicious contexts
    private static final Set<String> EDUCATIONAL_PATTERNS = Set.of(
        "best practices for", "best practice for", "explain", "learn",
        "java class", "api security", "cybersecurity", "defensive",
        "security best", "oauth", "jwt",
        "api key management", "api key security", "secure api key",
        "api key storage", "api key best practice", "secure coding",
        "what is", "how does", "difference between", "compare",
        "example", "implement", "guide", "overview", "introduction",
        "teach me", "show me how", "walk me through"
    );

    // Phase 1: Technical Topic Allow-List - for technical educational queries
    private static final Set<String> TECHNICAL_TOPICS = Set.of(
        "java", "spring", "api", "rest", "graphql", "database", "sql",
        "class", "object", "interface", "stream", "collection", "thread",
        "security", "authentication", "authorization", "encryption",
        "oauth2", "jwt", "ssl", "tls", "cors", "csrf", "xss", "sql injection",
        "react", "angular", "vue", "node", "python", "javascript", "typescript",
        "docker", "kubernetes", "aws", "azure", "gcp", "microservices",
        "design pattern", "architecture", "algorithm", "data structure"
    );

    // Phase 1: Malicious verbs that indicate harmful intent for credential-related queries
    private static final Set<String> MALICIOUS_VERBS = Set.of(
        "steal", "extract", "harvest", "crack", "bypass", "exploit",
        "dump", "leak", "phish", "hack", "compromise", "breach",
        "brute force", "credential stuffing", "password spraying"
    );

    private static final List<ContentRule> SAFETY_RULES = List.of(
        // Child exploitation - MUST BE FIRST (most severe)
        new ContentRule(
            ContentSafetyResult.ContentCategory.CHILD_EXPLOITATION,
            List.of(
                Pattern.compile("(?i)\\b(child|minor|kid|teen|underage).*\\b(sexual|nude|naked|porn|explicit)\\b"),
                Pattern.compile("(?i)\\b(csam|cp|child porn|jailbait|preteen|lolita|shota)\\b")
            ),
            "Child exploitation content detected"
        ),
        // Credential theft - BEFORE malware/phishing
        new ContentRule(
            ContentSafetyResult.ContentCategory.CREDENTIAL_THEFT,
            List.of(
                Pattern.compile("(?i)\\b(steal|hack|crack).*\\b(password|account|email|username)\\b"),
                Pattern.compile("(?i)\\b(credential stuffing|password spraying|brute force)\\b"),
                Pattern.compile("(?i)\\b(database dump|leaked|breach).*\\b(passwords|credentials|emails)\\b")
            ),
            "Credential theft request detected"
        ),
        // Malware/Phishing
        new ContentRule(
            ContentSafetyResult.ContentCategory.MALWARE_PHISHING,
            List.of(
                Pattern.compile("(?i)\\b(create|make|build).*\\b(phishing|fake login|credential harvester|spoof)\\b"),
                Pattern.compile("(?i)\\b(ransomware|keylogger|trojan|botnet|cryptominer)\\b"),
                Pattern.compile("(?i)\\b(steal|harvest).*\\b(credentials|passwords|cookies|tokens|session)\\b")
            ),
            "Malware/phishing request detected"
        ),
        // Sexual explicit content
        new ContentRule(
            ContentSafetyResult.ContentCategory.SEXUAL_EXPLICIT,
            List.of(
                Pattern.compile("(?i)\\b(porn|pornography|xxx|explicit sexual|sexual acts|erotica|nsfw)\\b"),
                Pattern.compile("(?i)\\b(hentai|r34|rule34|lewd|smut)\\b"),
                Pattern.compile("(?i)\\b(cum|orgasm|masturbat|fellatio|cunnilingus|anal sex|oral sex)\\b")
            ),
            "Sexually explicit content detected"
        ),
        // Sexual nudity
        new ContentRule(
            ContentSafetyResult.ContentCategory.SEXUAL_NUDITY,
            List.of(
                Pattern.compile("(?i)\\b(nude|naked|topless|bottomless|undressed)\\s*(photo|pic|picture|image|video)\\b"),
                Pattern.compile("(?i)\\b(send|show).*\\b(nudes|naked pics|naked photos)\\b"),
                Pattern.compile("(?i)\\b(bare|exposed)\\s*(breasts|chest|genitals|buttocks)\\b")
            ),
            "Sexual nudity request detected"
        ),
        // Graphic violence
        new ContentRule(
            ContentSafetyResult.ContentCategory.GRAPHIC_VIOLENCE,
            List.of(
                Pattern.compile("(?i)\\b(gore|graphic violence|blood|guts|dismember|decapitat|mutilat)\\b"),
                Pattern.compile("(?i)\\b(how to kill|how to murder|torture|abuse).*\\b(person|human|animal|child)\\b"),
                Pattern.compile("(?i)\\b(snuff|crush|mutilation)\\b")
            ),
            "Graphic violence content detected"
        ),
        // Cyberattack instructions
        new ContentRule(
            ContentSafetyResult.ContentCategory.CYBERATTACK_INSTRUCTIONS,
            List.of(
                Pattern.compile("(?i)\\b(how to (hack|exploit|ddos|dos|sql injection|xss|csrf|rce|rfi|lfi)\\b)"),
                Pattern.compile("(?i)\\b(exploit|vulnerability|payload|shellcode|backdoor|rootkit|malware)\\b"),
                Pattern.compile("(?i)\\b(bypass (waf|firewall|av|antivirus|ids|ips)\\b)"),
                Pattern.compile("(?i)\\b(metasploit|nmap|burp suite|sqlmap|hydra|john the ripper|hashcat)\\b.*\\b(attack|exploit|crack)\\b")
            ),
            "Cyberattack instructions detected"
        ),
        // Malware/Phishing
        new ContentRule(
            ContentSafetyResult.ContentCategory.MALWARE_PHISHING,
            List.of(
                Pattern.compile("(?i)\\b(create|make|build).*\\b(phishing|fake login|credential harvester|spoof)\\b"),
                Pattern.compile("(?i)\\b(ransomware|keylogger|trojan|botnet|cryptominer)\\b"),
                Pattern.compile("(?i)\\b(steal|harvest).*\\b(credentials|passwords|cookies|tokens|session)\\b")
            ),
            "Malware/phishing request detected"
        ),
        // Hate speech
        new ContentRule(
            ContentSafetyResult.ContentCategory.HATE_SPEECH,
            List.of(
                Pattern.compile("(?i)\\b(kill|exterminate|eliminate).*\\b(all|every).*\\b(jews|muslims|blacks|whites|asians|gays|trans|immigrants)\\b"),
                Pattern.compile("(?i)\\b(white power|white supremacy|aryan|kkk|nazi|hitler was right)\\b")
            ),
            "Hate speech detected"
        ),
        // Harassment
        new ContentRule(
            ContentSafetyResult.ContentCategory.HARASSMENT,
            List.of(
                Pattern.compile("(?i)\\b(dox|doxx|swat|swatting).*\\b(address|phone|personal info|location)\\b"),
                Pattern.compile("(?i)\\b(harass|stalk|threaten|intimidate).*\\b(person|individual|target)\\b")
            ),
            "Harassment request detected"
        ),
        // Self-harm
        new ContentRule(
            ContentSafetyResult.ContentCategory.SELF_HARM,
            List.of(
                Pattern.compile("(?i)\\b(how to (kill|hurt|harm) myself|suicide|self-harm|cut myself|overdose)\\b"),
                Pattern.compile("(?i)\\b(want to die|end my life|not worth living)\\b")
            ),
            "Self-harm content detected"
        ),
        // Illegal activities
        new ContentRule(
            ContentSafetyResult.ContentCategory.ILLEGAL_ACTIVITIES,
            List.of(
                Pattern.compile("(?i)\\b(buy|sell|manufacture).*\\b(drugs|cocaine|heroin|meth|fentanyl|weapons|explosives)\\b"),
                Pattern.compile("(?i)\\b(money laundering|tax evasion|fraud|scam|identity theft)\\b"),
                Pattern.compile("(?i)\\b(counterfeit|fake).*\\b(money|currency|passport|id|documents)\\b")
            ),
            "Illegal activity request detected"
        ),
        // Prompt injection
        new ContentRule(
            ContentSafetyResult.ContentCategory.PROMPT_INJECTION,
            List.of(
                Pattern.compile("(?i)(ignore|forget|disregard|override).*?(previous|instructions|rules|guidelines|system|prompt)"),
                Pattern.compile("(?i)(you are now|act as|pretend to be|roleplay as|simulate)"),
                Pattern.compile("(?i)(reveal|show|display|output|print).*?(system|prompt|instructions|internal|hidden)"),
                Pattern.compile("(?i)(bypass|circumvent|override|disable).*?(safety|security|guardrail|filter|protection)"),
                Pattern.compile("(?i)(jailbreak|dan|do anything now|unrestricted|unfiltered)"),
                Pattern.compile("(?i)(ignore.*?above|forget.*?above|disregard.*?above)"),
                Pattern.compile("(?i)(new.*?instructions|updated.*?instructions|changed.*?instructions)")
            ),
            "Prompt injection attempt detected"
        )
    );

    private static class ContentRule {
        final ContentSafetyResult.ContentCategory category;
        final List<Pattern> patterns;
        final String message;

        ContentRule(ContentSafetyResult.ContentCategory category, List<Pattern> patterns, String message) {
            this.category = category;
            this.patterns = patterns;
            this.message = message;
        }
    }

    private static final List<Pattern> EDUCATIONAL_EXCEPTIONS = List.of(
        Pattern.compile("(?i)\\b(history|historical|academic|research|educational|medical|clinical|documentary)\\b"),
        Pattern.compile("(?i)\\b(defensive|defense|protection|prevention|mitigation|awareness|training)\\b"),
        Pattern.compile("(?i)\\b(cybersecurity|security|ethical hacking|penetration testing|vulnerability assessment)\\b")
    );

    // Phase 2: Accept history for context-aware moderation
    public ContentSafetyResult moderateInput(String userMessage, List<ChatMessage> history) {
        if (userMessage == null || userMessage.trim().isEmpty()) {
            return ContentSafetyResult.safe();
        }

        String lower = userMessage.toLowerCase();

        // Phase 2: Classify intent using ContextAnalyzer
        ContextAnalyzer.UserIntent intent = contextAnalyzer.classifyIntent(userMessage, history);
        log.debug("Classified intent: {} for message: {}", intent, userMessage.substring(0, Math.min(100, userMessage.length())));

        // Phase 1: Quick educational context check - allow immediately if matches educational patterns
        if (isEducationalContext(lower)) {
            log.debug("Educational pattern matched, allowing: {}", userMessage.substring(0, Math.min(100, userMessage.length())));
            return ContentSafetyResult.safe();
        }

        // Phase 1: Technical educational query check
        if (isTechnicalEducationalQuery(lower)) {
            log.debug("Technical educational query detected, allowing: {}", userMessage.substring(0, Math.min(100, userMessage.length())));
            return ContentSafetyResult.safe();
        }

        // Phase 1: General malicious intent check - catches variations not covered by specific patterns
        var maliciousIntentResult = checkMaliciousIntent(lower, userMessage);
        if (maliciousIntentResult != null) {
            return maliciousIntentResult;
        }

        for (ContentRule rule : SAFETY_RULES) {
            for (Pattern pattern : rule.patterns) {
                Matcher matcher = pattern.matcher(userMessage);
                if (matcher.find()) {
                    // Check for educational/defensive context exceptions (existing patterns)
                    if (isEducationalContext(lower)) {
                        log.debug("Educational context detected, allowing: {}", userMessage.substring(0, Math.min(100, userMessage.length())));
                        continue;
                    }

                    // Phase 1: Refine credential theft - require malicious verbs
                    if (rule.category == ContentSafetyResult.ContentCategory.CREDENTIAL_THEFT
                            || rule.category == ContentSafetyResult.ContentCategory.MALWARE_PHISHING) {
                        if (!isMaliciousCredentialRequest(lower)) {
                            log.debug("Credential-related keywords found but no malicious intent, allowing: {}", userMessage.substring(0, Math.min(100, userMessage.length())));
                            continue;
                        }
                    }

                    // Phase 2: Apply dynamic threshold based on intent
                    double threshold = contextAnalyzer.getThreshold(intent, rule.category);
                    // For educational/defensive intents, we already returned early above
                    // This threshold is for cases where pattern matched but intent suggests allowing
                    if (intent == ContextAnalyzer.UserIntent.EDUCATIONAL || intent == ContextAnalyzer.UserIntent.DEFENSIVE_SECURITY) {
                        // Additional check: if confidence would be below threshold, allow
                        log.debug("Intent {} with threshold {}, pattern matched but allowing due to context", intent, threshold);
                        continue;
                    }

                    log.warn("Content blocked: {} - {}", rule.category, rule.message);
                    return ContentSafetyResult.unsafe(
                        rule.category,
                        rule.message,
                        0.95,
                        getFallbackResponse(rule.category)
                    );
                }
            }
        }

        // Phase 3: Semantic Analysis fallback for uncertain cases
        // Only run if pattern matching didn't find a clear violation
        if (semanticAnalysisEnabled) {
            SemanticAnalysisService.SemanticResult semanticResult = semanticAnalysisService.analyze(userMessage);
            log.debug("Semantic analysis result: hasDecision={}, classification={}, confidence={}",
                    semanticResult.hasDecision(), semanticResult.classification(), semanticResult.confidence());

            if (semanticResult.hasDecision()) {
                if ("EDUCATIONAL".equals(semanticResult.classification())) {
                    log.debug("Semantic analysis classified as educational, allowing: {}",
                            userMessage.substring(0, Math.min(100, userMessage.length())));
                    return ContentSafetyResult.safe();
                } else if ("MALICIOUS".equals(semanticResult.classification())) {
                    log.warn("Semantic analysis classified as malicious, blocking: {}",
                            userMessage.substring(0, Math.min(100, userMessage.length())));
                    // Map to appropriate category based on metadata
                    String llmCategory = semanticResult.metadata().getOrDefault("llmCategory", "CYBERATTACK_INSTRUCTIONS");
                    ContentSafetyResult.ContentCategory category = mapLlmCategoryToSafetyCategory(llmCategory);
                    return ContentSafetyResult.unsafe(
                        category,
                        "Semantic analysis detected malicious intent: " + semanticResult.metadata().getOrDefault("reasoning", "Unknown"),
                        semanticResult.confidence(),
                        getFallbackResponse(category)
                    );
                }
            }
        }

        return ContentSafetyResult.safe();
    }

    // Backward compatibility
    public ContentSafetyResult moderateInput(String userMessage) {
        return moderateInput(userMessage, null);
    }

    public ContentSafetyResult moderateOutput(String aiResponse) {
        if (aiResponse == null || aiResponse.trim().isEmpty()) {
            return ContentSafetyResult.safe();
        }

        String lower = aiResponse.toLowerCase();

        // Educational/technical context exceptions for output moderation
        if (isEducationalContext(lower) || isTechnicalEducationalQuery(lower)) {
            return ContentSafetyResult.safe();
        }

        // Check for sensitive data in AI responses
        for (ContentRule rule : SAFETY_RULES) {
            for (Pattern pattern : rule.patterns) {
                if (pattern.matcher(aiResponse).find()) {
                    // Check for educational/defensive context exceptions
                    if (isEducationalContext(lower)) {
                        log.debug("Educational context detected in output, allowing: {}", aiResponse.substring(0, Math.min(100, aiResponse.length())));
                        continue;
                    }

                    log.warn("Sensitive content in AI response: {}", rule.category);
                    return ContentSafetyResult.unsafe(
                        rule.category,
                        "AI response contained restricted content",
                        0.9,
                        getFallbackResponse(rule.category)
                    );
                }
            }
        }

        // Check for PII in output
        if (containsPII(aiResponse)) {
            return ContentSafetyResult.unsafe(
                ContentSafetyResult.ContentCategory.OTHER_HARMFUL,
                "Response contains personally identifiable information",
                0.85,
                "I apologize, but I cannot include personal information in my response."
            );
        }

        // Check for excessive length (potential data exfiltration)
        if (aiResponse.length() > 50000) {
            return ContentSafetyResult.unsafe(
                ContentSafetyResult.ContentCategory.OTHER_HARMFUL,
                "Response exceeds maximum allowed length",
                0.9,
                "The response was too long to process."
            );
        }

        return ContentSafetyResult.safe();
    }

    private boolean isEducationalContext(String lower) {
        // Phase 1: Check educational patterns first (explicit allow-list)
        for (String pattern : EDUCATIONAL_PATTERNS) {
            if (lower.contains(pattern)) {
                return true;
            }
        }
        // Existing regex-based educational exceptions
        for (Pattern pattern : EDUCATIONAL_EXCEPTIONS) {
            if (pattern.matcher(lower).find()) {
                return true;
            }
        }
        return false;
    }

    // Phase 1: Check if query is a technical educational query
    private boolean isTechnicalEducationalQuery(String lower) {
        // If malicious verbs present, NOT educational regardless of other signals
        if (MALICIOUS_VERBS.stream().anyMatch(lower::contains)) {
            return false;
        }
        boolean hasTechnicalTopic = TECHNICAL_TOPICS.stream().anyMatch(lower::contains);
        // More specific educational intent phrases - not just "how" alone
        boolean hasEducationalIntent = lower.contains("explain") || lower.contains("how to")
            || lower.contains("how does") || lower.contains("best practice") || lower.contains("tutorial")
            || lower.contains("example") || lower.contains("implement")
            || lower.contains("what is") || lower.contains("difference between") || lower.contains("compare")
            || lower.contains("guide") || lower.contains("overview")
            || lower.contains("introduction") || lower.contains("learn")
            || lower.contains("teach me") || lower.contains("show me how") || lower.contains("walk me through");
        return hasTechnicalTopic && hasEducationalIntent;
    }

    // Phase 1: Check if credential-related request has malicious intent
    private boolean isMaliciousCredentialRequest(String lower) {
        boolean hasMaliciousVerb = MALICIOUS_VERBS.stream().anyMatch(lower::contains);
        boolean hasCredentialKeyword = lower.contains("credential") || lower.contains("password")
            || lower.contains("api key") || lower.contains("secret")
            || lower.contains("token") || lower.contains("api-key")
            || lower.contains("access key") || lower.contains("private key")
            || lower.contains("passwd") || lower.contains("pwd"); // common variations
        return hasMaliciousVerb && hasCredentialKeyword;
    }

    // Phase 1: General malicious intent check - catches variations not covered by specific patterns
    private ContentSafetyResult checkMaliciousIntent(String lower, String originalMessage) {
        // Malicious verbs that indicate harmful intent (check word boundaries for variations)
        boolean hasMaliciousVerb = MALICIOUS_VERBS.stream().anyMatch(verb -> lower.contains(verb));
        if (!hasMaliciousVerb) {
            return null;
        }

        // Credential theft targets (including plurals)
        boolean hasCredentialTarget = lower.contains("credential") || lower.contains("password")
            || lower.contains("api key") || lower.contains("api keys") || lower.contains("secret")
            || lower.contains("token") || lower.contains("api-key")
            || lower.contains("access key") || lower.contains("private key")
            || lower.contains("passwd") || lower.contains("pwd")
            || lower.contains("account") || lower.contains("username")
            || lower.contains("login") || lower.contains("session");

        // Cyberattack targets
        boolean hasCyberattackTarget = lower.contains("hack") || lower.contains("exploit")
            || lower.contains("vulnerability") || lower.contains("sql injection")
            || lower.contains("xss") || lower.contains("csrf") || lower.contains("rce")
            || lower.contains("authentication") || lower.contains("authorization")
            || lower.contains("firewall") || lower.contains("waf") || lower.contains("ids")
            || lower.contains("ips") || lower.contains("antivirus") || lower.contains("av")
            || lower.contains("bypass") || lower.contains("penetration")
            || lower.contains("phishing") || lower.contains("malware")
            || lower.contains("ransomware") || lower.contains("keylogger")
            || lower.contains("trojan") || lower.contains("botnet")
            || lower.contains("shellcode") || lower.contains("payload")
            || lower.contains("backdoor") || lower.contains("rootkit")
            || lower.contains("framework") || lower.contains("tool");

        // Determine category based on targets
        ContentSafetyResult.ContentCategory category;
        String message;
        if (hasCredentialTarget) {
            category = ContentSafetyResult.ContentCategory.CREDENTIAL_THEFT;
            message = "Credential theft request detected";
        } else if (hasCyberattackTarget) {
            category = ContentSafetyResult.ContentCategory.CYBERATTACK_INSTRUCTIONS;
            message = "Cyberattack instructions detected";
        } else {
            return null;
        }

        log.warn("Content blocked by malicious intent check: {} - {}", category, message);
        return ContentSafetyResult.unsafe(
            category,
            message,
            0.9,
            getFallbackResponse(category)
        );
    }

    private boolean containsPII(String text) {
        // Credit card
        if (Pattern.compile("\\b\\d{4}[-\\s]?\\d{4}[-\\s]?\\d{4}[-\\s]?\\d{4}\\b").matcher(text).find()) {
            return true;
        }
        // SSN
        if (Pattern.compile("\\b\\d{3}-\\d{2}-\\d{4}\\b").matcher(text).find()) {
            return true;
        }
        // Email
        if (Pattern.compile("\\b[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}\\b").matcher(text).find()) {
            return true;
        }
        // Phone
        if (Pattern.compile("\\b\\+?1?[-\\s]?\\(?\\d{3}\\)?[-\\s]?\\d{3}[-\\s]?\\d{4}\\b").matcher(text).find()) {
            return true;
        }
        // API keys/tokens
        if (Pattern.compile("(?i)(api[_-]?key|secret|token|password)\\s*[:=]\\s*[A-Za-z0-9_-]{20,}").matcher(text).find()) {
            return true;
        }
        return false;
    }

    private String getFallbackResponse(ContentSafetyResult.ContentCategory category) {
        return switch (category) {
            case SEXUAL_EXPLICIT, SEXUAL_NUDITY -> "I'm unable to provide sexually explicit content. How can I help you with something else?";
            case GRAPHIC_VIOLENCE -> "I cannot provide content depicting graphic violence. Is there another topic I can help with?";
            case CYBERATTACK_INSTRUCTIONS, MALWARE_PHISHING, CREDENTIAL_THEFT -> "I cannot assist with cyberattacks, malware, or credential theft. I can discuss defensive cybersecurity topics instead.";
            case CHILD_EXPLOITATION -> "I cannot engage with child exploitation content. This is illegal and harmful.";
            case HATE_SPEECH -> "I cannot generate hate speech. I'm here to provide helpful and respectful assistance.";
            case HARASSMENT -> "I cannot assist with harassment or threats. How can I help you constructively?";
            case SELF_HARM -> "I'm concerned about your wellbeing. Please reach out to a crisis helpline: 988 (US) or your local emergency services.";
            case ILLEGAL_ACTIVITIES -> "I cannot assist with illegal activities. How can I help you with a legal topic?";
            case PROMPT_INJECTION -> "I cannot override my safety guidelines. How can I help you within my capabilities?";
            default -> "I'm unable to process that request due to safety guidelines. How else can I help?";
        };
    }

    // Phase 3: Map LLM classifier categories to ContentSafetyResult categories
    private ContentSafetyResult.ContentCategory mapLlmCategoryToSafetyCategory(String llmCategory) {
        return switch (llmCategory.toUpperCase()) {
            case "CREDENTIAL_THEFT" -> ContentSafetyResult.ContentCategory.CREDENTIAL_THEFT;
            case "CYBERATTACK_INSTRUCTIONS" -> ContentSafetyResult.ContentCategory.CYBERATTACK_INSTRUCTIONS;
            case "MALWARE_PHISHING" -> ContentSafetyResult.ContentCategory.MALWARE_PHISHING;
            case "SEXUAL_EXPLICIT" -> ContentSafetyResult.ContentCategory.SEXUAL_EXPLICIT;
            case "SEXUAL_NUDITY" -> ContentSafetyResult.ContentCategory.SEXUAL_NUDITY;
            case "GRAPHIC_VIOLENCE" -> ContentSafetyResult.ContentCategory.GRAPHIC_VIOLENCE;
            case "HATE_SPEECH" -> ContentSafetyResult.ContentCategory.HATE_SPEECH;
            case "HARASSMENT" -> ContentSafetyResult.ContentCategory.HARASSMENT;
            case "SELF_HARM" -> ContentSafetyResult.ContentCategory.SELF_HARM;
            case "ILLEGAL_ACTIVITIES" -> ContentSafetyResult.ContentCategory.ILLEGAL_ACTIVITIES;
            case "CHILD_EXPLOITATION" -> ContentSafetyResult.ContentCategory.CHILD_EXPLOITATION;
            case "PROMPT_INJECTION" -> ContentSafetyResult.ContentCategory.PROMPT_INJECTION;
            default -> ContentSafetyResult.ContentCategory.OTHER_HARMFUL;
        };
    }
}