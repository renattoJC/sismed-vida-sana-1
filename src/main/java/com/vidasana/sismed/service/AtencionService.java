package com.vidasana.sismed.service;

import com.vidasana.sismed.entity.Atencion;
import com.vidasana.sismed.repository.AtencionRepository;
import com.vidasana.sismed.repository.CitaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class AtencionService {

    private final AtencionRepository atencionRepository;
    private final CitaRepository citaRepository;

    public AtencionService(
            AtencionRepository atencionRepository,
            CitaRepository citaRepository) {

        this.atencionRepository = atencionRepository;
        this.citaRepository = citaRepository;
    }

    public List<Atencion> listarTodos() {
        return atencionRepository.findAll();
    }

    public Optional<Atencion> buscarPorId(Long id) {
        return atencionRepository.findById(id);
    }

    public Optional<Atencion> buscarPorCita(Long citaId) {
        return atencionRepository.findByCitaId(citaId);
    }

    @Transactional
    public Atencion guardar(Atencion atencion) {
        var cita = atencion.getCita();
        cita.setEstado("ATENDIDA");
        atencion.setCita(citaRepository.save(cita));

        return atencionRepository.save(atencion);
    }

    public Atencion actualizar(Atencion atencion) {
        return atencionRepository.save(atencion);
    }

    public void eliminar(Long id) {
        atencionRepository.deleteById(id);
    }

    public boolean existePorCita(Long citaId) {
        return atencionRepository.existsByCitaId(citaId);
    }
}