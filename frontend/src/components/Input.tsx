import React, { InputHTMLAttributes } from 'react';
import { clsx } from 'clsx';

interface InputProps extends InputHTMLAttributes<HTMLInputElement> {
  label: string;
  error?: string;
  icon?: React.ReactNode;
}

export const Input = React.forwardRef<HTMLInputElement, InputProps>(
  ({ label, error, icon, className, id, ...props }, ref) => {
    return (
      <div className="w-full space-y-1.5">
        <label
          htmlFor={id}
          className="block text-xs font-semibold text-slate-500 dark:text-slate-400 uppercase tracking-wider font-sans"
        >
          {label}
        </label>
        <div className="relative">
          {icon && (
            <div className="absolute inset-y-0 left-0 pl-3.5 flex items-center pointer-events-none text-slate-400 dark:text-slate-500">
              {icon}
            </div>
          )}
          <input
            id={id}
            ref={ref}
            className={clsx(
              "w-full px-4 py-3 rounded-xl border font-medium outline-none transition-all duration-200 text-sm",
              icon ? "pl-11" : "pl-4",
              error
                ? "border-red-500/80 bg-red-50/30 dark:bg-red-950/10 focus:border-red-500 text-red-900 dark:text-red-300 placeholder-red-300"
                : "border-slate-200 dark:border-slate-800 bg-white/60 dark:bg-slate-900/60 focus:border-brand-500 dark:focus:border-brand-500 text-slate-800 dark:text-slate-100 placeholder-slate-400",
              className
            )}
            {...props}
          />
        </div>
        {error && (
          <p className="text-xs text-red-500 font-medium tracking-wide flex items-center gap-1 animate-pulse">
            <span>●</span> {error}
          </p>
        )}
      </div>
    );
  }
);

Input.displayName = 'Input';
