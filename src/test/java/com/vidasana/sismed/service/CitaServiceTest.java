package com.vidasana.sismed.service;

import com.vidasana.sismed.entity.Cita;
import com.vidasana.sismed.repository.AtencionRepository;
import com.vidasana.sismed.repository.CitaRepository;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class CitaServiceTest {

    @Test
    void listarTodosMuestraComoAtendidasLasCitasConAtencion() {
        CitaRepository citaRepository = mock(CitaRepository.class);
        AtencionRepository atencionRepository = mock(AtencionRepository.class);
        CitaService citaService =
                new CitaService(citaRepository, atencionRepository);
        Cita citaAtendida = cita(12L);
        Cita citaPendiente = cita(13L);

        when(citaRepository.findAllByOrderByFechaHoraAsc())
                .thenReturn(List.of(citaAtendida, citaPendiente));
        when(atencionRepository.findCitaIdsWithAtencion(anyCollection()))
                .thenReturn(Set.of(12L));

        List<Cita> citas = citaService.listarTodos();

        assertEquals("ATENDIDA", citas.get(0).getEstado());
        assertEquals("PENDIENTE", citas.get(1).getEstado());
    }

    @Test
    void cambiarEstadoPermiteCancelarUnaCitaSinAtencion() {
        CitaRepository citaRepository = mock(CitaRepository.class);
        AtencionRepository atencionRepository = mock(AtencionRepository.class);
        CitaService citaService =
                new CitaService(citaRepository, atencionRepository);
        Cita cita = cita(14L);

        when(citaRepository.findById(14L)).thenReturn(Optional.of(cita));
        when(atencionRepository.existsByCitaId(14L)).thenReturn(false);
        when(citaRepository.save(cita)).thenReturn(cita);

        Cita actualizada = citaService.cambiarEstado(14L, "CANCELADA");

        assertEquals("CANCELADA", actualizada.getEstado());
        verify(citaRepository).save(cita);
    }

    @Test
    void cambiarEstadoNoMarcaAtendidaUnaCitaSinAtencion() {
        CitaRepository citaRepository = mock(CitaRepository.class);
        AtencionRepository atencionRepository = mock(AtencionRepository.class);
        CitaService citaService =
                new CitaService(citaRepository, atencionRepository);
        Cita cita = cita(15L);

        when(citaRepository.findById(15L)).thenReturn(Optional.of(cita));
        when(atencionRepository.existsByCitaId(15L)).thenReturn(false);

        assertThrows(
                IllegalStateException.class,
                () -> citaService.cambiarEstado(15L, "ATENDIDA")
        );
        verify(citaRepository, never()).save(cita);
    }

    @Test
    void cambiarEstadoNoPermiteCancelarUnaCitaAtendida() {
        CitaRepository citaRepository = mock(CitaRepository.class);
        AtencionRepository atencionRepository = mock(AtencionRepository.class);
        CitaService citaService =
                new CitaService(citaRepository, atencionRepository);
        Cita cita = cita(16L);

        when(citaRepository.findById(16L)).thenReturn(Optional.of(cita));
        when(atencionRepository.existsByCitaId(16L)).thenReturn(true);

        assertThrows(
                IllegalStateException.class,
                () -> citaService.cambiarEstado(16L, "CANCELADA")
        );
        verify(citaRepository, never()).save(cita);
    }

    private Cita cita(Long id) {
        Cita cita = new Cita();
        cita.setId(id);
        cita.setEstado("PENDIENTE");
        return cita;
    }
}
