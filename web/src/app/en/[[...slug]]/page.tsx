import { pagesIn } from '@/lib/page';

const { Page, generateStaticParams, generateMetadata } = pagesIn('en');

export const dynamicParams = false;
export { generateStaticParams, generateMetadata };
export default Page;
