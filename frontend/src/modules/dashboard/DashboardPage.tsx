import React from 'react';
import { useNavigate } from 'react-router-dom';
import { useAuthStore } from '@/store/authStore';
import { authService } from '@/services/authService';
import { ThemeToggle } from '@/components/ThemeToggle';
import { Button } from '@/components/Button';
import { 
  LogOut, Mail, Award, School, Wallet, 
  MapPin, ClipboardList, ShoppingBag, Truck 
} from 'lucide-react';

export const DashboardPage: React.FC = () => {
  const navigate = useNavigate();
  const { user } = useAuthStore();

  const handleLogout = async () => {
    try {
      await authService.logout();
      navigate('/login');
    } catch (err) {
      console.error('Logout failed', err);
    }
  };

  if (!user) {
    return (
      <div className="min-h-screen flex items-center justify-center bg-slate-50 dark:bg-slate-950 font-sans">
        <p className="text-sm font-semibold text-slate-500 animate-pulse">Redirecting...</p>
      </div>
    );
  }

  return (
    <div className="min-h-screen bg-slate-50 dark:bg-slate-950 font-sans transition-colors duration-200">
      
      {/* Navbar */}
      <header className="sticky top-0 z-40 bg-white/80 dark:bg-slate-900/80 border-b border-slate-200 dark:border-slate-800 backdrop-blur-md transition-colors duration-200">
        <div className="max-w-7xl mx-auto px-6 py-4 flex items-center justify-between">
          <div className="flex items-center gap-2">
            <span className="font-extrabold text-2xl bg-gradient-to-r from-brand-600 to-indigo-500 dark:from-brand-400 dark:to-indigo-300 bg-clip-text text-transparent tracking-tight">
              GateZy
            </span>
            <span className="px-2.5 py-0.5 text-[10px] font-bold uppercase tracking-wider bg-brand-500/10 text-brand-600 dark:text-brand-400 rounded-full">
              Foundation
            </span>
          </div>

          <div className="flex items-center gap-4">
            <ThemeToggle />
            <Button
              id="dashboard-logout-button"
              variant="secondary"
              size="sm"
              onClick={handleLogout}
              className="!py-2.5"
            >
              <LogOut className="w-4 h-4 mr-2" /> Log Out
            </Button>
          </div>
        </div>
      </header>

      {/* Hero section */}
      <main className="max-w-7xl mx-auto px-6 py-10 space-y-10">
        
        {/* Welcome Hero */}
        <section className="relative overflow-hidden rounded-3xl bg-gradient-to-br from-brand-900 via-indigo-900 to-slate-950 text-white p-8 md:p-12 shadow-xl border border-white/5">
          <div className="absolute top-[-20%] right-[-10%] w-[35vw] h-[35vw] bg-brand-500/20 rounded-full blur-[80px]" />
          <div className="relative z-10 space-y-4 max-w-2xl">
            <div className="inline-flex items-center gap-2 px-3 py-1 bg-white/10 rounded-full text-xs font-bold tracking-wider uppercase backdrop-blur-sm">
              <Truck className="w-3.5 h-3.5" /> Campus logistics sorted
            </div>
            <h1 className="text-3xl md:text-5xl font-extrabold tracking-tight">
              Welcome back, {user.name}!
            </h1>
            <p className="text-slate-300 text-sm md:text-base font-medium max-w-lg">
              Order meals from university canteens, request package pickups from campus gates, and track deliveries in real time.
            </p>
          </div>
        </section>

        {/* Info Grid */}
        <div className="grid grid-cols-1 lg:grid-cols-3 gap-8">
          
          {/* User Profile Card */}
          <article className="lg:col-span-1 glass rounded-3xl p-6 border border-slate-200/50 dark:border-slate-800/50 shadow-sm space-y-6">
            <div className="flex items-center gap-4">
              <div className="w-14 h-14 bg-brand-500 text-white rounded-2xl flex items-center justify-center font-extrabold text-xl shadow-md uppercase">
                {user.name.charAt(0)}
              </div>
              <div>
                <h2 className="font-extrabold text-lg text-slate-800 dark:text-slate-100">{user.name}</h2>
                <span className="px-2 py-0.5 text-[10px] font-bold bg-indigo-500/10 text-indigo-600 dark:text-indigo-400 rounded-full uppercase">
                  {user.role}
                </span>
              </div>
            </div>

            <hr className="border-slate-200 dark:border-slate-800" />

            <div className="space-y-4 text-sm font-medium">
              <div className="flex items-center gap-3 text-slate-600 dark:text-slate-300">
                <Mail className="w-4 h-4 text-brand-500" />
                <span className="truncate">{user.email}</span>
              </div>
              <div className="flex items-center gap-3 text-slate-600 dark:text-slate-300">
                <Award className="w-4 h-4 text-brand-500" />
                <span>Roll: {user.collegeId}</span>
              </div>
              <div className="flex items-center gap-3 text-slate-600 dark:text-slate-300">
                <School className="w-4 h-4 text-brand-500" />
                <span>University ID: <code className="text-xs bg-slate-100 dark:bg-slate-900 px-1.5 py-0.5 rounded text-brand-600 dark:text-brand-400 font-mono">{user.universityId}</code></span>
              </div>
            </div>

            <div className="pt-2">
              <div className="p-4 bg-emerald-500/10 border border-emerald-500/20 text-emerald-600 dark:text-emerald-400 rounded-2xl text-xs font-semibold flex items-center gap-2">
                <div className="w-2 h-2 rounded-full bg-emerald-500 animate-ping" />
                Account Status: Active & Verified
              </div>
            </div>
          </article>

          {/* Logistics & Actions Grid */}
          <div className="lg:col-span-2 grid grid-cols-1 sm:grid-cols-2 gap-6">
            
            {/* Quick Action 1: Canteen */}
            <div className="glass rounded-3xl p-6 border border-slate-200/50 dark:border-slate-800/50 shadow-sm flex flex-col justify-between hover:-translate-y-1 hover:shadow-md transition-all duration-300">
              <div className="space-y-4">
                <div className="p-3 w-fit bg-orange-500/10 text-orange-500 rounded-2xl">
                  <ShoppingBag className="w-6 h-6" />
                </div>
                <h3 className="font-extrabold text-lg text-slate-800 dark:text-slate-100">Order from Canteen</h3>
                <p className="text-sm font-medium text-slate-500 dark:text-slate-400">
                  Browse menus, customize dishes, and order from campus vendors.
                </p>
              </div>
              <div className="pt-6">
                <Button variant="secondary" size="sm" className="w-full">Browse Menu</Button>
              </div>
            </div>

            {/* Quick Action 2: Courier */}
            <div className="glass rounded-3xl p-6 border border-slate-200/50 dark:border-slate-800/50 shadow-sm flex flex-col justify-between hover:-translate-y-1 hover:shadow-md transition-all duration-300">
              <div className="space-y-4">
                <div className="p-3 w-fit bg-emerald-500/10 text-emerald-500 rounded-2xl">
                  <MapPin className="w-6 h-6" />
                </div>
                <h3 className="font-extrabold text-lg text-slate-800 dark:text-slate-100">Product Pickup Request</h3>
                <p className="text-sm font-medium text-slate-500 dark:text-slate-400">
                  Got a parcel at the main gate? Request a delivery partner to bring it to your hostel.
                </p>
              </div>
              <div className="pt-6">
                <Button variant="secondary" size="sm" className="w-full">Request Pickup</Button>
              </div>
            </div>

            {/* Quick Action 3: Wallet */}
            <div className="glass rounded-3xl p-6 border border-slate-200/50 dark:border-slate-800/50 shadow-sm flex flex-col justify-between hover:-translate-y-1 hover:shadow-md transition-all duration-300">
              <div className="space-y-4">
                <div className="p-3 w-fit bg-indigo-500/10 text-indigo-500 rounded-2xl">
                  <Wallet className="w-6 h-6" />
                </div>
                <h3 className="font-extrabold text-lg text-slate-800 dark:text-slate-100">GateZy Wallet</h3>
                <p className="text-sm font-medium text-slate-500 dark:text-slate-400">
                  Pre-load money for fast checkouts and digital transaction security.
                </p>
              </div>
              <div className="pt-6">
                <div className="flex items-center justify-between p-3.5 bg-slate-100 dark:bg-slate-900 rounded-2xl mb-3 text-sm font-bold">
                  <span className="text-slate-500">Balance</span>
                  <span className="text-brand-500">₹0.00</span>
                </div>
                <Button variant="primary" size="sm" className="w-full">Add Money</Button>
              </div>
            </div>

            {/* Quick Action 4: Active Orders */}
            <div className="glass rounded-3xl p-6 border border-slate-200/50 dark:border-slate-800/50 shadow-sm flex flex-col justify-between hover:-translate-y-1 hover:shadow-md transition-all duration-300">
              <div className="space-y-4">
                <div className="p-3 w-fit bg-blue-500/10 text-blue-500 rounded-2xl">
                  <ClipboardList className="w-6 h-6" />
                </div>
                <h3 className="font-extrabold text-lg text-slate-800 dark:text-slate-100">Active Orders</h3>
                <p className="text-sm font-medium text-slate-500 dark:text-slate-400">
                  Track delivery progress, check ETA, and fetch delivery OTP codes.
                </p>
              </div>
              <div className="pt-6">
                <div className="p-3.5 bg-slate-100 dark:bg-slate-900 rounded-2xl text-xs font-semibold text-slate-500 text-center">
                  No active orders right now
                </div>
              </div>
            </div>

          </div>

        </div>

      </main>
    </div>
  );
};
