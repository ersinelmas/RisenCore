import { useState } from "react";
import toast from "react-hot-toast";
import { showErrorToast } from "../../utils/apiError";
import habitService from "../../services/habitService";
import styles from "./CreateHabitForm.module.css";
import { useTranslation } from "react-i18next";

const FREQUENCY_TYPES = ["DAILY", "WEEKLY"];

function CreateHabitForm({ onHabitCreated }) {
  const { t } = useTranslation();
  const [name, setName] = useState("");
  const [frequency, setFrequency] = useState("DAILY");
  const [targetCount, setTargetCount] = useState(1);
  const [isSubmitting, setIsSubmitting] = useState(false);

  const handleSubmit = async (e) => {
    e.preventDefault();
    setIsSubmitting(true);
    const toastId = toast.loading(t("habits.adding"));
    try {
      // For DAILY habits, targetCount should always be 1
      const habitData = {
        name,
        frequency,
        targetCount: frequency === "DAILY" ? 1 : targetCount,
      };
      await habitService.createHabit(habitData);
      toast.success(t("habits.habitCreated"), { id: toastId });
      onHabitCreated(); // Notify parent component

      setName("");
      setFrequency("DAILY");
      setTargetCount(1);
    } catch (error) {
      showErrorToast(error, error.response?.data?.message || t("habits.createHabitError"), toastId);
      console.error("Habit creation failed:", error);
    } finally {
      setIsSubmitting(false);
    }
  };

  return (
    <form onSubmit={handleSubmit} className={styles.form}>
      <div className={styles.formGroup}>
        <label className={styles.label} htmlFor="habit-name">
          {t("habits.habitName")}
        </label>
        <input
          id="habit-name"
          type="text"
          value={name}
          onChange={(e) => setName(e.target.value)}
          required
          className={styles.input}
        />
      </div>
      <div className={styles.formGroup}>
        <label className={styles.label} htmlFor="habit-frequency">
          {t("habits.frequency")}
        </label>
        <select
          id="habit-frequency"
          value={frequency}
          onChange={(e) => setFrequency(e.target.value)}
          className={styles.select}
        >
          {FREQUENCY_TYPES.map((type) => (
            <option key={type} value={type}>
              {t(`habits.frequencyTypes.${type}`, type)}
            </option>
          ))}
        </select>
      </div>
      {frequency === "WEEKLY" && (
        <div className={styles.formGroup}>
          <label className={styles.label} htmlFor="habit-target">
            {t("habits.weeklyTarget")}
          </label>
          <input
            id="habit-target"
            type="number"
            min="1"
            max="7"
            value={targetCount}
            onChange={(e) => setTargetCount(parseInt(e.target.value, 10))}
            required
            className={styles.input}
          />
        </div>
      )}
      <div className={styles.formActions}>
        <button type="submit" disabled={isSubmitting} className={styles.button}>
          {isSubmitting ? t("habits.adding") : t("habits.addHabit")}
        </button>
      </div>
    </form>
  );
}

export default CreateHabitForm;
