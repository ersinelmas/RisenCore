import { useTranslation } from "react-i18next";
import BrandLogo from "../common/BrandLogo";
import styles from "./AuthLayout.module.css";

function AuthLayout({ children }) {
  const { i18n } = useTranslation();
  const isTurkish = i18n.language?.startsWith("tr");

  const toggleLanguage = () => {
    i18n.changeLanguage(isTurkish ? "en" : "tr");
  };

  return (
    <div className={styles.authContainer}>
      <div className={styles.formCard}>
        <div className={styles.cardHeader}>
          <div className={styles.brand}>
            <BrandLogo size={30} />
            <span className={styles.brandName}>RisenCore</span>
          </div>
          <button
            type="button"
            onClick={toggleLanguage}
            className={styles.langToggle}
            aria-label={isTurkish ? "Switch to English" : "Türkçeye geç"}
          >
            {isTurkish ? "EN" : "TR"}
          </button>
        </div>

        {children}
      </div>
    </div>
  );
}

export default AuthLayout;
