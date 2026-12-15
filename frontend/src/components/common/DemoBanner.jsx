import { useState } from "react";
import { FiInfo, FiX } from "react-icons/fi";
import { useTranslation } from "react-i18next";
import { useAuth } from "../../hooks/useAuth";
import styles from "./DemoBanner.module.css";

function DemoBanner() {
  const { user } = useAuth();
  const { t, i18n } = useTranslation();
  const [dismissed, setDismissed] = useState(false);

  if (!user || user.accountType === "ADMIN" || dismissed) {
    return null;
  }

  const formattedExpiry = user.expiresAt
    ? new Date(user.expiresAt.endsWith("Z") ? user.expiresAt : `${user.expiresAt}Z`).toLocaleString(
        i18n.language,
        {
          month: "short",
          day: "numeric",
          hour: "2-digit",
          minute: "2-digit",
        }
      )
    : null;

  const isDemo = user.accountType === "DEMO";

  return (
    <div className={styles.banner} role="status">
      <FiInfo className={styles.icon} aria-hidden="true" />
      <span className={styles.text}>
        {isDemo
          ? t("banner.demoNotice", { date: formattedExpiry || "" })
          : t("banner.sandboxNotice")}
      </span>
      <button
        type="button"
        className={styles.closeButton}
        onClick={() => setDismissed(true)}
        aria-label={t("common.close")}
      >
        <FiX size={16} />
      </button>
    </div>
  );
}

export default DemoBanner;
