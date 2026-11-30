package umu.tds.repositorio;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

import umu.tds.dominio.Alerta;
import umu.tds.dominio.Notificacion;

public class RepositorioAlertasMemoria implements RepositorioAlertas {

	private static RepositorioAlertasMemoria repositorio = null;
	
	private final Map<UUID,Alerta> alertas;
	private final Map<UUID, Notificacion> notificaciones;
	
	private  RepositorioAlertasMemoria() {
		this.alertas = new HashMap<>();
		this.notificaciones = new HashMap<>();
	}
	
	public static RepositorioAlertasMemoria getInstancia() {
		if(repositorio == null)
			repositorio = new RepositorioAlertasMemoria();
		return repositorio;
		
	}

	@Override
	public void guardarAlerta(Alerta alerta) {
		Objects.requireNonNull(alerta,"La alerta no puede ser vacia");
		alertas.put(alerta.getId(), alerta);
		
	}

	@Override
	public Optional<Alerta> buscarAlertaPorId(UUID id) {
		Objects.requireNonNull(id,"Se necesita un id valido para buscar");
		return Optional.ofNullable(alertas.get(id));
	}

	@Override
	public boolean eliminarAlerta(UUID id) {
		Objects.requireNonNull(id,"Se necesita un id valido para eliminar");
		return alertas.remove(id) != null;
	}

	@Override
	public List<Alerta> obtenerAlertas() {
		return List.copyOf(alertas.values());
	}

	@Override
	public void guardarNotificacion(Notificacion notificacion) {
		Objects.requireNonNull(notificacion, "La notificacion debe ser valida");
		notificaciones.put(notificacion.getId(), notificacion);
	}

	@Override
	public Optional<Notificacion> buscarNotificacionPorId(UUID id) {
		Objects.requireNonNull(id,"Se necesita un id valido para buscar");
		return Optional.ofNullable(notificaciones.get(id));
	}

	@Override
	public List<Notificacion> obtenerNotificaciones() {
		return List.copyOf(notificaciones.values());
	}

	@Override
	public List<Notificacion> obtenerNotificacionesNoLeidas() {
		return notificaciones.values().stream()
				.filter(n -> !n.isLeida())
				.toList();
	}

	
	
	
	
}
