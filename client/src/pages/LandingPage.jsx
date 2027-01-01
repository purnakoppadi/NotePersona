// The public start page. Every section has its own file in components/landing.
import { Navigate } from 'react-router-dom';
import Features from '@/components/landing/Features';
import FinalCall from '@/components/landing/FinalCall';
import Footer from '@/components/landing/Footer';
import Hero from '@/components/landing/Hero';
import HowItWorks from '@/components/landing/HowItWorks';
import Navbar from '@/components/landing/Navbar';
import Platforms from '@/components/landing/Platforms';
import { useAuth } from '@/context/AuthContext';

export default function LandingPage() {
  const { user, token, loading } = useAuth();

  if (!loading && token && user) {
    return <Navigate to="/app" replace />;
  }

  return (
    <>
      <Navbar />
      <main>
        <Hero />
        <Platforms />
        <HowItWorks />
        <Features />
        <FinalCall />
      </main>
      <Footer />
    </>
  );
}
