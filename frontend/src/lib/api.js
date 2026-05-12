const BASE_URL = "http://localhost:8080/api";

async function fetchWithAuth(endpoint, options = {}) {
  const token = localStorage.getItem("token");
  const headers = { ...options.headers };

  // Si no es FormData, ponemos el Content-Type por defecto
  if (!(options.body instanceof FormData)) {
    headers["Content-Type"] = "application/json";
  }

  if (token) {
    headers["Authorization"] = `Bearer ${token}`;
  }

  const response = await fetch(`${BASE_URL}${endpoint}`, {
    ...options,
    headers,
  });

  if (response.status === 401 || response.status === 403) {
    localStorage.removeItem("token");
    if (typeof window !== "undefined") window.location.href = "/login";
    throw new Error("Sesión expirada o no autorizada");
  }

  const data = await response.json();
  if (!response.ok) {
    throw new Error(data.message || "Error en la petición");
  }
  return data || { data: null };
}

export const api = {
  get: (endpoint) => fetchWithAuth(endpoint, { method: "GET" }),
  post: (endpoint, body) => fetchWithAuth(endpoint, { method: "POST", body: JSON.stringify(body) }),
  postMultipart: (endpoint, formData) => fetchWithAuth(endpoint, { method: "POST", body: formData }),
  put: (endpoint, body) => fetchWithAuth(endpoint, { method: "PUT", body: JSON.stringify(body) }),
  patch: (endpoint, body) => fetchWithAuth(endpoint, { method: "PATCH", body: JSON.stringify(body) }),
  delete: (endpoint) => fetchWithAuth(endpoint, { method: "DELETE" }),
  getBlob: async (endpoint) => {
    const token = localStorage.getItem("token");
    const headers = {};
    if (token) headers["Authorization"] = `Bearer ${token}`;
    
    const response = await fetch(`${BASE_URL}${endpoint}`, {
      method: "GET",
      headers,
    });

    if (!response.ok) {
      if (response.status === 401 || response.status === 403) {
        localStorage.removeItem("token");
        if (typeof window !== "undefined") window.location.href = "/login";
        throw new Error("Sesión expirada o no autorizada");
      }
      throw new Error("Error al obtener el archivo");
    }
    return response.blob();
  }
};
