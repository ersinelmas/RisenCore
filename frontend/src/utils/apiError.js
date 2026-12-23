import toast from 'react-hot-toast';

export function showErrorToast(error, message, toastId) {
  if (error?.handledGlobally) {
    if (toastId) {
      toast.dismiss(toastId);
    }
    return;
  }

  toast.error(message, toastId ? { id: toastId } : undefined);
}
