import { useState } from "react";
import { useNavigate, Link } from "react-router-dom";
import toast from "react-hot-toast";
import { showErrorToast } from "../utils/apiError";
import authService from "../services/authService";
import styles from "./LoginPage.module.css";
import AuthLayout from "../components/auth/AuthLayout";
import { useTranslation } from "react-i18next";

function RegisterPage() {
  const [username, setUsername] = useState("");
  const [password, setPassword] = useState("");
  const [loading, setLoading] = useState(false);
  const navigate = useNavigate();
  const { t } = useTranslation();

  const handleRegister = async (event) => {
    event.preventDefault();
    setLoading(true);
    try {
      await authService.register({
        username: username.trim(),
        password,
      });
      toast.success(t("auth.registerSuccess"));
      navigate("/login");
    } catch (err) {
      const errorMessage =
        err.response?.data?.message || t("auth.registerFailed");
      showErrorToast(err, errorMessage);
      console.error("Registration failed:", err);
    } finally {
      setLoading(false);
    }
  };

  return (
    <AuthLayout>
      <div className={styles.formWrapper}>
        <h1 className={styles.title}>{t("auth.createAccount")}</h1>
        <p className={styles.subtitle}>{t("auth.startStructuring")}</p>

        <form onSubmit={handleRegister}>
          <div className={styles.inputGroup}>
            <label htmlFor="username" className={styles.label}>
              {t("auth.username")}
            </label>
            <input
              type="text"
              id="username"
              value={username}
              onChange={(e) => setUsername(e.target.value)}
              required
              minLength={3}
              maxLength={20}
              pattern="^[a-zA-Z0-9_.\-]+$"
              className={styles.input}
              autoComplete="username"
            />
          </div>

          <div className={styles.inputGroup}>
            <label htmlFor="password" className={styles.label}>
              {t("auth.password")}
            </label>
            <input
              type="password"
              id="password"
              value={password}
              onChange={(e) => setPassword(e.target.value)}
              required
              minLength={8}
              maxLength={64}
              className={styles.input}
              autoComplete="new-password"
            />
          </div>

          <div className={styles.formActions}>
            <button type="submit" disabled={loading} className={styles.primarySubmit}>
              {loading ? t("auth.creatingAccount") : t("auth.createAccount")}
            </button>
          </div>
        </form>

        <p className={styles.linkText}>
          {t("auth.alreadyHaveAccount")} <Link to="/login">{t("auth.signIn")}</Link>
        </p>

        <p className={styles.disclaimer}>{t("auth.sandboxDisclaimer")}</p>
      </div>
    </AuthLayout>
  );
}

export default RegisterPage;
