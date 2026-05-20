import React, { useState } from 'react';
import { useNavigate, Link } from 'react-router-dom';
import { Mail, Lock, LogIn, Sparkles } from 'lucide-react';
import { Input } from '@/components/Input';
import { Button } from '@/components/Button';
import { ThemeToggle } from '@/components/ThemeToggle';
import { authService } from '@/services/authService';

export const LoginPage: React.FC = () => {
  const navigate = useNavigate();
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [error, setError] = useState<string | null>(null);
  const [isLoading, setIsLoading] = useState(false);

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!email || !password) {
      setError('Please fill in all fields');
      return;
    }

    setError(null);
    setIsLoading(true);

    try {
      await authService.login({
        email,
        passwordHash: password,
      });
      navigate('/dashboard');
    } catch (err: any) {
      console.error(err);
      setError(
        err.response?.data?.message || 
        'Invalid credentials or server error. Please try again.'
      );
    } finally {
      setIsLoading(false);
    }
  };

  return (
    <div className="min-h-screen flex items-center justify-center p-4 relative overflow-hidden radial-bg font-sans">
      {/* Background visual blobs */}
      <div className="absolute top-[-10%] right-[-10%] w-[40vw] h-[40vw] bg-brand-500/10 rounded-full blur-[80px] animate-pulse-slow" />
      <div className="absolute bottom-[-10%] left-[-10%] w-[40vw] h-[40vw] bg-pink-500/5 rounded-full blur-[80px]" />

      <div className="absolute top-6 right-6">
        <ThemeToggle />
      </div>

      <div className="w-full max-w-md glass rounded-3xl shadow-2xl border border-white/20 dark:border-white/5 overflow-hidden transition-all duration-300">
        <div className="p-8 sm:p-10 space-y-8">
          
          {/* Header */}
          <div className="text-center space-y-3">
            <div className="inline-flex items-center justify-center p-3.5 bg-brand-500/10 text-brand-600 dark:text-brand-400 rounded-2xl mb-2 animate-bounce-slow">
              <Sparkles className="w-6 h-6" />
            </div>
            <h1 className="text-3xl font-extrabold tracking-tight bg-gradient-to-r from-brand-600 to-indigo-500 dark:from-brand-400 dark:to-indigo-300 bg-clip-text text-transparent">
              Welcome to GateZy
            </h1>
            <p className="text-sm font-medium text-slate-500 dark:text-slate-400">
              Your campus courier & logistics companion.
            </p>
          </div>

          {/* Error Message */}
          {error && (
            <div className="p-4 bg-red-500/10 border border-red-500/20 text-red-600 dark:text-red-400 rounded-xl text-xs font-semibold animate-pulse">
              {error}
            </div>
          )}

          {/* Form */}
          <form onSubmit={handleSubmit} className="space-y-6">
            <Input
              id="login-email"
              label="Campus Email Address"
              type="email"
              placeholder="e.g. student@university.edu"
              icon={<Mail className="w-5 h-5" />}
              value={email}
              onChange={(e) => setEmail(e.target.value)}
              disabled={isLoading}
              required
            />

            <div className="space-y-2">
              <Input
                id="login-password"
                label="Password"
                type="password"
                placeholder="••••••••"
                icon={<Lock className="w-5 h-5" />}
                value={password}
                onChange={(e) => setPassword(e.target.value)}
                disabled={isLoading}
                required
              />
              <div className="flex justify-end">
                <Link
                  to="/forgot-password"
                  className="text-xs font-bold text-brand-600 dark:text-brand-400 hover:underline"
                >
                  Forgot Password?
                </Link>
              </div>
            </div>

            <Button
              id="login-button"
              type="submit"
              className="w-full"
              isLoading={isLoading}
            >
              <LogIn className="w-4 h-4 mr-2" /> Sign In
            </Button>
          </form>

          {/* Footer link */}
          <div className="text-center pt-2">
            <p className="text-xs font-medium text-slate-500 dark:text-slate-400">
              Don't have an account?{' '}
              <Link
                to="/register"
                className="font-bold text-brand-600 dark:text-brand-400 hover:underline"
              >
                Sign Up
              </Link>
            </p>
          </div>

        </div>
      </div>
    </div>
  );
};
