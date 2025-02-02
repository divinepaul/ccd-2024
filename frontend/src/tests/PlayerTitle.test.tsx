import { describe, it, expect, beforeEach, afterEach, vi } from 'vitest';
import { render, screen, waitFor } from '@testing-library/react';
import { Color } from '@/lib/types.d';
import '@testing-library/jest-dom';
import PlayerTitle from '@/components/PlayerTitle';

// Mock fetch globally
beforeEach(() => {
  global.fetch = vi.fn();
});

afterEach(() => {
  vi.restoreAllMocks();
});

const mockUserData = { userName: 'TestPlayer' };

describe('PlayerTitle Component', () => {
  it('fetches and displays the player name', async () => {
    vi.mocked(fetch).mockResolvedValueOnce({
      json: vi.fn().mockResolvedValueOnce(mockUserData),
    } as unknown as Response);

    render(<PlayerTitle userId={1} />);

    expect(fetch).toHaveBeenCalledWith('/3chess/api/user/1');

    await waitFor(() => expect(screen.getByText('TestPlayer')).toBeInTheDocument());
  });

  it('shows loading spinner while fetching', async () => {
    vi.mocked(fetch).mockResolvedValueOnce({
      json: vi.fn().mockResolvedValueOnce(mockUserData),
    } as unknown as Response);

    render(<PlayerTitle userId={2} />);

    expect(screen.getByTestId('loader-icon')).toBeInTheDocument();

    await waitFor(() => expect(screen.getByText('TestPlayer')).toBeInTheDocument());
  });

  it('displays swords icon if isActivePlayer is true', async () => {
    vi.mocked(fetch).mockResolvedValueOnce({
      json: vi.fn().mockResolvedValueOnce(mockUserData),
    } as unknown as Response);

    render(<PlayerTitle userId={3} isActivePlayer={true} />);

    await waitFor(() => expect(screen.getByText('TestPlayer')).toBeInTheDocument());

    expect(screen.getByTestId('swords-icon')).toBeInTheDocument();
  });

  it('displays correct pawn image when color prop is provided', async () => {
    vi.mocked(fetch).mockResolvedValueOnce({
      json: vi.fn().mockResolvedValueOnce(mockUserData),
    } as unknown as Response);

    render(<PlayerTitle userId={4} color={Color.RED} />);

    await waitFor(() => expect(screen.getByText('TestPlayer')).toBeInTheDocument());

    const pawnImage = screen.getByRole('img', { hidden: true });
    expect(pawnImage).toHaveAttribute('src', '/red/Pawn.png');
  });
});
