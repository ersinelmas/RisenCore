import { useState, useEffect, useCallback } from "react";
import PageLayout from "../components/layout/PageLayout";
import Card from "../components/Card";
import analyticsService from "../services/analyticsService";
import styles from "./WeeklyReviewPage.module.css";
import LoadingIndicator from "../components/common/LoadingIndicator";
import EmptyState from "../components/common/EmptyState";
import ErrorBoundary from "../components/common/ErrorBoundary";
import {
  FiAlertTriangle,
  FiBarChart2,
  FiCheckCircle,
  FiTrendingUp,
  FiDollarSign,
  FiActivity,
  FiInfo,
} from "react-icons/fi";
import { useTranslation } from "react-i18next";

function WeeklyReviewPage() {
  const [insights, setInsights] = useState(null);
  const [isLoading, setIsLoading] = useState(true);
  const [error, setError] = useState(null);
  const { t, i18n } = useTranslation();

  const fetchReview = useCallback(async () => {
    setIsLoading(true);
    setError(null);
    try {
      const response = await analyticsService.getWeeklyReview();
      setInsights(response.data);
    } catch (err) {
      setError(t("weeklyReview.error"));
      console.error("Failed to fetch weekly insights:", err);
    } finally {
      setIsLoading(false);
    }
  }, [t]);

  useEffect(() => {
    fetchReview();
  }, [fetchReview]);

  const formatDate = (isoDate) => {
    if (!isoDate) return "";
    return new Date(`${isoDate}T00:00:00Z`).toLocaleDateString(i18n.language, {
      month: "short",
      day: "numeric",
    });
  };

  const formatHighlightParams = (highlight) => {
    const params = { ...(highlight.params || {}) };
    if (params.category) {
      params.category = t(`finance.categories.${params.category}`, params.category);
    }
    return params;
  };

  const renderContent = () => {
    if (isLoading) {
      return (
        <Card>
          <LoadingIndicator fullHeight messageKey="weeklyReview.generating" />
        </Card>
      );
    }

    if (error) {
      return (
        <Card>
          <EmptyState
            icon={<FiAlertTriangle />}
            title={t("weeklyReview.error")}
            description={error}
            actionLabel={t("common.retry")}
            onAction={fetchReview}
          />
        </Card>
      );
    }

    if (!insights || !insights.hasActivity) {
      return (
        <Card>
          <EmptyState
            icon={<FiBarChart2 />}
            title={t("weeklyReview.empty")}
            description={t("weeklyReview.emptyDescription")}
          />
        </Card>
      );
    }

    const { taskSummary, habitSummary, budgetSummary, wellnessSummary, highlights } = insights;

    return (
      <div className={styles.container}>
        <Card className={styles.scoreCard}>
          <div className={styles.scoreHeader}>
            <div>
              <h2 className={styles.scoreTitle}>{t("weeklyReview.overallScore")}</h2>
              <p className={styles.periodText}>
                {formatDate(insights.periodStart)} — {formatDate(insights.periodEnd)}
              </p>
            </div>
            <div className={styles.scoreBadge}>
              <span className={styles.scoreValue}>{insights.overallScore}</span>
              <span className={styles.scoreMax}>/ 100</span>
            </div>
          </div>
          <div className={styles.progressTrack} aria-hidden="true">
            <div
              className={styles.progressFill}
              style={{ width: `${insights.overallScore}%` }}
            />
          </div>
        </Card>

        <div className={styles.kpiGrid}>
          <Card className={styles.kpiCard}>
            <div className={styles.kpiHeader}>
              <FiCheckCircle className={styles.kpiIcon} />
              <h3>{t("weeklyReview.tasksTitle")}</h3>
            </div>
            <div className={styles.kpiMain}>
              {taskSummary.completionRate}%
            </div>
            <p className={styles.kpiSub}>
              {t("weeklyReview.tasksDetail", {
                completed: taskSummary.completed,
                total: taskSummary.total,
                pending: taskSummary.pending,
              })}
            </p>
          </Card>

          <Card className={styles.kpiCard}>
            <div className={styles.kpiHeader}>
              <FiTrendingUp className={styles.kpiIcon} />
              <h3>{t("weeklyReview.habitsTitle")}</h3>
            </div>
            <div className={styles.kpiMain}>
              {habitSummary.completionsThisWeek}
            </div>
            <p className={styles.kpiSub}>
              {t("weeklyReview.habitsDetail", {
                streak: habitSummary.longestStreakDays,
                rate: habitSummary.consistencyRate,
              })}
            </p>
          </Card>

          <Card className={styles.kpiCard}>
            <div className={styles.kpiHeader}>
              <FiDollarSign className={styles.kpiIcon} />
              <h3>{t("weeklyReview.budgetTitle")}</h3>
            </div>
            <div className={styles.kpiMain}>
              ${Number(budgetSummary.netBalance || 0).toFixed(2)}
            </div>
            <p className={styles.kpiSub}>
              {t("weeklyReview.budgetDetail", {
                income: Number(budgetSummary.totalIncome || 0).toFixed(2),
                expense: Number(budgetSummary.totalExpense || 0).toFixed(2),
              })}
            </p>
          </Card>

          <Card className={styles.kpiCard}>
            <div className={styles.kpiHeader}>
              <FiActivity className={styles.kpiIcon} />
              <h3>{t("weeklyReview.wellnessTitle")}</h3>
            </div>
            <div className={styles.kpiMain}>
              {wellnessSummary.totalEntries}
            </div>
            <p className={styles.kpiSub}>
              {t("weeklyReview.wellnessDetail", {
                water: wellnessSummary.avgWaterLiters ?? "-",
                sleep: wellnessSummary.avgSleepHours ?? "-",
                exercise: wellnessSummary.totalExerciseMinutes ?? "-",
              })}
            </p>
          </Card>
        </div>

        <Card>
          <h2 className={styles.highlightsTitle}>{t("weeklyReview.highlightsTitle")}</h2>
          <ul className={styles.highlightsList}>
            {highlights.map((item, idx) => (
              <li
                key={`${item.code}-${idx}`}
                className={`${styles.highlightItem} ${styles[item.severity] || ""}`}
              >
                <FiInfo className={styles.highlightIcon} />
                <span>
                  {t(`weeklyReview.highlights.${item.code}`, formatHighlightParams(item))}
                </span>
              </li>
            ))}
          </ul>
        </Card>
      </div>
    );
  };

  return (
    <ErrorBoundary>
      <PageLayout title={t("weeklyReview.title")}>
        {renderContent()}
      </PageLayout>
    </ErrorBoundary>
  );
}

export default WeeklyReviewPage;
