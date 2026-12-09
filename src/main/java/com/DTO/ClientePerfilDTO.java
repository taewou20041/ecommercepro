package com.DTO;

import com.Entidad.Cliente;
import com.Entidad.Pedido;
import com.MongoDB.Documento.ClienteInfo;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ClientePerfilDTO {
    private Cliente cliente;
    private List<Pedido> pedidos;
    private ClienteInfo clienteInfo;
}
