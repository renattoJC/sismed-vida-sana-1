package com.vidasana.sismed.service;

import com.vidasana.sismed.entity.Cita;
import com.vidasana.sismed.repository.AtencionRepository;
import com.vidasana.sismed.repository.CitaRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class CitaService {

    private final CitaRepository citaRepository;
    private final AtencionRepository atencionRepository;

    public CitaService(
            CitaRepository citaRepository,
            AtencionRepository atencionRepository) {

        this.citaRepository = citaRepository;
        this.atencionRepository = atencionRepository;
    }

    public List<Cita> listarTodos() {
        return reflejarAtenciones(citaRepository.findAllByOrderByFechaHoraAsc());
    }

    public Optional<Cita> buscarPorId(Long id) {
        return citaRepository.findById(id)
                .map(cita -> {
                    if (atencionRepository.existsByCitaId(id)) {
                        cita.setEstado("ATENDIDA");
                    }
                    return cita;
                });
    }

    public Cita guardar(Cita cita) {
        return citaRepository.save(cita);
    }

    public Cita actualizar(Cita cita) {
        return citaRepository.save(cita);
    }

    public Cita cambiarEstado(Long id, String nuevoEstado) {
        if (nuevoEstado == null || nuevoEstado.isBlank()) {
            throw new IllegalArgumentException("Debe seleccionar un estado");
        }

        String estado = nuevoEstado.trim().toUpperCase(Locale.ROOT);
        if (!Set.of("PENDIENTE", "ATENDIDA", "CANCELADA").contains(estado)) {
            throw new IllegalArgumentException("El estado seleccionado no es válido");
        }

        Cita cita = citaRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("La cita no existe"));
        boolean tieneAtencion = atencionRepository.existsByCitaId(id);

        if (tieneAtencion && !"ATENDIDA".equals(estado)) {
            throw new IllegalStateException(
                    "No se puede cambiar el estado: la cita ya tiene una atención registrada");
        }

        if (!tieneAtencion && "ATENDIDA".equals(estado)) {
            throw new IllegalStateException(
                    "Para marcar la cita como atendida, primero registre la atención");
        }

        cita.setEstado(estado);
        return citaRepository.save(cita);
    }

    public void eliminar(Long id) {
        citaRepository.deleteById(id);
    }

    public List<Cita> listarPorEstado(String estado) {
        return reflejarAtenciones(
                citaRepository.findByEstadoOrderByFechaHoraAsc(estado));
    }

    private List<Cita> reflejarAtenciones(List<Cita> citas) {
        if (citas.isEmpty()) {
            return citas;
        }

        var citaIds = citas.stream()
                .map(Cita::getId)
                .collect(Collectors.toSet());
        var citaIdsAtendidas =
                atencionRepository.findCitaIdsWithAtencion(citaIds);

        citas.stream()
                .filter(cita -> citaIdsAtendidas.contains(cita.getId()))
                .forEach(cita -> cita.setEstado("ATENDIDA"));

        return citas;
    }
}