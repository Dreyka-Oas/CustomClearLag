import { createMDX } from 'fumadocs-mdx/next';

/** @type {import('next').NextConfig} */
const config = {
  output: 'export',
  reactStrictMode: true,
  // French and English each have their own root layout, so the 404 page needs a file of its own.
  experimental: { globalNotFound: true },
};

export default createMDX()(config);
