import { useState, useEffect, useCallback } from "react";
import { showErrorToast } from "../utils/apiError";
import PageLayout from "../components/layout/PageLayout";
import Card from "../components/Card";
import AddButton from "../components/common/AddButton";
import Modal from "../components/common/Modal";
import { useModal } from "../hooks/useModal";
import LoadingIndicator from "../components/common/LoadingIndicator";
import EmptyState from "../components/common/EmptyState";
import ErrorBoundary from "../components/common/ErrorBoundary";
import habitService from "../services/habitService";
import styles from "./HabitsPage.module.css";
import HabitItem from "../features/habits/HabitItem";
import CreateHabitForm from "../features/habits/CreateHabitForm";
import HabitStats from "../features/habits/HabitStats";
import { FiAlertTriangle, FiCompass } from "react-icons/fi";
import { useTranslation } from "react-i18next";

function HabitsPage() {
  const { t } = useTranslation();
  const [habits, setHabits] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const {
    isOpen: isAddModalOpen,
    openModal: openAddModal,
    closeModal: closeAddModal,
  } = useModal();

  const fetchHabits = useCallback(async () => {
    setLoading(true);
    setError(null);
    try {
      const response = await habitService.getAllHabits();
      setHabits(response.data);
    } catch (error) {
      showErrorToast(error, t("habits.loadError"));
      setError(t("habits.loadError"));
      console.error("Failed to fetch habits:", error);
    } finally {
      setLoading(false);
    }
  }, [t]);

  useEffect(() => {
    fetchHabits();
  }, [fetchHabits]);

  const handleHabitUpdate = (habitId, newCompletionDates) => {
    setHabits((currentHabits) =>
      currentHabits.map((h) =>
        h.id === habitId ? { ...h, completionDates: newCompletionDates } : h
      )
    );
  };

  const handleHabitDelete = (habitIdToDelete) => {
    setHabits((currentHabits) =>
      currentHabits.filter((h) => h.id !== habitIdToDelete)
    );
  };

  const handleHabitCreated = () => {
    fetchHabits();
    closeAddModal();
  };

  if (loading) {
    return (
      <PageLayout title={t("habits.title")}>
        <LoadingIndicator fullHeight messageKey="habits.loading" />
      </PageLayout>
    );
  }

  if (error) {
    return (
      <PageLayout title={t("habits.title")}>
        <EmptyState
          icon={<FiAlertTriangle />}
          title={t("habits.loadError")}
          description={t("habits.loadErrorDescription")}
          actionLabel={t("common.retry")}
          onAction={fetchHabits}
        />
      </PageLayout>
    );
  }

  return (
    <ErrorBoundary>
      <PageLayout
        title={t("habits.title")}
        headerAction={<AddButton label={t("habits.addHabit")} onClick={openAddModal} />}
      >
        <div className={styles.layoutGrid}>
          <Card>
            <h2 className={styles.sectionTitle}>{t("habits.myHabits")}</h2>
            {habits.length > 0 ? (
              <div className={styles.habitListContainer}>
                {habits.map((habit) => (
                  <HabitItem
                    key={habit.id}
                    habit={habit}
                    onUpdate={handleHabitUpdate}
                    onDelete={handleHabitDelete}
                  />
                ))}
              </div>
            ) : (
              <EmptyState
                compact
                icon={<FiCompass />}
                title={t("habits.noHabits")}
                description={t("habits.noHabitsDescription")}
                actionLabel={t("common.retry")}
                onAction={fetchHabits}
              />
            )}
          </Card>

          <HabitStats habits={habits} />
        </div>
      </PageLayout>

      <Modal
        isOpen={isAddModalOpen}
        onClose={closeAddModal}
        title={t("habits.addNew")}
      >
        <CreateHabitForm onHabitCreated={handleHabitCreated} />
      </Modal>
    </ErrorBoundary>
  );
}

export default HabitsPage;
