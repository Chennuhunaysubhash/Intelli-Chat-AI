import { MessageSquare, Zap, Shield, Code, Terminal, Brain } from 'lucide-react';
import { useState } from 'react';
import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { z } from 'zod';
import './WelcomeScreen.css';

const schema = z.object({
  message: z.string().min(1).max(10000),
});

const suggestions = [
  { icon: Code, text: 'Explain Java Stream API with examples', category: 'Coding' },
  { icon: Brain, text: 'How do LLMs work?', category: 'AI/ML' },
  { icon: Terminal, text: 'Write a bash script to backup files', category: 'DevOps' },
  { icon: Shield, text: 'Best practices for API security', category: 'Security' },
  { icon: Zap, text: 'Optimize React re-renders', category: 'Performance' },
  { icon: MessageSquare, text: 'Help me write a professional email', category: 'Writing' },
];

const features = [
  { icon: Zap, title: 'Fast Responses', desc: 'Optimized AI responses' },
  { icon: Brain, title: 'Tool Calling', desc: 'Date/time, calculator tools' },
  { icon: Shield, title: 'Content Safety', desc: '14-category moderation' },
  { icon: Code, title: 'Conversation Memory', desc: 'Context-aware chats' },
];

function WelcomeScreen({ onFirstMessage, onStream }) {
  const [hoveredIndex, setHoveredIndex] = useState(-1);

  const {
    register,
    handleSubmit,
    watch,
    reset,
    setValue,
    formState: { errors },
  } = useForm({
    resolver: zodResolver(schema),
    defaultValues: { message: '' },
  });

  const message = watch('message');

  const onSubmit = (data) => {
    if (data.message.trim()) {
      onFirstMessage(data.message.trim());
      reset();
    }
  };

  const handleStream = (data) => {
    if (data.message.trim() && onStream) {
      onStream(data.message.trim());
      reset();
    }
  };

  const handleSuggestionClick = (text) => {
    setValue('message', text, { shouldValidate: true });
    handleSubmit(onSubmit)({ preventDefault: () => {} });
  };

  return (
    <div className="welcome-screen">
      <div className="welcome-content">
        <div className="welcome-header">
          <div className="welcome-logo" aria-hidden="true">
            <MessageSquare size={48} />
          </div>
          <h1>Welcome to IntelliChat</h1>
          <p>Your AI-powered assistant with tools and conversation memory</p>
        </div>

        <div className="welcome-features">
          {features.map((feature, i) => (
            <div key={i} className="feature-card">
              <div className="feature-icon">
                <feature.icon size={24} />
              </div>
              <h3>{feature.title}</h3>
              <p>{feature.desc}</p>
            </div>
          ))}
        </div>

        <form onSubmit={handleSubmit(onSubmit)} className="welcome-input-form" noValidate>
          <div className="suggestions" role="listbox" aria-label="Suggested prompts">
            {suggestions.map((suggestion, index) => (
              <button
                key={index}
                type="button"
                role="option"
                className={`suggestion-chip ${hoveredIndex === index ? 'hovered' : ''}`}
                onClick={() => handleSuggestionClick(suggestion.text)}
                onMouseEnter={() => setHoveredIndex(index)}
                onMouseLeave={() => setHoveredIndex(-1)}
              >
                <suggestion.icon size={16} />
                <span>{suggestion.text}</span>
              </button>
            ))}
          </div>

          {errors.message && (
            <span className="input-error" role="alert">{errors.message.message}</span>
          )}

          <p className="welcome-disclaimer">
            IntelliChat uses NVIDIA Nemotron 3 Ultra. Responses may be inaccurate.
          </p>
        </form>
      </div>
    </div>
  );
}

export default WelcomeScreen;