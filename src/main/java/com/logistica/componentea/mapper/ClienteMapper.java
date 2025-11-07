package com.logistica.componentea.mapper;

import com.logistica.componentea.dto.ClienteCreateDTO;
import com.logistica.componentea.dto.ClienteResponseDTO;
import com.logistica.componentea.entity.Cliente;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Mapper para conversiones entre entidad Cliente y DTOs
 */
@Component
public class ClienteMapper {

    /**
     * Convierte de ClienteCreateDTO a entidad Cliente
     */
    public Cliente toEntity(ClienteCreateDTO dto) {
        if (dto == null) {
            return null;
        }

        return Cliente.builder()
                .nombre(dto.getNombre())
                .apellido(dto.getApellido())
                .email(dto.getEmail())
                .telefono(dto.getTelefono())
                .direccion(dto.getDireccion())
                .ciudad(dto.getCiudad())
                .pais(dto.getPais())
                .codigoPostal(dto.getCodigoPostal())
                .estado(dto.getEstado() != null ? dto.getEstado() : Cliente.EstadoCliente.ACTIVO)
                .build();
    }

    /**
     * Convierte de entidad Cliente a ClienteResponseDTO
     */
    public ClienteResponseDTO toResponseDTO(Cliente cliente) {
        if (cliente == null) {
            return null;
        }

        return ClienteResponseDTO.builder()
                .id(cliente.getId())
                .nombre(cliente.getNombre())
                .apellido(cliente.getApellido())
                .email(cliente.getEmail())
                .telefono(cliente.getTelefono())
                .direccion(cliente.getDireccion())
                .ciudad(cliente.getCiudad())
                .pais(cliente.getPais())
                .codigoPostal(cliente.getCodigoPostal())
                .estado(cliente.getEstado())
                .fechaCreacion(cliente.getFechaCreacion())
                .fechaActualizacion(cliente.getFechaActualizacion())
                .totalPedidos(cliente.getPedidos() != null ? cliente.getPedidos().size() : 0)
                .build();
    }

    /**
     * Convierte una lista de clientes a lista de ClienteResponseDTO
     */
    public List<ClienteResponseDTO> toResponseDTOList(List<Cliente> clientes) {
        if (clientes == null) {
            return null;
        }

        return clientes.stream()
                .map(this::toResponseDTO)
                .collect(Collectors.toList());
    }

    /**
     * Actualiza una entidad Cliente con datos de ClienteCreateDTO
     */
    public void updateEntity(Cliente cliente, ClienteCreateDTO dto) {
        if (cliente == null || dto == null) {
            return;
        }

        cliente.setNombre(dto.getNombre());
        cliente.setApellido(dto.getApellido());
        cliente.setEmail(dto.getEmail());
        cliente.setTelefono(dto.getTelefono());
        cliente.setDireccion(dto.getDireccion());
        cliente.setCiudad(dto.getCiudad());
        cliente.setPais(dto.getPais());
        cliente.setCodigoPostal(dto.getCodigoPostal());

        if (dto.getEstado() != null) {
            cliente.setEstado(dto.getEstado());
        }
    }

    /**
     * Convierte de entidad Cliente a ClienteResponseDTO simple (sin pedidos)
     */
    public ClienteResponseDTO toSimpleResponseDTO(Cliente cliente) {
        if (cliente == null) {
            return null;
        }

        return ClienteResponseDTO.builder()
                .id(cliente.getId())
                .nombre(cliente.getNombre())
                .apellido(cliente.getApellido())
                .email(cliente.getEmail())
                .telefono(cliente.getTelefono())
                .direccion(cliente.getDireccion())
                .ciudad(cliente.getCiudad())
                .pais(cliente.getPais())
                .codigoPostal(cliente.getCodigoPostal())
                .estado(cliente.getEstado())
                .fechaCreacion(cliente.getFechaCreacion())
                .fechaActualizacion(cliente.getFechaActualizacion())
                .totalPedidos(0) // No cargamos los pedidos para evitar lazy loading
                .build();
    }
}