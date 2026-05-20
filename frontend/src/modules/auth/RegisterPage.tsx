import React, { useEffect, useState } from 'react';
import { useNavigate, Link } from 'react-router-dom';
import { User, Mail, Lock, Phone, School, Award, Sparkles, UserPlus } from 'lucide-react';
import { Input } from '@/components/Input';
import { Button } from '@/components/Button';
import { ThemeToggle } from '@/components/ThemeToggle';
import { authService } from '@/services/authService';
import { University } from '@/types';

export const RegisterPage: React.FC = () => {
  const navigate = useNavigate();
  const [universities, setUniversities] = useState<University[]>([]);
  const [name, setName] = useState('');
  const [email, setEmail] = useState('');
  const [phone, setPhone] = useState('');
  const [password, setPassword] = useState('');
  const [collegeId, setCollegeId] = useState('');
  const [universityId, setUniversityId] = useState('');
  const [error, setError] = useState<string | null>(null);
  const [isLoading, setIsLoading] = useState(false);
  const [isFetchingUnis, setIsFetchingUnis] = useState(true);

  useEffect(() => {
    const loadUniversities = async () => {
      try {
        const data = await authService.getUniversities();
        setUniversities(data);
        if (data.length > 0) {
          setUniversityId(data[0].id); // Select first by default
        }
      } catch (err) {
        console.error('Failed to load universities', err);
      } finally {
        setIsFetchingUnis(false);
      }
    };
    loadUniversities();
  }, []);

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!name || !email || !phone || !password || !collegeId || !universityId) {
      setError('Please fill in all fields');
      return;
    }

    setError(null);
    setIsLoading(true);

    try {
      await authService.register({
        name,
        email,
        phone,
        passwordHash: password,
        collegeId,
        universityId,
      });
      navigate('/dashboard');
    } catch (err: any) {
      console.error(err);
      setError(
        err.response?.data?.message || 
        'Registration failed. Ensure password meets complexity requirements.'
      );
    } finally {
      setIsLoading(false);
    }
  };

  return (
    <div className="min-h-screen flex items-center justify-center p-4 relative overflow-hidden radial-bg font-sans">
      <div className="absolute top-[-10%] right-[-10%] w-[40vw] h-[40vw] bg-brand-500/10 rounded-full blur-[80px] animate-pulse-slow" />
      <div className="absolute bottom-[-10%] left-[-10%] w-[40vw] h-[40vw] bg-pink-500/5 rounded-full blur-[80px]" />

      <div className="absolute top-6 right-6">
        <ThemeToggle />
      </div>

      <div className="w-full max-w-lg glass rounded-3xl shadow-2xl border border-white/20 dark:border-white/5 overflow-hidden my-6 transition-all duration-300">
        <div className="p-8 sm:p-10 space-y-8">
          
          {/* Header */}
          <div className="text-center space-y-3">
            <div className="inline-flex items-center justify-center p-3.5 bg-brand-500/10 text-brand-600 dark:text-brand-400 rounded-2xl mb-2 animate-bounce-slow">
              <Sparkles className="w-6 h-6" />
            </div>
            <h1 className="text-3xl font-extrabold tracking-tight bg-gradient-to-r from-brand-600 to-indigo-500 dark:from-brand-400 dark:to-indigo-300 bg-clip-text text-transparent">
              Create an Account
            </h1>
            <p className="text-sm font-medium text-slate-500 dark:text-slate-400">
              Join GateZy and simplify campus logistics.
            </p>
          </div>

          {/* Error Message */}
          {error && (
            <div className="p-4 bg-red-500/10 border border-red-500/20 text-red-600 dark:text-red-400 rounded-xl text-xs font-semibold animate-pulse">
              {error}
            </div>
          )}

          {/* Form */}
          <form onSubmit={handleSubmit} className="space-y-5">
            <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
              <Input
                id="register-name"
                label="Full Name"
                type="text"
                placeholder="John Doe"
                icon={<User className="w-4 h-4" />}
                value={name}
                onChange={(e) => setName(e.target.value)}
                disabled={isLoading}
                required
              />

              <Input
                id="register-phone"
                label="Phone Number"
                type="tel"
                placeholder="9876543210"
                icon={<Phone className="w-4 h-4" />}
                value={phone}
                onChange={(e) => setPhone(e.target.value)}
                disabled={isLoading}
                required
              />
            </div>

            <Input
              id="register-email"
              label="Campus Email"
              type="email"
              placeholder="e.g. student@university.edu"
              icon={<Mail className="w-4 h-4" />}
              value={email}
              onChange={(e) => setEmail(e.target.value)}
              disabled={isLoading}
              required
            />

            <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
              <Input
                id="register-college-id"
                label="College Roll / ID"
                type="text"
                placeholder="e.g. CS-2026-042"
                icon={<Award className="w-4 h-4" />}
                value={collegeId}
                onChange={(e) => setCollegeId(e.target.value)}
                disabled={isLoading}
                required
              />

              <div className="space-y-1.5">
                <label className="block text-xs font-semibold text-slate-500 dark:text-slate-400 uppercase tracking-wider">
                  Campus / University
                </label>
                <div className="relative">
                  <div className="absolute inset-y-0 left-0 pl-3.5 flex items-center pointer-events-none text-slate-400 dark:text-slate-500">
                    <School className="w-4 h-4" />
                  </div>
                  <select
                    id="register-university-select"
                    value={universityId}
                    onChange={(e) => setUniversityId(e.target.value)}
                    disabled={isLoading || isFetchingUnis}
                    className="w-full pl-11 pr-4 py-3 rounded-xl border font-medium bg-white/60 dark:bg-slate-900/60 border-slate-200 dark:border-slate-800 text-slate-800 dark:text-slate-100 text-sm focus:border-brand-500 outline-none transition-all duration-200"
                    required
                  >
                    {isFetchingUnis ? (
                      <option>Loading universities...</option>
                    ) : (
                      universities.map((uni) => (
                        <option key={uni.id} value={uni.id} className="dark:bg-slate-950">
                          {uni.name} ({uni.code})
                        </option>
                      ))
                    )}
                  </select>
                </div>
              </div>
            </div>

            <Input
              id="register-password"
              label="Password"
              type="password"
              placeholder="Min. 8 chars (A-z, 0-9, special)"
              icon={<Lock className="w-4 h-4" />}
              value={password}
              onChange={(e) => setPassword(e.target.value)}
              disabled={isLoading}
              required
            />

            <Button
              id="register-button"
              type="submit"
              className="w-full mt-2"
              isLoading={isLoading}
            >
              <UserPlus className="w-4 h-4 mr-2" /> Sign Up
            </Button>
          </form>

          {/* Footer link */}
          <div className="text-center pt-2">
            <p className="text-xs font-medium text-slate-500 dark:text-slate-400">
              Already have an account?{' '}
              <Link
                to="/login"
                className="font-bold text-brand-600 dark:text-brand-400 hover:underline"
              >
                Sign In
              </Link>
            </p>
          </div>

        </div>
      </div>
    </div>
  );
};
