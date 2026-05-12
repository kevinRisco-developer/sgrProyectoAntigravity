"use client";
import styles from "./dashboard.module.css";

export default function Dashboard() {
  return (
    <div className={styles.container}>
      <header className={styles.welcomeSection}>
        <h1>Panel de Control</h1>
        <p>Bienvenido, Admin User (Supervisor)</p>
      </header>
      
      <section className={styles.statsGrid}>
        <div className={styles.statCard}>
          <div className={styles.statInfo}>
            <h3>Ventas Totales</h3>
            <div className={styles.statValue}>S/ 128,450.00</div>
          </div>
          <span className={`material-symbols-outlined ${styles.statIcon}`}>payments</span>
        </div>
        
        <div className={styles.statCard}>
          <div className={styles.statInfo}>
            <h3>Cotizaciones Pendientes</h3>
            <div className={styles.statValue}>24</div>
          </div>
          <span className={`material-symbols-outlined ${styles.statIcon}`}>request_quote</span>
        </div>
        
        <div className={styles.statCard}>
          <div className={styles.statInfo}>
            <h3>Margen Promedio</h3>
            <div className={styles.statValue}>32.8%</div>
          </div>
          <span className={`material-symbols-outlined ${styles.statIcon}`}>trending_up</span>
        </div>
        
        <div className={styles.statCard}>
          <div className={styles.statInfo}>
            <h3>Mejor Vendedor</h3>
            <div className={styles.statValue}>Juan Pérez</div>
            <small style={{ color: "var(--text-secondary)" }}>S/ 42,300 este mes</small>
          </div>
          <span className={`material-symbols-outlined ${styles.statIcon}`}>stars</span>
        </div>
      </section>

      <div className={styles.mainGrid}>
        <section className={styles.card}>
          <h2><span className="material-symbols-outlined">analytics</span> Rendimiento de Ventas</h2>
          <div style={{ height: "300px", display: "flex", alignItems: "center", justifyContent: "center", background: "var(--surface-container-low)", borderRadius: "var(--radius-md)", color: "var(--text-muted)" }}>
             [ Gráfico de Ingresos Mensuales ]
          </div>
          
          <div style={{ marginTop: "2rem" }}>
            <h3 style={{ fontSize: "0.9rem", marginBottom: "1rem" }}>Top Productos</h3>
            <div className={styles.productList}>
              <div className={styles.productItem}>
                <div>
                  <div style={{ fontWeight: "700" }}>Brochures A4</div>
                  <small style={{ color: "var(--text-secondary)" }}>Papel Couché 150g</small>
                </div>
                <div style={{ textAlign: "right" }}>
                  <div style={{ fontWeight: "700" }}>S/ 12.5k</div>
                  <span className={`${styles.badge} ${styles.success}`}>Líder</span>
                </div>
              </div>
              <div className={styles.productItem}>
                <div>
                  <div style={{ fontWeight: "700" }}>Tarjetas de Visita</div>
                  <small style={{ color: "var(--text-secondary)" }}>Mate + Sectorizado UV</small>
                </div>
                <div style={{ textAlign: "right" }}>
                  <div style={{ fontWeight: "700" }}>S/ 8.2k</div>
                  <span className={`${styles.badge} ${styles.success}`}>Estable</span>
                </div>
              </div>
            </div>
          </div>
        </section>

        <section style={{ display: "flex", flexDirection: "column", gap: "1.5rem" }}>
          <div className={styles.card}>
            <h2><span className="material-symbols-outlined">warning</span> Atención Requerida</h2>
            <div className={styles.productList}>
              <div className={styles.productItem}>
                <div>
                  <div style={{ fontWeight: "700" }}>Banners Vinilo</div>
                  <small style={{ color: "var(--text-secondary)" }}>Baja Rotación (-15%)</small>
                </div>
                <span className={`${styles.badge} ${styles.error}`}>Revisar</span>
              </div>
              <div className={styles.productItem}>
                <div>
                  <div style={{ fontWeight: "700" }}>Sobres Corporativos</div>
                  <small style={{ color: "var(--text-secondary)" }}>Stock Crítico</small>
                </div>
                <span className={`${styles.badge} ${styles.warning}`}>Pedir</span>
              </div>
            </div>
          </div>

          <div className={styles.card}>
            <h2><span className="material-symbols-outlined">format_list_numbered</span> Ranking Vendedores</h2>
            <div className={styles.productList}>
              <div className={styles.productItem}>
                <div>
                  <div style={{ fontWeight: "700" }}>Juan Pérez</div>
                  <small style={{ color: "var(--text-secondary)" }}>42 Ventas</small>
                </div>
                <div style={{ fontWeight: "700", color: "var(--primary)" }}>S/ 42.3k</div>
              </div>
              <div className={styles.productItem}>
                <div>
                  <div style={{ fontWeight: "700" }}>Maria Garcia</div>
                  <small style={{ color: "var(--text-secondary)" }}>38 Ventas</small>
                </div>
                <div style={{ fontWeight: "700", color: "var(--primary)" }}>S/ 35.1k</div>
              </div>
            </div>
          </div>
        </section>
      </div>
    </div>
  );
}
