import { useState, useEffect, useCallback } from "react";
import toast from "react-hot-toast";
import { showErrorToast } from "../utils/apiError";
import { useTranslation } from "react-i18next";
import taskService from "../services/taskService";

export function useTasks() {
  const { t } = useTranslation();
  const [tasks, setTasks] = useState([]);
  const [loadingTasks, setLoadingTasks] = useState(true);
  const [isCreating, setIsCreating] = useState(false);
  const [editingTaskId, setEditingTaskId] = useState(null);
  const [editingText, setEditingText] = useState("");
  const [error, setError] = useState(null);

  const fetchTasks = useCallback(async () => {
    setLoadingTasks(true);
    setError(null);
    try {
      const response = await taskService.getAllTasks();
      setTasks(response.data);
    } catch (error) {
      showErrorToast(error, t("tasks.loadError"));
      setError(t("tasks.loadError"));
      console.error("Failed to fetch tasks:", error);
    } finally {
      setLoadingTasks(false);
    }
  }, [t]);

  useEffect(() => {
    fetchTasks();
  }, [fetchTasks]);

  const createTask = useCallback(
    async (description, onSuccessCallback) => {
      if (!description.trim()) {
        toast.error(t("tasks.descriptionEmpty"));
        return;
      }
      const toastId = toast.loading(t("tasks.creating"));
      setIsCreating(true);
      try {
        await taskService.createTask(description);
        await fetchTasks();
        toast.success(t("tasks.createSuccess"), { id: toastId });
        if (onSuccessCallback) {
          onSuccessCallback();
        }
      } catch (err) {
        showErrorToast(err, t("tasks.createError"), toastId);
        console.error("Error creating task:", err);
      } finally {
        setIsCreating(false);
      }
    },
    [fetchTasks, t]
  );

  const toggleTaskComplete = useCallback(async (taskToToggle) => {
    setTasks((currentTasks) =>
      currentTasks.map((t) =>
        t.id === taskToToggle.id ? { ...t, completed: !t.completed } : t
      )
    );

    try {
      await taskService.updateTask(taskToToggle.id, {
        completed: !taskToToggle.completed,
      });
    } catch (err) {
      showErrorToast(err, t("tasks.updateError"));
      console.error("Error updating task completion:", err);
      setTasks((currentTasks) =>
        currentTasks.map((t) =>
          t.id === taskToToggle.id
            ? { ...t, completed: taskToToggle.completed }
            : t
        )
      );
    }
  }, [t]);

  const deleteTask = useCallback(
    async (taskToDelete) => {
      const toastId = toast.loading(t("tasks.deleting"));
      setTasks((currentTasks) =>
        currentTasks.filter((t) => t.id !== taskToDelete.id)
      );

      try {
        await taskService.deleteTask(taskToDelete.id);
        toast.success(t("tasks.deleted"), { id: toastId });
      } catch (err) {
        showErrorToast(err, t("tasks.deleteError"), toastId);
        console.error("Error deleting task:", err);
        await fetchTasks();
      }
    },
    [fetchTasks, t]
  );

  const updateTaskDescription = useCallback(
    async (taskToSave, newDescription) => {
      if (!newDescription.trim()) {
        toast.error(t("tasks.descriptionEmpty"));
        return;
      }
      const toastId = toast.loading(t("tasks.saving"));

      setTasks((currentTasks) =>
        currentTasks.map((t) =>
          t.id === taskToSave.id ? { ...t, description: newDescription } : t
        )
      );
      setEditingTaskId(null);

      try {
        await taskService.updateTask(taskToSave.id, {
          description: newDescription,
          completed: taskToSave.completed,
        });
        toast.success(t("tasks.updated"), { id: toastId });
      } catch (err) {
        showErrorToast(err, t("tasks.saveError"), toastId);
        console.error("Error updating task description:", err);
        await fetchTasks();
      }
    },
    [fetchTasks, t]
  );

  return {
    tasks,
    loadingTasks,
    error,
    isCreating,
    createTask,
    deleteTask,
    toggleTaskComplete,
    editingTaskId,
    setEditingTaskId,
    editingText,
    setEditingText,
    updateTaskDescription,
  };
}