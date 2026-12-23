import { useState } from "react";
import { useNavigate } from "react-router-dom";
import toast from "react-hot-toast";
import { showErrorToast } from "../utils/apiError";
import { useAuth } from "../hooks/useAuth";
import PageLayout from "../components/layout/PageLayout";
import ChangePasswordForm from "../components/profile/ChangePasswordForm";
import ProfileDetails from "../components/profile/ProfileDetails";
import Card from "../components/Card";
import Modal from "../components/common/Modal";
import modalStyles from "../components/common/Modal.module.css";
import { useModal } from "../hooks/useModal";
import userService from "../services/userService";
import styles from "./ProfilePage.module.css";
import { useTranslation } from "react-i18next";

function ProfilePage() {
  const { user, logout } = useAuth();
  const { t } = useTranslation();
  const navigate = useNavigate();
  const [activeTab, setActiveTab] = useState("details");
  const [exporting, setExporting] = useState(false);
  const [deleting, setDeleting] = useState(false);
  const {
    isOpen: isDeleteModalOpen,
    openModal: openDeleteModal,
    closeModal: closeDeleteModal,
  } = useModal();

  const userInitial = user?.username
    ? user.username.charAt(0).toUpperCase()
    : "?";

  const handleExport = async () => {
    setExporting(true);
    try {
      const response = await userService.exportMyData();
      const blob = new Blob([JSON.stringify(response.data, null, 2)], {
        type: "application/json",
      });
      const url = URL.createObjectURL(blob);
      const link = document.createElement("a");
      link.href = url;
      link.download = `risencore-${user?.username || "export"}.json`;
      document.body.appendChild(link);
      link.click();
      link.remove();
      URL.revokeObjectURL(url);
      toast.success(t("profile.exportSuccess"));
    } catch (error) {
      console.error("Failed to export user data:", error);
      showErrorToast(error, t("profile.exportError"));
    } finally {
      setExporting(false);
    }
  };

  const confirmDeleteAccount = async () => {
    closeDeleteModal();
    setDeleting(true);
    const toastId = toast.loading(t("profile.deletingAccount"));
    try {
      await userService.deleteMyAccount();
      toast.success(t("profile.accountDeleted"), { id: toastId });
      logout();
      navigate("/login");
    } catch (error) {
      const msg = error.response?.data?.message || t("profile.deleteAccountError");
      showErrorToast(error, msg, toastId);
    } finally {
      setDeleting(false);
    }
  };

  const isAdminAccount = user?.accountType === "ADMIN" || user?.roles?.includes("ADMIN");

  return (
    <PageLayout title={t("profile.title")}>
      <div className={styles.profileHeader}>
        <div className={styles.avatar}>{userInitial}</div>
        <div className={styles.userInfo}>
          <h2>{user?.username}</h2>
          <p>{t(`profile.accountTypes.${user?.accountType || "SANDBOX"}`)}</p>
        </div>
      </div>

      <div className={styles.tabs} role="tablist">
        <button
          type="button"
          role="tab"
          aria-selected={activeTab === "details"}
          className={`${styles.tabButton} ${activeTab === "details" ? styles.active : ""}`}
          onClick={() => setActiveTab("details")}
        >
          {t("profile.profileDetails")}
        </button>
        <button
          type="button"
          role="tab"
          aria-selected={activeTab === "password"}
          className={`${styles.tabButton} ${activeTab === "password" ? styles.active : ""}`}
          onClick={() => setActiveTab("password")}
        >
          {t("profile.changePassword")}
        </button>
      </div>

      <div className={styles.tabContent}>
        {activeTab === "details" && (
          <div className={styles.sectionStack}>
            <ProfileDetails />

            <Card>
              <h2 className={styles.sectionHeading}>
                {t("profile.dataPrivacyTitle")}
              </h2>
              <p className={styles.noticeText}>{t("profile.deleteAccountDescription")}</p>
              <div className={styles.actionRow}>
                <button
                  type="button"
                  className={styles.button}
                  onClick={handleExport}
                  disabled={exporting}
                >
                  {exporting ? t("profile.exporting") : t("profile.exportData")}
                </button>
                <button
                  type="button"
                  className={styles.dangerButton}
                  onClick={openDeleteModal}
                  disabled={deleting || isAdminAccount}
                >
                  {t("profile.deleteAccountButton")}
                </button>
              </div>
              {isAdminAccount && (
                <p className={styles.noticeText}>{t("profile.adminDeleteDisabled")}</p>
              )}
            </Card>
          </div>
        )}
        {activeTab === "password" && <ChangePasswordForm />}
      </div>

      <Modal
        isOpen={isDeleteModalOpen}
        onClose={closeDeleteModal}
        title={t("profile.deleteAccountTitle")}
        actions={
          <>
            <button className={modalStyles.actionButton} onClick={closeDeleteModal}>
              {t("common.cancel")}
            </button>
            <button
              className={`${modalStyles.actionButton} ${modalStyles.confirmButton}`}
              onClick={confirmDeleteAccount}
            >
              {t("common.delete")}
            </button>
          </>
        }
      >
        <p>{t("profile.deleteAccountConfirm")}</p>
      </Modal>
    </PageLayout>
  );
}

export default ProfilePage;
