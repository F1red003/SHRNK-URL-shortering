import { useEffect, useRef, useState } from 'react';
import { Check, Copy } from 'lucide-react';

interface CopyButtonProps {
  /** The exact text placed on the clipboard. */
  text: string;
  /** Optional visible label; icon-only when omitted. */
  label?: string;
  className?: string;
}

/**
 * The signature micro-interaction: click → clipboard → a brief "Copied!"
 * confirmation before settling back.
 */
export function CopyButton({ text, label, className }: CopyButtonProps) {
  const [copied, setCopied] = useState(false);
  const timer = useRef<ReturnType<typeof setTimeout>>(undefined);

  useEffect(() => () => clearTimeout(timer.current), []);

  async function handleCopy() {
    try {
      await navigator.clipboard.writeText(text);
      setCopied(true);
      clearTimeout(timer.current);
      timer.current = setTimeout(() => setCopied(false), 1800);
    } catch {
      // Clipboard unavailable (permissions/insecure context) — leave state as-is.
    }
  }

  const Icon = copied ? Check : Copy;
  return (
    <button
      type="button"
      className={`copy-btn ${copied ? 'is-copied' : ''} ${className ?? ''}`}
      onClick={handleCopy}
      aria-label={copied ? 'Copied' : `Copy ${text}`}
      aria-live="polite"
    >
      <Icon size={15} aria-hidden />
      {label !== undefined && <span>{copied ? 'Copied!' : label}</span>}
    </button>
  );
}
