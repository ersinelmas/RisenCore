import { useState } from "react";
import { useAuth } from "../hooks/useAuth";
import { useNavigate, Link } from "react-router-dom";
import toast from "react-hot-toast";
import { showErrorToast } from "../utils/apiError";
import styles from "./LoginPage.module.css";
import AuthLayout from "../components/auth/AuthLayout";
import { useTranslation } from "react-i18next";

function LoginPage() {
  const [username, setUsername] = useState("");
  const [password, setPassword] = useState("");
  const [loading, setLoading] = useState(false);
  const [demoLoading, setDemoLoading] = useState(false);
  const { login, loginDemo } = useAuth();
  const navigate = useNavigate();
  const { t } = useTranslation();

  const handleLogin = async (event) => {
    event.preventDefault();
    setLoading(true);

    try {
      await login(username, password);
      toast.success(t("auth.loginSuccess"));
      navigate("/");
    } catch (err) {
      const errorMessage =
        err.response?.data?.message ||
        t("auth.loginFailed");
      showErrorToast(err, errorMessage);
      console.error("Login failed:", err);
    } finally {
      setLoading(false);
    }
  };

  const handleDemoLogin = async () => {
    setDemoLoading(true);
    try {
      await loginDemo();
      toast.success(t("auth.demoStarted"));
      navigate("/");
    } catch (err) {
      const errorMessage =
        err.response?.data?.message || t("auth.demoFailed");
      showErrorToast(err, errorMessage);
      console.error("Demo session failed:", err);
    } finally {
      setDemoLoading(false);
    }
  };

  return (
    <AuthLayout>
      <div className={styles.formWrapper}>
        <h1 className={styles.title}>{t("auth.welcomeBack")}</h1>
        <p className={styles.subtitle}>
          {t("auth.enterCredentials")}
        </p>

        <button
          type="button"
          onClick={handleDemoLogin}
          disabled={demoLoading || loading}
          className={styles.demoButton}
        >
          {demoLoading ? t("auth.startingDemo") : t("auth.tryDemo")}
        </button>

        <div className={styles.divider}>{t("auth.orSignIn")}</div>

        <form onSubmit={handleLogin}>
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
              className={styles.input}
              autoComplete="current-password"
            />
          </div>
          <div className={styles.formActions}>
            <button type="submit" disabled={loading || demoLoading} className={styles.button}>
              {loading ? t("auth.signingIn") : t("auth.signIn")}
            </button>
          </div>
        </form>

        <p className={styles.linkText}>
          {t("auth.dontHaveAccount")} <Link to="/register">{t("auth.createOne")}</Link>
        </p>

        <p className={styles.disclaimer}>{t("auth.demoDisclaimer")}</p>
      </div>
    </AuthLayout>
  );
}

export default LoginPage;
