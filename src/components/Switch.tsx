import React from 'react';

interface SwitchProps {
  checked: boolean;
  onChange: () => void;
  ariaLabel: string;
  darkSurface?: boolean;
}

export function Switch({ checked, onChange, ariaLabel, darkSurface = false }: SwitchProps) {
  return (
    <button
      type="button"
      role="switch"
      aria-checked={checked}
      aria-label={ariaLabel}
      onClick={onChange}
      className={`relative inline-flex h-8 w-14 shrink-0 cursor-pointer items-center rounded-full border-2 p-0.5 transition-colors duration-state-change focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-light-primary ${
        checked
          ? darkSurface
            ? 'border-transparent bg-dark-primary-container'
            : 'border-transparent bg-light-primary-container'
          : darkSurface
          ? 'border-dark-outline bg-dark-surface-container-highest'
          : 'border-light-outline bg-light-surface-variant dark:border-dark-outline dark:bg-dark-surface-container-highest'
      }`}
    >
      <span
        className={`pointer-events-none inline-block h-6 w-6 rounded-full shadow-sm transition-transform duration-state-change ${
          checked
            ? 'translate-x-6 bg-light-on-primary'
            : darkSurface
            ? 'translate-x-0 bg-dark-outline'
            : 'translate-x-0 bg-light-outline dark:bg-dark-outline'
        }`}
      />
    </button>
  );
}
