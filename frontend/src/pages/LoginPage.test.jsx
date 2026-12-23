import { render, screen, fireEvent, waitFor } from '@testing-library/react';
import { describe, it, expect, vi, beforeEach } from 'vitest';
import { MemoryRouter } from 'react-router-dom';
import toast from 'react-hot-toast';
import LoginPage from './LoginPage';

const mockLoginDemo = vi.fn().mockResolvedValue({});

// Mock hooks
vi.mock('../hooks/useAuth', () => ({
    useAuth: () => ({
        login: vi.fn(),
        loginDemo: mockLoginDemo,
    }),
}));

vi.mock('react-i18next', () => ({
    useTranslation: () => ({
        t: (key) => key,
        i18n: {
            language: 'en',
            changeLanguage: vi.fn(),
        },
    }),
}));

// Mock toast to avoid errors
vi.mock('react-hot-toast', () => ({
    default: {
        success: vi.fn(),
        error: vi.fn(),
    },
}));

describe('LoginPage', () => {
    beforeEach(() => {
        vi.clearAllMocks();
    });

    it('renders login form and demo CTA correctly', () => {
        render(
            <MemoryRouter>
                <LoginPage />
            </MemoryRouter>
        );

        expect(screen.getByText('auth.welcomeBack')).toBeInTheDocument();
        expect(screen.getByRole('button', { name: 'auth.tryDemo' })).toBeInTheDocument();
        expect(screen.getByLabelText('auth.username')).toBeInTheDocument();
        expect(screen.getByLabelText('auth.password')).toBeInTheDocument();
        expect(screen.getByRole('button', { name: 'auth.signIn' })).toBeInTheDocument();
    });

    it('updates input values on change and triggers demo login', async () => {
        render(
            <MemoryRouter>
                <LoginPage />
            </MemoryRouter>
        );

        const usernameInput = screen.getByLabelText('auth.username');
        const passwordInput = screen.getByLabelText('auth.password');

        fireEvent.change(usernameInput, { target: { value: 'testuser' } });
        fireEvent.change(passwordInput, { target: { value: 'password123' } });

        expect(usernameInput.value).toBe('testuser');
        expect(passwordInput.value).toBe('password123');

        fireEvent.click(screen.getByRole('button', { name: 'auth.tryDemo' }));
        await waitFor(() => expect(mockLoginDemo).toHaveBeenCalledTimes(1));
    });

    it('does not show a duplicate error toast when error was handled globally', async () => {
        const consoleErrorSpy = vi.spyOn(console, 'error').mockImplementation(() => {});
        mockLoginDemo.mockRejectedValueOnce({
            handledGlobally: true,
            response: { status: 429, data: { message: 'Rate limit exceeded.' } },
        });

        render(
            <MemoryRouter>
                <LoginPage />
            </MemoryRouter>
        );

        fireEvent.click(screen.getByRole('button', { name: 'auth.tryDemo' }));
        await waitFor(() => expect(mockLoginDemo).toHaveBeenCalledTimes(1));
        expect(toast.error).not.toHaveBeenCalled();

        consoleErrorSpy.mockRestore();
    });
});
