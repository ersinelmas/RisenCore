import { describe, it, expect, vi, beforeEach } from 'vitest';
import toast from 'react-hot-toast';
import { showErrorToast } from './apiError';

vi.mock('react-hot-toast', () => ({
  default: {
    error: vi.fn(),
    dismiss: vi.fn(),
  },
}));

describe('showErrorToast', () => {
  beforeEach(() => {
    vi.clearAllMocks();
  });

  it('skips toast.error and dismisses loading toast when handledGlobally is true', () => {
    showErrorToast({ handledGlobally: true }, 'Fallback error', 'loading-1');

    expect(toast.error).not.toHaveBeenCalled();
    expect(toast.dismiss).toHaveBeenCalledWith('loading-1');
  });

  it('does not call toast.dismiss when handledGlobally is true and no toastId is provided', () => {
    showErrorToast({ handledGlobally: true }, 'Fallback error');

    expect(toast.error).not.toHaveBeenCalled();
    expect(toast.dismiss).not.toHaveBeenCalled();
  });

  it('shows toast.error with optional toastId when error is not handled globally', () => {
    showErrorToast(new Error('Boom'), 'Request failed', 'loading-2');

    expect(toast.dismiss).not.toHaveBeenCalled();
    expect(toast.error).toHaveBeenCalledWith('Request failed', { id: 'loading-2' });
  });

  it('shows toast.error without options when toastId is omitted', () => {
    showErrorToast(new Error('Boom'), 'Request failed');

    expect(toast.error).toHaveBeenCalledWith('Request failed', undefined);
  });
});
