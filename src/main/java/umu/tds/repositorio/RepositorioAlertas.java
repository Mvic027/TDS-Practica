package umu.tds.repositorio;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import umu.tds.dominio.Alerta;
import umu.tds.dominio.Notificacion;

public interface RepositorioAlertas {

	void guardarAlerta(Alerta alerta);

	Optional<Alerta> buscarAlertaPorId(UUID id);

	boolean eliminarAlerta(UUID id);

	List<Alerta> obtenerAlertas();

	void guardarNotificacion(Notificacion notificacion);

	Optional<Notificacion> buscarNotificacionPorId(UUID id);

	List<Notificacion> obtenerNotificaciones();

	List<Notificacion> obtenerNotificacionesNoLeidas();
}
