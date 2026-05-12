package com.sgr_project.demo.common;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sgr_project.demo.common.entity.PeruApiCache;
import com.sgr_project.demo.common.exception.PeruApiException;
import com.sgr_project.demo.common.repository.PeruApiCacheRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@Slf4j
@Service
public class PeruApiIntegrationService {

    @Autowired
    private RestTemplate restTemplate;

    @Autowired
    private PeruApiCacheRepository cacheRepository;

    private final ObjectMapper objectMapper = new ObjectMapper();

    private static final String SUNAT_BASE_URL = "https://ww1.sunat.gob.pe/ol-ti-itfisdenreg/itfisdenreg.htm";
    private static final String DNI_REGEX = "^\\d{8}$";
    private static final String RUC_REGEX = "^\\d{11}$";

    /**
     * Consulta datos por DNI. Prioriza la caché local en MySQL.
     */
    public ApiPersonaData consultarDni(String dni) {
        validarFormato(dni, DNI_REGEX, "DNI inválido. Debe tener exactamente 8 dígitos.");

        // 1. Buscar en Cache
        Optional<PeruApiCache> cached = cacheRepository.findById(dni);
        if (cached.isPresent()) {
            log.info("Cache HIT para DNI: {}", dni);
            return mapCacheToDto(cached.get());
        }

        // 2. Consultar SUNAT
        log.info("Cache MISS. Consultando SUNAT para DNI: {}", dni);
        String url = UriComponentsBuilder.fromUriString(SUNAT_BASE_URL)
                .queryParam("accion", "obtenerDatosDni")
                .queryParam("numDocumento", dni)
                .toUriString();

        ApiPersonaData data = consumirApiExterna(url, "DNI");
        
        // 3. Guardar en Cache si tuvo éxito
        if (data != null) {
            cacheRepository.save(new PeruApiCache(dni, data.getNombre(), data.getApellido(), "DNI"));
        }
        
        return data;
    }

    /**
     * Consulta datos por RUC. Prioriza la caché local en MySQL.
     */
    public ApiPersonaData consultarRuc(String ruc) {
        validarFormato(ruc, RUC_REGEX, "RUC inválido. Debe tener exactamente 11 dígitos.");

        // 1. Buscar en Cache
        Optional<PeruApiCache> cached = cacheRepository.findById(ruc);
        if (cached.isPresent()) {
            log.info("Cache HIT para RUC: {}", ruc);
            return mapCacheToDto(cached.get());
        }

        // 2. Consultar SUNAT
        log.info("Cache MISS. Consultando SUNAT para RUC: {}", ruc);
        String url = UriComponentsBuilder.fromUriString(SUNAT_BASE_URL)
                .queryParam("accion", "obtenerDatosRuc")
                .queryParam("nroRuc", ruc)
                .toUriString();

        ApiPersonaData data = consumirApiExterna(url, "RUC");

        // 3. Guardar en Cache
        if (data != null) {
            cacheRepository.save(new PeruApiCache(ruc, data.getNombre(), "", "RUC"));
        }

        return data;
    }

    private void validarFormato(String input, String regex, String errorMsg) {
        if (input == null || !input.matches(regex)) {
            throw new PeruApiException(errorMsg);
        }
    }

    private ApiPersonaData consumirApiExterna(String url, String tipo) {
        HttpHeaders headers = new HttpHeaders();
        headers.set("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36");
        headers.setAccept(List.of(MediaType.APPLICATION_JSON, MediaType.TEXT_PLAIN));
        
        HttpEntity<String> entity = new HttpEntity<>(headers);

        try {
            ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.POST, entity, String.class);
            
            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                String bodyStr = response.getBody().trim();
                
                // Detectar si la SUNAT nos devolvió HTML de error en lugar de JSON
                if (bodyStr.startsWith("<")) {
                    log.error("La SUNAT devolvió HTML inesperado: {}", bodyStr.substring(0, Math.min(100, bodyStr.length())));
                    throw new PeruApiException("Error en el servidor de SUNAT (Respuesta no válida).");
                }

                return parsearRespuestaSunat(bodyStr);
            }
            
            throw new PeruApiException("Respuesta vacía o inválida de SUNAT.");

        } catch (HttpStatusCodeException e) {
            log.error("Error HTTP consultando SUNAT: {} - {}", e.getStatusCode(), e.getResponseBodyAsString());
            if (e.getStatusCode() == HttpStatus.TOO_MANY_REQUESTS) {
                throw new PeruApiException("Límite de consultas excedido en SUNAT. Intente más tarde.");
            }
            throw new PeruApiException("Error al comunicar con SUNAT (" + e.getStatusCode() + ").");
        } catch (ResourceAccessException e) {
            log.error("Timeout consultando SUNAT: {}", e.getMessage());
            throw new PeruApiException("El servicio de SUNAT está demorando demasiado. Intente nuevamente.");
        } catch (Exception e) {
            log.error("Error inesperado en consulta SUNAT: ", e);
            throw new PeruApiException("No se pudieron obtener los datos en este momento.");
        }
    }

    private ApiPersonaData parsearRespuestaSunat(String json) {
        try {
            Map<String, Object> body = objectMapper.readValue(json, Map.class);
            if ("success".equals(body.get("message"))) {
                List<Map<String, String>> lista = (List<Map<String, String>>) body.get("lista");
                if (lista != null && !lista.isEmpty()) {
                    Map<String, String> data = lista.get(0);
                    ApiPersonaData result = new ApiPersonaData();
                    
                    String nombreFull = data.getOrDefault("nombresapellidos", data.get("apenomdenunciado"));
                    if (nombreFull != null) {
                        result.setNombre(nombreFull.trim());
                        result.setApellido(""); // SUNAT devuelve todo en un solo campo a veces
                    }
                    return result;
                }
            }
            return null;
        } catch (Exception e) {
            log.error("Error parseando JSON de SUNAT: {}", json);
            return null;
        }
    }

    private ApiPersonaData mapCacheToDto(PeruApiCache cache) {
        ApiPersonaData dto = new ApiPersonaData();
        dto.setNombre(cache.getNombre());
        dto.setApellido(cache.getApellido());
        return dto;
    }

    public static class ApiPersonaData {
        private String nombre;
        private String apellido;

        public String getNombre() { return nombre; }
        public void setNombre(String nombre) { this.nombre = nombre; }
        public String getApellido() { return apellido; }
        public void setApellido(String apellido) { this.apellido = apellido; }
    }
}
