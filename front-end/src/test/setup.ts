import '@testing-library/jest-dom/vitest';
import { afterEach } from 'vitest';
import { cleanup } from '@testing-library/react';
import i18n from '@/i18n';

// Each test starts in English, the app's default language (I18N baseline).
afterEach(async () => {
  cleanup();
  await i18n.changeLanguage('en');
});
