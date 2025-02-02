import { describe, it, vi, expect, beforeEach, Mock } from 'vitest';
import { render } from '@testing-library/react';
import { MemoryRouter } from 'react-router-dom';
import UserContext from '@/lib/userContext';
import '@testing-library/jest-dom';
import ProtectedRoute from '@/layouts/ProtectedRoute';

vi.mock('react-router-dom', async () => {
  const actual = await vi.importActual('react-router-dom');
  return {
    ...actual,
    Navigate: ({ to }: { to: string }) => {
      mockNavigate(to);
      return null;
    },
  };
});

let mockNavigate: Mock;

beforeEach(() => {
  mockNavigate = vi.fn();
});

describe('ProtectedRoute Component', () => {
  it('renders child component if user exists', () => {
    const mockUser = { auth: 'auth', id: 1, userName: 'sdf' };

    const { getByText } = render(
      <UserContext.Provider value={[mockUser, vi.fn()]}>
        <MemoryRouter>
          <ProtectedRoute>
            <div>Protected Content</div>
          </ProtectedRoute>
        </MemoryRouter>
      </UserContext.Provider>
    );

    expect(getByText('Protected Content')).toBeInTheDocument();
  });

  it('redirects to home (/) if user is not logged in', () => {
    render(
      <UserContext.Provider value={[null, vi.fn()]}>
        <MemoryRouter>
          <ProtectedRoute>
            <div>Protected Content</div>
          </ProtectedRoute>
        </MemoryRouter>
      </UserContext.Provider>
    );

    expect(mockNavigate).toHaveBeenCalledWith('/');
  });
});
