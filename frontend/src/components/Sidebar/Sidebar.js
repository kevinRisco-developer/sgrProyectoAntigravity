"use client";
import Link from "next/link";
import { usePathname } from "next/navigation";
import styles from "./Sidebar.module.css";

const MENU_GROUPS = [
  {
    title: "PRINCIPAL",
    items: [
      { label: "Dashboard", path: "/dashboard", icon: "dashboard" },
    ]
  },
  {
    title: "CATÁLOGO",
    items: [
      { label: "Categorías", path: "/categorias", icon: "category" },
      { label: "Productos", path: "/productos", icon: "inventory_2" },
      { label: "Gramaje", path: "/gramajes", icon: "layers" },
      { label: "Relación Prod.-Gramaje", path: "/relaciones", icon: "account_tree" },
    ]
  },
  {
    title: "OPERACIONES",
    items: [
      { label: "Clientes", path: "/clientes", icon: "groups" },
      { label: "Todas las Cotizaciones", path: "/cotizaciones", icon: "request_quote" },
      { label: "Detalle de Cotizaciones", path: "/cotizaciones/detalle", icon: "description" },
      { label: "Gastos por Cotización", path: "/cotizaciones/gastos", icon: "receipt_long" },
    ]
  },
  {
    title: "SISTEMA",
    items: [
      { label: "Usuarios", path: "/usuarios", icon: "group" },
      { label: "Roles", path: "/roles", icon: "admin_panel_settings" },
    ]
  }
];

export default function Sidebar() {
  const pathname = usePathname();

  const handleLogout = () => {
    localStorage.removeItem("token");
    window.location.href = "/login";
  };

  return (
    <aside className={styles.sidebar}>
      <div className={styles.logo}>
        <div className={styles.logoIcon}>G</div>
        <div className={styles.logoText}>
          <span className={styles.brand}>SGR</span>
          <span className={styles.subtitle}>Soluciones Gráficas</span>
        </div>
      </div>

      <nav className={styles.nav}>
        {MENU_GROUPS.map((group, gIdx) => (
          <div key={gIdx} className={styles.navGroup}>
            <span className={styles.groupTitle}>{group.title}</span>
            {group.items.map((item) => (
              <Link 
                key={item.path} 
                href={item.path}
                className={`${styles.navItem} ${pathname === item.path ? styles.active : ""}`}
              >
                <span className="material-symbols-outlined">{item.icon}</span>
                <span className={styles.label}>{item.label}</span>
              </Link>
            ))}
          </div>
        ))}
      </nav>

      <div className={styles.footer}>
        <button onClick={handleLogout} className={styles.logoutBtn}>
          <span className="material-symbols-outlined">logout</span>
          Salir
        </button>
      </div>
    </aside>
  );
}
