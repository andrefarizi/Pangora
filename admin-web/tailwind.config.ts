import type { Config } from 'tailwindcss';

const config: Config = {
  content: [
    './src/pages/**/*.{js,ts,jsx,tsx,mdx}',
    './src/components/**/*.{js,ts,jsx,tsx,mdx}',
    './src/app/**/*.{js,ts,jsx,tsx,mdx}',
  ],
  theme: {
    extend: {
      colors: {
        pangora: {
          50: '#EAF8F3',
          100: '#D6F2E9',
          500: '#10B981',
          600: '#0F9D6F',
          700: '#0A835D',
          900: '#064E3B',
        },
        cream: '#F8F7F3',
      },
    },
  },
  plugins: [],
};
export default config;
