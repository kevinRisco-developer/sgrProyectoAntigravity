"use client";
import { useState } from "react";
import styles from "./page.module.css";

export default function Login() {
  const [step, setStep] = useState(1);
  const [correo, setCorreo] = useState("");
  const [password, setPassword] = useState("");
  const [mfaCode, setMfaCode] = useState("");
  const [qrUrl, setQrUrl] = useState(null);
  const [error, setError] = useState(null);
  const [loading, setLoading] = useState(false);

  const handleLogin = async (e) => {
    e.preventDefault();
    setError(null);
    setLoading(true);
    try {
      const res = await fetch("http://localhost:8080/api/auth/login", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ correo, password })
      });
      const data = await res.json();
      if (!res.ok) throw new Error(data.message || "Credenciales inválidas");

      // Caso 1: Cliente → Recibe token directamente (sin MFA)
      if (data.token) {
        localStorage.setItem("token", data.token);
        localStorage.setItem("userId", data.userId);
        localStorage.setItem("role", data.role);
        window.location.href = "/dashboard";
        return;
      }

      // Caso 2: Admin/Vendedor primer ingreso → Necesita configurar Google Authenticator
      if (data.requiresMfaSetup) {
        setQrUrl(data.mfaQrUrl);
        setStep(2);
        return;
      }

      // Caso 3: Admin/Vendedor ya configurado → Pedir PIN
      if (data.mfaRequired) {
        setStep(3);
      }
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  };

  const handleMfa = async (e) => {
    e.preventDefault();
    setError(null);
    setLoading(true);
    try {
      const res = await fetch("http://localhost:8080/api/auth/mfa-verify", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ correo, mfaCode })
      });
      
      const data = await res.json();
      if (!res.ok) throw new Error(data || "Código MFA inválido");

      localStorage.setItem("token", data.token);
      localStorage.setItem("userId", data.userId);
      localStorage.setItem("role", data.role);
      window.location.href = "/dashboard";
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className={styles.container}>
      <div className={styles.leftPanel}>
        <div className={styles.logoArea}>
          <h1>Soluciones Gráficas Risco</h1>
          <p>The Precision Press</p>
        </div>
      </div>
      
      <div className={styles.rightPanel}>
        <div className={styles.card}>
          <div className={styles.header}>
            <h2>Acceso Seguro</h2>
            <p>Plataforma de Gestión Empresarial</p>
          </div>

          {error && <div className={styles.errorBanner}>{error}</div>}

          {step === 1 && (
            <form onSubmit={handleLogin} className={styles.form}>
              <div className={styles.formGroup}>
                <label>Correo Electrónico</label>
                <input 
                  type="email" 
                  value={correo} 
                  onChange={(e) => setCorreo(e.target.value)} 
                  placeholder="admin@risco.com"
                  required 
                />
              </div>
              <div className={styles.formGroup}>
                <label>Contraseña</label>
                <input 
                  type="password" 
                  value={password} 
                  onChange={(e) => setPassword(e.target.value)} 
                  placeholder="••••••••"
                  required 
                />
              </div>
              <button type="submit" className={styles.primaryBtn} disabled={loading}>
                {loading ? "Validando..." : "Ingresar"}
              </button>
            </form>
          )}

          {step === 2 && (
            <div className={styles.mfaSetup}>
              <h3>Configura Google Authenticator</h3>
              <p>Por políticas de seguridad de la empresa, es requisito vincular tu dispositivo móvil antes de continuar.</p>
              <div className={styles.qrContainer}>
                {qrUrl ? <img src={qrUrl} alt="Google Auth QR Code" /> : <p>Cargando QR...</p>}
              </div>
              <button onClick={() => setStep(3)} className={styles.secondaryBtn}>
                Ya escaneé el código
              </button>
            </div>
          )}

          {step === 3 && (
            <form onSubmit={handleMfa} className={styles.form}>
              <div className={styles.formGroup}>
                <label>Código de Seguridad (PIN de 6 dígitos)</label>
                <input 
                  type="text" 
                  maxLength="6" 
                  value={mfaCode} 
                  onChange={(e) => setMfaCode(e.target.value.replace(/\D/g, ''))} 
                  placeholder="000000"
                  style={{ textAlign: 'center', letterSpacing: '4px', fontSize: '1.5rem' }}
                  required 
                />
              </div>
              <button type="submit" className={styles.accentBtn} disabled={loading}>
                {loading ? "Verificando..." : "Validar Token"}
              </button>
            </form>
          )}
        </div>
      </div>
    </div>
  );
}
