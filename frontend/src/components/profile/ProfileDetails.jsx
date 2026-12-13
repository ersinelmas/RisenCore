import Card from "../Card";
import { useAuth } from "../../hooks/useAuth";
import styles from './ProfileDetails.module.css';

import { useTranslation } from "react-i18next";

function ProfileDetails() {
    const { user } = useAuth();
    const { t, i18n } = useTranslation();

    const formattedExpiry = user?.expiresAt
        ? new Date(user.expiresAt.endsWith("Z") ? user.expiresAt : `${user.expiresAt}Z`).toLocaleString(
            i18n.language,
            {
                year: "numeric",
                month: "short",
                day: "numeric",
                hour: "2-digit",
                minute: "2-digit",
            }
        )
        : t("profile.neverExpires");

    return (
        <Card>
            <h2 className={styles.title}>{t("profile.accountInfo")}</h2>
            <div className={styles.infoGrid}>
                <div className={styles.infoLabel}>{t("profile.username")}</div>
                <div className={styles.infoValue}>{user?.username}</div>

                <div className={styles.infoLabel}>{t("profile.accountType")}</div>
                <div className={styles.infoValue}>
                    {t(`profile.accountTypes.${user?.accountType || "SANDBOX"}`)}
                </div>

                <div className={styles.infoLabel}>{t("profile.expiresAt")}</div>
                <div className={styles.infoValue}>{formattedExpiry}</div>

                <div className={styles.infoLabel}>{t("profile.roles")}</div>
                <div className={styles.infoValue}>
                    {user?.roles?.map(role => (
                        <span
                            key={role}
                            className={`${styles.roleBadge} ${role === 'ADMIN' ? styles.roleAdmin : styles.roleUser
                                }`}
                        >
                            {role.replace('ROLE_', '')}
                        </span>
                    ))}
                </div>
            </div>
        </Card>
    );
}

export default ProfileDetails;
