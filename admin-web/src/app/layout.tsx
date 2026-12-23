import type { Metadata } from 'next';
import { Poppins } from 'next/font/google';
import { FeedbackProvider } from '@/components/ui';
import './globals.css';

const poppins = Poppins({
  subsets: ['latin'],
  weight: ['400', '500', '600', '700', '800'],
});

export const metadata: Metadata = {
  title: 'Pangora Admin',
  description: 'Panel moderasi, data warung, bahan, dan pengaturan Pangora',
};

export default function RootLayout({ children }: { children: React.ReactNode }) {
  return (
    <html lang="id">
      <body className={poppins.className}>
        <FeedbackProvider>{children}</FeedbackProvider>
      </body>
    </html>
  );
}
