/** @type {import('tailwindcss').Config} */
module.exports = {
  darkMode: ["class"],
  content: ["./index.html", "./src/**/*.{ts,tsx}"],
  theme: {
    extend: {
      colors: {
        background: "hsl(222.2 84% 4.9%)",
        foreground: "hsl(210 40% 98%)",
        card: "hsl(222.2 84% 4.9%)",
        "card-foreground": "hsl(210 40% 98%)",
        muted: "hsl(215 20.2% 16.9%)",
        "muted-foreground": "hsl(215 20.2% 65.1%)",
        primary: "hsl(217.2 91.2% 59.8%)",
        "primary-foreground": "hsl(222.2 47.4% 11.2%)",
        secondary: "hsl(210 40% 96.1%)",
        "secondary-foreground": "hsl(222.2 47.4% 11.2%)",
        accent: "hsl(210 40% 96.1%)",
        "accent-foreground": "hsl(222.2 47.4% 11.2%)"
      }
    }
  },
  plugins: []
};

