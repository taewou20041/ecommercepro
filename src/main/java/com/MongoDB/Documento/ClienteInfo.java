package com.MongoDB.Documento;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Document(collection = "clientes_info")
public class ClienteInfo {

    @Id
    private String id;

    private Long idCliente;

    private List<Comentario> comentarios;

    private Map<String, Object> preferencias; // idioma, metodoPago, notificaciones

    public static class Comentario {
        private String texto;
        private LocalDateTime fecha;

        public String getTexto() {
            return texto;
        }

        public void setTexto(String texto) {
            this.texto = texto;
        }

        public LocalDateTime getFecha() {
            return fecha;
        }

        public void setFecha(LocalDateTime fecha) {
            this.fecha = fecha;
        }
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public Long getIdCliente() {
        return idCliente;
    }

    public void setIdCliente(Long idCliente) {
        this.idCliente = idCliente;
    }

    public List<Comentario> getComentarios() {
        return comentarios;
    }

    public void setComentarios(List<Comentario> comentarios) {
        this.comentarios = comentarios;
    }

    public Map<String, Object> getPreferencias() {
        return preferencias;
    }

    public void setPreferencias(Map<String, Object> preferencias) {
        this.preferencias = preferencias;
    }
}