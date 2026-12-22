import { render, screen } from '@testing-library/react';
import { MemoryRouter } from 'react-router';
import { describe, expect, it } from 'vitest';
import Home from './home';

describe('home-menu (as-built baseline)', () => {
  it('HOME-01 shows the five menu entries with their current destinations', () => {
    render(
      <MemoryRouter>
        <Home />
      </MemoryRouter>,
    );

    const links = screen.getAllByRole('link');
    expect(links.map((a) => a.getAttribute('href'))).toEqual([
      '/about',
      '/projects',
      '/experiences',
      '/statistics',
      '/Contatos',
    ]);
  });
});
